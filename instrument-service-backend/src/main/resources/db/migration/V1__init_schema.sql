CREATE TYPE instrument_status AS ENUM ('INACTIVE', 'READY', 'MAINTENANCE');

CREATE TYPE reagent_status AS ENUM ('INSTALLED', 'IN_USE', 'NOT_IN_USE', 'EXPIRED', 'REMOVED');

CREATE TYPE config_scope AS ENUM ('GENERAL', 'SPECIFIC');

CREATE TYPE reagent_type AS ENUM ('DILUENT', 'LYSING', 'STAINING', 'CLOTTING', 'CLEANER');

CREATE TABLE instruments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(255) NOT NULL,
  model VARCHAR(100) NOT NULL,
  serial_number VARCHAR(100) NOT NULL,
  location VARCHAR(255),
  status instrument_status NOT NULL DEFAULT 'INACTIVE',
  metadata JSONB,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_serial_model UNIQUE (serial_number, model)
);

CREATE INDEX idx_instruments_status ON instruments(status);
CREATE INDEX idx_instruments_serial_model ON instruments(serial_number, model);

-- this table is used to keep tracking instrument mode change with reasons
CREATE TABLE instrument_events (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  event_type TEXT NOT NULL,
  -- mode change tracking
  previous_status instrument_status,
  new_status instrument_status,
  reason TEXT,
  qc_passed BOOLEAN,

  payload JSONB,
  actor UUID NOT NULL,
  created_at TIMESTAMP DEFAULT now()
);
CREATE INDEX idx_events_instrument_id ON instrument_events(instrument_id);
CREATE INDEX idx_events_type ON instrument_events(event_type);
CREATE INDEX idx_events_created_at ON instrument_events(created_at DESC);

CREATE TABLE raw_results (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  run_id UUID NOT NULL, -- ID của 1 lần chạy test (test run/batch)
  test_order_id UUID, -- May be null if auto-created
  barcode TEXT NOT NULL,
  hl7_message TEXT NOT NULL,
  sent_to_monitoring BOOLEAN DEFAULT false,
  sent_to_test_order BOOLEAN DEFAULT false,

  monitoring_ack_at TIMESTAMP, -- Confirmation from Monitoring Service
  test_order_ack_at TIMESTAMP, -- Confirmation from Test Order Service

  can_delete BOOLEAN GENERATED ALWAYS AS (
      monitoring_ack_at IS NOT NULL AND sent_to_monitoring = true
    ) STORED,

  created_at TIMESTAMP DEFAULT now(),
  sent_at TIMESTAMP,
  deleted_at TIMESTAMP,
  deleted_by UUID
);


CREATE INDEX idx_raw_results_instrument ON raw_results(instrument_id);
CREATE INDEX idx_raw_results_run ON raw_results(run_id);
CREATE INDEX idx_raw_results_test_order ON raw_results(test_order_id);
CREATE INDEX idx_raw_results_can_delete ON raw_results(can_delete) WHERE deleted_at IS NULL;
CREATE INDEX idx_raw_results_created_at ON raw_results(created_at DESC);

CREATE TABLE reagents (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  reagent_type reagent_type NOT NULL, -- DILUENT, LYSING, STAINING, CLOTTING, CLEANER
  lot_number VARCHAR(100) NOT NULL,
  expiry_date DATE NOT NULL,
  status reagent_status  NOT NULL DEFAULT 'INSTALLED',
  -- Quantity tracking
  initial_quantity DECIMAL(10,2) NOT NULL,
  current_quantity DECIMAL(10,2) NOT NULL,
  unit VARCHAR(20) NOT NULL, -- ml, μL

  -- vendor info
  vendor_id UUID,

  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT chk_quantity_positive CHECK (current_quantity >= 0),
  CONSTRAINT chk_initial_quantity_positive CHECK (initial_quantity > 0),
  CONSTRAINT chk_current_lte_initial CHECK (current_quantity <= initial_quantity),
  CONSTRAINT chk_expiry_future CHECK (expiry_date > CURRENT_DATE)
);

CREATE INDEX idx_reagents_instrument ON reagents(instrument_id);
CREATE INDEX idx_reagents_status ON reagents(status);
CREATE INDEX idx_reagents_expiry ON reagents(expiry_date);
CREATE INDEX idx_reagents_lot ON reagents(lot_number);

CREATE TABLE reagent_usage (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  run_id UUID NOT NULL, -- ID của 1 lần chạy test (test run/batch)
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  reagent_id UUID NOT NULL REFERENCES reagents(id) ON DELETE CASCADE,
  test_order_id TEXT, -- May be NULL
  barcode TEXT,

  -- Usage details
  quantity_used DECIMAL(10,2) NOT NULL,
  unit VARCHAR(20) NOT NULL,

  used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT chk_usage_positive CHECK (quantity_used > 0)
);

