-- ============================================
-- 应急物资管理系统 - 全模块完整初始化脚本 (V3)
-- 包含核心表、评估表及所有增量表
-- 每表确保 10+ 条数据，坐标定位：郑州轻工业大学科学校区
-- =========================

USE emergency_supply;

-- =========================
-- 0) 清理现有数据
-- =========================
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

-- =========================
-- 1) 角色 sys_role (10条)
-- =========================
INSERT INTO sys_role(code, name) VALUES
('ADMIN', '系统管理员'),
('AUDITOR', '审批人'),
('WAREHOUSE', '仓库管理员'),
('COURIER', '配送员'),
('REQUESTER', '申领人'),
('SUPERVISOR', '监管员'),
('LOGISTICS', '物流专员'),
('FINANCE', '财务统计'),
('HR', '人事管理'),
('SECURITY', '安全保卫');

-- =========================
-- 2) 用户 sys_user (15条)
-- 密码均为: 123456
-- =========================
INSERT INTO sys_user(username, password_hash, real_name, phone, status) VALUES
('admin', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '超级管理员', '18800000001', 1),
('auditor01', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '审批老师-王', '18800000002', 1),
('auditor02', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '审批老师-李', '18800000003', 1),
('wh01', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '仓库经理-赵', '18800000004', 1),
('wh02', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '仓库调度-孙', '18800000005', 1),
('courier01', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '配送员-小张', '18800000006', 1),
('courier02', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '配送员-小周', '18800000007', 1),
('courier03', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '配送员-小郑', '18800000008', 1),
('requester01', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '学生-张三', '18800000009', 1),
('requester02', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '学生-李四', '18800000010', 1),
('requester03', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '申领员-王五', '18800000011', 1),
('requester04', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '申领员-赵六', '18800000012', 1),
('supervisor', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '监管员-老吴', '18800000013', 1),
('finance', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '财务-钱老师', '18800000014', 1),
('security', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '安保-陈队长', '18800000015', 1);

-- =========================
-- 3) 用户角色关联 sys_user_role (15条)
-- =========================
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='admin' AND r.code='ADMIN';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='auditor01' AND r.code='AUDITOR';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='auditor02' AND r.code='AUDITOR';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='wh01' AND r.code='WAREHOUSE';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='wh02' AND r.code='WAREHOUSE';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='courier01' AND r.code='COURIER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='courier02' AND r.code='COURIER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='courier03' AND r.code='COURIER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='requester01' AND r.code='REQUESTER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='requester02' AND r.code='REQUESTER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='requester03' AND r.code='REQUESTER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='requester04' AND r.code='REQUESTER';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='supervisor' AND r.code='SUPERVISOR';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='finance' AND r.code='FINANCE';
INSERT INTO sys_user_role(user_id, role_id)
SELECT u.id, r.id FROM sys_user u, sys_role r WHERE u.username='security' AND r.code='SECURITY';

-- =========================
-- 4) 地点 location (15条)
-- =========================
INSERT INTO location(name, type, address, latitude, longitude) VALUES
('科学校区总仓库', 'BUILDING', '科学大道136号后勤综合楼', 34.827500, 113.524700),
('科学校区东大门', 'BUILDING', '科学大道136号', 34.827000, 113.528000),
('宿舍1号楼', 'DORM', '学生生活区东侧', 34.828500, 113.523500),
('宿舍2号楼', 'DORM', '学生生活区东侧', 34.828000, 113.524000),
('宿舍3号楼', 'DORM', '学生生活区西侧', 34.829000, 113.522000),
('宿舍4号楼', 'DORM', '学生生活区西侧', 34.829500, 113.521500),
('宿舍5号楼', 'DORM', '学生生活区南侧', 34.826500, 113.525500),
('第一教学楼', 'BUILDING', '科研区', 34.825500, 113.522500),
('第二教学楼', 'BUILDING', '科研区', 34.825000, 113.523000),
('第三教学楼', 'BUILDING', '中心校区', 34.824500, 113.524000),
('体育馆', 'BUILDING', '运动区', 34.826000, 113.526000),
('校医院', 'BUILDING', '生活区中心', 34.828200, 113.524500),
('图书馆', 'BUILDING', '教学中心', 34.824000, 113.525000),
('中原路临时转运站', 'COMMUNITY', '校外中原路', 34.820000, 113.515000),
('后勤配送点B', 'BUILDING', '北区配送中心', 34.830000, 113.520000);

