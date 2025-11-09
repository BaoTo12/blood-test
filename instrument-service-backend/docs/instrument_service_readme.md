# Instrument Service - Functional & Development README


### 🔬 LUỒNG 1: QUẢN LÝ MÁY XÉT NGHIỆM (INSTRUMENT MANAGEMENT)
#### BƯỚC 1: Thêm máy mới vào hệ thống (SRS 3.3.1.1)
Tình huống: Lab vừa mua máy Sysmex XN-1000 mới

```
👤 Tôi (Lab Manager) làm gì:
1. Login vào hệ thống
2. Vào menu "Warehouse" → "Add New Instrument"
3. Điền form:
   ├─ Name: "Sysmex XN-1000 - Lab A"
   ├─ Model: "XN-1000"
   ├─ Serial Number: "SN-2025-XN-001"
   ├─ Location: "Room 203, Floor 2"
   └─ Status: "INACTIVE" (mặc định khi mới thêm)

4. Chọn cách setup reagents:
   Option A: Để trống (setup sau)
   Option B: Clone từ máy XN-1000 khác đã có

5. Nhấn "Create"

✅ Hệ thống thực hiện:
   → INSERT INTO instruments (...)
   → INSERT INTO instrument_events (
       event_type = 'INSTRUMENT_ADDED',
       actor = {user_id, username},
       new_status = 'INACTIVE'
     )
   → Hiển thị thông báo: "Instrument added successfully"
   → Redirect đến trang chi tiết máy

❌ Validation:
   → Serial Number + Model đã tồn tại 
      → Error: "This instrument already exists in the system"
   → Serial Number format sai 
      → Error: "Invalid serial number format"

```

#### BƯỚC 2: Cài đặt Reagents cho máy (SRS 3.6.2.1)
Tình huống: Máy mới cần gắn reagents trước khi dùng

```
👤 Tôi (Lab Technician) làm gì:
1. Vào trang chi tiết máy "Sysmex XN-1000 - Lab A"
2. Tab "Reagents" → Nhấn "Install New Reagent"
3. Điền thông tin từ chai reagent:

   📦 Reagent 1: Diluent
   ├─ Reagent Type: DILUENT (dropdown)
   ├─ Lot Number: "LOT-D-20250101" (đọc từ nhãn chai)
   ├─ Initial Quantity: 1000 ml
   ├─ Expiry Date: 31/12/2025
   ├─ Vendor Name: "Sysmex Corporation"
   ├─ Vendor ID: "VEN-SYS-001"
   └─ PO Number: "PO-2025-0001" (số đơn hàng)

4. Nhấn "Install"

✅ Hệ thống thực hiện:
   → Validate expiry_date > CURRENT_DATE
   → Validate initial_quantity > 0
   → INSERT INTO reagents (
       instrument_id = 'uuid-machine-1',
       status = 'INSTALLED',
       current_quantity = initial_quantity
     )
   → INSERT INTO reagent_history (
       event_type = 'INSTALLED',
       quantity_after = 1000,
       operator_id = current_user
     )
   → INSERT INTO vendor_supplies (
       reagent_type = 'DILUENT',
       quantity_received = 1000,
       received_by = current_user,
       reagent_id = 'uuid-reagent-1'
     )
   → Hiển thị: "Reagent installed successfully"

❌ Validation:
   → Expiry date < hôm nay 
      → Warning: "This reagent is expired. Are you sure?"
   → Quantity = 0 
      → Error: "Quantity must be greater than 0"
   → Lot number đã tồn tại trên máy này 
      → Error: "This lot is already installed on this instrument"


🔁 Lặp lại BƯỚC 2 cho các reagent còn lại:
   - LYSING (200 ml)
   - STAINING (100 ml)
   - CLEANER (500 ml)
   - CLOTTING (50 ml)
```

#### BƯỚC 3: Chuyển máy sang chế độ MAINTENANCE (SRS 3.6.1.1)
Tình huống: Máy mới cần chạy QC trước khi dùng

```
👤 Tôi làm gì:
1. Tại trang chi tiết máy, nhìn thấy:
   Status: 🔴 INACTIVE

2. Nhấn button "Change Mode" → Chọn "MAINTENANCE"
3. Popup hiện lên yêu cầu nhập lý do:
   
   ┌─────────────────────────────────────┐
   │ Change Instrument Mode              │
   ├─────────────────────────────────────┤
   │ From: INACTIVE                      │
   │ To: MAINTENANCE                     │
   │                                     │
   │ Reason (required):                  │
   │ [Initial QC calibration for new  ]  │
   │ [instrument setup                ]  │
   │                                     │
   │ [Cancel]  [Confirm]                 │
   └─────────────────────────────────────┘

4. Nhấn "Confirm"

✅ Hệ thống thực hiện:
   → UPDATE instruments 
     SET status = 'MAINTENANCE', 
         updated_at = NOW()
   → INSERT INTO instrument_events (
       event_type = 'MODE_CHANGE',
       previous_status = 'INACTIVE',
       new_status = 'MAINTENANCE',
       reason = 'Initial QC calibration...',
       actor = {user_id, username}
     )
   → Publish event E_00009 (SRS 2.8)
   → Hiển thị: "Mode changed to MAINTENANCE"

❌ Validation:
   → Không điền reason 
      → Error: "Reason is required when switching to MAINTENANCE"
   → Máy đang PROCESSING 
      → Error: "Cannot change mode while test is running"

```

