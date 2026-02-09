USE emergency_supply;

CREATE TABLE IF NOT EXISTS vehicle (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  warehouse_id BIGINT NOT NULL,
  name         VARCHAR(64) NOT NULL,
  plate_no     VARCHAR(32) NOT NULL,
  capacity     INT NOT NULL COMMENT '可承载数量（与分配数量同单位）',
  status       TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0停用',
  created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_vehicle_plate (plate_no),
  KEY idx_vehicle_wh_status (warehouse_id, status)
) ENGINE=InnoDB COMMENT='配送车辆';

SET @ddl = (
  SELECT IF(
    EXISTS(
      SELECT 1
      FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'delivery_task'
        AND COLUMN_NAME = 'vehicle_id'
    ),
    'SELECT 1',
    'ALTER TABLE delivery_task ADD COLUMN vehicle_id BIGINT NULL AFTER courier_id'
  )
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = (
  SELECT IF(
    EXISTS(
      SELECT 1
      FROM information_schema.COLUMNS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'delivery_task'
        AND COLUMN_NAME = 'planned_load'
    ),
    'SELECT 1',
    'ALTER TABLE delivery_task ADD COLUMN planned_load INT NULL DEFAULT 0 AFTER planned_eta_min'
  )
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = (
  SELECT IF(
    EXISTS(
      SELECT 1
      FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = DATABASE()
        AND TABLE_NAME = 'delivery_task'
        AND INDEX_NAME = 'idx_delivery_task_vehicle'
    ),
    'SELECT 1',
    'ALTER TABLE delivery_task ADD INDEX idx_delivery_task_vehicle (vehicle_id)'
  )
);
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

INSERT INTO vehicle (warehouse_id, name, plate_no, capacity, status)
SELECT 1, '中型厢式车A', '豫A-EM001', 300, 1
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE plate_no = '豫A-EM001');

INSERT INTO vehicle (warehouse_id, name, plate_no, capacity, status)
SELECT 1, '大型厢式车B', '豫A-EM002', 800, 1
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE plate_no = '豫A-EM002');

UPDATE delivery_task
SET planned_load = COALESCE(planned_load, 0)
WHERE planned_load IS NULL;