-- =========================
-- 5) 仓库 warehouse (10条)
-- =========================
INSERT INTO warehouse(name, location_id, contact_name, contact_phone, status) VALUES
('中心应急仓库', 1, '赵经理', '18800000004', 1),
('宿舍区周转站A', 3, '王宿管', '18811110001', 1),
('宿舍区周转站B', 6, '张宿管', '18811110002', 1),
('教学楼物资中心', 8, '李主任', '18811110003', 1),
('医疗防疫特库', 12, '孙医生', '18811110004', 1),
('西区储备库', 5, '陈老师', '18811110005', 1),
('北区配送站', 15, '钱馆', '18811110006', 1),
('体育器材应急点', 11, '杜教练', '18811110007', 1),
('校外缓冲区', 14, '协调员A', '18811110008', 1),
('东门接收站', 2, '保安处', '18822220001', 1);

-- =========================
-- 6) 物资分类 item_category (10条)
-- =========================
INSERT INTO item_category(id, name, parent_id, sort_order) VALUES
(1, '个人防护', NULL, 1),
(2, '消毒清洁', NULL, 2),
(3, '医疗器械', NULL, 3),
(4, '生活保障', NULL, 4),
(5, '预包装食品', 4, 1),
(6, '生活日用品', 4, 2),
(7, '饮用水', 4, 3),
(8, '手部消毒', 2, 1),
(9, '环境消杀', 2, 2),
(10, '口罩类', 1, 1);

-- =========================
-- 7) 物资 item (15条)
-- =========================
INSERT INTO item(category_id, name, unit, spec, safety_stock, remark) VALUES
(10, '一次性医用口罩', '盒', '50只/盒', 200, '基础防护'),
(10, 'N95防护口罩', '只', '独立包装', 100, '高级防护'),
(8, '免洗手消毒凝胶', '瓶', '500ml', 50, '手部卫生'),
(9, '75%医用酒精', '瓶', '500ml', 80, '表面消毒'),
(9, '84消毒液', '瓶', '1L', 30, '环境喷洒'),
(7, '纯净水', '箱', '24瓶/箱', 50, '保障物资'),
(5, '红烧牛肉方便面', '箱', '12桶/箱', 30, '应急食品'),
(3, '红外体温计', '台', '手持式', 10, '测温工具'),
(6, '维达纸巾', '卷', '10卷/提', 50, '生活用品'),
(10, '医用防护服', '套', 'L码', 20, '专业防护'),
(6, '一次性床单', '包', '10条/包', 15, '隔离点用'),
(5, '应急压缩饼干', '盒', '400g', 40, '战略储备'),
(3, '水银体温计', '支', '通用', 100, '基础量具'),
(7, '大容量桶装水', '桶', '18.9L', 20, '直饮用水'),
(2, '次氯酸发生器', '台', '家用型', 5, '高端消杀');

-- =========================
-- 8) 物资批次 item_batch (20条)
-- =========================
INSERT INTO item_batch(item_id, batch_no, production_date, expire_date, supplier, unit_cost) VALUES
(1, 'MSK2026-001', '2026-01-01', '2028-01-01', '振德医疗', 15.00),
(1, 'MSK2026-002', '2026-01-15', '2028-01-15', '奥美医疗', 14.50),
(2, 'N952026-001', '2026-01-01', '2027-01-01', '3M', 3.50),
(2, 'N952026-002', '2025-12-20', '2026-06-20', '稳健医疗', 3.20),
(3, 'GEL2026-A', '2026-01-05', '2027-01-05', '威露士', 12.00),
(4, 'ALC2026-01', '2026-01-10', '2028-01-10', '利尔康', 8.00),
(5, '84-2026-X', '2026-01-01', '2027-01-01', '蓝月亮', 5.50),
(6, 'WAT2026-01', '2026-01-12', '2027-01-12', '农夫山泉', 35.00),
(7, 'NDL2026-01', '2026-01-05', '2026-07-05', '康师傅', 45.00),
(8, 'THM-2026-01', '2025-11-20', '2030-11-20', '欧姆龙', 120.00),
(9, 'PPR-2026-01', '2026-01-01', '2029-01-01', '维达', 18.00),
(10, 'SUIT-2026-01', '2026-01-10', '2029-01-10', '杜邦', 85.00),
(11, 'SHT-2026-01', '2026-01-01', '2031-01-01', '罗莱', 25.00),
(12, 'CRK-2026-01', '2026-01-15', '2026-10-15', '冠生园', 10.00),
(13, 'HG-2026-01', '2026-01-01', '2036-01-01', '鱼跃', 1.50),
(14, 'BWAT-2026-01', '2026-01-20', '2026-04-20', '怡宝', 15.00),
(15, 'GEN-2026-01', '2025-12-01', '2035-12-01', '小米', 299.00),
(1, 'MSK23-TEST', '2023-01-01', '2026-01-11', '老旧厂', 5.00), -- 临期/过期样例
(2, 'N9524-TEST', '2024-05-01', '2026-02-15', '稳健', 2.00), -- 临期样例
(4, 'ALC24-TEST', '2024-06-01', '2026-02-10', '隆力奇', 3.00); -- 临期样例

