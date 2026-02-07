-- ============================================
-- 应急物资管理系统 - 完整测试数据脚本
-- 为所有表插入示例数据
-- ============================================

USE emergency_supply;

-- =========================
-- 0) 清理现有数据（按外键依赖顺序删除）
-- =========================
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE warning;
TRUNCATE TABLE delivery_trace;
TRUNCATE TABLE delivery_task;
TRUNCATE TABLE allocation_item;
TRUNCATE TABLE allocation;
TRUNCATE TABLE request_audit;
TRUNCATE TABLE request_item;
TRUNCATE TABLE request;
TRUNCATE TABLE stock_txn;
TRUNCATE TABLE stock;
TRUNCATE TABLE item_batch;
TRUNCATE TABLE item;
TRUNCATE TABLE item_category;
TRUNCATE TABLE warehouse;
TRUNCATE TABLE location;
TRUNCATE TABLE sys_user_role;
TRUNCATE TABLE sys_user;
TRUNCATE TABLE sys_role;
SET FOREIGN_KEY_CHECKS = 1;

-- =========================
-- 1) 角色 sys_role
-- =========================
INSERT INTO sys_role(code, name) VALUES
('ADMIN', '系统管理员'),
('AUDITOR', '审批人'),
('WAREHOUSE', '仓库管理员'),
('COURIER', '配送员'),
('REQUESTER', '申领人');

-- =========================
-- 2) 用户 sys_user（密码: 123456 的 BCrypt hash）
-- =========================
-- 标准 BCrypt hash for "123456": $2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG
INSERT INTO sys_user(username, password_hash, real_name, phone, status) VALUES
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '管理员', '18800000001', 1),
('auditor', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '审批老师', '18800000002', 1),
('wh', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '仓库管理员', '18800000003', 1),
('courier', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '配送员小王', '18800000004', 1),
('requester', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '申领人张三', '18800000005', 1);

-- =========================
-- 3) 用户角色绑定 sys_user_role
-- =========================
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='admin' AND r.code='ADMIN';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='auditor' AND r.code='AUDITOR';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='wh' AND r.code='WAREHOUSE';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='courier' AND r.code='COURIER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='requester' AND r.code='REQUESTER';

-- 4) 地点 location
-- =========================
INSERT INTO location(name, type, address, latitude, longitude) VALUES
('学校总仓库点', 'BUILDING', '科学校区后勤楼', 34.827500, 113.524700),
('1号宿舍楼', 'DORM', '科学校区1号宿舍', 34.828500, 113.523500),
('2号宿舍楼', 'DORM', '科学校区2号宿舍', 34.826500, 113.525500),
('3号宿舍楼', 'DORM', '科学校区3号宿舍', 34.829500, 113.526500),
('教学楼A', 'BUILDING', '科学校区教学楼A', 34.825500, 113.522500),
('社区服务中心', 'COMMUNITY', '高新区社区服务中心', 34.820000, 113.515000);

-- =========================
-- 5) 仓库 warehouse
-- =========================
INSERT INTO warehouse(name, location_id, contact_name, contact_phone, status)
SELECT '科学校区应急仓库', id, '仓库管理员', '18800000003', 1
FROM location WHERE name='学校总仓库点';

-- =========================
-- 6) 物资分类 item_category
-- =========================
INSERT INTO item_category(name, parent_id, sort_order) VALUES
('饮用水与食品', NULL, 1),
('医疗与防护', NULL, 2),
('生活保障', NULL, 3),
('消毒清洁', NULL, 4);

-- =========================
-- 7) 物资 item
-- =========================
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '矿泉水', '瓶', '550ml', 200, '常备饮用水', 1 FROM item_category WHERE name='饮用水与食品';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '方便面', '桶', '红烧牛肉味', 100, '应急食品', 1 FROM item_category WHERE name='饮用水与食品';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '压缩饼干', '包', '500g', 50, '应急食品', 1 FROM item_category WHERE name='饮用水与食品';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '一次性医用口罩', '只', '独立包装', 500, '防护用品', 1 FROM item_category WHERE name='医疗与防护';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, 'N95口罩', '只', '独立包装', 200, '高级防护', 1 FROM item_category WHERE name='医疗与防护';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '体温计', '支', '电子体温计', 30, '测温设备', 1 FROM item_category WHERE name='医疗与防护';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '医用酒精', '瓶', '500ml', 100, '消毒用品', 1 FROM item_category WHERE name='医疗与防护';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '消毒湿巾', '包', '80片/包', 80, '消毒用品', 1 FROM item_category WHERE name='消毒清洁';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '84消毒液', '瓶', '1L', 50, '环境消毒', 1 FROM item_category WHERE name='消毒清洁';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '应急手电筒', '个', '充电式', 20, '照明设备', 1 FROM item_category WHERE name='生活保障';
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark, status)
SELECT id, '应急毛毯', '条', '便携式', 30, '保暖用品', 1 FROM item_category WHERE name='生活保障';

