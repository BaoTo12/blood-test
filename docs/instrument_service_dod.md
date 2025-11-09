# Instrument Service – Detailed Task Breakdown (with DoD & Story Points)

**Sprint Capacity:** 12 members × 8-10 points × 4 hours/point = 384-480 hours (96-120 points total)  
**Sprint Duration:** 2 weeks

---

## Story Point Reference Guide

| Points | Hours | Complexity | Description |
|--------|-------|------------|-------------|
| 1 | 4h | Trivial | Simple config change, minor update |
| 2 | 8h | Easy | Basic CRUD endpoint, simple form |
| 3 | 12h | Medium | Endpoint with validation + tests |
| 5 | 20h | Complex | Feature with integration + E2E tests |
| 8 | 32h | Very Complex | Multi-component feature with broker integration |

---

## Epic 1 – Project & Infra Setup (Total: 24 points)

### US-1.1 – Create Backend Skeleton 
**Story Points:** 2  
**Estimated Hours:** 8h  
==**Create Spring Boot Project Structure**==
**Description:**
Create Spring Boot Maven project with modules: `instrument-service`

**DoD:**
- [ ] Project structure created with standard layout:
  - `src/main/java/com/lab/instrument/{controller,service,repository,dto,entity,config}`
  - `src/main/resources/{application.yml}`
  - `src/test/java` with matching package structure
- [ ] Maven builds successfully with `./mvnw clean install`.
- [ ] `pom.xml` includes Spring Boot parent/plugin 
- [ ] Main application class runs and starts on port 8080
- [ ] README.md created with project description and setup instructions
- [ ] `.gitignore` includes `target/`, `build/`, `*.iml`, `.idea/`, `.env`
- [ ] Project committed to Git repository with initial commit message

---
==**Add Core Dependencies**==
**Description:**
Add dependencies: Spring Web, Spring Data JPA, Flyway, Springdoc OpenAPI, Micrometer, Logback JSON.

**DoD:**
- [ ] Dependencies added to `pom.xml`/`build.gradle`:
  - `spring-boot-starter-web`
  - `spring-boot-starter-data-jpa`
  - `spring-boot-starter-validation`
  - `flyway-core`
  - `springdoc-openapi-starter-webmvc-ui` (v2.x)
  - ....
- [ ] `application.yml` configured with:
  - Server port: 8080
  - Spring JPA: `show-sql: true`, `ddl-auto: validate`
  - Flyway: `enabled: true`, `baseline-on-migrate: true`
  - Springdoc: `/api-docs` and `/swagger-ui.html` paths
---

==**Create Base Package Structure**==
**Description:**
Create base packages and placeholder classes: `controller`, `service`, `repository`, `dto`, `entity`, `config`.

**DoD:**
- [ ] Sample classes created:
  - `controller`
  - `service/InstrumentService.java` interface with placeholder methods
  - `repository/InstrumentRepository.java` extending `JpaRepository`
  - `dto/InstrumentDto.java` with Lombok annotations
  - `entity/InstrumentEntity.java` with JPA annotations
  - `config/OpenApiConfig.java` with Springdoc customization
- [ ] All classes compile without errors
- [ ] Health endpoint returns `200 OK` with JSON: `{"status": "UP"}`
- [ ] Code follows Java naming conventions (PascalCase for classes, camelCase for methods)

---

==**Add Unit Test Framework**==
**Description:**
Add JUnit 5, Mockito, AssertJ and create sample test.

**DoD:**
- [ ] Dependencies added:
  - `spring-boot-starter-test` (includes JUnit 5, Mockito, AssertJ)
  - `testcontainers-postgresql` for integration tests
- [ ] Sample unit test created: `HealthControllerTest.java`
  - Uses `@WebMvcTest(HealthController.class)`
  - Mocks service dependencies with `@MockBean`
  - Tests GET `/health` returns 200 OK
  - Test passes with `./mvnw test`
- [ ] Test coverage report configured (JaCoCo plugin)
- [ ] Test coverage ≥ 80% for sample controller
- [ ] Tests run in < 5 seconds
- [ ] CI pipeline includes test execution step

---

### US-1.2 – Local Dev Infrastructure

#### Task 1.2.1 – Docker Compose with Postgres
**Story Points:** 3
**Estimated Hours:** 12h  

**Description:**
Create Docker Compose with Postgres and provide `.env`.

**DoD:**
- [ ] `docker-compose.yml` created with services:
  - `postgres:15-alpine` on port 5432
    - Environment: `POSTGRES_DB=instrument_db`, `POSTGRES_USER=lab`, `POSTGRES_PASSWORD=${DB_PASSWORD}`
    - Volume: `postgres_data:/var/lib/postgresql/data`
- [ ] `.env` created with placeholders:
  ```
  DB_PASSWORD=changeme
  ```
- [ ] `docker-compose up -d` starts all services successfully
- [ ] Postgres accessible: `psql -h localhost -U lab -d instrument_db` connects
- [ ] `docker-compose down -v` cleans up volumes

---

#### Task 1.2.2 – Flyway Baseline Migrations
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
Create Flyway baseline migration scaffold.

**DoD:**
- [ ] `src/main/resources/db/migration/V1__init_schema.sql` created with:
  - `CREATE TABLE instruments` (id, name, model, serial_number, location, status, created_at, updated_at, deleted_at)
  - `CREATE TABLE instrument_events` (id, instrument_id, event_type, payload, created_at)
  - Indexes: `idx_instruments_serial_model`, `idx_events_instrument_id`
  - ....
- [ ] Migration runs successfully: `./mvnw flyway:migrate`
- [ ] `flyway_schema_history` table created with version 1 entry
- [ ] Rollback script created: `V1__init_schema_rollback.sql`
- [ ] Migration tested on fresh database (drop + recreate)

---
### US-1.3 – Create FrontEnd Skeleton 
**Story Points:** 5
**Estimated Hours:** 20h
<!-- TODO -->

## Epic 2 – Instruments (CRUD + Mode Management) (Total: 80 points)

### US-2.1 – Instrument Create (API + UI)

#### Task 2.1.1 – DB Migration for Instruments Table
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
Create Flyway migration: `create table instruments` with unique constraint.