#### BƯỚC 4: Chạy QC và chuyển máy về READY (SRS 3.6.1.1)
Tình huống: QC pass, máy sẵn sàng chạy test thật
```
👤 Tôi làm gì:
1. Chạy QC samples (ngoài hệ thống)
2. Kiểm tra kết quả QC → Pass ✅
3. Trong hệ thống: Nhấn "Change Mode" → "READY"
4. Popup hiện ra:

   ┌─────────────────────────────────────┐
   │ Change Instrument Mode              │
   ├─────────────────────────────────────┤
   │ From: MAINTENANCE                   │
   │ To: READY                           │
   │                                     │
   │ ☑ QC Check Passed                   │
   │ ☑ All reagents sufficient           │
   │ ☑ No errors detected                │
   │                                     │
   │ [Cancel]  [Confirm]                 │
   └─────────────────────────────────────┘

5. Nhấn "Confirm"

✅ Hệ thống thực hiện:
   → Validate: Tất cả reagents > minimum threshold
   → Validate: Không có error logs trong 24h gần đây
   → UPDATE instruments SET status = 'READY'
   → INSERT INTO instrument_events (
       event_type = 'MODE_CHANGE',
       previous_status = 'MAINTENANCE',
       new_status = 'READY',
       qc_passed = true
     )
   → Hiển thị: "Instrument is now READY for testing"

❌ Validation:
   → Reagents không đủ 
      → Error: "Cannot switch to READY. Diluent below minimum (50ml remaining)"
   → Có error chưa clear 
      → Warning: "Instrument has unresolved errors. Proceed anyway?"

```

🎯 Màn hình Dashboard giờ hiển thị:

Instruments Available (1)
┌──────────────────────────────────────┐
│ 🟢 Sysmex XN-1000 - Lab A           │
│ Status: READY                        │
│ Location: Room 203                   │
│ Reagents: ✅ All sufficient          │
│ Last QC: 09/01/2025 08:30           │
└──────────────────────────────────────┘


### 🧪 LUỒNG 2: CHẠY TEST MÁU (BLOOD SAMPLE ANALYSIS)
📍 Kịch bản: Có 3 bệnh nhân đến xét nghiệm
#### BƯỚC 5: Nhận mẫu máu và kiểm tra test orders (SRS 3.6.1.2)
```
👤 Tôi (Lab Technician) làm gì:
1. Nhận 3 ống máu từ phòng khám:
   - Ống 1: Barcode BC-2025-001 (bệnh nhân: Nguyễn Văn A)
   - Ống 2: Barcode BC-2025-002 (bệnh nhân: Trần Thị B)
   - Ống 3: Barcode BC-2025-003 (không có đơn, cấp cứu)

2. Quét barcode vào hệ thống để verify:
   
   Scan BC-2025-001:
   ✅ Found Test Order TO-2025-001
      Patient: Nguyễn Văn A
      Test: CBC (Complete Blood Count)
      Status: PENDING
      Created: 09/01/2025 08:00
   
   Scan BC-2025-002:
   ✅ Found Test Order TO-2025-002
      Patient: Trần Thị B
      Test: CBC
      Status: PENDING
   
   Scan BC-2025-003:
   ❌ No Test Order found
   → Popup: "Create emergency test order?"
      [Yes] [No]
   → Nhấn Yes
   ✅ Test Order TO-2025-003 created
      Patient: [Unknown - To be updated]
      Test: CBC
      Status: PENDING - NEEDS PATIENT INFO
      Note: Emergency case, update patient later

✅ Hệ thống thực hiện:
   → Query Test Order Service API: GET /test-orders?barcode={barcode}
   → Nếu không tìm thấy:
      → INSERT INTO test_orders (
          barcode = 'BC-2025-003',
          status = 'PENDING',
          patient_name = 'Unknown - Emergency',
          requires_update = true
        )
   → Hiển thị danh sách samples ready to run
```

#### BƯỚC 6: Bắt đầu chạy test (SRS 3.6.1.2)

```
👤 Tôi làm gì:
1. Đặt 3 ống máu vào rack của máy Sysmex
2. Trong hệ thống, nhấn "Start New Run"
3. Chọn instrument: "Sysmex XN-1000 - Lab A"
4. Màn hình hiện:

   ┌────────────────────────────────────────┐
   │ Start Test Run                         │
   ├────────────────────────────────────────┤
   │ Instrument: Sysmex XN-1000 - Lab A    │
   │ Status: 🟢 READY                       │
   │                                        │
   │ Samples to process:                    │
   │ ☑ BC-2025-001 (Nguyễn Văn A)         │
   │ ☑ BC-2025-002 (Trần Thị B)           │
   │ ☑ BC-2025-003 (Emergency)            │
   │                                        │
   │ Estimated time: 15 minutes             │
   │ Reagent check: ✅ All sufficient       │
   │                                        │
   │ [Cancel]  [Start Run]                  │
   └────────────────────────────────────────┘

5. Nhấn "Start Run"

✅ Hệ thống thực hiện (PRE-RUN VALIDATION):
   
   Step 1: Kiểm tra reagents
   → Query: SELECT * FROM reagents 
            WHERE instrument_id = 'machine-1'
              AND status = 'IN_USE'
   → Validate: current_quantity >= (usage_per_sample * sample_count)
   → Ví dụ: Diluent cần: 3 samples × 2ml = 6ml
           Current: 994ml ✅ OK
   
   Step 2: Kiểm tra instrument status
   → Validate: status = 'READY'
   → Validate: Không có run nào đang chạy
   
   Step 3: Tạo test run
   → run_id = generate_unique_id() // "RUN-20250109-001"
   → INSERT INTO test_runs (
       run_id = 'RUN-20250109-001',
       instrument_id = 'machine-1',
       operator_id = current_user.id,
       total_samples = 3,
       status = 'RUNNING',
       started_at = NOW()
     )
   
   Step 4: Update instrument status
   → UPDATE instruments 
     SET status = 'PROCESSING' 
     WHERE id = 'machine-1'
   → INSERT INTO instrument_events (
       event_type = 'RUN_STARTED',
       new_status = 'PROCESSING',
       payload = {run_id: 'RUN-20250109-001', samples: 3}
     )

❌ Validation Errors:
   → Reagent không đủ:
      Error: "Insufficient reagent: DILUENT
              Required: 6ml
              Available: 4ml
              Please install new reagent"
      → Không cho phép start
   
   → Máy không READY:
      Error: "Instrument is in MAINTENANCE mode.
              Change to READY first"
   
   → Có run đang chạy:
      Error: "Another run is in progress (RUN-20250109-001).
              Wait for completion or cancel it"
```

