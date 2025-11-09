-- ============================================================================================================================
-- ENUMS
-- ============================================================================================================================
CREATE TYPE instrument_status AS ENUM ('INACTIVE', 'READY', 'MAINTENANCE');
CREATE TYPE reagent_status AS ENUM ('INSTALLED', 'IN_USE', 'NOT_IN_USE', 'EXPIRED', 'REMOVED');
CREATE TYPE config_scope AS ENUM ('GENERAL', 'SPECIFIC');
CREATE TYPE reagent_type AS ENUM ('DILUENT', 'LYSING', 'STAINING', 'CLOTTING', 'CLEANER');
CREATE TYPE run_status AS ENUM ('PENDING', 'RUNNING', 'COMPLETED', 'FAILED', 'CANCELLED');

-- ============================================================================================================================
-- VENDORS TABLE (Must be created first as it's referenced by vendor_supplies)
-- ============================================================================================================================
CREATE TABLE vendors (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(255) NOT NULL UNIQUE,
  contact_person VARCHAR(255),
  phone_number VARCHAR(50),
  email VARCHAR(255),
  address TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Sample vendor data
INSERT INTO vendors (name, contact_person, phone_number, email, address) VALUES
('Sysmex Corporation', 'John Doe', '+1-123-456-7890', 'john.doe@sysmex.com', '123 Sysmex Way, City, Country'),
('Siemens Healthineers', 'Jane Smith', '+1-987-654-3210', 'jane.smith@siemens-healthineers.com', '456 Siemens Blvd, City, Country'),
('Roche Diagnostics', 'Peter Jones', '+1-555-123-4567', 'peter.jones@roche.com', '789 Roche Lane, City, Country');

-- ============================================================================================================================
-- VENDOR SUPPLIES TABLE
-- ============================================================================================================================
CREATE TABLE vendor_supplies (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  
  -- Vendor details
  vendor_id UUID NOT NULL REFERENCES vendors(id) ON DELETE RESTRICT,
  
  -- Order information
  po_number TEXT NOT NULL,
  order_date DATE NOT NULL,
  receipt_date DATE NOT NULL,
  quantity_received DECIMAL(10,2) NOT NULL,
  
  -- Receiving information
  received_by UUID NOT NULL,
  storage_location VARCHAR(255),
  
  -- Status
  status VARCHAR(50) DEFAULT 'RECEIVED',
  notes TEXT,  -- Ghi chú về đơn hàng

  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  CONSTRAINT chk_supply_quantity_positive CHECK (quantity_received > 0)
);

CREATE INDEX idx_vendor_supplies_vendor_id ON vendor_supplies(vendor_id);

-- ============================================================================================================================
-- INSTRUMENTS TABLE
-- ============================================================================================================================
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

-- ============================================================================================================================
-- INSTRUMENT EVENTS TABLE
-- ============================================================================================================================
CREATE TABLE instrument_events (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  -- Mode change tracking
  previous_status instrument_status,
  new_status instrument_status,
  reason TEXT,
  qc_passed BOOLEAN,
  payload JSONB,
  actor UUID NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_events_instrument_id ON instrument_events(instrument_id);
CREATE INDEX idx_events_created_at ON instrument_events(created_at DESC);

-- ============================================================================================================================
-- TEST RUNS TABLE (Must be before raw_results and reagent_usage)
-- ============================================================================================================================
CREATE TABLE test_runs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  run_id TEXT UNIQUE NOT NULL,
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE RESTRICT,
  
  -- Metadata
  operator_id UUID NOT NULL, -- who runs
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

-- ============================================================================================================================
-- RAW RESULTS TABLE
-- ============================================================================================================================
CREATE TABLE raw_results (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  run_id UUID NOT NULL REFERENCES test_runs(id) ON DELETE CASCADE,
  test_order_id UUID,  -- Nullable - có thể auto-create sau
  barcode TEXT NOT NULL,
  hl7_message TEXT NOT NULL,

  sent_to_monitoring BOOLEAN DEFAULT false,
  sent_to_test_order BOOLEAN DEFAULT false,
  
  monitoring_ack_at TIMESTAMP,
  test_order_ack_at TIMESTAMP,
  
  can_delete BOOLEAN GENERATED ALWAYS AS (
    monitoring_ack_at IS NOT NULL AND sent_to_monitoring = true
  ) STORED,
  
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  sent_at TIMESTAMP,
  deleted_at TIMESTAMP,
  deleted_by UUID
);

CREATE INDEX idx_raw_results_instrument ON raw_results(instrument_id);
CREATE INDEX idx_raw_results_run ON raw_results(run_id);
CREATE INDEX idx_raw_results_test_order ON raw_results(test_order_id);
CREATE INDEX idx_raw_results_can_delete ON raw_results(can_delete) WHERE deleted_at IS NULL;
CREATE INDEX idx_raw_results_created_at ON raw_results(created_at DESC);

-- ============================================================================================================================
-- REAGENT BATCHES TABLE (Các lô hóa chất trong 1 đơn hàng)
-- Mỗi record = 1 LOT cụ thể được nhận từ vendor
-- 1 Vendor Supply có thể có NHIỀU Batches (nhiều lots khác nhau)
-- ============================================================================================================================
CREATE TABLE reagent_batches (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  vendor_supply_id UUID NOT NULL REFERENCES vendor_supplies(id) ON DELETE RESTRICT,

  -- Reagent info
  reagent_type reagent_type NOT NULL,
  lot_number VARCHAR(100) NOT NULL UNIQUE,  -- LOT number từ nhà sản xuất
  expiry_date DATE NOT NULL,
  -- Quantity tracking
  total_quantity DECIMAL(10,2) NOT NULL,
  remaining_quantity DECIMAL(10,2) NOT NULL,
  unit VARCHAR(20) NOT NULL,

  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

  CONSTRAINT chk_remaining_lte_total CHECK (remaining_quantity <= total_quantity),
  CONSTRAINT chk_total_positive CHECK (total_quantity > 0)
);

CREATE INDEX idx_reagent_batches_vendor_supply ON reagent_batches(vendor_supply_id);
CREATE INDEX idx_reagent_batches_lot_number ON reagent_batches(lot_number);
CREATE INDEX idx_reagent_batches_expiry_date ON reagent_batches(expiry_date);
CREATE INDEX idx_reagent_batches_type ON reagent_batches(reagent_type);


-- ============================================================================================================================
-- REAGENT INSTALLATIONS TABLE
-- ============================================================================================================================
CREATE TABLE reagent_installations (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  batch_id UUID NOT NULL REFERENCES reagent_batches(id) ON DELETE RESTRICT,
  status reagent_status NOT NULL DEFAULT 'INSTALLED',
  installed_quantity DECIMAL(10,2) NOT NULL,
  current_quantity DECIMAL(10,2) NOT NULL,
  unit VARCHAR(20) NOT NULL,
  installed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  removed_at TIMESTAMP,
  CONSTRAINT chk_installed_positive CHECK (installed_quantity > 0),
  CONSTRAINT chk_current_lte_installed CHECK (current_quantity <= installed_quantity)
);

CREATE INDEX idx_installations_instrument ON reagent_installations(instrument_id);
CREATE INDEX idx_installations_batch ON reagent_installations(batch_id);
CREATE INDEX idx_installations_status ON reagent_installations(status);

-- ============================================================================================================================
-- REAGENT USAGE TABLE
-- ============================================================================================================================
CREATE TABLE reagent_usage (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  run_id UUID NOT NULL REFERENCES test_runs(id) ON DELETE CASCADE,
  instrument_id UUID NOT NULL REFERENCES instruments(id) ON DELETE CASCADE,
  installation_id UUID NOT NULL REFERENCES reagent_installations(id) ON DELETE RESTRICT,
  quantity_used DECIMAL(10,2) NOT NULL,
  unit VARCHAR(20) NOT NULL,
  used_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT chk_usage_positive CHECK (quantity_used > 0)
);

CREATE INDEX idx_reagent_usage_run ON reagent_usage(run_id);
CREATE INDEX idx_reagent_usage_instrument ON reagent_usage(instrument_id);
CREATE INDEX idx_reagent_usage_installation ON reagent_usage(installation_id);

-- ============================================================================================================================
-- REAGENT HISTORY TABLE
-- ============================================================================================================================
CREATE TABLE reagent_history (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  installation_id UUID NOT NULL REFERENCES reagent_installations(id) ON DELETE CASCADE,
  previous_status reagent_status,
  new_status reagent_status,
  operator_id UUID,
  metadata JSONB,
  received_by UUID NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_history_installation ON reagent_history(installation_id);
CREATE INDEX idx_history_created_at ON reagent_history(created_at DESC);

-- ============================================================================================================================
-- CONFIGURATIONS TABLE
-- ============================================================================================================================
CREATE TABLE configurations (
  key TEXT NOT NULL,
  scope config_scope NOT NULL,
  instrument_model VARCHAR(100),
  
  value JSONB NOT NULL,
  version BIGINT DEFAULT 1,
  is_active BOOLEAN DEFAULT true,
  
  updated_by UUID NOT NULL,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  
  PRIMARY KEY (key, scope),
  
  CONSTRAINT chk_specific_has_model CHECK (
    scope = 'GENERAL' OR (scope = 'SPECIFIC' AND instrument_model IS NOT NULL)
  )
);

CREATE INDEX idx_configurations_scope ON configurations(scope);
CREATE INDEX idx_configurations_model ON configurations(instrument_model) WHERE instrument_model IS NOT NULL;
CREATE INDEX idx_configurations_active ON configurations(is_active);


-- ============================================================================================================================
-- SAMPLE DATA
-- ============================================================================================================================

-- GENERAL configurations (áp dụng cho tất cả)
INSERT INTO configurations (key, scope, value, updated_by) VALUES
('lockout_policy', 'GENERAL', '{"max_attempts": 5}', '00000000-0000-0000-0000-000000000001'),
('session_timeout', 'GENERAL', '{"minutes": 15}', '00000000-0000-0000-0000-000000000001'),
('ai_auto_review', 'GENERAL', '{"enabled": false}', '00000000-0000-0000-0000-000000000001'),
('password_policy', 'GENERAL', '{"min_length": 8, "require_uppercase": true, "require_lowercase": true, "require_numbers": true}', '00000000-0000-0000-0000-000000000001'),
('expired_password', 'GENERAL', '{"days": 90}', '00000000-0000-0000-0000-000000000001'),
('automatic_deactivation', 'GENERAL', '{"days": 30}', '00000000-0000-0000-0000-000000000001');

-- SPECIFIC configurations (cho từng model máy cụ thể)
INSERT INTO configurations (key, scope, instrument_model, value, updated_by) VALUES
('reagent_usage', 'SPECIFIC', 'Sysmex XN-Series',
 '{"diluent": "1-2ml", "lysing": "50-200μL", "staining": "50-100μL", "clotting": "50-100μL", "cleaner": "1-2ml"}',
 '00000000-0000-0000-0000-000000000001'),

('wbc_normal_range', 'SPECIFIC', 'Mindray BC-Series',
 '{"min": 4000, "max": 10000, "unit": "cells/μL"}',
 '00000000-0000-0000-0000-000000000001'),

-- All CBC parameters for reference (Section 2.6)
('cbc_parameters', 'GENERAL',
 '{
   "WBC": {"min": 4000, "max": 10000, "unit": "cells/μL"},
   "RBC_male": {"min": 4.7, "max": 6.1, "unit": "million/μL"},
   "RBC_female": {"min": 4.2, "max": 5.4, "unit": "million/μL"},
   "Hb_male": {"min": 14, "max": 18, "unit": "g/dL"},
   "Hb_female": {"min": 12, "max": 16, "unit": "g/dL"},
   "HCT_male": {"min": 42, "max": 52, "unit": "%"},
   "HCT_female": {"min": 37, "max": 47, "unit": "%"},
   "PLT": {"min": 150000, "max": 350000, "unit": "cells/μL"},
   "MCV": {"min": 80, "max": 100, "unit": "fL"},
   "MCH": {"min": 27, "max": 33, "unit": "pg"},
   "MCHC": {"min": 32, "max": 36, "unit": "g/dL"}
 }',
 '00000000-0000-0000-0000-000000000001');