-- =========================
-- 8) 批次 item_batch
-- =========================
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT id, 'WATER-2026A', '2026-01-01', '2027-01-01', '农夫山泉', 1.20 FROM item WHERE name='矿泉水';
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT id, 'WATER-2026B', '2026-01-10', '2026-07-10', '怡宝', 1.10 FROM item WHERE name='矿泉水';
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT id, 'NOODLE-2026A', '2026-01-05', '2026-07-05', '康师傅', 4.50 FROM item WHERE name='方便面';
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT id, 'MASK-2026A', '2026-01-05', '2028-01-05', '振德医疗', 0.35 FROM item WHERE name='一次性医用口罩';
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT id, 'N95-2026A', '2026-01-08', '2028-01-08', '3M', 3.50 FROM item WHERE name='N95口罩';
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT id, 'WIPE-2026A', '2026-01-10', '2027-01-10', '心相印', 8.00 FROM item WHERE name='消毒湿巾';
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT id, 'ALCOHOL-2026A', '2026-01-12', '2028-01-12', '利尔康', 12.00 FROM item WHERE name='医用酒精';

-- =========================
-- 9) 库存 stock
-- =========================
SET @wh_id = (SELECT id FROM warehouse WHERE name='A校区应急仓库' LIMIT 1);

INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT @wh_id, b.id, 300, 0 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='矿泉水' AND b.batch_no='WATER-2026A';
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT @wh_id, b.id, 120, 0 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='矿泉水' AND b.batch_no='WATER-2026B';
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT @wh_id, b.id, 150, 0 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='方便面' AND b.batch_no='NOODLE-2026A';
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT @wh_id, b.id, 800, 0 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='一次性医用口罩' AND b.batch_no='MASK-2026A';
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT @wh_id, b.id, 200, 0 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='N95口罩' AND b.batch_no='N95-2026A';
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT @wh_id, b.id, 100, 0 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='消毒湿巾' AND b.batch_no='WIPE-2026A';
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT @wh_id, b.id, 80, 0 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='医用酒精' AND b.batch_no='ALCOHOL-2026A';

-- =========================
-- 10) 库存流水 stock_txn
-- =========================
INSERT INTO stock_txn(warehouse_id, item_batch_id, txn_type, qty, ref_type, ref_id, operator_id, remark)
SELECT @wh_id, b.id, 'IN', 300, 'INBOUND', NULL, 3, '初始入库'
FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='矿泉水' AND b.batch_no='WATER-2026A';
INSERT INTO stock_txn(warehouse_id, item_batch_id, txn_type, qty, ref_type, ref_id, operator_id, remark)
SELECT @wh_id, b.id, 'IN', 120, 'INBOUND', NULL, 3, '初始入库'
FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='矿泉水' AND b.batch_no='WATER-2026B';
INSERT INTO stock_txn(warehouse_id, item_batch_id, txn_type, qty, ref_type, ref_id, operator_id, remark)
SELECT @wh_id, b.id, 'IN', 800, 'INBOUND', NULL, 3, '初始入库'
FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='一次性医用口罩' AND b.batch_no='MASK-2026A';

-- =========================
-- 11) 需求单 request
-- =========================
SET @requester_id = (SELECT id FROM sys_user WHERE username='requester' LIMIT 1);
SET @location_id = (SELECT id FROM location WHERE name='1号宿舍楼' LIMIT 1);

-- 需求单1: 已完成
INSERT INTO request(requester_id, requester_location_id, priority, status, note, submitted_at, approved_at, allocated_at, closed_at)
VALUES (@requester_id, @location_id, 1, 'CLOSED', '紧急需要防疫物资', '2026-01-20 09:00:00', '2026-01-20 10:00:00', '2026-01-20 11:00:00', '2026-01-20 16:00:00');

