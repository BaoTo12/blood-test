# Instrument Service — Flows & Implementation (for backend/frontend engineers)

> Purpose: single-file reference that converts SRS flows and the provided DB schema into concrete UI flows, API endpoints, DB operations, validations, and Definition-of-Done (DoD). Focused on Warehouse / Instrument / Reagent / Run flows.

---

## Table of Contents
1. Overview
2. Flow 1 — Instrument Management
3. Flow 2 — Test Run (Start → Process → Complete)
4. Flow 3 — Sync & Backup (Monitoring ↔ TestOrder)
5. Flow 4 — Data Cleanup (Manual & Auto)
6. Flow 5 — Reagent Lifecycle (Install → Use → Replace)
7. Flow 6 — Vendor & Supply Intake
8. Configurations & Model-specific settings
9. Events, Monitoring & Health Checks
10. API Surface (suggested endpoints + payloads)
11. DB mapping (SQL tables & constraints used per flow)
12. Acceptance Criteria / DoD per user story
13. QA checklist and edge-case notes
14. Migration / rollout notes

---

## 1. Overview
This document translates the SRS and the supplied SQL schema into repeatable engineering flows. Each flow contains:
- Actor (who triggers)
- UI steps (for frontend)
- Server-side validations & DB operations (for backend)
- Events published to message broker
- Failure modes and rollback/compensation actions
- DoD (Definition of Done)

Assumptions:
- Message broker available for events (topic names are suggested)
- HL7 messages stored raw in `raw_results` for backup and replay
- Reagents follow `reagent_batches`, `reagent_installations`, `reagent_usage`, and `reagent_history`

---

## 2. Flow 1 — Instrument Management
**Actors:** Lab Manager, Service, Admin

### Typical sub-flows
#### 2.1 Add new instrument
- UI: Warehouse → Add New Instrument (form: name, model, serial_number, location, optional clone-from)
- Backend validations:
  - `serial_number` + `model` uniqueness: check `instruments` (`uq_serial_model`)
  - Model allowed in config? optional
  - If clone option: copy reagent installations + configurations (clone as new rows with new UUIDs)
- DB actions (transactional):
  1. INSERT INTO `instruments` (fields)
  2. INSERT INTO `instrument_events` (event_type='INSTRUMENT_ADDED', actor, payload)
- Publish: `instrument.events` `{type: "INSTRUMENT_ADDED", instrumentId}`
- DoD: instrument row exists, event log inserted, UI confirmation returned

#### 2.2 Change instrument mode (e.g., INACTIVE → MAINTENANCE → READY)
- UI: Change Mode modal (require reason when entering MAINTENANCE)
- Backend validations:
  - Cannot change to MAINTENANCE if `test_runs` has a RUNNING record for the instrument
  - Transition to READY requires reagent sufficiency & QC flags if enforced
- DB actions:
  - UPDATE `instruments` set `status`
  - INSERT `instrument_events` (previous_status, new_status, qc_passed boolean, reason)
- Publish: `instrument.mode.change`
- Failure: if validation fails, return HTTP 400 + clear message; no DB changes
- DoD: status updated, event inserted, message broker publish succeeded (or queued)

#### 2.3 View instruments / status
- Query: SELECT from `instruments` with JOINs to latest reagent_installations and aggregated reagent levels
- Indexes: `idx_instruments_status`, `idx_instruments_serial_model` assist queries
- DoD: pagination, filters (status, model, location), 200ms response SLA for first page

#### 2.4 Auto-delete deactivated instrument
- Scheduled job (cron) checks `instruments` with `status = 'INACTIVE'` and `updated_at < now() - interval '90 days'` (SRS says 3 months)
- Action: delete or soft-delete depending on policy (SRS: delete; but schema has no soft-delete flag on instruments — consider `deleted_at` column addition)
- Event: `instrument.events` with `RAW_RESULTS_AUTO_DELETED` for associated raw_results cleanup.
- DoD: scheduled task logged, deletion audited, cancellation when re-activated

