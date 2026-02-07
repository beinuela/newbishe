-- 为 delivery_task 表添加 warehouse_id 列
ALTER TABLE delivery_task ADD COLUMN warehouse_id BIGINT NULL COMMENT '仓库ID（按仓库拆分任务时使用）' AFTER request_id;

-- 添加索引
CREATE INDEX idx_delivery_task_warehouse ON delivery_task(warehouse_id);