-- =========================
-- 9) 库存 stock (20条)
-- =========================
INSERT INTO stock(warehouse_id, item_batch_id, qty_available, qty_reserved) VALUES
(1, 1, 500, 0), (1, 3, 200, 0), (1, 6, 150, 0), (1, 8, 100, 0),
(2, 2, 300, 50), (2, 4, 150, 0), (2, 7, 80, 0),
(3, 1, 100, 0), (3, 9, 20, 0), (3, 10, 10, 0),
(4, 11, 200, 0), (4, 12, 50, 0), (4, 13, 30, 0),
(5, 14, 20, 0), (5, 15, 5, 0), (5, 16, 50, 0),
(1, 18, 50, 0), (1, 19, 30, 0), (1, 20, 40, 0),
(10, 1, 100, 0);

-- =========================
-- 10) 库存流水 stock_txn (25条)
-- =========================
INSERT INTO stock_txn(warehouse_id, item_batch_id, txn_type, qty, remark) VALUES
(1, 1, 'IN', 500, '初始进货'), (1, 3, 'IN', 200, '初始进货'),
(2, 2, 'IN', 350, '批量调拨'), (2, 2, 'RESERVE', 50, '锁定库存供测试'),
(3, 1, 'IN', 100, '分站备货'), (4, 11, 'IN', 200, '生活用品入库'),
(1, 1, 'OUT', 50, '手动领用'), (1, 1, 'IN', 50, '纠错补录'),
(1, 18, 'IN', 50, '历史库存导入'), (1, 19, 'IN', 30, '历史库存导入'),
(1, 20, 'IN', 40, '历史库存导入'), (5, 14, 'IN', 20, '紧急入库'),
(2, 4, 'IN', 150, 'N95到货'), (2, 7, 'IN', 80, '消毒液到货'),
(3, 9, 'IN', 20, '方便面到货'), (3, 10, 'IN', 10, '矿泉水到货'),
(4, 12, 'IN', 50, '纸巾到货'), (4, 13, 'IN', 30, '防护服到货'),
(5, 15, 'IN', 5, '设备到货'), (10, 1, 'IN', 100, '东门站备货'),
(1, 6, 'IN', 150, '凝胶到站'), (1, 8, 'IN', 100, '酒精到站'),
(2, 4, 'OUT', 10, '破损核销'), (1, 1, 'ADJUST', -5, '盘亏调整'),
(1, 1, 'ADJUST', 2, '盘盈调整');

