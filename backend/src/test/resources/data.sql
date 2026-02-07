INSERT INTO sys_user (username, password_hash, real_name, phone, status) VALUES
('requester', 'test', 'Requester', '10000000000', 1),
('auditor', 'test', 'Auditor', '10000000001', 1),
('wh', 'test', 'Warehouse', '10000000002', 1),
('courier', 'test', 'Courier', '10000000003', 1);

INSERT INTO location (name, type, address, latitude, longitude) VALUES
('Test Location', 'OTHER', 'Test Address', 0.0, 0.0);

INSERT INTO warehouse (name, location_id, contact_name, contact_phone, status) VALUES
('Test Warehouse', 1, 'Tester', '10086', 1);

INSERT INTO item_category (name, sort_order) VALUES
('Default Category', 0);

INSERT INTO item (category_id, name, unit, spec, safety_stock, remark, status) VALUES
(1, 'Test Item', 'box', 'spec', 0, 'test', 1);

INSERT INTO item_batch (item_id, batch_no, production_date, expire_date, supplier, unit_cost) VALUES
(1, 'BATCH-1', DATE '2025-01-01', DATE '2026-12-31', 'TestSupplier', 1.00);

INSERT INTO stock (warehouse_id, item_batch_id, qty_available, qty_reserved) VALUES
(1, 1, 100, 0);