#### BƯỚC 7: Máy xử lý từng sample (Tự động - SRS 3.6.1.2)

```
🤖 Hệ thống tự động thực hiện (cho mỗi sample):

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Sample 1: BC-2025-001
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

Step 1: Máy analyzer bắt đầu test
   → Máy hút 2ml Diluent
   → Máy hút 100μL Lysing
   → Máy hút 50μL Staining
   → Analyzer processing...

Step 2: Record reagent usage
   → INSERT INTO reagent_usage (
       run_id = 'RUN-20250109-001',
       instrument_id = 'machine-1',
       reagent_id = 'reagent-diluent-1',
       test_order_id = 'TO-2025-001',
       barcode = 'BC-2025-001',
       quantity_used = 2.0,
       unit = 'ml'
     )
   → INSERT INTO reagent_usage (
       reagent_id = 'reagent-lysing-1',
       quantity_used = 100,
       unit = 'μL',
       ...
     )
   → ... (tương tự cho các reagent khác)

Step 3: Update reagent quantities
   → UPDATE reagents 
     SET current_quantity = current_quantity - 2.0
     WHERE id = 'reagent-diluent-1'
   → UPDATE reagents 
     SET current_quantity = current_quantity - 0.1
     WHERE id = 'reagent-lysing-1'

Step 4: Analyzer trả về kết quả (HL7 format)
   Raw result:
   MSH|^~\&|SYSMEX|XN1000|||20250109093000||ORU^R01|...
   PID|||BC-2025-001||Nguyen^Van^A|||M
   OBR|1||TO-2025-001|CBC^Complete Blood Count
   OBX|1|NM|WBC||7500|cells/μL|4000-10000|N|||F
   OBX|2|NM|RBC||5.2|million/μL|4.7-6.1|N|||F
   OBX|3|NM|HGB||15.5|g/dL|14-18|N|||F
   ...

Step 5: Save raw results
   → INSERT INTO raw_results (
       id = uuid_generate_v4(),
       instrument_id = 'machine-1',
       run_id = 'RUN-20250109-001',
       test_order_id = 'TO-2025-001',
       barcode = 'BC-2025-001',
       hl7_message = '[full HL7 message]',
       sent_to_monitoring = false,
       sent_to_testorder = false,
       created_at = NOW()
     )

Step 6: Publish results (SRS 3.6.1.3)
   → Publish to Message Broker:
      Topic: "test_results.new"
      Message: {
        event_id: "E_00001",
        run_id: "RUN-20250109-001",
        test_order_id: "TO-2025-001",
        barcode: "BC-2025-001",
        hl7_data: "[HL7 message]",
        timestamp: "2025-01-09T09:30:00Z"
      }
   
   → Nếu publish thành công:
      UPDATE raw_results 
      SET sent_to_monitoring = true,
          sent_to_testorder = true,
          sent_at = NOW()
   
   → Nếu Test Order Service OFFLINE:
      ⚠️  Warning logged: "Test Order Service unavailable"
      → Kết quả vẫn lưu trong raw_results
      → Sẽ sync sau khi service online (SRS 3.6.1.4)

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Lặp lại cho Sample 2 & 3...
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```

#### BƯỚC 8: Hoàn thành run (Tự động)

```
🤖 Sau khi test xong 3 samples:

1. Update test run status
   → UPDATE test_runs
     SET status = 'COMPLETED',
         completed_at = NOW()
     WHERE run_id = 'RUN-20250109-001'

2. Update instrument status
   → UPDATE instruments
     SET status = 'READY'
     WHERE id = 'machine-1'
   → INSERT INTO instrument_events (
       event_type = 'RUN_COMPLETED',
       previous_status = 'PROCESSING',
       new_status = 'READY',
       payload = {
         run_id: 'RUN-20250109-001',
         samples_processed: 3,
         duration: '15 minutes'
       }
     )

3. Check reagent levels (Auto alert)
   → Query: SELECT * FROM reagents 
            WHERE instrument_id = 'machine-1'
              AND current_quantity < 100  -- threshold
   
   → Nếu Diluent còn 80ml:
      ⚠️  Alert: "Diluent is running low (80ml remaining).
                  Please prepare replacement"

📱 Notification to Lab Technician:
   "✅ Run RUN-20250109-001 completed successfully
    - 3 samples processed
    - Duration: 15 minutes
    - All results sent to Test Order Service
    ⚠️  Diluent running low (80ml)"
```

### 🔄 LUỒNG 3: SYNC & BACKUP (Xử lý lỗi)
📍 Kịch bản: Test Order Service bị down lúc chạy test

#### BƯỚC 9: Test Order Service offline (SRS 3.6.1.2, 3.2.2.2)
```
Tình huống:
- 09:30 - Run bắt đầu, Test Order Service đang hoạt động
- 09:35 - Test Order Service bị crash
- 09:40 - Sample 2 & 3 xử lý xong nhưng không gửi được

🤖 Hệ thống tự động:

1. Khi publish results bị lỗi:
   try {
     publish_to_testorder_service(hl7_message)
   } catch (ServiceUnavailableError) {
     → Log: "Test Order Service unavailable at 09:35:12"
     → raw_results.sent_to_testorder = false
     → Continue processing (không block test run)
   }

2. Monitoring Service vẫn nhận được backup:
   → raw_results.sent_to_monitoring = true ✅

3. Kết quả: 
   raw_results table:
   | barcode     | sent_monitoring | sent_testorder | status |
   |-------------|-----------------|----------------|---------|
   | BC-2025-001 | true           | true          | ✅ OK   |
   | BC-2025-002 | true           | false         | ⚠️ PENDING |
   | BC-2025-003 | true           | false         | ⚠️ PENDING |
```