---

## 3. Flow 2 — Test Run (Start → Process → Complete)
**Actors:** Lab Technician (operator), System (automation)

### Preconditions
- Instrument `status = 'READY'`
- No active `test_runs` for the instrument with `status = 'RUNNING'`
- Reagents sufficient for requested sample count

### 3.1 Start Run (Pre-run validations)
- UI: Start Run modal (choose instrument, scans/barcodes list, estimated samples)
- Backend:
  1. Validate instrument status (SELECT instruments WHERE id = ? AND status = 'READY')
  2. Ensure reagents: query `reagent_installations` for `instrument_id` and sum `current_quantity` by type vs required per-sample consumption (from `configurations` SPECIFIC or GENERAL)
  3. Insert `test_runs` with `status = 'RUNNING'`, generate human-friendly `run_id`
  4. UPDATE `instruments` set `status = 'PROCESSING'`
  5. INSERT `instrument_events` (RUN_STARTED)
- Transaction: commit `test_runs` and `instruments` status update together. Event insertion/publish may happen after commit.

### 3.2 Per-sample processing (automated)
For each sample (loop):
- System receives HL7 or the physical analyzer pushes HL7 lines.
- Record reagent usage: INSERT INTO `reagent_usage` (run_id, installation_id, quantity_used, unit)
- Decrement installation: UPDATE `reagent_installations` SET current_quantity = current_quantity - quantity_used
- Save raw result: INSERT INTO `raw_results` (instrument_id, run_id, barcode, hl7_message, sent_to_monitoring, sent_to_test_order)
- Publish event: `test_results.new` with minimal metadata
- If publish to Test Order Service fails, mark `raw_results.sent_to_testorder = false` and continue (do not roll back run)

**Important constraints**
- Atomicity of reagent update per-sample must be ACID: use row-level locking (`SELECT ... FOR UPDATE`) when updating `reagent_installations` to prevent races between simultaneous runs (if multiple runs allowed across instruments sharing same batch)
- Validate `chk_usage_positive` and `chk_current_lte_installed`

### 3.3 End Run
- After last sample processed, update `test_runs.status = 'COMPLETED'` and `completed_at` set
- Update instrument `status = 'READY'`
- Insert `instrument_events` RUN_COMPLETED with payload (duration, sample_count)
- Reagent low-level check: create alerts if any `current_quantity` < threshold (configurable)

### Failure handling during run
- If instrument error occurs: set `test_runs.status = 'FAILED'`, update `instruments.status = 'MAINTENANCE'`, insert event with reason
- If reagent shortage mid-run: optionally pause run or mark remaining samples as PENDING depending on business rule

---

## 4. Flow 3 — Sync & Backup (Monitoring ↔ TestOrder)
**Actors:** Monitoring service (consumer/publisher), Test Order Service

### 4.1 Save raw HL7 backup
- Every HL7 received from instrument is written into `raw_results` as backup before attempting external publishes

### 4.2 Publish results to Test Order Service
- Attempt publish to Test Order Service. If fails:
  - leave `raw_results.sent_to_testorder = false`
  - log retry attempts and publish to monitoring with `sent_to_monitoring = true` if monitoring is available

### 4.3 Sync mechanism
- When Test Order Service recovers, it emits `sync_request` containing `last_sync` timestamp
- Monitoring queries `raw_results WHERE sent_to_testorder = false AND created_at > last_sync` and republishes
- Upon ACK from Test Order Service: update `raw_results.testorder_ack_at = NOW()`, `sent_to_testorder = true`

### Idempotency
- `run_id` and `raw_results.id` must be included in messages and Test Order Service should perform idempotent writes based on `run_id` + `barcode` or HL7 message control ID

---

## 5. Flow 4 — Data Cleanup (Manual & Auto)
**Actors:** Lab Technician (manual), System (scheduled)