**DoD:**
- [ ] `V2__create_instruments_table.sql` created with:
  ```sql
  CREATE TABLE instruments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    model VARCHAR(100) NOT NULL,
    serial_number VARCHAR(100) NOT NULL,
    location VARCHAR(255),
    status VARCHAR(50) DEFAULT 'INACTIVE',
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP,
    CONSTRAINT uq_serial_model UNIQUE (serial_number, model)
  );
  CREATE INDEX idx_instruments_status ON instruments(status);
  CREATE INDEX idx_instruments_deleted ON instruments(deleted_at);
  ```
- [ ] Migration runs: `./mvnw flyway:migrate` succeeds
- [ ] Unique constraint tested: inserting duplicate `(serial_number, model)` fails
- [ ] Table structure verified: `\d instruments` in psql shows correct columns
- [ ] Rollback script created and tested

---

#### Task 2.1.2 – Entity, Repository, and DTO Classes
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
Create `InstrumentEntity`, `InstrumentRepository`, `InstrumentCreateDto`, `InstrumentResponseDto`.

**DoD:**
- [ ] `InstrumentEntity.java` created with:
  - JPA annotations: `@Entity`, `@Table(name = "instruments")`
  - Fields: `id` (UUID), `name`, `model`, `serialNumber`, `location`, `status`, `metadata` (Map), `createdAt`, `updatedAt`, `deletedAt`
  - Lombok: `@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
  - Unique constraint: `@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"serialNumber", "model"}))`
- [ ] `InstrumentRepository.java` extends `JpaRepository<InstrumentEntity, UUID>`
  - Custom query: `Optional<InstrumentEntity> findBySerialNumberAndModel(String serialNumber, String model)`
- [ ] `InstrumentCreateDto.java` with validation:
  - `@NotBlank String name`, `@NotBlank String model`, `@NotBlank String serialNumber`
  - `@Size(max = 255) String location`
- [ ] `InstrumentResponseDto.java` with all fields from entity
- [ ] MapStruct mapper: `InstrumentMapper` for Entity ↔ DTO conversion
- [ ] Unit test: `InstrumentRepositoryTest` verifies save and findBy methods

---

#### Task 2.1.3 – Service Method createInstrument
**Story Points:** 3  
**Estimated Hours:** 12h  

**Description:**
Service method `createInstrument(InstrumentCreateDto)`: validate uniqueness, persist, emit event.

**DoD:**
- [ ] `InstrumentService.java` method created:
  ```java
  InstrumentResponseDto createInstrument(InstrumentCreateDto dto) {
    // 1. Validate uniqueness
    if (repository.findBySerialNumberAndModel(dto.getSerialNumber(), dto.getModel()).isPresent()) {
      throw new DuplicateInstrumentException("Instrument already exists");
    }
    // 2. Map DTO to Entity
    InstrumentEntity entity = mapper.toEntity(dto);
    entity.setStatus("INACTIVE");
    // 3. Save entity
    InstrumentEntity saved = repository.save(entity);
    // 4. Publish event
    eventPublisher.publish("instrument.events", InstrumentEvent.builder()
      .eventType("CREATE")
      .instrumentId(saved.getId())
      .timestamp(Instant.now())
      .data(saved)
      .build());
    // 5. Return response
    return mapper.toDto(saved);
  }
  ```
- [ ] Custom exception `DuplicateInstrumentException` extends `RuntimeException`
- [ ] Event publisher interface: `InstrumentEventPublisher` with RabbitMQ/Kafka implementation
- [ ] Unit test: `InstrumentServiceTest` mocks repository and verifies:
  - Duplicate check throws exception
  - Entity saved with correct status
  - Event published with correct payload
- [ ] Test coverage ≥ 85%

---

#### Task 2.1.4 – Controller POST /api/v1/instruments
**Story Points:** 3  
**Estimated Hours:** 12h  

**Description:**
Controller endpoint `POST /api/v1/instruments` with validation, returns 201 with Location header.

**DoD:**
- [ ] `InstrumentController.java` method created:
  ```java
  @PostMapping
  public ResponseEntity<InstrumentResponseDto> createInstrument(
    @Valid @RequestBody InstrumentCreateDto dto) {
    InstrumentResponseDto created = service.createInstrument(dto);
    URI location = ServletUriComponentsBuilder.fromCurrentRequest()
      .path("/{id}")
      .buildAndExpand(created.getId())
      .toUri();
    return ResponseEntity.created(location).body(created);
  }
  ```
- [ ] Global exception handler: `@ControllerAdvice` class handles:
  - `DuplicateInstrumentException` → 409 Conflict
  - `MethodArgumentNotValidException` → 400 Bad Request with field errors
- [ ] OpenAPI annotations: `@Operation`, `@ApiResponses` with 201, 400, 409 responses
- [ ] Unit test: `InstrumentControllerTest` with `@WebMvcTest`:
  - Valid request returns 201 with Location header
  - Missing required field returns 400 with error details
  - Duplicate returns 409
- [ ] Integration test with `@SpringBootTest` and Testcontainers verifies DB insert

---

#### Task 2.1.5 – Unit and Integration Tests
**Story Points:** 3  
**Estimated Hours:** 12h  

**Description:**
Comprehensive unit tests for service/controller; integration test with Testcontainers.

**DoD:**
- [ ] Unit tests created:
  - `InstrumentServiceTest`: 5 test cases (create success, duplicate, validation)
  - `InstrumentControllerTest`: 4 test cases (201, 400, 409, Location header)
- [ ] Integration test: `InstrumentIntegrationTest` with:
  - `@Testcontainers` and `@Container PostgreSQLContainer`
  - `@SpringBootTest(webEnvironment = RANDOM_PORT)`
  - Test POST request → verify DB insert → verify event published
- [ ] All tests pass with `./mvnw test`
- [ ] Code coverage report shows ≥ 80% for service and controller
- [ ] No test pollution: tests clean up data after execution

---

#### Task 2.1.6 – OpenAPI Spec Update
**Story Points:** 1  
**Estimated Hours:** 4h  

**Description:**
Update OpenAPI annotations and export spec.

**DoD:**
- [ ] OpenAPI annotations complete on controller:
  - `@Tag(name = "Instruments", description = "Instrument management APIs")`
  - `@Operation(summary = "Create new instrument")`
  - `@ApiResponse(responseCode = "201", description = "Instrument created")`
- [ ] OpenAPI spec exported: `./mvnw springdoc-openapi:generate`
- [ ] Spec validated with Swagger Editor (no errors)
---

#### Task 2.1.7 – Frontend InstrumentCreateForm Component
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
Form component with React Hook Form + yup validation.

**DoD:**
- [ ] `InstrumentCreateForm.tsx` created with:
  - React Hook Form: `useForm` with yup resolver
  - Fields: name, model, location, ... (all required except location)
  - schema validation
  - Submit handler calls `POST /api/v1/instruments`
- [ ] Client-side validation shows errors before submission
- [ ] Server-side errors displayed (409 duplicate, 400 validation)
- [ ] Component unit test: `InstrumentCreateForm.test.tsx`
  - Renders all fields
  - Shows validation errors on empty submit
  - Calls API on valid submit
- [ ] Test coverage ≥ 80%
---



### US-2.2 – Instrument Read (List + Detail)

#### Task 2.2.1 – Controller GET /api/v1/instruments
**Story Points:** 3  
**Estimated Hours:** 12h  

**Description:**
Implement get list of patients (do caching later).

**DoD:**
- [ ] `InstrumentController` method created:
  ```java
  @GetMapping
  public ResponseEntity<PagedResponse<InstrumentResponseDto>> getInstruments( ) {
    // Service call with pagination/filtering
  }
  ```
- [ ] Response format:
  ```json
  {
    "items": [...],
  }
  ```
- [ ] OpenAPI spec updated with query params
---

#### Task 2.2.2 – Controller GET /api/v1/instruments/{id}
**Story Points:** 3    
**Estimated Hours:** 12h  

**Description:**
GET detail endpoint returning instrument.

**DoD:**
- [ ] Controller method created:
  ```java
  @GetMapping("/{id}")
  public ResponseEntity<InstrumentDetailDto> getInstrument(@PathVariable UUID id) {
    return ResponseEntity.ok(service.getInstrumentDetail(id));
  }
  ```
- [ ] `InstrumentDetailDto` includes:
  - All instrument fields
- [ ] Service fetches instrument + joins `instrument_events` table
- [ ] Returns 404 if instrument not found or soft-deleted
- [ ] Unit test: mock service and verify response structure
- [ ] Integration test: create instrument + events, verify fetch
- [ ] OpenAPI spec updated
---

#### Task 2.2.3 – Add DTOs and Repository Queries
**Story Points:** 2      
**Estimated Hours:** 8h  

**Description:**
Create  `InstrumentDetailDto`, repository query methods.

**DoD:**
- [ ] `InstrumentDetailDto` must have `recentEvents` field about 10 recent events.
- [ ] `InstrumentEventDto` created with fields: id, eventType, payload, createdAt
- [ ] Unit test: verify specifications build correct SQL predicates

---
#### Task 2.2.5 – Frontend InstrumentsListPage with Table
**Story Points:** 8    
**Estimated Hours:** 32h  

**Description:**
List page with pagination of instruments.

**DoD:**
- [ ] fetching instruments with pagination params
  - Table component (shadcn/ui or custom) with columns: name, model, serial, status, lastHeartbeat, actions
  - Pagination controls: prev/next, page numbers, size selector
  - Search input with debounce (500ms)
  - Filter dropdowns: status, model
  - Loading skeleton during fetch
  - Empty state: "No instruments found"
- [ ] Status column shows badge with color: READY (green), MAINTENANCE (yellow), INACTIVE (gray).
- [ ] Actions column: View, Edit, Delete icons
- [ ] Click row navigates to detail page
- [ ] Component unit test verifies table rendering
---

#### Task 2.2.6 – Frontend InstrumentDetailPage
**Story Points:** 5   
**Estimated Hours:** 20h  

**Description:**
Detail page showing metadata, reagents panel, events feed, runs stub.

**DoD:**
- [ ] `pages/instruments/[id].tsx` created with fetching instrument detail
- [ ] Status badge matches list page styling
- [ ] Loading state shows skeletons for each section
- [ ] Responsive design

---

#### Task 2.2.7 – Add Loading & Error Handling UI
**Story Points:** 3   
**Estimated Hours:** 12h  

**Description:**
Implement loading skeletons, empty states, error handling for list/detail pages.

**DoD:**
- [ ] Loading skeleton component created: `InstrumentSkeleton.tsx` (matches table/card layout)
- [ ] Empty state component: `EmptyState.tsx` with icon + message + optional CTA button
- [ ] Error boundary component: `ErrorBoundary.tsx` catches render errors
- [ ] Error handling shows toast + inline error message
- [ ] 404 page for invalid instrument ID

---

### US-2.3 – Instrument Update (Partial Update)

#### Task 2.3.1 – PATCH /api/v1/instruments/{id} Controller
**Story Points:** 3  
**Estimated Hours:** 12h  

**Description:**
PATCH endpoint with `InstrumentPatchDto` for partial updates.

**DoD:**
- [ ] `InstrumentPatchDto` created with optional fields: `name`, `model`, `location`, `metadata`
- [ ] Controller method:
  ```java
  @PatchMapping("/{id}")
  public ResponseEntity<InstrumentResponseDto> patchInstrument(
    @PathVariable UUID id,
    @Valid @RequestBody InstrumentPatchDto dto) {
    return ResponseEntity.ok(service.patchInstrument(id, dto, ifMatch));
  }
  ```
- [ ] Returns 404 if instrument not found
- [ ] Validation: name/model max length enforced
- [ ] Unit test: verify partial update only changes specified fields
- [ ] OpenAPI spec updated

---

#### Task 2.3.2 – Service Method with Event Logging
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
Service applies partial changes, writes event with changedFields.

**DoD:**
- [ ] Service method:
  ```java
  InstrumentResponseDto patchInstrument(UUID id, InstrumentPatchDto dto, String ifMatch) {
    InstrumentEntity entity = repository.findById(id)
      .orElseThrow(() -> new InstrumentNotFoundException(id));
    
    // Check ETag
    if (ifMatch != null && !ifMatch.equals(entity.getVersion())) {
      throw new OptimisticLockException("Version mismatch");
    }
    
    // Track changed fields
    Map<String, Object> changedFields = new HashMap<>();
    if (dto.getName() != null && !dto.getName().equals(entity.getName())) {
      changedFields.put("name", Map.of("old", entity.getName(), "new", dto.getName()));
      entity.setName(dto.getName());
    }
    // ... repeat for other fields
    
    entity.setUpdatedAt(Instant.now());
    InstrumentEntity saved = repository.save(entity);
    
    // Publish event
    eventPublisher.publish("instrument.events", InstrumentEvent.builder()
      .eventType("UPDATE")
      .instrumentId(saved.getId())
      .changedFields(changedFields)
      .timestamp(Instant.now())
      .build());
    
    return mapper.toDto(saved);
  }
  ```
- [ ] Event payload includes `changedFields` with old/new values
- [ ] `@Version` field added to entity for optimistic locking
- [ ] Unit test: verify only changed fields updated
- [ ] Unit test: verify event contains changedFields
- [ ] Integration test: concurrent updates trigger 409

---

#### Task 2.3.3 – Unit Tests for Partial Updates
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
Unit tests for partial update validation and concurrency.

**DoD:**
- [ ] All tests pass
- [ ] Test coverage ≥ 85% for service method
---

#### Task 2.3.4 – Frontend InstrumentEditForm Component
**Story Points:** 5    
**Estimated Hours:** 20h  

**Description:**
Edit form accessible from detail page, prefills values, submits PATCH.

**DoD:**
- [ ] `InstrumentEditForm.tsx` created with:
  - React Hook Form with `schema validation`
  - Fields: name, model, location, metadata (JSON editor)
  - Form prefilled with current instrument values
  - Submit handler calls `PATCH /api/v1/instruments/{id}`
- [ ] Validation matches backend rules
- [ ] Cancel button resets form
- [ ] Unit test: form prefills correctly
- [ ] Unit test: PATCH API called with changed fields only

---

### US-2.4 – Instrument Delete (Soft Delete & Scheduled Auto-Delete)

#### Task 2.4.1 – DELETE /api/v1/instruments/{id} Soft Delete
**Story Points:** 3      
**Estimated Hours:** 12h  

**Description:**
Soft delete endpoint sets `deleted_at` and writes event.

**DoD:**
- [ ] Controller method:
  ```java
  @DeleteMapping("/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void deleteInstrument(@PathVariable UUID id) {
    service.softDeleteInstrument(id);
  }
  ```
- [ ] Service method:
  - Sets `deleted_at = Instant.now()`
  - Saves entity
  - Publishes event: `instrument.events.SOFT_DELETE`
- [ ] Soft-deleted instruments excluded from list queries
- [ ] Returns 404 if already deleted
- [ ] Unit test: verify `deleted_at` set
- [ ] Integration test: verify soft-deleted instrument not in list
- [ ] OpenAPI spec updated

---

#### Task 2.4.2 – Scheduler Job for Auto-Delete
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
Daily scheduler deletes instruments with `deleted_at < now() - 90 days`.

**DoD:**
- [ ] Spring `@Scheduled` job created:
  ```java
  @Scheduled(cron = "0 0 2 * * ?") // 2 AM daily
  public void autoDeleteInstruments() {
    Instant threshold = Instant.now().minus(90, ChronoUnit.DAYS);
    List<InstrumentEntity> toDelete = repository.findByDeletedAtBefore(threshold);
    
    toDelete.forEach(instrument -> {
      repository.delete(instrument);
      eventPublisher.publish("instrument.events", InstrumentEvent.builder()
        .eventType("AUTO_DELETE")
        .instrumentId(instrument.getId())
        .timestamp(Instant.now())
        .build());
    });
  }
  ```
- [ ] Configurable threshold: `app.instrument.auto-delete-days=90`
- [ ] Unit test: mock repository and verify delete logic
- [ ] Integration test: insert old deleted instrument, run scheduler, verify hard delete
- [ ] Manual trigger endpoint for admin: `POST /api/v1/admin/instruments/auto-delete` for testing purpose.

---

#### Task 2.4.3 – Unit and Integration Tests for Delete
**Story Points:** 2   
**Estimated Hours:** 8h  

**Description:**
Tests for soft delete and scheduler.

**DoD:**
- [ ] All tests pass
- [ ] Scheduler test uses `@SpringBootTest` with manual trigger

---

#### Task 2.4.4 – Frontend Delete Confirmation Modal
**Story Points:** 3     
**Estimated Hours:** 12h  

**Description:**
Delete button with confirmation modal showing scheduled deletion info.

**DoD:**
- [ ] Delete button on detail page opens modal
- [ ] Modal content:
  - Title: "...."
  - Message: "This instrument will be permanently deleted."
  - Buttons: "Cancel", "Delete"
- [ ] On confirm: calls `DELETE /api/v1/instruments/{id}`
- [ ] Success: shows toast "Instrument deleted, scheduled for permanent removal in 90 days"
- [ ] Redirects to instruments list
- [ ] Error handling: shows error message in modal
- [ ] Unit test: modal opens/closes correctly
---

#### Task 2.4.5 – Frontend Admin Override to Cancel Deletion
**Story Points:** 3     
**Estimated Hours:** 12h  

**Description:**
Admin can cancel restore soft-deleted instrument.

**DoD:**
- [ ] Admin instruments list shows soft-deleted instruments with `...` badge
- [ ] "Restore" button visible for soft-deleted instruments (admin only)
- [ ] On click: calls `PATCH /api/v1/instruments/{id}/restore`
- [ ] Backend endpoint:
  ```java
  @PatchMapping("/{id}/restore")
  public ResponseEntity<InstrumentResponseDto> restoreInstrument(@PathVariable UUID id) {
    return ResponseEntity.ok(service.restoreInstrument(id));
  }
  ```
- [ ] Service sets `deleted_at = null`
- [ ] Success: instrument appears in normal list
- [ ] Toast: "Instrument restored successfully"
- [ ] Role check: only ADMIN role can restore
- [ ] Unit test: verify restore logic
---

### US-2.5 – Instrument Mode Change (Ready/Maintenance/Inactive/Error)

**Story Points:** 5   
**Estimated Hours:** 20h  

==**PATCH /api/v1/instruments/{id}/mode Endpoint**==
**Description:**
Mode change endpoint with validation rules.

**DoD:**
- [ ] `InstrumentModeChangeDto` created:
  ```java
  public record InstrumentModeChangeDto(
    @NotBlank String mode, // READY, MAINTENANCE, INACTIVE, ERROR
    String reason,
    Boolean qcPassed
  ) {}
  ```
- [ ] Controller method:
  ```java
  @PatchMapping("/{id}/mode")
  public ResponseEntity<InstrumentResponseDto> changeMode(
    @PathVariable UUID id,
    @Valid @RequestBody InstrumentModeChangeDto dto) {
    return ResponseEntity.ok(service.changeMode(id, dto));
  }
  ```
- [ ] Validation rules enforced in service:
  - READY requires `qcPassed == true`
  - MAINTENANCE requires `reason` not empty
  - INACTIVE requires `reason` not empty
- [ ] Returns 400 if validation fails with specific message
- [ ] Returns 404 if instrument not found
- [ ] Unit test: all validation rules tested
- [ ] OpenAPI spec updated with enum values
---

==**Service Enforces Mode Change Rules**==
**Description:**
Service validates mode transitions and enforces business rules.

**DoD:**
- [ ] Service method:
  ```java
  InstrumentResponseDto changeMode(UUID id, InstrumentModeChangeDto dto) {
    InstrumentEntity entity = repository.findById(id)
      .orElseThrow(() -> new InstrumentNotFoundException(id));
    
    String previousMode = entity.getStatus();
    
    // Validate transition
    if ("READY".equals(dto.mode()) && !Boolean.TRUE.equals(dto.qcPassed())) {
      throw new InvalidModeChangeException("QC must pass to set READY");
    }
    
    if (("MAINTENANCE".equals(dto.mode()) || "INACTIVE".equals(dto.mode())) 
        && (dto.reason() == null || dto.reason().isBlank())) {
      throw new InvalidModeChangeException("Reason required for MAINTENANCE/INACTIVE");
    }
    
    entity.setStatus(dto.mode());
    entity.setUpdatedAt(Instant.now());
    InstrumentEntity saved = repository.save(entity);
    
    // Publish event (next task)
    
    return mapper.toDto(saved);
  }
  ```
- [ ] Custom exception: `InvalidModeChangeException` → 400 response
- [ ] Unit test: all validation rules pass/fail correctly
- [ ] Integration test: mode changes persist

---

==**Persist Mode Change and Write Event**==

**Description:**
Save mode change, write `instrument_events` with previous/new states.

**DoD:**
- [ ] Event published:
  ```java
  eventPublisher.publish("instrument.events", InstrumentEvent.builder()
    .eventType("MODE_CHANGE")
    .instrumentId(saved.getId())
    .timestamp(Instant.now())
    .data(Map.of(
      "previousMode", previousMode,
      "newMode", dto.mode(),
      "reason", dto.reason(),
      "qcPassed", dto.qcPassed(),
      "operator", getCurrentUser()
    ))
    .build());
  ```
- [ ] Event persisted to `instrument_events` table
- [ ] Event includes operator (current logged-in user)
- [ ] Unit test: verify event payload structure
- [ ] Integration test: verify event inserted to DB
---

#### Task 2.5.4 – Publish Event to Broker with Retry
**Story Points:** 5 
**Estimated Hours:** 20h  

**Description:**
Publish event to `instrument.events` topic with envelope (messageId, traceId) and retry.

**DoD:**
- [ ] Event :
  ```java
  public record EventInstrumentChange(
    String messageId,      // UUID
    String traceId,        // for distributed tracing
    String eventType,      // MODE_CHANGE
    UUID instrumentId,
    Instant timestamp,
    Map<String, Object> data
  ) {}
  ```
- [ ] Publisher implementation:
  ```java
  @Service
  public class InstrumentEventPublisher {
    private final RabbitTemplate rabbitTemplate; // or KafkaTemplate
    
    public void publish(String topic, InstrumentEvent event) {
      EventEnvelope envelope = EventEnvelope.builder()
        .messageId(UUID.randomUUID().toString())
        .traceId(MDC.get("traceId"))
        .eventType(event.getEventType())
        .instrumentId(event.getInstrumentId())
        .timestamp(event.getTimestamp())
        .data(event.getData())
        .build();
      
      rabbitTemplate.convertAndSend(topic, envelope);
    }
  }
  ```
- [ ] Retry policy configured: 3 attempts with exponential backoff
- [ ] Dead letter queue (DLQ) for failed messages
- [ ] Unit test: mock template and verify envelope structure
---

#### Task 2.5.5 – Unit Tests for Validation & Event Emission
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
Comprehensive tests for mode change validation and events.

**DoD:**
- [ ] All tests pass
- [ ] Test coverage ≥ 80% for mode change logic
---

#### Task 2.5.6 – Frontend ModeChangeModal Component
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
Modal for mode change with reason field, QC checkbox, event preview.

**DoD:**
- [ ] Client-side validation matches backend rules
- [ ] Conditional rendering: reason/QC fields based on selected mode
- [ ] Submit calls `PATCH /api/v1/instruments/{id}/mode`
- [ ] Success: closes modal, shows toast, refetches instrument data
- [ ] Error: displays error message in modal
- [ ] Unit test: modal validation logic
- [ ] Unit test: API called with correct payload
---

#### Task 2.5.7 – SSE for Real-time Status Updates
**Story Points:** 8    
**Estimated Hours:** 32h  

**Description:**
Subscribe to SSE `GET /api/v1/instruments/{id}/stream` for real-time updates.

**DoD:**
- [ ] Backend SSE endpoint:
  ```java
  @GetMapping(value = "/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  public Flux<ServerSentEvent<InstrumentEventDto>> streamInstrumentEvents(@PathVariable UUID id) {
    return instrumentEventService.streamEvents(id)
      .map(event -> ServerSentEvent.<InstrumentEventDto>builder()
        .id(event.getId().toString())
        .event("instrument-event")
        .data(event)
        .build());
  }
  ```
- [ ] Frontend hook: `useInstrumentStream(instrumentId)`
  ```typescript
  export function useInstrumentStream(instrumentId: string) {
    const queryClient = useQueryClient();
    
    useEffect(() => {
      const eventSource = new EventSource(`/api/v1/instruments/${instrumentId}/stream`);
      
      eventSource.addEventListener('instrument-event', (e) => {
        const event = JSON.parse(e.data);
        // Invalidate query to refetch latest data
        queryClient.invalidateQueries(['instrument', instrumentId]);
      });
      
      eventSource.onerror = () => {
        // Exponential backoff reconnect logic
      };
      
      return () => eventSource.close();
    }, [instrumentId]);
  }
  ```
- [ ] UI shows "Live" indicator when SSE connected
- [ ] UI updates instrument status within 2s of mode change
- [ ] Integration test: mode change → SSE event received → UI updates
- [ ] Browser console logs SSE connection status

---


## Epic 3 – Reagents (CRUD + Usage History) (Total: 26 points)

### US-3.1 – Reagent Instance Create

#### Task 3.1.1 – DB Migrations for Reagents Tables
**Story Points:** 3    
**Estimated Hours:** 12h  

**Description:**
Create `reagents` and `reagent_history` tables (append-only).

**DoD:**
- [ ] `V3__create_reagents_tables.sql`:
  ```sql
  CREATE TABLE reagents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
    reagent_type VARCHAR(50) NOT NULL, -- DILUENT, LYSING, STAINING, etc.
    lot_number VARCHAR(100) NOT NULL,
    expiry_date DATE NOT NULL,
    quantity DECIMAL(10,2) NOT NULL,
    unit VARCHAR(20) NOT NULL, -- ml, μL
    vendor_name VARCHAR(255),
    vendor_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_quantity_positive CHECK (quantity >= 0),
    CONSTRAINT chk_expiry_future CHECK (expiry_date > CURRENT_DATE)
  );
  
  CREATE TABLE reagent_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    reagent_id UUID NOT NULL REFERENCES reagents(id),
    event_type VARCHAR(50) NOT NULL, -- INSTALLED, USED, REMOVED, LOW
    quantity_change DECIMAL(10,2),
    run_id UUID,
    operator_id UUID,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    metadata JSONB
  );
  
  CREATE INDEX idx_reagents_instrument ON reagents(instrument_id);
  CREATE INDEX idx_reagents_expiry ON reagents(expiry_date);
  CREATE INDEX idx_history_reagent ON reagent_history(reagent_id);
  CREATE INDEX idx_history_event_type ON reagent_history(event_type);
  ```
- [ ] Migration runs successfully
- [ ] Constraints tested: negative quantity rejected, past expiry rejected
- [ ] Rollback script created
- [ ] Documentation updated with table schema

---

#### Task 3.1.2 – Create Reagent API
**Story Points:** 5     
**Estimated Hours:** 20h  

**Description:**
Create reagent endpoint with validation, insert reagent + history event.

**DoD:**
- [ ] `ReagentCreateDto`:
  ```java
  public record ReagentCreateDto(
    @NotBlank String reagentType,
    @NotBlank String lotNumber,
    @Future LocalDate expiryDate,
    @Positive BigDecimal quantity,
    @NotBlank String unit,
    String vendorName,
    String vendorId
  ) {}
  ```
- [ ] Controller method:
  ```java
  @PostMapping("/{id}/reagents")
  public ResponseEntity<ReagentResponseDto> createReagent(
    @PathVariable UUID id,
    @Valid @RequestBody ReagentCreateDto dto) {
    return ResponseEntity.status(HttpStatus.CREATED)
      .body(service.createReagent(id, dto));
  }
  ```
- [ ] Service method:
  - Validates instrument exists
  - Validates expiry date in future
  - Validates quantity > 0
  - Inserts reagent entity
  - Inserts history entry: `REAGENT_INSTALLED`
- [ ] Returns 400 if validation fails
- [ ] Returns 404 if instrument not found
- [ ] Unit test: validation rules
- [ ] Integration test: reagent + history inserted

---
**==Validation: Expiry Date and Quantity==**
**Description:**
Implement and test validation: expiry > today, quantity > 0.

**DoD:**
- [ ] Bean validation annotations on DTO:
  - `@Future` on `expiryDate`
  - `@Positive` on `quantity`
- [ ] Custom validator for expiry date buffer (e.g., must be > 30 days from today):
  ```java
  @Constraint(validatedBy = ExpiryDateValidator.class)
  public @interface ValidExpiryDate {}
  
  public class ExpiryDateValidator implements ConstraintValidator<ValidExpiryDate, LocalDate> {
    @Override
    public boolean isValid(LocalDate date, ConstraintValidatorContext context) {
      return date != null && date.isAfter(LocalDate.now().plusDays(30));
    }
  }
  ```
- [ ] Unit test: expiry today rejected
- [ ] Unit test: expiry 20 days from today rejected (if buffer applied)
- [ ] Unit test: quantity 0 rejected
- [ ] Unit test: quantity -1 rejected
---

#### Task 3.1.5 – Frontend ReagentInstallForm
**Story Points:** 5    
**Estimated Hours:** 20h  

**Description:**
Form to add reagent with fields + optional upload vendor invoice.

- [ ] Client-side validation matches backend
- [ ] Submit calls `POST /api/v1/instruments/{id}/reagents`
- [ ] Success: closes form, shows toast, refetches reagent list
- [ ] Error: displays error messages
- [ ] Unit test: form validation
- [ ] Success toast: "Reagent installed: {reagentType} - Lot {lotNumber}"
- [ ] React Query mutation with `onSuccess`:
  - Invalidate query: `['instruments', id, 'reagents']`
  - Refetch reagent list automatically
- [ ] Reagent appears in list within 1s
- [ ] Loading indicator during refetch
- [ ] Manual test: install → see toast → see new reagent

---

### US-3.2 – Reagent Usage & Low-level Guard
**Story Points:** 5   
**Estimated Hours:** 20h  
**==/api/v1/instruments/{id}/reagents/{reagentId}/use==**

**Description:**
Deduct quantity, append REAGENT_USED history, emit LOW event if below threshold.

**DoD:**
- [ ] `ReagentUseDto`:
  ```java
  public record ReagentUseDto(
    @Positive BigDecimal quantity,
    @NotNull UUID runId
  ) {}
  ```
- [ ] Controller method:
  ```java
  @PostMapping("/{id}/reagents/{reagentId}/use")
  public ResponseEntity<ReagentResponseDto> useReagent(
    @PathVariable UUID id,
    @PathVariable UUID reagentId,
    @Valid @RequestBody ReagentUseDto dto) {
    return ResponseEntity.ok(service.useReagent(id, reagentId, dto));
  }
  ```
- [ ] Service method:
  - Validates reagent exists and belongs to instrument
  - Validates sufficient quantity available
  - Deducts quantity (with SELECT FOR UPDATE for concurrency)
  - Appends history: `REAGENT_USED` with `quantity_change = -dto.quantity()`
  - Checks if `quantity < threshold` (configurable, e.g., 10% of original)
  - If low, publishes event: `instrument.events.REAGENT_LOW`
- [ ] Returns 400 if insufficient quantity
- [ ] Returns 404 if reagent not found
- [ ] Optimistic locking prevents concurrent usage issues
- [ ] Unit test: quantity deducted correctly
- [ ] Unit test: LOW event published when below threshold
---

**==Validate Quantity and Raise REAGENT_LOW Event==**

**Description:**
Validation logic and low-level warning event.

**DoD:**
- [ ] Low threshold configuration: `app.reagent.low-threshold-percent=10`
- [ ] Logic:
  ```java
  BigDecimal remainingQuantity = reagent.getQuantity().subtract(dto.quantity());
  if (remainingQuantity.compareTo(BigDecimal.ZERO) < 0) {
    throw new InsufficientReagentException("Not enough reagent");
  }
  
  reagent.setQuantity(remainingQuantity);
  repository.save(reagent);
  
  // Check threshold
  BigDecimal threshold = reagent.getOriginalQuantity()
    .multiply(BigDecimal.valueOf(lowThresholdPercent / 100.0));
  
  if (remainingQuantity.compareTo(threshold) <= 0) {
    eventPublisher.publish("instrument.events", ReagentEvent.builder()
      .eventType("REAGENT_LOW")
      .instrumentId(instrumentId)
      .reagentId(reagentId)
      .remainingQuantity(remainingQuantity)
      .threshold(threshold)
      .timestamp(Instant.now())
      .build());
  }
  ```
- [ ] Event includes: reagent type, remaining quantity, threshold
- [ ] Unit test: LOW event published at threshold
- [ ] Unit test: LOW event not published above threshold
- [ ] Integration test: verify event in DB/broker

---

#### Task 3.2.5 – Frontend: Reagent History Table UI
**Story Points:** 8     
**Estimated Hours:** 32h  

**Description:**
- [ ] Reagent history table component with columns: date, event type, quantity change, operator, run ID
- [ ] Filters: date range picker, event type dropdown
- [ ] Sorting by date (asc/desc)
- [ ] Pagination (server-side)
- [ ] Export to CSV button
- [ ] Color-coded event types: INSTALLED (green), USED (blue), LOW (orange), REMOVED (red)
- [ ] Click row expands to show metadata
- [ ] Unit test: table renders correctly
---

## Epic 4 – Raw HL7 Ingestion & Publish (Total: 22 points)

### US-4.1 – Manual HL7 Ingest API

#### Task 4.1.1 – POST /api/v1/instruments/{id}/runs Endpoint
**Story Points:** 5 
**Estimated Hours:** 20h  

**Description:**
- [ ] `RawResultCreateDto` with fields: runId, cassetteId, position, barcode (optional), hl7 (text)
- [ ] Controller validates HL7 MSH header present
- [ ] Creates `raw_results` table entry with fields: id, instrument_id, run_id, cassette_id, position, barcode, hl7_content, hl7_compressed (boolean), sent_to_monitoring, sent_to_testorder, quarantined, created_at
- [ ] Compresses HL7 if size > 1MB using GZIP
- [ ] Returns 201 with raw result ID
- [ ] Returns 422 if invalid HL7 (missing MSH segment)
- [ ] Returns 404 if instrument not found
- [ ] Unit test: valid HL7 accepted
- [ ] Unit test: invalid HL7 rejected with clear error
---

#### Task 4.1.2 – Store HL7 with Compression
**Story Points:** 3   
**Estimated Hours:** 12h  

**Description:**
- [ ] Service method compresses HL7 content if > 1MB threshold
- [ ] Uses GZIP compression algorithm
- [ ] Sets `hl7_compressed = true` flag in DB
- [ ] Decompression utility method for retrieval
- [ ] Configuration: `app.hl7.compression-threshold-kb=1024`
- [ ] Unit test: compression triggered for large HL7
- [ ] Unit test: no compression for small HL7
---

#### Task 4.1.3 – Validate HL7 Header (MSH Segment)
**Story Points:** 3  
**Estimated Hours:** 12h  

**Description:**
- [ ] HL7 validator class checks MSH segment present
- [ ] Validates MSH-9 (message type) is ORU^R01 or configured types
- [ ] Validates MSH-10 (message control ID) present
- [ ] Custom exception: `InvalidHL7Exception` with detailed error message
- [ ] Returns 422 with specific validation errors
- [ ] Unit test: valid HL7 passes
- [ ] Unit test: missing MSH rejected
- [ ] Unit test: invalid message type rejected
- [ ] Parser handles different HL7 segment delimiters

---

#### Task 4.1.5 – Frontend: Debug Admin Page for HL7 Upload
**Story Points:** 5   
**Estimated Hours:** 20h  

**Description:**
Admin-only page: `/admin/instruments/{id}/debug`
- [ ] Textarea for pasting HL7 content
- [ ] Input fields for runId, cassetteId, position, barcode
- [ ] Submit button calls ingest API
- [ ] Shows validation errors from API
- [ ] Success displays raw result ID and database record
- [ ] Syntax highlighting for HL7 content
---

### US-4.2 – Publish Raw HL7 to Broker

#### Task 4.2.1 – Background Worker Publishes to instrument.raw_results
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
- [ ] Spring `@Scheduled` job runs every 10 seconds (configurable)
- [ ] Fetches raw_results where `sent_to_monitoring = false` and `quarantined = false`
- [ ] Publishes to `instrument.raw_results` topic with envelope: messageId (= rawResultId), instrumentId, runId, hl7 (or S3 reference if large), createdAt, traceId
- [ ] On success: sets `sent_to_monitoring = true`, increments metrics counter
- [ ] On failure: increments `publish_attempts` counter
- [ ] Batch size configurable: `app.publisher.batch-size=50`
- [ ] Unit test: verify fetching logic
- [ ] Integration test: verify message published to RabbitMQ/Kafka
---



### US-4.3 – Ack Handling and Flags

#### Task 4.3.1 – Consumer for instrument.raw_results.ack
**Story Points:** 3    
**Estimated Hours:** 12h  

**Description:**
- [ ] Consumer listens to `instrument.raw_results.ack` topic
- [ ] Ack message format: `{ rawResultId: UUID, testOrderId: UUID, status: "SUCCESS" | "FAILURE", timestamp: ISO8601 }`
- [ ] On ack received: updates `sent_to_testorder = true` where rawResultId matches
- [ ] Idempotent: duplicate acks ignored (check if already updated)
- [ ] Logs ack received with traceId
- [ ] Unit test: verify update logic
---

#### Task 4.3.3 – Integration Tests for Ack Flow
**Story Points:** 2      
**Estimated Hours:** 8h  

**Description:**
End-to-end test: ingest HL7 → publish → simulate ack → verify flag updated
- [ ] Test with Testcontainers for Kafka
- [ ] Verify event ordering
---

#### Task 4.3.4 – Frontend: Raw Results List with Status Columns
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
Admin page: `/admin/raw-results` lists all raw results
- [ ] Columns: ....
- [ ] Icons: checkmark (green) if sent, X (red) if not, warning (orange) if quarantined
- [ ] Filters: sent status, date range
- [ ] Click row shows HL7 preview

---

## Epic 5 – Sync & Backfill API (Total: 12 points)

### US-5.1 – Sync Request Handler

#### Task 5.1.1 – Consumer for instrument.sync.request
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
- [ ] Consumer listens to `instrument.sync.request` topic
- [ ] Message format: `{ testOrderIds: [UUID], requestId: UUID, timestamp: ISO8601 }`
- [ ] Queries raw_results for matching testOrderIds
- [ ] Builds response list with available results
- [ ] Publishes to `instrument.sync.response` topic
- [ ] Response format: `{ requestId: UUID, results: [{ testOrderId, rawResultId, hl7 }], missingIds: [UUID] }`
- [ ] Logs missing testOrderIds at WARN level
- [ ] Unit test: verify query logic
- [ ] Integration test: request → response flow

---

#### Task 5.1.2 – Build Response with Available Raw Results
**Story Points:** 3 
**Estimated Hours:** 12h  

**Description:**
Service queries: `SELECT * FROM raw_results WHERE test_order_id IN (:ids)`
- [ ] Maps results to response DTOs
- [ ] Includes HL7 content or S3 reference
- [ ] Logs number of found vs missing results
- [ ] Unit test: verify response structure
- [ ] Integration test: 5 requested, 3 found, 2 missing

---

#### Task 5.1.3 – Log Missing TestOrderIds
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
- [ ] Calculates missing IDs: `requestedIds - foundIds`
- [ ] Logs at WARN level: "Sync request missing results for testOrderIds: [...]"
- [ ] Includes requestId in log for tracing
- [ ] Response includes `missingIds` array
- [ ] Unit test: verify logging
- [ ] Integration test: verify missing IDs in response

---

#### Task 5.1.4 – Unit Tests & Contract Tests
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
- [ ] Test cases: all found, partial found, none found, invalid request format
- [ ] Contract test (Pact/Spring Cloud Contract) defines request/response schema
- [ ] Published contract used by Test Order Service
- [ ] All tests pass in < 15 seconds

---


## Epic 6 – Admin & Quarantine Flows (Total: 7 points)


#### Task 6.1.2 – Authorization Check: Admin Role
**Story Points:** 2   
**Estimated Hours:** 8h  

**Description:**
- [ ] Spring Security configured with role-based access
- [ ] Returns 403 Forbidden if non-admin attempts reprocess
- [ ] Integration test: non-admin user gets 403
- [ ] Admin user gets 200
- [ ] Establishing role checking for FE

---

#### Exponential Backoff & Quarantine After N Failures
**Story Points:** 5     
**Estimated Hours:** 20h  

**Description:**
- [ ] Retry policy: attempts = 5 (configurable), delay = 2^attempt seconds (2s, 4s, 8s, 16s, 32s)
- [ ] After max attempts: publish to `raw_results.quarantine` topic with error details
- [ ] Set `quarantined = true` in DB
- [ ] Add `error_message` and `quarantined_at` columns
- [ ] Admin can view quarantine queue
- [ ] Configuration: `app.publisher.max-attempts=5`, `app.publisher.initial-delay-seconds=2`
- [ ] Unit test: retry logic with exponential backoff
- [ ] Integration test: 5 failures → quarantine
- [ ] Metrics: `raw_results_quarantined_total`

---

### US-7.2 – SSE Stream for Instrument Events

#### Task 7.2.1 – Backend SSE Controller GET /api/v1/instruments/{id}/stream
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
- [ ] Controller returns `text/event-stream`
- [ ] Uses Spring WebFlux `Flux<ServerSentEvent>`
- [ ] Streams events from `instrument_events` table filtered by instrumentId
- [ ] Also subscribes to broker topic for real-time events
- [ ] Heartbeat every 30 seconds to keep connection alive
- [ ] Connection timeout: 5 minutes
- [ ] Unit test: mock event stream
---

#### Task 7.2.2 – Server-side Publisher for SSE Subscriptions
**Story Points:** 5  
**Estimated Hours:** 20h  

**Description:**
- [ ] Service maintains map of active SSE connections: `Map<UUID, List<SseEmitter>>`
- [ ] When event published to broker, pushes to all subscribed SSE connections for that instrument
- [ ] Handles connection closed: removes from map
- [ ] Handles connection error: removes from map, logs error
- [ ] Unit test: verify event pushed to subscribers
---

#### Task 7.2.3 – Frontend useInstrumentStream Hook
**Story Points:** 3
**Estimated Hours:** 12h  

**Description:**
- [ ] Custom hook connects to SSE endpoint
- [ ] Automatically reconnects on disconnect with exponential backoff
- [ ] Returns: events array, connection status, error
- [ ] Cleans up EventSource on unmount
- [ ] Unit test: hook connects and receives events
- [ ] E2E test: SSE stream updates UI in real-time

---

#### Task 7.2.4 – Frontend Use Hook to Update UI
**Story Points:** 2  
**Estimated Hours:** 8h  

**Description:**
- [ ] Instrument detail page uses `useInstrumentStream(instrumentId)`
- [ ] On event received: invalidates React Query cache, refetches data
- [ ] UI updates within 2 seconds of mode change
- [ ] Shows "Live" indicator when connected
- [ ] Shows "Offline" indicator when disconnected
- [ ] Manual test: change mode → see update in < 2s

---