#### BƯỚC 10: Test Order Service khôi phục - Auto Sync (SRS 3.6.1.4)
```
🤖 10:00 - Test Order Service online trở lại

1. Test Order Service publish sync request:
   → Message Broker: "sync_request" topic
   → Payload: {
       service: "test_order_service",
       last_sync: "2025-01-09T09:35:00Z",
       request_missing_data: true
     }

2. Monitoring Service nhận request:
   → Query backup data:
      SELECT * FROM raw_test_results_backup
      WHERE created_at > '2025-01-09T09:35:00Z'
        AND sent_to_testorder = false
   
   → Tìm thấy 2 results: BC-2025-002, BC-2025-003
   
   → Publish lại results:
      FOR EACH missing_result:
        publish_to_testorder_service(hl7_message)

3. Test Order Service nhận và xử lý:
   → Parse HL7 messages
   → Update test orders với results
   → ACK back to Monitoring Service

4. Update status:
   → UPDATE raw_results
     SET sent_to_testorder = true,
         testorder_ack_at = NOW()
     WHERE barcode IN ('BC-2025-002', 'BC-2025-003')

📱 Notification:
   "✅ Sync completed: 2 pending results sent to Test Order Service"
```

### 🗑️ LUỒNG 4: XÓA DỮ LIỆU CŨ (Data Cleanup)
📍 Kịch bản: Máy đầy bộ nhớ sau 1 tháng


#### BƯỚC 11: Xóa raw results cũ (SRS 3.6.1.5 - Manual)

```
👤 Tôi (Lab Technician) làm gì:

1. Vào "Instrument Management" → chọn máy
2. Tab "Raw Results" hiển thị:

   ┌──────────────────────────────────────────────────┐
   │ Raw Test Results (Storage: 850MB / 1GB)         │
   ├──────────────────────────────────────────────────┤
   │ ⚠️  Storage almost full                          │
   │                                                  │
   │ Safe to delete (backed up):                      │
   │ ☑ 2024-12-01 to 2024-12-31 (1,250 results)    │
   │   Status: ✅ Backed up to Monitoring Service    │
   │                                                  │
   │ Cannot delete (not backed up):                   │
   │ ☐ 2025-01-08 (15 results)                      │
   │   Status: ⚠️  Backup pending                     │
   │                                                  │
   │ [Select Date Range]  [Delete Selected]          │
   └──────────────────────────────────────────────────┘

3. Chọn tháng 12/2024 → nhấn "Delete Selected"
4. Popup xác nhận:

   ┌──────────────────────────────────────┐
   │ ⚠️  Confirm Deletion                 │
   ├──────────────────────────────────────┤
   │ You are about to delete:             │
   │ • 1,250 raw test results             │
   │ • Date range: Dec 1-31, 2024         │
   │ • Size: ~400MB                       │
   │                                      │
   │ ✅ All selected results are backed   │
   │    up in Monitoring Service          │
   │                                      │
   │ This action cannot be undone.        │
   │                                      │
   │ Type "DELETE" to confirm:            │
   │ [________________]                   │
   │                                      │
   │ [Cancel]  [Confirm Delete]           │
   └──────────────────────────────────────┘

5. Gõ "DELETE" → nhấn "Confirm Delete"

✅ Hệ thống thực hiện:
   
   Step 1: Validate can_delete
   → Query: SELECT COUNT(*) FROM raw_results
            WHERE created_at BETWEEN '2024-12-01' AND '2024-12-31'
              AND can_delete = false
   → Nếu count > 0:
      Error: "Cannot delete. X results not backed up yet"
      → ABORT
   
   Step 2: Soft delete
   → UPDATE raw_results
     SET deleted_at = NOW(),
         deleted_by = {user_id: 'xxx', username: 'tech1'}
     WHERE created_at BETWEEN '2024-12-01' AND '2024-12-31'
       AND can_delete = true
   
   Step 3: Log event
   → INSERT INTO instrument_events (
       event_type = 'RAW_RESULTS_DELETED',
       payload = {
         date_range: ['2024-12-01', '2024-12-31'],
         count: 1250,
         size_mb: 400
       },
       actor = current_user
     )
   
   Step 4: Publish audit event
   → Publish to Monitoring Service:
      Event: "raw_results_deleted"
      Data: {
        instrument_id, 
        deleted_by, 
        count, 
        date_range
      }

📱 Notification:
   "✅ Successfully deleted 1,250 raw results
    Storage freed: 400MB
    New storage: 450MB / 1GB"

❌ Validation:
   → Có results chưa backup:
      Error: "Cannot delete. 15 results from Jan 8 
              are not backed up yet. Please wait for 
              Monitoring Service acknowledgment"
   
   → Chưa gõ "DELETE":
      Error: "Please type DELETE to confirm"
```
#### BƯỚC 12: Auto delete (SRS 3.6.1.6 - Automated)
```
🤖 Hệ thống tự động chạy (Cron job - mỗi ngày 2:00 AM):

1. Tìm raw results cũ hơn 90 ngày:
   → Query: SELECT * FROM raw_results
            WHERE created_at < NOW() - INTERVAL '90 days'
              AND deleted_at IS NULL
              AND can_delete = true

2. Batch delete (1000 records mỗi lần):
   → FOR EACH batch:
       UPDATE raw_results
       SET deleted_at = NOW(),
           deleted_by = {system: true, job: 'auto_cleanup'}
       WHERE id IN (batch_ids)

3. Log deletion:
   → INSERT INTO instrument_events (
       event_type = 'RAW_RESULTS_AUTO_DELETED',
       payload = {
         trigger: 'scheduled_cleanup',
         retention_policy: '90_days',
         deleted_count: 1000
       },
       actor = {system: true}
     )

4. Alert if cannot delete:
   → Query: SELECT COUNT(*) FROM raw_results
            WHERE created_at < NOW() - INTERVAL '90 days'
              AND can_delete = false
   
   → Nếu count > 0:
      ⚠️  Alert to Admin:
         "Warning: 250 raw results older than 90 days
          cannot be deleted due to missing backup
          acknowledgment. Please check Monitoring Service"

📊 Cleanup Report (email to Lab Manager):
   Subject: Daily Cleanup Report - Jan 9, 2025
   
   ✅ Successfully deleted: 1,000 raw results
   📅 Date range: Oct 1-10, 2024
   💾 Storage freed: 320MB
   
   ⚠️  Unable to delete: 250 results
   Reason: Backup pending
   Action required: Check Monitoring Service connection
```