### 4.1 Manual delete
- UI: instrument → Raw Results → select date range → Delete
- Backend checks:
  - SELECT COUNT(*) FROM raw_results WHERE created_at BETWEEN a AND b AND can_delete = false
  - If count > 0: block deletion, return list sample IDs that are not backed up
  - If OK: UPDATE raw_results SET deleted_at = NOW(), deleted_by = current_user
  - Insert instrument_event RAW_RESULTS_DELETED

### 4.2 Auto delete
- Cron job runs daily at 02:00, batches older than retention (90 days) with `can_delete = true`
- Updates `deleted_at` and `deleted_by = system` in batches (e.g., 1000 rows)
- Alert to admin if count of older-than-retention but `can_delete = false` > 0

---

## 6. Flow 5 — Reagent Lifecycle
**Actors:** Lab Technician, Vendor, System

### 6.1 Vendor supply intake
- UI: Add Vendor Supply (PO number, order_date, receipt_date, received_by, quantities)
- For each reagent lot received: INSERT INTO `reagent_batches` (vendor_supply_id, reagent_type, lot_number, expiry_date, total_quantity, remaining_quantity, unit)
- Optionally create `vendor_supplies` record linking to `reagent_batches`

### 6.2 Install reagent on instrument
- UI: Instrument → Reagents → Install new reagent (choose batch)
- Validations: expiry_date > today, installed_quantity <= batch.remaining_quantity
- DB actions:
  - INSERT INTO `reagent_installations` (instrument_id, batch_id, status='INSTALLED', installed_quantity, current_quantity, unit)
  - UPDATE `reagent_batches` SET remaining_quantity = remaining_quantity - installed_quantity
  - INSERT INTO `reagent_history` (installation_id, previous_status, new_status, operator_id)

### 6.3 Use reagent (during runs)
- For each sample, INSERT `reagent_usage` and UPDATE `reagent_installations.current_quantity`
- When `current_quantity` approaches thresholds, generate alert levels (LOW/CRITICAL)

### 6.4 Remove / replace reagent
- UI: Mark as `NOT_IN_USE` or `REMOVED`
- DB: UPDATE `reagent_installations` status and set `removed_at` as appropriate
- Append `reagent_history`

---

## 7. Flow 6 — Vendor & Supply Intake
- Ensure `vendors` has valid contact data
- `vendor_supplies` must include `quantity_received` constraint (schema had a `CONSTRAINT chk_supply_quantity_positive` referencing `quantity_received` which must exist — ensure column exists in schema)
- For each vendor supply line: create `reagent_batches` rows
- Audit: vendor supply entries insert `instrument_events` and `reagent_history` entries as needed

---

## 8. Configurations & Model-specific settings
- Table `configurations` stores key, scope (`GENERAL` or `SPECIFIC`) and a JSONB `value`
- Typical keys: `reagent_usage`, `wbc_normal_range`, `lockout_policy`, `session_timeout`
- Lookups to drive per-model reagent volumes, thresholds, and validation rules
- Strategy: when validating reagent sufficiency, first look for `SPECIFIC` configuration for `instrument_model`, fallback to `GENERAL`

Example SQL to read reagent usage per-sample:
```sql
SELECT value->>'diluent' as diluent_per_sample
FROM configurations
WHERE key='reagent_usage' AND (scope='SPECIFIC' AND instrument_model='Sysmex XN-Series')
UNION
SELECT value->>'diluent' FROM configurations WHERE key='reagent_usage' AND scope='GENERAL' LIMIT 1;
```

---

## 9. Events, Monitoring & Health Checks
- Topics:
  - `instrument.events`
  - `test_results.new`
  - `monitoring.health`
  - `cleanup.report`
- Monitoring health checks: periodic check of message broker, and dependent services; log to centralized event logs and raise alerts
- Event schema should include: `event_type`, `timestamp`, `actor`, `payload`, `trace_id` for distributed tracing

