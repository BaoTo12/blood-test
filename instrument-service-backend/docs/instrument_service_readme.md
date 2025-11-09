# Instrument Service - Functional & Development README


**Purpose:**
 the component responsible for managing hematology analyzers (instruments), reagent inventory, configurations, instrument lifecycle, running blood sample analysis, publishing raw HL7 results and providing sync/backfill capabilities to other services (TestOrder Service, Monitoring Service).


---

## 1. Glossary (Domain Terms)
- **Instrument**: A hematology analyzer connected to the system (e.g., Sysmex, Mindray). The service keeps metadata, status, reagents, and raw result backups for each instrument.
- **Reagent**: Consumable chemicals used by instruments (Diluent, Lysing, Staining, Clotting, Cleaner). Tracked per instrument with lot, expiry, quantity, vendor.
- **Test Order**: Domain owned by TestOrder Service. Instrument Service references testOrderId but does not own the canonical TestOrder.
- **Raw Result (HL7)**: The raw HL7 message produced by an instrument after analyzing a cassette/sample. Instrument Service stores raw HL7, publishes it, and marks delivery flags.
- **Flagging Set / Configuration**: Business rules and thresholds (e.g., abnormal ranges) that may affect how results are flagged or reviewed. Stored centrally in Warehouse/Configuration service.
- **Sync-up**: Backfill or reconciliation procedure where Monitoring or TestOrder Service requests raw results from Instrument Service.

---

## 2. Actors & Permissions
- **Admin**: Full CRUD for instruments, configurations, reagents; can delete records and run admin jobs.
- **Service (Operator)**: Manage instrument modes, start/stop runs, view logs, install reagents.
- **Lab User**: Execute blood testing, view instrument status, initiate local runs.
- **Normal user (patient)**: readonly view of published processed results via TestOrder Service (not in scope here).



---

## 3. High-level Workflows (Business Flows)
### 3.1 Instrument Lifecycle
- States: `Ready`,  `Maintenance`, `Inactive`, `Processing`, `Available`. 
- Actions:
  - Change mode to `Maintenance` / `Inactive`: require `reason` input; log event.
  - Change mode to `Ready`: require QC confirmation; log event.
  - Activate/Deactivate: instrument cannot be assigned test orders when `Inactive`.
  - ==Auto-delete scheduler: deactivated instruments > 3 months → scheduled deletion (cancelled if reactivated).==

Acceptance: every state change writes an `instrument_event` and publishes to `instrument.events` topic.

### 3.2 Blood Sample Analysis (Run)
- Preconditions: barcode present, test order linked or created, reagents sufficient.
- Process:
  1. Instrument receives cassette / barcode list.
  2. Validate barcode(s):
     - if **invalid** → skip & log `raw_run` with `skipped=true`.
     - if **barcode valid but no TestOrder** → create temporary TestOrder placeholder via message to TestOrder Service (or publish `instrument.missing_test_order` event) and notify UI to reconcile later.
  3. Check reagents levels: if insufficient → halt run and notify operator.
  4. Run analysis → generate HL7 raw string.
  5. Persist raw HL7 as `raw_results` record (local backup) with metadata.
  6. Publish HL7 message to `instrument.raw_results` topic (consumers: Monitoring Service, TestOrder Service). Mark delivery flags when acks received. --> ==Note==: HL7 raw is published to monitoring service and HT7 format message is published to Test order service and then will be converted to compatible database format.
  7. Update instrument status to `Available` when complete.

Edge-cases: instrument runs when TestOrder Service is down → still run, publish to message broker, and synchronize when TestOrder Service recovers.

### 3.3 Publish & Backup
- Publish raw HL7 to two consumers: TestOrder Service and Monitoring Service. Monitoring Service stores raw HL7 backup; Instrument Service keeps its own copy.
- Mark `sent_to_monitoring` and `sent_to_testorder` booleans on send success.
- If publish fails, retry with exponential backoff. If unrecoverable, route to quarantine queue for manual inspection.

### 3.4 Sync-up / Backfill
- Monitoring Service or TestOrder Service may send `sync.request` containing testOrderIds.
- Instrument Service responds with `sync.response` containing found rawResults (HL7 or references).
- Instrument Service exposes REST: `GET /api/instruments/{id}/raw-results?testOrderId=` to support direct pull if needed.

### 3.5 Reagents Management
- Track inventory and usage per instrument.
- When reagent installed or used, create append-only `reagent_history` record with actor metadata.
- Prevent run if required reagent quantities < configured thresholds.