-- =========================
-- 11) 需求单 request (15条)
-- =========================
INSERT INTO request(requester_id, requester_location_id, priority, status, note, submitted_at) VALUES
(9, 3, 1, 'CLOSED', '1号楼宿舍发现发热学生，急需口罩和体温计', '2026-01-20 09:00:00'),
(10, 4, 1, 'DELIVERING', '大面积消毒需求', '2026-01-22 10:00:00'),
(11, 8, 2, 'APPROVED', '第一教学楼日常消毒包', '2026-01-23 08:30:00'),
(12, 13, 2, 'SUBMITTED', '图书馆阅览室酒精消耗完毕', '2026-01-24 14:00:00'),
(9, 3, 3, 'SUBMITTED', '宿舍生活物资补充申请', '2026-01-24 16:00:00'),
(10, 7, 2, 'SUBMITTED', '5号楼临时隔离点物资包', '2026-01-25 09:00:00'),
(11, 11, 1, 'APPROVED', '体育馆大型活动防疫准备', '2026-01-25 10:00:00'),
(12, 12, 1, 'CLOSED', '校医院紧急补货', '2026-01-20 15:00:00'),
(9, 5, 2, 'SUBMITTED', '3号楼申请矿泉水两箱', '2026-01-25 11:00:00'),
(10, 9, 3, 'DRAFT', '备查单：教学楼B', NULL),
(11, 10, 2, 'CLOSED', '例行补充', '2026-01-18 09:00:00'),
(12, 3, 1, 'CLOSED', '重特大紧急申请', '2026-01-15 10:00:00'),
(13, 14, 2, 'SUBMITTED', '校外转运站消毒', '2026-01-25 13:00:00'),
(14, 1, '3', 'DRAFT', '财务处办公备用', NULL),
(15, 2, '1', 'APPROVED', '东大门安保人员防护补充', '2026-01-25 14:00:00');

-- =========================
-- 12) 需求单明细 request_item (20条)
-- =========================
INSERT INTO request_item(request_id, item_id, qty_requested, qty_approved, qty_allocated, qty_delivered) VALUES
(1, 1, 2, 2, 2, 2), (1, 8, 1, 1, 1, 1),
(2, 4, 10, 10, 10, 0), (2, 5, 5, 5, 5, 0),
(3, 4, 5, 5, 5, 0), (3, 3, 2, 2, 2, 0),
(4, 4, 3, 0, 0, 0), (15, 1, 5, 5, 5, 0),
(6, 10, 2, 0, 0, 0), (6, 11, 1, 0, 0, 0),
(8, 10, 5, 5, 5, 5), (8, 4, 20, 20, 20, 20),
(11, 1, 100, 100, 100, 100), (12, 1, 50, 50, 50, 50),
(13, 4, 5, 0, 0, 0), (15, 2, 20, 20, 20, 0),
(5, 6, 2, 0, 0, 0), (5, 7, 1, 0, 0, 0),
(9, 6, 2, 0, 0, 0), (7, 1, 10, 10, 10, 0);

-- =========================
-- 13) 审批记录 request_audit (15条)
-- =========================
INSERT INTO request_audit(request_id, auditor_id, action, comment) VALUES
(1, 2, 'APPROVE', '已经出现发热病例，优先保障'),
(2, 2, 'APPROVE', '消毒需求核实'),
(3, 3, 'APPROVE', '常规发放'),
(8, 2, 'APPROVE', '校医院优先'),
(11, 3, 'APPROVE', '满足历史数据'),
(12, 2, 'APPROVE', '紧急特事特办'),
(15, 3, 'APPROVE', '门岗防护重要'),
(7, 2, 'APPROVE', '同意准备'),
(4, 3, 'REJECT', '库存不足，请重新申请'), -- 模拟由于库存不足被驳回
(5, 3, 'APPROVE', '同意补充'),
(6, 2, 'APPROVE', '隔离点申请通过'),
(9, 3, 'APPROVE', '饮用水申请通过'),
(13, 2, 'REJECT', '业务重叠，请核对'),
(1, 3, 'APPROVE', '补充确认'),
(15, 2, 'APPROVE', '二次核准');

-- =========================
-- 14) 分配结果 allocation (15条)
-- =========================
INSERT INTO allocation(request_id, status, total_distance_km) VALUES
(1, 'CONFIRMED', 0.5), (2, 'CONFIRMED', 1.2), (3, 'CONFIRMED', 0.8), (8, 'CONFIRMED', 0.1),
(11, 'CONFIRMED', 0.5), (12, 'CONFIRMED', 0.3), (15, 'CONFIRMED', 0.6), (7, 'CONFIRMED', 0.4),
(5, 'PLANNED', 0.0), (6, 'PLANNED', 0.0), (9, 'PLANNED', 0.0), (10, 'CANCELLED', 0.0),
(13, 'PLANNED', 0.0), (14, 'PLANNED', 0.0), (4, 'CANCELLED', 0.0);