-- 需求单2: 配送中
SET @location_id2 = (SELECT id FROM location WHERE name='2号宿舍楼' LIMIT 1);
INSERT INTO request(requester_id, requester_location_id, priority, status, note, submitted_at, approved_at, allocated_at)
VALUES (@requester_id, @location_id2, 2, 'DELIVERING', '日常补充物资', '2026-01-21 09:00:00', '2026-01-21 10:00:00', '2026-01-21 11:00:00');

-- 需求单3: 待审批
SET @location_id3 = (SELECT id FROM location WHERE name='3号宿舍楼' LIMIT 1);
INSERT INTO request(requester_id, requester_location_id, priority, status, note, submitted_at)
VALUES (@requester_id, @location_id3, 2, 'SUBMITTED', '申请口罩和消毒用品', '2026-01-22 08:00:00');

-- 需求单4: 草稿
INSERT INTO request(requester_id, requester_location_id, priority, status, note)
VALUES (@requester_id, @location_id, 3, 'DRAFT', '待提交需求');

-- =========================
-- 12) 需求单明细 request_item
-- =========================
-- 需求单1的明细
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 1, id, 50, 50, 50, 50 FROM item WHERE name='矿泉水';
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 1, id, 100, 100, 100, 100 FROM item WHERE name='一次性医用口罩';

-- 需求单2的明细
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 2, id, 30, 30, 30, 0 FROM item WHERE name='矿泉水';
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 2, id, 50, 50, 50, 0 FROM item WHERE name='一次性医用口罩';
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 2, id, 20, 20, 20, 0 FROM item WHERE name='消毒湿巾';

-- 需求单3的明细
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 3, id, 200, 0, 0, 0 FROM item WHERE name='一次性医用口罩';
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 3, id, 50, 0, 0, 0 FROM item WHERE name='N95口罩';

-- 需求单4的明细（草稿）
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered)
SELECT 4, id, 10, 0, 0, 0 FROM item WHERE name='矿泉水';

-- =========================
-- 13) 审批记录 request_audit
-- =========================
SET @auditor_id = (SELECT id FROM sys_user WHERE username='auditor' LIMIT 1);

INSERT INTO request_audit(request_id, auditor_id, action, comment)
VALUES (1, @auditor_id, 'APPROVE', '同意发放');
INSERT INTO request_audit(request_id, auditor_id, action, comment)
VALUES (2, @auditor_id, 'APPROVE', '同意发放');

-- =========================
-- 14) 分配结果 allocation
-- =========================
-- 需求单1的分配
INSERT INTO allocation(request_id, status, total_distance_km, confirmed_at)
VALUES (1, 'CONFIRMED', 0.35, '2026-01-20 11:30:00');

-- 需求单2的分配
INSERT INTO allocation(request_id, status, total_distance_km, confirmed_at)
VALUES (2, 'CONFIRMED', 0.42, '2026-01-21 11:30:00');

-- =========================
-- 15) 分配明细 allocation_item
-- =========================
-- 需求单1的分配明细
INSERT INTO allocation_item(allocation_id, request_item_id, warehouse_id, item_batch_id, qty_allocated)
SELECT 1, 1, @wh_id, b.id, 50 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='矿泉水' AND b.batch_no='WATER-2026B';
INSERT INTO allocation_item(allocation_id, request_item_id, warehouse_id, item_batch_id, qty_allocated)
SELECT 1, 2, @wh_id, b.id, 100 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='一次性医用口罩' AND b.batch_no='MASK-2026A';

-- 需求单2的分配明细
INSERT INTO allocation_item(allocation_id, request_item_id, warehouse_id, item_batch_id, qty_allocated)
SELECT 2, 3, @wh_id, b.id, 30 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='矿泉水' AND b.batch_no='WATER-2026B';
INSERT INTO allocation_item(allocation_id, request_item_id, warehouse_id, item_batch_id, qty_allocated)
SELECT 2, 4, @wh_id, b.id, 50 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='一次性医用口罩' AND b.batch_no='MASK-2026A';
INSERT INTO allocation_item(allocation_id, request_item_id, warehouse_id, item_batch_id, qty_allocated)
SELECT 2, 5, @wh_id, b.id, 20 FROM item_batch b JOIN item i ON i.id=b.item_id WHERE i.name='消毒湿巾' AND b.batch_no='WIPE-2026A';

-- =========================
-- 16) 配送任务 delivery_task
-- =========================
SET @courier_id = (SELECT id FROM sys_user WHERE username='courier' LIMIT 1);