---

## 10. API Surface (suggested)
```
POST   /api/v1/instruments            -> create instrument
GET    /api/v1/instruments           -> list instruments (filters=status,model)
GET    /api/v1/instruments/:id       -> view instrument detail
PATCH  /api/v1/instruments/:id/mode  -> change mode {new_status, reason, qc_passed}
POST   /api/v1/instruments/:id/reagents/install -> install reagent
POST   /api/v1/test-runs/start       -> start run {instrument_id, barcodes[]}
POST   /api/v1/test-runs/:id/finish  -> finish run (or done automatically)
GET    /api/v1/raw-results           -> query raw results with filters
POST   /api/v1/vendor-supplies       -> create vendor supply and batches
POST   /api/v1/configurations        -> upsert config
POST   /internal/sync/raw-results    -> endpoint used by monitoring to re-send pending raw results
```

**Idempotency keys:** include `Idempotency-Key` or rely on `run_id`/`hl7 control id` to prevent duplicates.

---

## 11. DB mapping (which tables are touched per flow)
- Instruments: `instruments`, `instrument_events`
- Runs & results: `test_runs`, `raw_results`, `reagent_usage`
- Reagents: `vendor_supplies`, `reagent_batches`, `reagent_installations`, `reagent_history`
- Config: `configurations`
- Monitoring/audits: `instrument_events`, `raw_results.sent_to_monitoring` flags

---

## 12. Acceptance Criteria / DoD per user story (practical checklist)
Each story must include:
- ✅ API contract (openapi / swagger) and example requests
- ✅ Unit tests covering happy path + 3 error cases
- ✅ Integration tests covering DB state changes (use test container)
- ✅ E2E scenario testing with mocked Message Broker
- ✅ Logging and metrics: counts of runs started / completed, reagent level alerts
- ✅ Security: endpoints protected via IAM (roles: ADMIN, SERVICE, LAB_MANAGER, LAB_USER)
- ✅ Documentation: update this markdown & instrument_service_readme

Example DoD for "Start Run":
- API documented
- Pre-run validations covered by unit tests
- `test_runs` row created and `instruments.status` updated atomically
- Published `RUN_STARTED` event (or queued) and test run completes status transition
- Manual QA: simulate Test Order Service offline and verify `raw_results.sent_to_testorder=false`

---

## 13. QA checklist & edge cases
- Race conditions when two operators attempt `Start Run` for same instrument
- Partial failures during reagent consumption update — ensure idempotent retry logic
- Expired reagent installation should be flagged and optionally block runs
- HL7 large messages — ensure raw_results.hl7_message column size and indexing policy
- Retention & GDPR / privacy: consider redaction or encryption at rest for `hl7_message`

---

## 14. Migration & rollout notes
- Add missing `deleted_at` columns where needed (instruments) if soft-delete is preferred
- Perform DB migration in a zero-downtime fashion: add columns with defaults then migrate logic
- Seed `configurations` for models supported in the lab
- Back up existing `raw_results` before enabling auto cleanup

---

## Appendix — Example cURL & SQL snippets
**Start Run (sample cURL)**
```bash
curl -X POST https://lab.example.com/api/v1/test-runs/start \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"instrument_id":"<uuid>", "barcodes": ["BC-2025-001","BC-2025-002"]}'
```

**Atomic reagent update (pseudo SQL)**
```sql
BEGIN;
-- lock installation row
SELECT * FROM reagent_installations WHERE id = $inst_id FOR UPDATE;
UPDATE reagent_installations SET current_quantity = current_quantity - $qty WHERE id=$inst_id;
INSERT INTO reagent_usage (...) VALUES (...);
COMMIT;
```

---

## Next steps / Suggestions
- Convert each major flow above into a concrete Jira epic → user stories → tasks (include story points)
- Add automated tests using Testcontainers for Postgres and a Mock broker
- Add runbook for troubleshooting failed syncs and critical reagent alerts