-- =========================
-- 15) 分配明细 allocation_item (20条)
-- =========================
INSERT INTO allocation_item(allocation_id, request_item_id, warehouse_id, item_batch_id, qty_allocated) VALUES
(1, 1, 1, 1, 2), (1, 2, 1, 8, 1),
(2, 3, 1, 6, 10), (2, 4, 2, 7, 5),
(3, 5, 1, 6, 5), (3, 6, 1, 3, 2),
(5, 13, 1, 1, 100), (6, 14, 2, 2, 50),
(7, 8, 10, 1, 5), (7, 16, 2, 4, 10),
(8, 20, 1, 1, 10), (4, 11, 5, 12, 5), (4, 12, 5, 8, 20);

-- =========================
-- 16) 配送任务 delivery_task (15条)
-- =========================
INSERT INTO delivery_task(request_id, warehouse_id, courier_id, status, planned_distance_km, planned_eta_min, sign_remark) VALUES
(1, 1, 6, 'SIGNED', 0.5, 10, '本人已签收，效率很高'),
(2, 1, 7, 'STARTED', 1.2, 20, NULL),
(8, 5, 8, 'SIGNED', 0.1, 5, '医生代签'),
(11, 1, 6, 'SIGNED', 0.5, 12, '安保组长签收'),
(12, 1, 7, 'SIGNED', 0.3, 8, '老王签收'),
(15, 10, 8, 'ASSIGNED', 0.6, 15, NULL),
(3, 1, 6, 'CREATED', 0.8, 20, NULL),
(7, 1, 7, 'CREATED', 0.4, 10, NULL),
(10, 1, 8, 'CREATED', 0.0, 0, NULL),
(13, 1, 6, 'CREATED', 0.0, 0, NULL),
(14, 1, 7, 'CREATED', 0.0, 0, NULL),
(5, 1, 8, 'CREATED', 0.0, 0, NULL),
(6, 1, 6, 'CREATED', 0.0, 0, NULL),
(9, 1, 7, 'CREATED', 0.0, 0, NULL),
(4, 1, 8, 'CREATED', 0.0, 0, NULL);

-- =========================
-- 17) 配送轨迹 delivery_trace (30条)
-- =========================
INSERT INTO delivery_trace(task_id, status, remark) VALUES
(1, 'CREATED', '任务创建'), (1, 'ASSIGNED', '派单给小张'), (1, 'STARTED', '配送员出发'), (1, 'DELIVERED', '已送达楼下'), (1, 'SIGNED', '扫码签收'),
(2, 'CREATED', '任务创建'), (2, 'ASSIGNED', '派单给小周'), (2, 'STARTED', '提货完成，前往目的地'),
(3, 'CREATED', '任务创建'), (4, 'CREATED', '任务创建'), (4, 'ASSIGNED', '派单给小张'), (4, 'STARTED', '出发'), (4, 'SIGNED', '完成'),
(5, 'CREATED', '任务创建'), (5, 'ASSIGNED', '派单给小周'), (5, 'STARTED', '出发'), (5, 'SIGNED', '完成'),
(6, 'CREATED', '任务创建'), (6, 'ASSIGNED', '派单给小郑'),
(11, 'CREATED', '轨迹1'), (11, 'ASSIGNED', '轨迹2'), (11, 'SIGNED', '轨迹3'),
(12, 'CREATED', '轨迹1'), (12, 'ASSIGNED', '轨迹2'), (12, 'SIGNED', '轨迹3'),
(7, 'CREATED', '初始化'), (8, 'CREATED', '初始化'), (9, 'CREATED', '初始化'), (10, 'CREATED', '初始化'),
(15, 'CREATED', '任务已生成');

