-- ============================================
-- 应急物资管理系统 - 最终修复初始化脚本 (V4)
-- 特点：使用固定 ID 插入，确保外键关联 100% 正确
-- 定位：郑州轻工业大学科学校区
-- =========================

USE emergency_supply;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE evaluation_item;
TRUNCATE TABLE evaluation_run;
TRUNCATE TABLE courier_location;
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

-- 1) 角色 (固定 ID)
INSERT INTO sys_role(id, code, name) VALUES
(1, 'ADMIN', '系统管理员'),
(2, 'AUDITOR', '审批人'),
(3, 'WAREHOUSE', '仓库管理员'),
(4, 'COURIER', '配送员'),
(5, 'REQUESTER', '申领人');

-- 2) 用户 (固定 ID)
INSERT INTO sys_user(id, username, password_hash, real_name, phone, status) VALUES
(1, 'admin', '$2a$10$PvfBTB57uXWvKHXu/xFepeWCz1mbqBPq1IqT0eF/LAx.tz70I2Ram', '超级管理员', '18800000001', 1),
(2, 'auditor01', '$2a$10$PvfBTB57uXWvKHXu/xFepeWCz1mbqBPq1IqT0eF/LAx.tz70I2Ram', '审批老师-王', '18800000002', 1),
(3, 'wh01', '$2a$10$PvfBTB57uXWvKHXu/xFepeWCz1mbqBPq1IqT0eF/LAx.tz70I2Ram', '仓库经理-赵', '18800000004', 1),
(4, 'courier01', '$2a$10$PvfBTB57uXWvKHXu/xFepeWCz1mbqBPq1IqT0eF/LAx.tz70I2Ram', '配送员-小张', '18800000006', 1),
(5, 'requester01', '$2a$10$PvfBTB57uXWvKHXu/xFepeWCz1mbqBPq1IqT0eF/LAx.tz70I2Ram', '学生-张三', '18800000009', 1);

-- 3) 用户角色
INSERT INTO sys_user_role(user_id, role_id) VALUES
(1, 1), (2, 2), (3, 3), (4, 4), (5, 5);

-- 4) 地点 (固定 ID)
INSERT INTO location(id, name, type, address, latitude, longitude) VALUES
(1, '科学校区中心仓库', 'BUILDING', '科学大道136号后勤综合楼', 34.818500, 113.524700),
(2, '第一教学楼', 'BUILDING', '核心教学区', 34.816500, 113.522500),
(3, '宿舍1号楼', 'DORM', '学生生活区东侧', 34.821500, 113.523500);

-- 5) 仓库 (固定 ID)
INSERT INTO warehouse(id, name, location_id, contact_name, contact_phone, status) VALUES
(1, '中心应急仓库', 1, '赵经理', '18800000004', 1);

-- 6) 物资分类 (固定 ID)
INSERT INTO item_category(id, name, parent_id, sort_order) VALUES
(1, '防护用品', NULL, 1);

-- 7) 物资 (固定 ID)
INSERT INTO item(id, category_id, name, unit, spec, safety_stock) VALUES
(1, 1, '一次性医用口罩', '盒', '50只/盒', 100);

-- 8) 物资批次 (固定 ID)
INSERT INTO item_batch(id, item_id, batch_no, production_date, expire_date, supplier, unit_cost) VALUES
(1, 1, 'BATCH-202601', '2026-01-01', '2028-01-01', '振德医疗', 15.00);

-- 9) 库存
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved) VALUES
(1, 1, 5000, 0);

-- 10) 需求单
INSERT INTO request(id, requester_id, requester_location_id, priority, status, note, submitted_at) VALUES
(1, 5, 3, 1, 'APPROVED', '宿舍急需口罩', '2026-01-25 10:00:00');

-- 11) 需求单明细
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered) VALUES
(1, 1, 10, 10, 10, 0);

-- 12) 配送任务 (重要：带 warehouse_id)
INSERT INTO delivery_task(id, request_id, warehouse_id, courier_id, status, planned_distance_km, planned_eta_min) VALUES
(1, 1, 1, 4, 'ASSIGNED', 0.5, 10);

SELECT '精简版修复数据执行完成' AS message;