---

*Prepared for: Backend & Frontend engineers — focused on clarity and actionability.*



*Questions for you to refine this deliverable:*
1. Do you want soft-delete or hard-delete for `instruments` and `raw_results` by default? (SRS implies both for RAW results; instruments were auto-deleted.)
2. Which message broker are we using (Kafka / RabbitMQ / NATS)? This affects publishing guarantees and client libraries.
3. Do you want per-model reagent consumption stored as numeric values (e.g., 2.0 ml) instead of free-text (current sample JSON in configurations)?

Please tell me which choices and I will update the flows and split into Jira-ready user stories.


## Additional flows — Complete coverage
Below are extra flows to ensure the application covers all realistic operations across admin, integrations, compliance, and operational continuity. Each flow includes: Actor, UI steps, Backend actions & DB touches, Events published, and Definition of Done (DoD).

### Flow 7 — User & Role Management
**Actors:** System Admin
- UI: Admin → Users → Create / Edit / Deactivate user (fields: name, email, roles, phone, teams)
- Backend: validations for unique email, password strength, role existence; create audit entry in `instrument_events` or a dedicated `user_events` table (recommended addition)
- DB touches: new `users` table (if not present), `roles`, `user_roles`, `sessions`
- Events: `user.created`, `user.role.updated`
- DoD: CRUD endpoints, unit tests, role-based protection enforced across API surface, audit logs for changes

### Flow 8 — Authentication & Authorization
**Actors:** All Users
- UI: Login (username/password, MFA), Password reset flow, Session management
- Backend: JWT/opaque session creation, MFA via TOTP or SMS, session revocation, login attempt throttling (use `configurations.lockout_policy`)
- DB touches: `users`, `sessions`, `failed_logins`
- Security: rate limiting, password hashing (argon2/bcrypt), refresh token rotation
- DoD: secure login + MFA, password reset with email token, tests for auth flows

### Flow 9 — Audit & Compliance (Immutable Logs)
**Actors:** Auditors, Admin
- UI: Audit Viewer (filters by actor, event type, date)
- Backend: write immutable audit logs for critical actions (create/update/delete on instruments, reagents, test_runs, raw_results exports)
- DB touches: `audit_logs` (append-only), or use separate write-ahead log service
- Events: write audit entries on every state-changing API; retention policy enforced via admin-configurable rules
- DoD: searchable audit viewer, exportable CSV, retention & WORM capabilities depending on policy

### Flow 10 — Notifications & Alerting
**Actors:** Lab Techs, Admins
- UI: Settings for alerts (email, SMS, webhook), alert inbox
- Backend: alert generation for reagent low/expired, instrument errors, failed syncs, data retention warnings; deduplication and escalation rules
- DB touches: `alerts` table, `notification_channels`
- Events: `alert.created`, `alert.acknowledged`
- DoD: alert triggers implemented, delivery retries, acknowledgement APIs, tests for deduplication and escalation

### Flow 11 — Reporting & Analytics
**Actors:** Managers, QA
- UI: Reports dashboard (daily runs, reagent consumption, failure rates, SLA metrics) with export to CSV/PDF
- Backend: scheduled ETL jobs or materialized views; pre-aggregated metrics for performance
- DB touches: `reports`, `report_aggregates` or materialized views on `test_runs`, `reagent_usage`, `raw_results`
- DoD: several standard reports implemented, able to schedule and export, docs for custom report queries

### Flow 12 — Instrument Maintenance, Service & Calibration
**Actors:** Service Engineer, Lab Manager
- UI: Create maintenance ticket, schedule calibration, record actions and parts used
- Backend: lifecycle of maintenance tickets; block runs during maintenance (instrument status change); link maintenance to `instrument_events` and optionally `reagent_history` if replaced during service
- DB touches: `maintenance_tickets`, `maintenance_logs`, update `instruments.status`
- Events: `maintenance.scheduled`, `maintenance.completed`
- DoD: ticket creation, instrument blocking, activity log, tests for status transitions