### 3.6 Raw Results Deletion / Retention
- Manual delete allowed only if backup (Monitoring) confirmed.
- Soft delete (set `deleted_at`) and create `instrument_event` record.
- Background job auto-deletes raw results older than retention window (configurable) only if `sent_to_monitoring = true` and `sent_to_testorder = true`.

---

## 5. API Design (REST) — Summary + Example payloads
All REST endpoints require authentication (token/mTLS) and role-based authorization.

### Base URL
`/api/v1`

### Instruments
- `POST /api/v1/instruments`
  - Body:
```json
{
  "name":"Hemo-1",
  "model":"Sysmex XN-1000",
  "serialNumber":"SN-001",
  "metadata": { "location": "Lab A" },
  "cloneFromInstrumentId": "optional-uuid"
}
```
- `GET /api/v1/instruments` → list + filters (status, model)
- `GET /api/v1/instruments/{id}`
- `PATCH /api/v1/instruments/{id}` → partial updates
- `PATCH /api/v1/instruments/{id}/mode`
  - Body example:
```json
{ "mode": "Maintenance", "reason": "Calibration" }
```

### Runs / Results
- `POST /api/v1/instruments/{id}/runs`
  - Body:
```json
{
  "runId": "client-generated-uuid",
  "barcodes": ["BC-123","BC-456"],
  "initiatedBy": {"userId":"u-1","name":"BaoTo"}
}
```
- Response: immediate validation result and created run id.
- `GET /api/v1/instruments/{id}/runs/{runId}/status`
- `GET /api/v1/instruments/{id}/runs/{runId}/results` → returns processed summary + raw references

### Raw Results (sync & retrieval)
- `GET /api/v1/instruments/{id}/raw-results?testOrderId=to-123` → returns list of `RawResultRecord`
- `DELETE /api/v1/instruments/{id}/raw-results/{rawId}` → manual delete (validates backup flags)

### Reagents
- `POST /api/v1/instruments/{id}/reagents` — install reagent
- `PATCH /api/v1/instruments/{id}/reagents/{reagentId}` — modify qty/status
- `DELETE /api/v1/instruments/{id}/reagents/{reagentId}` — delete
- `GET /api/v1/reagents/history?vendor=&from=&to=` — vendor supply and usage history

### Configurations
- `GET /api/v1/configurations` — returns key-value configs + version
- Instrument Service subscribes to configuration change events (preferred) or receives `POST /api/v1/configurations/sync`

---

## 6. Event Topics / Message Contracts
Use a message broker (Kafka/RabbitMQ). Topics are persistent; messages must be idempotent/versioned.

### Topics (recommended)
- `instrument.raw_results` — payload: envelope + HL7 string
- `instrument.events` — instrument lifecycle and admin events
- `instrument.sync.request` — request for backfill (from Monitoring/TestOrder)
- `instrument.sync.response` — response with raw results
- `instrument.reagent.events` — reagent installed/used/removed

### Example: `instrument.raw_results` message
```json
{
  "messageId": "uuid",
  "timestamp": "ISO-8601",
  "version": "v1",
  "source": "instrument-service",
  "data": {
    "rawResultId": "uuid",
    "instrumentId": "uuid",
    "runId": "string",
    "testOrderId": "string or null",
    "barcode": "string",
    "hl7": "string",        // HL7 v2.x raw content
    "metadata": {
      "cassetteId": "string or null",
      "tubePosition": "number or null"
    }
  }
}
```
#### Example

```
{
  "messageId": "9f93c55e-2343-4b06-9abc-4a68c3cd9c90",
  "timestamp": "2025-11-07T03:01:05Z",
  "version": "v1",
  "source": "instrument-service",
  "data": {
    "rawResultId": "3f2cb381-4f67-4b79-a4b9-55d0a0bf84fc",
    "instrumentId": "instr-001",
    "runId": "run-128",
    "testOrderId": null,
    "barcode": "BC-12345",
    "hl7": "MSH|^~\\&|...<long HL7>...",
    "metadata": { "cassetteId": "CAS-07", "tubePosition": 3 }
  }
}

```

### Example: `instrument.events` message
```json
{
  "messageId": "uuid",
  "timestamp": "ISO-8601",
  "version": "v1",
  "source": "instrument-service",
  "data": {
    "eventType": "MODE_CHANGE | RAW_RESULT_DELETED | INSTRUMENT_CREATED | ...",
    "instrumentId": "uuid",
    "payload": { },
    "actor": {
      "userId": "string",
      "displayName": "string"
    }
  }
}

```
#### Example

