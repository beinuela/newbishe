USE emergency_supply;

START TRANSACTION;

-- 生成 1..50 的序号（兼容 MySQL 5.7/8.0，不依赖递归 CTE）
DROP TEMPORARY TABLE IF EXISTS tmp_seed_seq_50;
CREATE TEMPORARY TABLE tmp_seed_seq_50 (
  n INT PRIMARY KEY
);

INSERT INTO tmp_seed_seq_50 (n)
SELECT t.n * 10 + u.n + 1 AS n
FROM (
  SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
) t
CROSS JOIN (
  SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4
  UNION ALL SELECT 5 UNION ALL SELECT 6 UNION ALL SELECT 7 UNION ALL SELECT 8 UNION ALL SELECT 9
) u
WHERE t.n * 10 + u.n + 1 <= 50;

-- 1) 新增 50 条分类（幂等：按 name 去重）
INSERT INTO item_category (name, parent_id, sort_order)
SELECT CONCAT('扩展示例分类-', LPAD(s.n, 3, '0')) AS name,
       NULL AS parent_id,
       1000 + s.n AS sort_order
FROM tmp_seed_seq_50 s
LEFT JOIN item_category c
  ON c.name = CONCAT('扩展示例分类-', LPAD(s.n, 3, '0'))
WHERE c.id IS NULL;

-- 2) 新增 50 条物资（幂等：按 name 去重）
INSERT INTO item (category_id, name, unit, spec, safety_stock, remark, status)
SELECT c.id AS category_id,
       CONCAT('扩展示例物资-', LPAD(s.n, 3, '0')) AS name,
       '箱' AS unit,
       CONCAT((s.n MOD 5 + 1) * 10, '件/箱') AS spec,
       20 + s.n AS safety_stock,
       'seed-v5 自动生成' AS remark,
       1 AS status
FROM tmp_seed_seq_50 s
JOIN item_category c
  ON c.name = CONCAT('扩展示例分类-', LPAD(s.n, 3, '0'))
LEFT JOIN item i
  ON i.name = CONCAT('扩展示例物资-', LPAD(s.n, 3, '0'))
WHERE i.id IS NULL;

-- 3) 为 50 条物资补 1 个批次（保证“物资列表只看有库存”时可见）
INSERT INTO item_batch (item_id, batch_no, production_date, expire_date, supplier, unit_cost)
SELECT i.id AS item_id,
       CONCAT('SEED-BATCH-', LPAD(s.n, 3, '0')) AS batch_no,
       CURDATE() AS production_date,
       DATE_ADD(CURDATE(), INTERVAL (365 + s.n) DAY) AS expire_date,
       '系统种子供应商' AS supplier,
       ROUND(10 + s.n * 0.5, 2) AS unit_cost
FROM tmp_seed_seq_50 s
JOIN item i
  ON i.name = CONCAT('扩展示例物资-', LPAD(s.n, 3, '0'))
LEFT JOIN item_batch b
  ON b.item_id = i.id
 AND b.batch_no = CONCAT('SEED-BATCH-', LPAD(s.n, 3, '0'))
WHERE b.id IS NULL;

-- 4) 为上述批次补库存（默认写入最小 warehouse.id，幂等）
INSERT INTO stock (warehouse_id, item_batch_id, qty_available, qty_reserved)
SELECT w.id AS warehouse_id,
       b.id AS item_batch_id,
       100 + s.n AS qty_available,
       0 AS qty_reserved
FROM tmp_seed_seq_50 s
JOIN item i
  ON i.name = CONCAT('扩展示例物资-', LPAD(s.n, 3, '0'))
JOIN item_batch b
  ON b.item_id = i.id
 AND b.batch_no = CONCAT('SEED-BATCH-', LPAD(s.n, 3, '0'))
JOIN (
  SELECT MIN(id) AS id
  FROM warehouse
) w
  ON w.id IS NOT NULL
LEFT JOIN stock st
  ON st.warehouse_id = w.id
 AND st.item_batch_id = b.id
WHERE st.id IS NULL;

COMMIT;

-- 可选校验
SELECT COUNT(*) AS seeded_category_count
FROM item_category
WHERE name LIKE '扩展示例分类-%';

SELECT COUNT(*) AS seeded_item_count
FROM item
WHERE name LIKE '扩展示例物资-%';