### Flow 13 — HL7 / LIS / EHR Integration (Inbound & Outbound)
**Actors:** Integration Engineer, System
- UI: Integration settings (endpoints, ack behavior, mapping rules), HL7 viewer
- Backend: robust HL7 ingestion with validation, mapping HL7 to `raw_results` and `test_orders`, ACK handling, idempotency, transformation rules for EHR/LIS
- DB touches: `raw_results`, `test_runs`, `configurations` for mapping rules
- Events: `hl7.received`, `hl7.ack.sent`
- DoD: message parsing rules, idempotent writes, retry & DLQ for bad messages, integration tests with sample HL7

### Flow 14 — Bulk Import / Export & Data Portability
**Actors:** Admin, Data Engineer
- UI: Bulk import for instruments, vendors, supplies (CSV/XLSX), data export (CSV/JSON) per date range
- Backend: validation pipeline, dry-run mode, large-file queuing, transactional import with per-row error reporting
- DB touches: many tables depending on import; consider staging tables for import
- DoD: dry-run implemented, detailed import report, rollback on fatal errors, tests for large imports

### Flow 15 — Backup, Disaster Recovery & Retention
**Actors:** SRE, Admin
- UI: Backup status dashboard, restore points listing, manual restore action
- Backend: schedule DB backups, verify checksum, store backups in offsite storage, automated restore drills, retention policy enforcement for `raw_results` and audit logs
- DoD: documented RTO/RPO, automated backups, restore tested in staging, alerts on failed backups

### Flow 16 — Monitoring, Metrics & Health Endpoints
**Actors:** SRE, Admin
- UI: System health dashboard (queue lengths, DB connections, run latencies, failed job counts)
- Backend: Prometheus metrics, health endpoints `/health/live`, `/health/ready`, alerting rules
- DoD: instrumented metrics for core functions, runbook for major alerts, dashboards

### Flow 17 — Versioning, Feature Flags & Gradual Rollout
**Actors:** Product, SRE
- UI: Admin feature flag panel, environment targeting
- Backend: feature flag checks, config-driven toggles in `configurations`, internal metrics to observe rollout impact
- DoD: safe rollout via flags, ability to rollback instantly, automated metrics for feature health

### Flow 18 — Mobile / Offline Mode (Optional)
**Actors:** Lab Technician (in field)
- UI: mobile-friendly pages with offline caching for key actions (scan barcode, queue results)
- Backend: sync endpoint to accept batched offline payloads; conflict resolution strategy for concurrent updates
- DoD: offline queueing, sync with idempotency, tests for conflict cases

### Flow 19 — Consent, PII Handling & Data Redaction
**Actors:** Compliance Officer
- UI: PII redaction settings, consent management
- Backend: redaction pipeline for `hl7_message`, encryption at rest for sensitive fields, selective export masking
- DoD: PII policies enforced, exportable audit trail of redactions, tests for redaction correctness

### Flow 20 — API Rate Limiting & Throttling
**Actors:** External Integrations, SRE
- UI: API usage dashboard, per-client rate limits
- Backend: API gateway or in-app rate-limiter; throttling strategies with appropriate HTTP status codes and retry-after headers
- DoD: per-client limits enforced, graceful error messages, monitoring for limit breaches

---

## Closing notes
These additional flows complete the operational, security, integration, and administrative coverage for the instrument service. If you want, I can now:
- Convert each flow into epics → user stories with story points and DoD
- Generate a CSV or markdown-ready backlog for Jira import
- Produce sequence diagrams for the trickier flows (e.g., HL7 ingestion, reagent consumption during parallel runs)

Tell me which of the above you'd like turned into epics & stories next, and whether to assume soft-delete or hard-delete for instruments/raw_results when creating acceptance criteria.