```
{
  "messageId": "a0d8e9d2-77e7-4ea6-8fd4-5f662e9cc22b",
  "timestamp": "2025-11-07T03:11:22Z",
  "version": "v1",
  "source": "instrument-service",
  "data": {
    "eventType": "MODE_CHANGE",
    "instrumentId": "instr-001",
    "payload": { "from": "Ready", "to": "Maintenance", "reason": "Calibration" },
    "actor": { "userId": "u-101", "displayName": "Nguyen Van A" }
  }
}

```

### Example: `instrument.sync.request` message

```
{
  "messageId": "uuid",
  "timestamp": "ISO-8601",
  "version": "v1",
  "source": "monitoring-service | testorder-service",
  "data": {
    "requestId": "uuid",
    "instrumentId": "uuid",
    "testOrderIds": ["string", "string", "..."]
  }
}

```

#### Example

```
{
  "messageId": "c33a40ad-3d4d-4def-b083-6298e0b0e8fa",
  "timestamp": "2025-11-07T05:33:01Z",
  "version": "v1",
  "source": "monitoring-service",
  "data": {
    "requestId": "sync-777",
    "instrumentId": "instr-001",
    "testOrderIds": ["TO-1001", "TO-1002"]
  }
}


```


### Example: `instrument.sync.response` message

```
{
  "messageId": "uuid",
  "timestamp": "ISO-8601",
  "version": "v1",
  "source": "instrument-service",
  "data": {
    "requestId": "uuid",
    "results": [
      {
        "testOrderId": "string",
        "found": true,
        "rawResultId": "uuid",
        "hl7": "string"
      }
    ]
  }
}

```

#### Example

```
{
  "messageId": "f8c8e1d0-4268-4dbb-8839-bfadd91042c6",
  "timestamp": "2025-11-07T05:33:05Z",
  "version": "v1",
  "source": "instrument-service",
  "data": {
    "requestId": "sync-777",
    "results": [
      {
        "testOrderId": "TO-1001",
        "found": true,
        "rawResultId": "3f2cb381-4f67-4b79-a4b9-55d0a0bf84fc",
        "hl7": "MSH|^~\\&|...<HL7>..."
      }
    ]
  }
}


```
---

## 7. Database Schema (Main tables)
Postgres-style definitions (simplified). Use migrations tools (Flyway/Liquibase)

### instruments
```sql
CREATE TABLE instruments (
  id UUID PRIMARY KEY,
  name TEXT NOT NULL,
  model TEXT,
  serial_number TEXT UNIQUE,
  status TEXT NOT NULL,
  metadata JSONB,
  last_heartbeat TIMESTAMP,
  created_at TIMESTAMP DEFAULT now(),
  updated_at TIMESTAMP DEFAULT now()
);
```

### instrument_events
```sql
CREATE TABLE instrument_events (
  id UUID PRIMARY KEY,
  instrument_id UUID REFERENCES instruments(id),
  event_type TEXT,
  payload JSONB,
  actor JSONB,
  created_at TIMESTAMP DEFAULT now()
);
```

### raw_results
```sql
CREATE TABLE raw_results (
  id UUID PRIMARY KEY,
  instrument_id UUID REFERENCES instruments(id),
  run_id TEXT,
  test_order_id TEXT,
  barcode TEXT,
  hl7_message TEXT,
  sent_to_monitoring BOOLEAN DEFAULT false,
  sent_to_testorder BOOLEAN DEFAULT false,
  created_at TIMESTAMP DEFAULT now(),
  sent_at TIMESTAMP,
  deleted_at TIMESTAMP
);
```

### reagents
```sql
CREATE TABLE reagents (
  id UUID PRIMARY KEY,
  instrument_id UUID REFERENCES instruments(id),
  name TEXT,
  catalog_num TEXT,
  lot_number TEXT,
  vendor_id TEXT,
  vendor_name VARCHAR(125),
  vendor_contact TEXT,
  quantity NUMERIC,
  unit TEXT,
  expiry_date DATE,
  status TEXT,
  created_at TIMESTAMP DEFAULT now(),
  updated_at TIMESTAMP DEFAULT now()
);
```

### reagent_history
```sql
CREATE TABLE reagent_history (
  id UUID PRIMARY KEY,
  reagent_id UUID,
  action TEXT,
  qty_change NUMERIC,
  reason TEXT,
  actor JSONB,
  timestamp TIMESTAMP DEFAULT now(),
  metadata JSONB
);
```

### configurations
```sql
CREATE TABLE configurations (
  key TEXT PRIMARY KEY,
  value JSONB,
  version BIGINT DEFAULT 1,
  updated_by JSONB,
  updated_at TIMESTAMP DEFAULT now()
);
```

Notes:
- Keep `test_order_id` as TEXT (external system key) — do not join to unknown DB.
- HL7 strings may be large — consider compression or storing as `bytea` if needed.

---