### 📦 LUỒNG 5: QUẢN LÝ REAGENT LIFECYCLE
📍 Kịch bản: Reagent sắp hết và thay mới
#### BƯỚC 13: Monitor reagent levels (Real-time)

```
👤 Tôi vào Dashboard, thấy cảnh báo:

┌────────────────────────────────────────────────────┐
│ ⚠️  Reagent Alerts                                 │
├────────────────────────────────────────────────────┤
│ Sysmex XN-1000 - Lab A                            │
│                                                    │
│ 🔴 DILUENT                                         │
│    Current: 45ml / 1000ml (4.5%)                  │
│    Lot: LOT-D-20250101                            │
│    Status: CRITICAL - Replace immediately          │
│    Est. runs left: ~22 samples                    │
│                                                    │
│ 🟡 LYSING                                          │
│    Current: 25ml / 200ml (12.5%)                  │
│    Lot: LOT-L-20250101                            │
│    Status: LOW - Prepare replacement               │
│    Est. runs left: ~250 samples                   │
│                                                    │
│ 🟢 CLEANER                                         │
│    Current: 480ml / 500ml (96%)                   │
│    Status: OK                                      │
│                                                    │
│ [View Details]  [Install New Reagent]             │
└────────────────────────────────────────────────────┘

🤖 Hệ thống tự động theo dõi:

Trigger: Sau mỗi lần reagent_usage INSERT
→ UPDATE reagents 
  SET current_quantity = current_quantity - used_quantity
→ Check threshold:
  IF current_quantity < (initial_quantity * 0.1):
    Alert level = 'CRITICAL'
  ELSE IF current_quantity < (initial_quantity * 0.2):
    Alert level = 'LOW'

→ Nếu CRITICAL:
  Notification to Lab Manager + Lab Technicians:
  "🔴 URGENT: DILUENT on Sysmex XN-1000 is critical (45ml left)"
  
→ Prevent new runs if critically low:
  IF any_reagent.current_quantity < minimum_per_run:
    Block "Start Run" button
    Error: "Cannot start run. DILUENT insufficient for even 1 sample"
```

#### BƯỚC 14: Thay reagent mới (SRS 3.6.2.2)

```
👤 Tôi (Lab Technician) làm gì:

1. Lấy chai DILUENT mới từ tủ lạnh:
   - Lot: LOT-D-20250115
   - Volume: 1000ml
   - Expiry: 31/12/2025

2. Thao tác vật lý:
   - Tháo chai cũ (LOT-D-20250101) ra khỏi máy
   - Lắp chai mới (LOT-D-20250115) vào máy

3. Trong hệ thống:
   Vào "Sysmex XN-1000 - Lab A" → Tab "Reagents"
   
   Thấy:
   ┌────────────────────────────────────────┐
   │ Current Reagents                       │
   ├────────────────────────────────────────┤
   │ DILUENT (LOT-D-20250101)              │
   │ Status: IN_USE                         │
   │ Quantity: 45ml                         │
   │ [Mark as NOT_IN_USE]  [Remove]        │
   └────────────────────────────────────────┘

4. Nhấn "Mark as NOT_IN_USE"
   → Popup:
   ┌────────────────────────────────────┐
   │ Change Reagent Status              │
   ├────────────────────────────────────┤
   │ Reagent: DILUENT                   │
   │ Lot: LOT-D-20250101               │
   │ From: IN_USE → NOT_IN_USE         │
   │                                    │
   │ Reason:                            │
   │ [Replaced with new lot          ]  │
   │                                    │
   │ [Cancel]  [Confirm]                │
   └────────────────────────────────────┘

5. Nhấn "Confirm"

✅ Hệ thống thực hiện:
   → UPDATE reagents
     SET status = 'NOT_IN_USE',
         updated_at = NOW()
     WHERE id = 'reagent-diluent-1'
   
   → INSERT INTO reagent_history (
       reagent_id = 'reagent-diluent-1',
       event_type = 'STATUS_CHANGED',
       previous_status = 'IN_USE',
       new_status = 'NOT_IN_USE',
       quantity_before = 45,
       quantity_after = 45, -- không đổi
       operator_id = current_user.id,
       metadata = {reason: 'Replaced with new lot'}
     )

6. Nhấn "Install New Reagent" (quay lại BƯỚC 2)
   → Install LOT-D-20250115

✅ Sau khi install xong:
   ┌────────────────────────────────────────┐
   │ Current Reagents                       │
   ├────────────────────────────────────────┤
   │ DILUENT (LOT-D-20250115) 🟢           │
   │ Status: INSTALLED                      │
   │ Quantity: 1000ml (100%)                │
   │ Installed: 09/01/2025 10:30           │
   │ [Mark as IN_USE]                       │
   │                                        │
   │ DILUENT (LOT-D-20250101) ⚫            │
   │ Status: NOT_IN_USE                     │
   │ Quantity: 45ml                         │
   │ [Remove from system]                   │
   └────────────────────────────────────────┘

7. Nhấn "Mark as IN_USE" cho lot mới

❌ Validation:
   → Đã có reagent cùng type đang IN_USE:
      Warning: "DILUENT (LOT-D-20250101) is still IN_USE.
                Please mark it NOT_IN_USE first"
   
   → Reagent expired:
      Error: "Cannot mark as IN_USE. This reagent expired on 01/01/2025"
   
   → Quantity = 0:
      Error: "Cannot use empty reagent"
```

