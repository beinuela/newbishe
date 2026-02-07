-- ============================================
-- 应急物资管理系统 - 数据库建表脚本
-- MySQL 8.0+
-- ============================================

CREATE DATABASE IF NOT EXISTS emergency_supply DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE emergency_supply;

-- =========================
-- 1) 用户 / 角色
-- =========================
CREATE TABLE sys_user (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  username      VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  real_name     VARCHAR(64) NOT NULL,
  phone         VARCHAR(32),
  status        TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='系统用户表';

CREATE TABLE sys_role (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  code      VARCHAR(64) NOT NULL UNIQUE COMMENT 'ADMIN/AUDITOR/WAREHOUSE/COURIER/REQUESTER',
  name      VARCHAR(64) NOT NULL COMMENT '角色名称'
) ENGINE=InnoDB COMMENT='系统角色表';

CREATE TABLE sys_user_role (
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY(user_id, role_id),
  CONSTRAINT fk_ur_user FOREIGN KEY(user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
  CONSTRAINT fk_ur_role FOREIGN KEY(role_id) REFERENCES sys_role(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='用户角色关联表';

-- =========================
-- 2) 地点 / 仓库
-- =========================
CREATE TABLE location (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  name      VARCHAR(128) NOT NULL,
  type      VARCHAR(32) NOT NULL COMMENT 'DORM/BUILDING/COMMUNITY/OTHER',
  address   VARCHAR(255),
  latitude  DECIMAL(10,6) COMMENT '纬度',
  longitude DECIMAL(10,6) COMMENT '经度',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='地点表';

CREATE TABLE warehouse (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  name          VARCHAR(128) NOT NULL,
  location_id   BIGINT NOT NULL,
  contact_name  VARCHAR(64),
  contact_phone VARCHAR(32),
  status        TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_wh_loc FOREIGN KEY(location_id) REFERENCES location(id)
) ENGINE=InnoDB COMMENT='仓库表';

-- =========================
-- 3) 物资 / 批次 / 库存
-- =========================
CREATE TABLE item_category (
  id        BIGINT PRIMARY KEY AUTO_INCREMENT,
  name      VARCHAR(128) NOT NULL,
  parent_id BIGINT NULL,
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='物资分类表';

CREATE TABLE item (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id   BIGINT NOT NULL,
  name          VARCHAR(128) NOT NULL,
  unit          VARCHAR(32) NOT NULL COMMENT '单位：瓶/箱/个...',
  spec          VARCHAR(128) COMMENT '规格',
  safety_stock  INT NOT NULL DEFAULT 0 COMMENT '安全库存',
  remark        VARCHAR(255),
  status        TINYINT NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_item_cat FOREIGN KEY(category_id) REFERENCES item_category(id)
) ENGINE=InnoDB COMMENT='物资表';

CREATE TABLE item_batch (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  item_id         BIGINT NOT NULL,
  batch_no        VARCHAR(64) NOT NULL,
  production_date DATE NULL,
  expire_date     DATE NULL,
  supplier        VARCHAR(128),
  unit_cost       DECIMAL(10,2) DEFAULT 0 COMMENT '单位成本',
  created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_item_batch(item_id, batch_no),
  CONSTRAINT fk_batch_item FOREIGN KEY(item_id) REFERENCES item(id)
) ENGINE=InnoDB COMMENT='物资批次表';

-- 库存（按仓库+批次）
CREATE TABLE stock (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  warehouse_id  BIGINT NOT NULL,
  item_batch_id BIGINT NOT NULL,
  qty_available INT NOT NULL DEFAULT 0 COMMENT '可用数量',
  qty_reserved  INT NOT NULL DEFAULT 0 COMMENT '预占数量',
  updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_stock(warehouse_id, item_batch_id),
  CONSTRAINT fk_stock_wh FOREIGN KEY(warehouse_id) REFERENCES warehouse(id),
  CONSTRAINT fk_stock_batch FOREIGN KEY(item_batch_id) REFERENCES item_batch(id),
  CONSTRAINT chk_available CHECK (qty_available >= 0),
  CONSTRAINT chk_reserved CHECK (qty_reserved >= 0)
) ENGINE=InnoDB COMMENT='库存表';

-- 库存流水
CREATE TABLE stock_txn (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  warehouse_id  BIGINT NOT NULL,
  item_batch_id BIGINT NOT NULL,
  txn_type      VARCHAR(32) NOT NULL COMMENT 'IN/OUT/RESERVE/RELEASE/ADJUST',
  qty           INT NOT NULL,
  ref_type      VARCHAR(32) COMMENT 'REQUEST/DELIVERY/ADJUST',
  ref_id        BIGINT COMMENT '关联业务ID',
  operator_id   BIGINT,
  remark        VARCHAR(255),
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_txn_wh FOREIGN KEY(warehouse_id) REFERENCES warehouse(id),
  CONSTRAINT fk_txn_batch FOREIGN KEY(item_batch_id) REFERENCES item_batch(id)
) ENGINE=InnoDB COMMENT='库存流水表';

-- =========================
-- 4) 需求单 / 审批
-- =========================
CREATE TABLE request (
  id                    BIGINT PRIMARY KEY AUTO_INCREMENT,
  requester_id          BIGINT NOT NULL,
  requester_location_id BIGINT NOT NULL,
  priority              TINYINT NOT NULL DEFAULT 2 COMMENT '1高 2中 3低',
  status                VARCHAR(32) NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
  note                  VARCHAR(500),
  submitted_at          DATETIME NULL,
  approved_at           DATETIME NULL,
  allocated_at          DATETIME NULL,
  closed_at             DATETIME NULL,
  created_at            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at            DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_req_user FOREIGN KEY(requester_id) REFERENCES sys_user(id),
  CONSTRAINT fk_req_loc FOREIGN KEY(requester_location_id) REFERENCES location(id)
) ENGINE=InnoDB COMMENT='需求单表';

CREATE TABLE request_item (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id    BIGINT NOT NULL,
  item_id       BIGINT NOT NULL,
  qty_requested INT NOT NULL COMMENT '申请数量',
  qty_approved  INT NOT NULL DEFAULT 0 COMMENT '批准数量',
  qty_allocated INT NOT NULL DEFAULT 0 COMMENT '分配数量',
  qty_delivered INT NOT NULL DEFAULT 0 COMMENT '已送达数量',
  CONSTRAINT fk_ri_req FOREIGN KEY(request_id) REFERENCES request(id) ON DELETE CASCADE,
  CONSTRAINT fk_ri_item FOREIGN KEY(item_id) REFERENCES item(id)
) ENGINE=InnoDB COMMENT='需求单明细表';

CREATE TABLE request_audit (
  id          BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id  BIGINT NOT NULL,
  auditor_id  BIGINT NOT NULL,
  action      VARCHAR(32) NOT NULL COMMENT 'APPROVE/REJECT',
  comment     VARCHAR(500),
  created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_aud_req FOREIGN KEY(request_id) REFERENCES request(id) ON DELETE CASCADE,
  CONSTRAINT fk_aud_user FOREIGN KEY(auditor_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='审批记录表';

-- =========================
-- 5) 分配结果
-- =========================
CREATE TABLE allocation (
  id           BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id   BIGINT NOT NULL,
  status       VARCHAR(32) NOT NULL DEFAULT 'PLANNED' COMMENT 'PLANNED/CONFIRMED/CANCELLED',
  total_distance_km DECIMAL(10,2) DEFAULT 0 COMMENT '总距离',
  created_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  confirmed_at DATETIME NULL,
  CONSTRAINT fk_alloc_req FOREIGN KEY(request_id) REFERENCES request(id)
) ENGINE=InnoDB COMMENT='分配结果表';

CREATE TABLE allocation_item (
  id              BIGINT PRIMARY KEY AUTO_INCREMENT,
  allocation_id   BIGINT NOT NULL,
  request_item_id BIGINT NOT NULL,
  warehouse_id    BIGINT NOT NULL,
  item_batch_id   BIGINT NOT NULL,
  qty_allocated   INT NOT NULL,
  CONSTRAINT fk_ai_alloc FOREIGN KEY(allocation_id) REFERENCES allocation(id) ON DELETE CASCADE,
  CONSTRAINT fk_ai_ri FOREIGN KEY(request_item_id) REFERENCES request_item(id),
  CONSTRAINT fk_ai_wh FOREIGN KEY(warehouse_id) REFERENCES warehouse(id),
  CONSTRAINT fk_ai_batch FOREIGN KEY(item_batch_id) REFERENCES item_batch(id)
) ENGINE=InnoDB COMMENT='分配明细表';

-- =========================
-- 6) 配送
-- =========================
CREATE TABLE delivery_task (
  id                  BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id          BIGINT NOT NULL,
  warehouse_id        BIGINT NULL,
  courier_id          BIGINT NULL,
  status              VARCHAR(32) NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/ASSIGNED/STARTED/DELIVERED/SIGNED',
  planned_distance_km DECIMAL(10,2) DEFAULT 0,
  planned_eta_min     INT DEFAULT 0 COMMENT '预计配送时间(分钟)',
  route_json          JSON NULL COMMENT '路线数据',
  started_at          DATETIME NULL,
  finished_at         DATETIME NULL,
  signed_at           DATETIME NULL,
  sign_remark         VARCHAR(255),
  created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_dt_req FOREIGN KEY(request_id) REFERENCES request(id),
  CONSTRAINT fk_dt_wh  FOREIGN KEY(warehouse_id) REFERENCES warehouse(id),
  CONSTRAINT fk_dt_courier FOREIGN KEY(courier_id) REFERENCES sys_user(id)
) ENGINE=InnoDB COMMENT='配送任务表';

CREATE TABLE delivery_trace (
  id         BIGINT PRIMARY KEY AUTO_INCREMENT,
  task_id    BIGINT NOT NULL,
  status     VARCHAR(32) NOT NULL COMMENT '状态节点',
  operator_id BIGINT NULL,
  remark     VARCHAR(255),
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_trace_task FOREIGN KEY(task_id) REFERENCES delivery_task(id) ON DELETE CASCADE
) ENGINE=InnoDB COMMENT='配送轨迹表';

-- =========================
-- 7) 预警
-- =========================
CREATE TABLE warning (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  type          VARCHAR(32) NOT NULL COMMENT 'LOW_STOCK/EXPIRE_SOON',
  level         TINYINT NOT NULL DEFAULT 2 COMMENT '1高 2中 3低',
  warehouse_id  BIGINT NULL,
  item_id       BIGINT NULL,
  item_batch_id BIGINT NULL,
  message       VARCHAR(255) NOT NULL,
  status        VARCHAR(32) NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/RESOLVED',
  uniq_key      VARCHAR(64) COMMENT '去重key',
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  resolved_at   DATETIME NULL,
  resolved_by   BIGINT NULL,
  CONSTRAINT fk_warn_wh FOREIGN KEY(warehouse_id) REFERENCES warehouse(id),
  CONSTRAINT fk_warn_item FOREIGN KEY(item_id) REFERENCES item(id),
  CONSTRAINT fk_warn_batch FOREIGN KEY(item_batch_id) REFERENCES item_batch(id)
) ENGINE=InnoDB COMMENT='预警表';

-- =========================
-- 8) 索引
-- =========================
CREATE INDEX idx_req_status_time ON request(status, created_at);
CREATE INDEX idx_req_user ON request(requester_id, created_at);
CREATE INDEX idx_req_item ON request_item(request_id, item_id);
CREATE INDEX idx_alloc_req ON allocation(request_id, status);
CREATE INDEX idx_alloc_item ON allocation_item(allocation_id);
CREATE INDEX idx_txn_time ON stock_txn(created_at, txn_type);
CREATE INDEX idx_txn_ref ON stock_txn(ref_type, ref_id);
CREATE INDEX idx_delivery_status ON delivery_task(status, created_at);
CREATE INDEX idx_warn_status ON warning(status, type, created_at);
CREATE UNIQUE INDEX uk_warn_open ON warning(uniq_key, status);