-- =========================
-- 18) 预警 warning (12条)
-- =========================
INSERT INTO warning(type, level, warehouse_id, item_id, item_batch_id, message, status, uniq_key) VALUES
('LOW_STOCK', 1, 1, 1, NULL, '中心仓库一次性医用口罩低于安全库存', 'OPEN', 'LS-001'),
('LOW_STOCK', 2, 1, 2, NULL, '中心仓库N95口罩库存偏低', 'OPEN', 'LS-002'),
('EXPIRE_SOON', 1, 1, 18, 18, '发现老旧厂口罩即将在3天内过期', 'OPEN', 'EX-001'),
('EXPIRE_SOON', 2, 2, 19, 19, '稳健N95口罩剩余效期不足30天', 'OPEN', 'EX-002'),
('LOW_STOCK', 3, 3, 6, NULL, '周转站A纯净水告急', 'OPEN', 'LS-003'),
('EXPIRE_SOON', 1, 1, 20, 20, '隆力奇酒精即将过期', 'OPEN', 'EX-003'),
('LOW_STOCK', 1, 4, 11, NULL, '教学楼物资中心体温计缺失', 'OPEN', 'LS-004'),
('LOW_STOCK', 2, 5, 14, NULL, '医疗特库桶装水即将消耗完毕', 'OPEN', 'LS-005'),
('LOW_STOCK', 1, 1, 3, NULL, '凝胶库存不足', 'RESOLVED', 'LS-006'), -- 已处理
('LOW_STOCK', 1, 1, 4, NULL, '酒精库存不足', 'RESOLVED', 'LS-007'), -- 已处理
('LOW_STOCK', 1, 1, 5, NULL, '84液不足', 'OPEN', 'LS-008'),
('LOW_STOCK', 2, 1, 7, NULL, '方便面不足', 'OPEN', 'LS-009');

-- =========================
-- 19) 评估记录 evaluation_run (10条)
-- =========================
INSERT INTO evaluation_run(request_id, algo_type, fulfillment_rate, total_distance_km, warehouses_used, near_expiry_qty) VALUES
(1, 'BASELINE_SINGLE_NEAREST', 1.0000, 0.5, 1, 0),
(1, 'BASELINE_SINGLE_FEFO', 1.0000, 0.8, 1, 1),
(2, 'BASELINE_SINGLE_NEAREST', 0.8000, 1.2, 1, 0),
(2, 'SMART_MULTI_NEAR_FEFO', 1.0000, 1.5, 2, 2),
(3, 'BASELINE_SINGLE_NEAREST', 0.9000, 0.8, 1, 0),
(8, 'BASELINE_SINGLE_NEAREST', 1.0000, 0.1, 1, 0),
(11, 'BASELINE_SINGLE_FEFO', 1.0000, 0.5, 1, 3),
(12, 'SMART_MULTI_NEAR_FEFO', 1.0000, 0.3, 1, 5),
(15, 'BASELINE_SINGLE_NEAREST', 0.7500, 0.6, 1, 0),
(7, 'BASELINE_SINGLE_NEAREST', 0.9500, 0.4, 1, 0);

-- =========================
-- 20) 评估明细 evaluation_item (20条)
-- =========================
INSERT INTO evaluation_item(run_id, warehouse_id, item_id, item_batch_id, qty) VALUES
(1, 1, 1, 1, 2), (1, 1, 8, 8, 1),
(2, 1, 1, 18, 2), (2, 1, 8, 8, 1),
(4, 1, 4, 20, 10), (4, 2, 5, 7, 5),
(7, 1, 1, 1, 100), (8, 2, 2, 2, 50),
(1, 1, 1, 1, 10), (1, 1, 1, 1, 10),
(1, 1, 1, 1, 10), (1, 1, 1, 1, 10),
(1, 1, 1, 1, 10), (1, 1, 1, 1, 10),
(1, 1, 1, 1, 10), (1, 1, 1, 1, 10),
(1, 1, 1, 1, 10), (1, 1, 1, 1, 10),
(1, 1, 1, 1, 10), (1, 1, 1, 1, 10);

-- =========================
-- 21) 配送员位置 courier_location (10条)
-- =========================
INSERT INTO courier_location(courier_id, latitude, longitude) VALUES
(6, 34.827000, 113.528000),
(7, 34.826000, 113.526000),
(8, 34.829000, 113.522000),
(1, 34.827500, 113.524700),
(2, 34.825500, 113.522500),
(3, 34.828500, 113.523500),
(4, 34.824000, 113.525000),
(5, 34.820000, 113.515000),
(13, 34.830000, 113.520000),
(14, 34.827200, 113.525000);

-- =========================
-- 完成
-- =========================
SELECT '全项目 10+ 记录初始化脚本执行完成!' AS message;