#### BƯỚC 15: Xóa reagent cũ khỏi hệ thống (SRS 3.6.2.3)

```
👤 Tôi làm gì:

1. Chai cũ (LOT-D-20250101) đã tháo ra, vứt vào thùng rác
2. Trong hệ thống, nhấn "Remove from system"
3. Popup xác nhận:

   ┌────────────────────────────────────┐
   │ ⚠️  Remove Reagent                 │
   ├────────────────────────────────────┤
   │ Reagent: DILUENT                   │
   │ Lot: LOT-D-20250101               │
   │ Remaining: 45ml                    │
   │                                    │
   │ This will permanently remove this  │
   │ reagent from the system.           │
   │                                    │
   │ History will be preserved for      │
   │ audit purposes.                    │
   │                                    │
   │ [Cancel]  [Remove]                 │
   └────────────────────────────────────┘

4. Nhấn "Remove"

✅ Hệ thống thực hiện:
   → DELETE FROM reagents
     WHERE id = 'reagent-diluent-1'
   
   → INSERT INTO reagent_history (
       reagent_id = 'reagent-diluent-1',
       event_type = 'DELETED',
       previous_status = 'NOT_IN_USE',
       new_status = NULL,
       quantity_before = 45,
       quantity_after = 0,
       operator_id = current_user.id,
       metadata = {
         reason: 'Physically removed and disposed',
         disposal_date: '2025-01-09'
       }
     )
   
   → Reagent_usage records vẫn giữ nguyên (không xóa)
   → Vendor_supplies vẫn giữ nguyên (audit trail)

📱 Notification:
   "✅ Reagent DILUENT (LOT-D-20250101) removed from system"

❌ Validation:
   → Status vẫn là IN_USE:
      Error: "Cannot remove reagent that is IN_USE.
              Mark as NOT_IN_USE first"
   
   → Reagent đã bị xóa trước đó:
      Error: "Reagent not found or already removed"
```

### 📊 LUỒNG 6: TRACEABILITY & REPORTING
Kịch bản: FDA audit - cần trace lot number

#### BƯỚC 16: Trace reagent usage history (SRS 3.3.2.2)

```
👤 Tôi (Lab Manager) nhận yêu cầu audit:

"FDA Inspector hỏi: Lot LOT-D-20250101 đã được dùng 
cho những test nào từ ngày 1/1 đến 9/1?"

1. Vào "Reports" → "Reagent Traceability"
2. Điền form:

   ┌────────────────────────────────────────┐
   │ Reagent Traceability Report            │
   ├────────────────────────────────────────┤
   │ Lot Number: [LOT-D-20250101____]      │
   │ Date Range: [01/01/2025] to [09/01/25]│
   │ Instrument: [All____________]          │
   │                                        │
   │ [Generate Report]                      │
   └────────────────────────────────────────┘

3. Nhấn "Generate Report"

✅ Hệ thống query:

   Query 1: Lấy thông tin reagent
   SELECT r.*, vs.vendor_name, vs.po_number, vs.receipt_date
   FROM reagents r
   LEFT JOIN vendor_supplies vs ON r.id = vs.reagent_id
   WHERE r.lot_number = 'LOT-D-20250101'

   Query 2: Lấy lịch sử usage
   SELECT 
     ru.run_id,
     ru.test_order_id,
     ru.barcode,
     ru.quantity_used,
     ru.used_at,
     rr.hl7_message,
     tr.operator_id,
     tr.started_at,
     tr.completed_at
   FROM reagent_usage ru
   JOIN reagents r ON ru.reagent_id = r.id
   LEFT JOIN raw_results rr ON ru.barcode = rr.barcode
   LEFT JOIN test_runs tr ON ru.run_id = tr.run_id
   WHERE r.lot_number = 'LOT-D-20250101'
     AND ru.used_at BETWEEN '2025-01-01' AND '2025-01-09'
   ORDER BY ru.used_at

   Query 3: Lấy history events
   SELECT * FROM reagent_history
   WHERE reagent_id IN (
     SELECT id FROM reagents WHERE lot_number = 'LOT-D-20250101'
   )
   ORDER BY created_at

4. Hệ thống generate PDF report:

   ═══════════════════════════════════════════════════════
   REAGENT TRACEABILITY REPORT
   ═══════════════════════════════════════════════════════
   
   Generated: 09/01/2025 11:00:00
   Generated by: Lab Manager (user-001)
   
   ───────────────────────────────────────────────────────
   REAGENT INFORMATION
   ───────────────────────────────────────────────────────
   Type:           DILUENT
   Lot Number:     LOT-D-20250101
   Manufacturer:   Sysmex Corporation
   Vendor:         Sysmex Corp (VEN-SYS-001)
   PO Number:      PO-2025-0001
   Received:       30/12/2024
   Received By:    Lab Manager (user-001)
   Expiry Date:    31/12/2025
   
   Initial Quantity:   1000ml
   Current Quantity:   45ml
   Total Used:         955ml
   
   ───────────────────────────────────────────────────────
   INSTALLATION HISTORY
   ───────────────────────────────────────────────────────
   01/01/2025 08:00  INSTALLED     Sysmex XN-1000 - Lab A
   01/01/2025 08:15  STATUS→IN_USE  Started active use
   09/01/2025 10:30  STATUS→NOT_IN_USE  Replaced with new lot
   09/01/2025 10:35  DELETED       Removed from system
   
   ───────────────────────────────────────────────────────
   USAGE DETAILS (955ml total, 477 tests)
   ───────────────────────────────────────────────────────
   
   Run ID: RUN-20250101-001
   Date: 01/01/2025 09:00-09:15
   Operator: Lab Tech 1 (user-002)
   Instrument: Sysmex XN-1000 - Lab A
   
   | Barcode      | Test Order   | Patient      | Used  | Result |
   |--------------|--------------|--------------|-------|--------|
   | BC-2025-001  | TO-2025-001  | Nguyen Van A | 2.0ml | Normal |
   | BC-2025-002  | TO-2025-002  | Tran Thi B   | 2.0ml | Normal |
   | BC-2025-003  | TO-2025-003  | Le Van C     | 2.0ml | Abnormal|
   
   Subtotal: 6.0ml
   
   ───────────────────────────────────────────────────────
   Run ID: RUN-20250101-002
   Date: 01/01/2025 10:30-10:42
   Operator: Lab Tech 2 (user-003)
   ...
   [Tổng cộng 159 runs, 477 tests]
   
   ───────────────────────────────────────────────────────
   ABNORMAL RESULTS LINKED TO THIS LOT
   ───────────────────────────────────────────────────────
   BC-2025-003  01/01/2025  WBC: 15000 (High)
   BC-2025-045  02/01/2025  HGB: 8.5 (Low)
   BC-2025-123  05/01/2025  PLT: 90000 (Low)
   ... (total 23 abnormal results)
   
   ───────────────────────────────────────────────────────
   CERTIFICATION
   ───────────────────────────────────────────────────────
   I certify that this report accurately reflects the 
   usage of reagent lot LOT-D-20250101 for the period
   01/01/2025 to 09/01/2025.
   
   Lab Manager: ______________________  Date: __________
   
   ═══════════════════════════════════════════════════════

5. Export options:
   - PDF (for FDA)
   - Excel (for analysis)
   - JSON (for integration)

📱 Report generated:
   "✅ Traceability report generated
    - Total tests: 477
    - Total usage: 955ml
    - Abnormal results: 23
    - File: reagent_trace_LOT-D-20250101.pdf"
```