CREATE TABLE reagent_history (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  reagent_id UUID NOT NULL REFERENCES reagents(id),
  -- Event
  event_type reagent_status NOT NULL,
  -- Status tracking
  previous_status reagent_status,
  new_status reagent_status,
  -- Actor and metadata
  operator_id UUID,
  metadata JSONB,
  received_by UUID NOT NULL ,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_history_reagent ON reagent_history(reagent_id);
CREATE INDEX idx_history_event_type ON reagent_history(event_type);
CREATE INDEX idx_history_created_at ON reagent_history(created_at DESC);

CREATE TABLE configurations (
  key TEXT NOT NULL,
  scope config_scope NOT NULL, -- GENERAL or SPECIFIC
  instrument_model VARCHAR(100), -- Required for SPECIFIC configs

  value JSONB NOT NULL,
  version BIGINT DEFAULT 1,
  is_active BOOLEAN DEFAULT true,

  updated_by UUID NOT NULL,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  PRIMARY KEY (key, scope),

  -- Ensure instrument_model is provided for SPECIFIC configs
  CONSTRAINT chk_specific_has_model CHECK (
    scope = 'GENERAL' OR (scope = 'SPECIFIC' AND instrument_model IS NOT NULL)
  )
);

CREATE TABLE vendor_supplies (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

  -- Reagent information
  reagent_type reagent_type NOT NULL,
    reagent_id UUID REFERENCES reagents(id),
  -- Vendor details
  vendor_name VARCHAR(255) NOT NULL,
  vendor_id VARCHAR(100),

  -- Order information
  po_number TEXT NOT NULL, -- Số đơn đặt hàng từ nhà cung cấp.
  order_date DATE NOT NULL,
  receipt_date DATE NOT NULL,

  -- Shipment details
  quantity_received DECIMAL(10,2) NOT NULL,
  unit VARCHAR(20) NOT NULL,
  lot_number VARCHAR(100) NOT NULL,
  expiry_date DATE NOT NULL,

  -- Receiving information
  received_by UUID NOT NULL,
  storage_location VARCHAR(255),

  -- Status
  status VARCHAR(50) DEFAULT 'RECEIVED', -- RECEIVED, PARTIAL_SHIPMENT, RETURNED

  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT chk_supply_quantity_positive CHECK (quantity_received > 0)
);


CREATE TYPE run_status AS ENUM ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED');

-- I add an additional field run_id to identify a single batch test run
--Lab technician cho 5 ống máu vào máy
--→ Máy chạy 1 lần = 1 run_id = "RUN-2025-001"
--
-- 5 ống này tương ứng 5 test_order_id khác nhau:
--- BC001 → test_order_id = "TO-2025-001"
--- BC002 → test_order_id = "TO-2025-002"
--- BC003 → test_order_id = "TO-2025-003"
--- BC004 → test_order_id = "TO-2025-004"
--- BC005 → test_order_id = "TO-2025-005"
--
--→ Tất cả 5 test này có CÙNG run_id = "RUN-2025-001"


CREATE TABLE test_runs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  run_id TEXT UNIQUE NOT NULL,  -- e.g., "RUN-2025-001"
  instrument_id UUID NOT NULL REFERENCES instruments(id),

  -- Metadata
  operator_id UUID NOT NULL,  -- Người chạy test
  total_samples INT NOT NULL DEFAULT 0,
  status run_status NOT NULL DEFAULT 'PENDING',

  -- Timestamps
  started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  completed_at TIMESTAMP,

  -- Notes
  notes TEXT,

  CONSTRAINT chk_completed_timestamp CHECK (
    status != 'COMPLETED' OR completed_at IS NOT NULL
  )
);

CREATE INDEX idx_test_runs_instrument ON test_runs(instrument_id);
CREATE INDEX idx_test_runs_status ON test_runs(status);
CREATE INDEX idx_test_runs_started_at ON test_runs(started_at DESC);

-- Sau đó thêm foreign key
ALTER TABLE raw_results
  ADD CONSTRAINT fk_raw_results_run
  FOREIGN KEY (run_id) REFERENCES test_runs(id);

ALTER TABLE reagent_usage
  ADD CONSTRAINT fk_reagent_usage_run
  FOREIGN KEY (run_id) REFERENCES test_runs(id);

-- Add id for reagents table
ALTER TABLE reagents
    ADD CONSTRAINT fk_reagent_vendor_supplies
    FOREIGN KEY (vendor_id) REFERENCES vendor_supplies(id);


COMMENT ON TABLE instruments IS 'Core instrument registry. Status transitions must be logged in instrument_events.';
COMMENT ON COLUMN instruments.status IS 'Current operational mode: INACTIVE (awaiting maintenance), READY (available for testing), MAINTENANCE (QC/repair)';

COMMENT ON TABLE instrument_events IS 'Audit trail for all instrument actions. Mode changes require reason/qc_passed fields ';
COMMENT ON COLUMN instrument_events.reason IS 'Required when transitioning to MAINTENANCE or INACTIVE';
COMMENT ON COLUMN instrument_events.qc_passed IS 'Required when transitioning to READY mode';

COMMENT ON TABLE raw_results IS 'Stores raw HL7 test results. Cannot be deleted until monitoring_ack_at is set ';
COMMENT ON COLUMN raw_results.can_delete IS 'Computed field: true only when safely backed up to Monitoring Service';

COMMENT ON TABLE reagents IS 'Active reagent inventory per instrument. Consumption tracked in reagent_usage table';
COMMENT ON COLUMN reagents.current_quantity IS 'Decremented automatically via triggers when reagent_usage records are inserted';

COMMENT ON TABLE reagent_usage IS 'Per-run reagent consumption tracking. Links test runs to reagent batches for traceability ';

COMMENT ON TABLE reagent_history IS 'Complete audit trail for reagent lifecycle: installation, usage, status changes, deletions';

COMMENT ON TABLE configurations IS 'System and instrument-specific configurations. GENERAL applies to all, SPECIFIC requires instrument_model ';

COMMENT ON TABLE vendor_supplies IS 'Incoming reagent shipment records. Provides vendor traceability';
