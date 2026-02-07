-- ============================================
-- 智能调度决策支持系统 - 数据库增量脚本 V2
-- 用于Baseline对比评估和配送员位置
-- ============================================

USE emergency_supply;

-- =========================
-- 1) 评估运行记录表
-- =========================
CREATE TABLE IF NOT EXISTS evaluation_run (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id    BIGINT NOT NULL,
  algo_type     VARCHAR(64) NOT NULL COMMENT 'BASELINE_SINGLE_NEAREST/BASELINE_SINGLE_FEFO/SMART_MULTI_NEAR_FEFO',
  fulfillment_rate DECIMAL(5,4) DEFAULT 0 COMMENT '满足率',
  total_distance_km DECIMAL(10,2) DEFAULT 0 COMMENT '总配送距离',
  warehouses_used INT DEFAULT 0 COMMENT '使用仓库数',
  near_expiry_qty INT DEFAULT 0 COMMENT '临期出库数量',
  metrics_json  JSON NULL COMMENT '完整指标JSON',
  plan_json     JSON NULL COMMENT '分配计划JSON',
  explain_json  JSON NULL COMMENT '解释说明JSON',
  created_by    BIGINT NULL,
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_eval_req FOREIGN KEY(request_id) REFERENCES request(id)
) ENGINE=InnoDB COMMENT='评估运行表';

-- =========================
-- 2) 评估明细表
-- =========================
CREATE TABLE IF NOT EXISTS evaluation_item (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  run_id        BIGINT NOT NULL,
  warehouse_id  BIGINT NOT NULL,
  item_id       BIGINT NOT NULL,
  item_batch_id BIGINT NOT NULL,
  qty           INT NOT NULL,
  expire_date   DATE NULL,
  CONSTRAINT fk_ei_run FOREIGN KEY(run_id) REFERENCES evaluation_run(id) ON DELETE CASCADE,
  CONSTRAINT fk_ei_wh FOREIGN KEY(warehouse_id) REFERENCES warehouse(id),
  CONSTRAINT fk_ei_item FOREIGN KEY(item_id) REFERENCES item(id),
  CONSTRAINT fk_ei_batch FOREIGN KEY(item_batch_id) REFERENCES item_batch(id)
) ENGINE=InnoDB COMMENT='评估明细表';

-- =========================
-- 3) 配送员位置表
-- =========================
CREATE TABLE IF NOT EXISTS courier_location (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  courier_id    BIGINT NOT NULL,
  latitude      DECIMAL(10,6) NOT NULL COMMENT '纬度',
  longitude     DECIMAL(10,6) NOT NULL COMMENT '经度',
  updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_courier(courier_id),
  CONSTRAINT fk_cl_user FOREIGN KEY(courier_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='配送员位置表';

-- =========================
-- 4) 索引
-- =========================
CREATE INDEX idx_eval_request ON evaluation_run(request_id, algo_type);
CREATE INDEX idx_eval_created ON evaluation_run(created_at);
CREATE INDEX idx_eval_item_run ON evaluation_item(run_id);