#### BƯỚC 17: Vendor supply report (SRS 3.3.2.1)

```
👤 Tôi cần báo cáo: "Tháng 1 đã nhận reagent gì từ vendor?"

1. Vào "Reports" → "Vendor Supply History"
2. Điền:

   ┌────────────────────────────────────────┐
   │ Vendor Supply Report                   │
   ├────────────────────────────────────────┤
   │ Vendor: [Sysmex Corporation____]      │
   │ Date Range: [01/01/25] to [31/01/25]  │
   │ Reagent Type: [All____________]        │
   │                                        │
   │ [Generate Report]                      │
   └────────────────────────────────────────┘

✅ Query:
   SELECT 
     vs.*,
     r.id as reagent_id,
     r.instrument_id,
     i.name as instrument_name,
     r.status as current_status,
     r.current_quantity
   FROM vendor_supplies vs
   LEFT JOIN reagents r ON vs.reagent_id = r.id
   LEFT JOIN instruments i ON r.instrument_id = i.id
   WHERE vs.vendor_name = 'Sysmex Corporation'
     AND vs.receipt_date BETWEEN '2025-01-01' AND '2025-01-31'
   ORDER BY vs.receipt_date

📊 Report output (Excel):

| PO Number    | Receipt Date | Reagent   | Lot Number    | Qty Received | Status      | Installed On        | Current Qty |
|--------------|--------------|-----------|---------------|--------------|-------------|---------------------|-------------|
| PO-2025-0001 | 30/12/2024   | DILUENT   | LOT-D-20250101| 1000ml       | NOT_IN_USE  | Sysmex XN-1000-A    | 45ml        |
| PO-2025-0002 | 05/01/2025   | DILUENT   | LOT-D-20250115| 2000ml       | IN_USE      | Sysmex XN-1000-A    | 1000ml      |
|              |              |           |               |              | INSTALLED   | Sysmex XN-1000-B    | 1000ml      |
| PO-2025-0003 | 10/01/2025   | LYSING    | LOT-L-20250110| 500ml        | IN_USE      | Sysmex XN-1000-A    | 400ml       |
| PO-2025-0004 | 15/01/2025   | CLEANER   | LOT-C-20250115| 1000ml       | INSTALLED   | (Not installed yet) | 1000ml      |

📈 Summary:
   Total received: 4 shipments, 4500ml
   Total value: $2,500
   Installed: 3 shipments
   Pending install: 1 shipment (1000ml Cleaner)
```
### 🔧 LUỒNG 7: CONFIGURATION MANAGEMENT
📍 Kịch bản: Sync cấu hình cho máy mới
#### BƯỚC 18: Sync configuration (SRS 3.6.3.1)