-- 需求单1的配送任务（已完成）
INSERT INTO delivery_task(request_id, courier_id, status, planned_distance_km, planned_eta_min, started_at, finished_at, signed_at, sign_remark)
VALUES (1, @courier_id, 'SIGNED', 0.35, 15, '2026-01-20 12:00:00', '2026-01-20 12:20:00', '2026-01-20 12:25:00', '物资已签收，感谢配送');

-- 需求单2的配送任务（配送中）
INSERT INTO delivery_task(request_id, courier_id, status, planned_distance_km, planned_eta_min, started_at)
VALUES (2, @courier_id, 'STARTED', 0.42, 18, '2026-01-22 14:00:00');

-- =========================
-- 17) 配送轨迹 delivery_trace
-- =========================
-- 需求单1的配送轨迹
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (1, 'CREATED', 3, '配送任务创建', '2026-01-20 11:30:00');
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (1, 'ASSIGNED', 3, '分配配送员', '2026-01-20 11:35:00');
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (1, 'STARTED', @courier_id, '开始配送', '2026-01-20 12:00:00');
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (1, 'DELIVERED', @courier_id, '送达', '2026-01-20 12:20:00');
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (1, 'SIGNED', @requester_id, '物资已签收', '2026-01-20 12:25:00');

-- 需求单2的配送轨迹
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (2, 'CREATED', 3, '配送任务创建', '2026-01-21 11:30:00');
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (2, 'ASSIGNED', 3, '分配配送员', '2026-01-21 11:35:00');
INSERT INTO delivery_trace(task_id, status, operator_id, remark, created_at)
VALUES (2, 'STARTED', @courier_id, '开始配送', '2026-01-22 14:00:00');

-- =========================
-- 18) 预警 warning
-- =========================
-- 低库存预警
INSERT INTO warning(type, level, warehouse_id, item_id, item_batch_id, message, status, uniq_key)
SELECT 'LOW_STOCK', 2, @wh_id, i.id, NULL, CONCAT(i.name, ' 库存低于安全库存'), 'OPEN', MD5(CONCAT('LOW_STOCK', @wh_id, i.id))
FROM item i WHERE i.name='方便面';

-- 临期预警
INSERT INTO warning(type, level, warehouse_id, item_id, item_batch_id, message, status, uniq_key)
SELECT 'EXPIRE_SOON', 1, @wh_id, i.id, b.id, CONCAT(i.name, ' 批次 ', b.batch_no, ' 将于30天内到期'), 'OPEN', MD5(CONCAT('EXPIRE_SOON', @wh_id, i.id, b.id))
FROM item_batch b JOIN item i ON i.id = b.item_id
WHERE i.name='矿泉水' AND b.batch_no='WATER-2026B';

-- 已处理的预警
INSERT INTO warning(type, level, warehouse_id, item_id, item_batch_id, message, status, uniq_key, resolved_at, resolved_by)
SELECT 'LOW_STOCK', 2, @wh_id, i.id, NULL, CONCAT(i.name, ' 库存已补充'), 'RESOLVED', MD5(CONCAT('LOW_STOCK_OLD', @wh_id, i.id)), '2026-01-21 10:00:00', 3
FROM item i WHERE i.name='矿泉水';

-- =========================
-- 完成
-- =========================
SELECT '所有表数据插入完成!' AS message;
SELECT 'sys_role' AS table_name, COUNT(*) AS count FROM sys_role
UNION SELECT 'sys_user', COUNT(*) FROM sys_user
UNION SELECT 'sys_user_role', COUNT(*) FROM sys_user_role
UNION SELECT 'location', COUNT(*) FROM location
UNION SELECT 'warehouse', COUNT(*) FROM warehouse
UNION SELECT 'item_category', COUNT(*) FROM item_category
UNION SELECT 'item', COUNT(*) FROM item
UNION SELECT 'item_batch', COUNT(*) FROM item_batch
UNION SELECT 'stock', COUNT(*) FROM stock
UNION SELECT 'stock_txn', COUNT(*) FROM stock_txn
UNION SELECT 'request', COUNT(*) FROM request
UNION SELECT 'request_item', COUNT(*) FROM request_item
UNION SELECT 'request_audit', COUNT(*) FROM request_audit
UNION SELECT 'allocation', COUNT(*) FROM allocation
UNION SELECT 'allocation_item', COUNT(*) FROM allocation_item
UNION SELECT 'delivery_task', COUNT(*) FROM delivery_task
UNION SELECT 'delivery_trace', COUNT(*) FROM delivery_trace
UNION SELECT 'warning', COUNT(*) FROM warning;