```
👤 Tôi (Service Engineer) cài đặt máy Sysmex XN-2000 mới:

1. Add instrument vào system (BƯỚC 1)
2. Vào "Instrument Settings" → "Sync Configuration"

   ┌────────────────────────────────────────┐
   │ Configuration Sync                     │
   ├────────────────────────────────────────┤
   │ Instrument: Sysmex XN-2000 - Lab B    │
   │ Model: XN-2000                         │
   │ Status: INACTIVE                       │
   │                                        │
   │ Available Configurations:              │
   │ ☑ General Lab Configurations          │
   │ ☑ XN-2000 Specific Settings           │
   │ ☐ Custom Flagging Rules               │
   │                                        │
   │ [Preview]  [Sync Now]                  │
   └────────────────────────────────────────┘

3. Nhấn "Preview" để xem config:

   General Configurations (scope=GENERAL):
   ────────────────────────────────────────
   - lockout_policy: 5 attempts
   - session_timeout: 15 minutes
   - password_policy: {min_length: 12, complexity: high}
   - ai_auto_review: off
   - expired_password: 90 days
   
   XN-2000 Specific (scope=SPECIFIC, model=XN-2000):
   ────────────────────────────────────────
   - sample_volume: 50μL
   - measurement_time: 60 seconds
   - qc_frequency: daily
   - calibration_interval: 30 days
   - flagging_thresholds: {
       WBC_high: 10000,
       WBC_low: 4000,
       ...
     }

4. Nhấn "Sync Now"

✅ Hệ thống thực hiện:

   Step 1: Fetch configurations
   -- General configs
   SELECT * FROM configurations
   WHERE scope = 'GENERAL'
     AND is_active = true

   -- Model-specific configs
   SELECT * FROM configurations
   WHERE scope = 'SPECIFIC'
     AND instrument_model = 'XN-2000'
     AND is_active = true

   Step 2: Validate instrument model
   IF instrument.model != config.instrument_model:
     Error: "Configuration mismatch. 
             Cannot apply XN-2000 configs to XN-1000"
     ABORT

   Step 3: Apply to instrument
   FOR EACH config:
     Send to instrument via TCP/IP or ASTM protocol
     Wait for ACK

   Step 4: Log sync event
   INSERT INTO instrument_events (
     event_type = 'CONFIG_SYNCED',
     payload = {
       configs_applied: [
         {key: 'lockout_policy', value: 5},
         {key: 'sample_volume', value: 50},
         ...
       ],
       sync_time: '2025-01-09T12:00:00Z'
     },
     actor = current_user
   )

   Step 5: Update instrument metadata
   UPDATE instruments
   SET metadata = jsonb_set(
         metadata,
         '{last_config_sync}',
         '"2025-01-09T12:00:00Z"'
       )
   WHERE id = 'instrument-xn2000'

📱 Notification:
   "✅ Configuration synced successfully
    - 5 general configs applied
    - 8 XN-2000 specific configs applied
    - Instrument ready for QC"

❌ Errors:
   → Instrument model không tìm thấy config:
      Error: "No specific configurations found for model XN-2000.
              Please create configurations first"
   
   → Instrument không online:
      Error: "Cannot sync. Instrument is offline.
              Please check network connection"
   
   → Config version conflict:
      Warning: "Configuration version mismatch.
               Local: v2.0, Server: v2.1
               Update may cause inconsistency"
```

### 🚨 LUỒNG 8: ERROR HANDLING & ALERTS
📍 Kịch bản: Máy gặp lỗi giữa chừng test
#### BƯỚC 19: Xử lý lỗi test run
```
Tình huống: Đang chạy RUN-20250109-002 (5 samples)
- Sample 1 & 2: ✅ Hoàn thành
- Sample 3: ❌ Máy báo lỗi "Clot detected"

🤖 Hệ thống tự động:

1. Instrument publish error event:
   → Message: {
       event: 'test_error',
       run_id: 'RUN-20250109-002',
       barcode: 'BC-2025-006',
       error_code: 'E_CLOT_001',
       error_message: 'Blood clot detected in sample',
       timestamp: '2025-01-09T14:25:00Z'
     }

2. Update test run status:
   → UPDATE test_runs
     SET status = 'FAILED'
     WHERE run_id = 'RUN-20250109-002'

3. Update instrument status:
   → UPDATE instruments
     SET status = 'MAINTENANCE'
     WHERE id = 'machine-1'

4. Log error:
   → INSERT INTO instrument_events (
       event_type = 'TEST_ERROR',
       payload = {
         run_id: 'RUN-20250109-002',
         failed_at_sample: 'BC-2025-006',
         error_code: 'E_CLOT_001',
         completed_samples: 2,
         pending_samples: 3
       },
       actor = {system: true}
     )

5. Insert partial results:
   → BC-2025-004: ✅ Inserted to raw_results
   → BC-2025-005: ✅ Inserted to raw_results
   → BC-2025-006: ❌ NULL (error state)
   → BC-2025-007: ⏸️  PENDING (not tested yet)
   → BC-2025-008: ⏸️  PENDING (not tested yet)

📱 Real-time alert:

   ┌────────────────────────────────────────┐
   │ 🚨 INSTRUMENT ERROR                    │
   ├────────────────────────────────────────┤
   │ Instrument: Sysmex XN-1000 - Lab A    │
   │ Run ID: RUN-20250109-002              │
   │                                        │
   │ Error: Blood clot detected            │
   │ Sample: BC-2025-006 (Pham Van D)      │
   │                                        │
   │ Status:                                │
   │ ✅ Completed: 2 samples                │
   │ ❌ Failed: 1 sample                    │
   │ ⏸️  Pending: 2 samples                 │
   │                                        │
   │ Actions required:                      │
   │ 1. Remove clotted sample               │
   │ 2. Request new sample from patient     │
   │ 3. Clean instrument                    │
   │ 4. Resume run for pending samples      │
   │                                        │
   │ [View Details]  [Clear Error]          │
   └────────────────────────────────────────┘

👤 Tôi (Lab Technician) xử lý:

1. Lấy ống BC-2025-006 ra khỏi máy
2. Gọi phòng khám xin lấy mẫu máu mới
3. Chạy chương trình clean của máy
4. Trong hệ thống, nhấn "Clear Error"
5. Chọn action:

   ┌────────────────────────────────────────┐
   │ Resume Test Run                        │
   ├────────────────────────────────────────┤
   │ Pending samples:                       │
   │ ☑ BC-2025-007 (Le Thi E)              │
   │ ☑ BC-2025-008 (Nguyen Van F)          │
   │                                        │
   │ Failed sample:                         │
   │ ☐ BC-2025-006 (Pham Van D)            │
   │   Status: Awaiting new sample          │
   │                                        │
   │ [Cancel]  [Resume Run]                 │
   └────────────────────────────────────────┘

6. Nhấn "Resume Run"

✅ Hệ thống:
   → Create new run_id: RUN-20250109-002-RESUMED
   → Link to original run
   → Continue với 2 samples còn lại
   → Status: MAINTENANCE → PROCESSING → READY

📝 Final result:
   Original Run: RUN-20250109-002 (FAILED - 2/5 completed)
   Resumed Run: RUN-20250109-002-RESUMED (COMPLETED - 2/2)
   Failed Sample: BC-2025-006 (Awaiting retest)
```