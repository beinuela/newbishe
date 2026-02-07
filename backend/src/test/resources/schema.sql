CREATE TABLE sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(64) NOT NULL,
  password_hash VARCHAR(255),
  real_name VARCHAR(64),
  phone VARCHAR(32),
  status INT DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE location (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(128) NOT NULL,
  type VARCHAR(32),
  address VARCHAR(255),
  latitude DECIMAL(10,6),
  longitude DECIMAL(10,6),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE warehouse (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(128) NOT NULL,
  location_id BIGINT,
  contact_name VARCHAR(64),
  contact_phone VARCHAR(32),
  status INT DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE item_category (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(128) NOT NULL,
  parent_id BIGINT,
  sort_order INT DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  category_id BIGINT NOT NULL,
  name VARCHAR(128) NOT NULL,
  unit VARCHAR(32) NOT NULL,
  spec VARCHAR(128),
  safety_stock INT DEFAULT 0,
  remark VARCHAR(255),
  status INT DEFAULT 1,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE item_batch (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  item_id BIGINT NOT NULL,
  batch_no VARCHAR(64) NOT NULL,
  production_date DATE,
  expire_date DATE,
  supplier VARCHAR(128),
  unit_cost DECIMAL(10,2) DEFAULT 0,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE stock (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  warehouse_id BIGINT NOT NULL,
  item_batch_id BIGINT NOT NULL,
  qty_available INT NOT NULL,
  qty_reserved INT NOT NULL,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE stock_txn (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  warehouse_id BIGINT NOT NULL,
  item_batch_id BIGINT NOT NULL,
  txn_type VARCHAR(32) NOT NULL,
  qty INT NOT NULL,
  ref_type VARCHAR(32),
  ref_id BIGINT,
  operator_id BIGINT,
  remark VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE request (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  requester_id BIGINT NOT NULL,
  requester_location_id BIGINT NOT NULL,
  priority INT NOT NULL,
  status VARCHAR(32) NOT NULL,
  note VARCHAR(255),
  submitted_at TIMESTAMP,
  approved_at TIMESTAMP,
  allocated_at TIMESTAMP,
  closed_at TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE request_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id BIGINT NOT NULL,
  item_id BIGINT NOT NULL,
  qty_requested INT NOT NULL,
  qty_approved INT NOT NULL DEFAULT 0,
  qty_allocated INT NOT NULL DEFAULT 0,
  qty_delivered INT NOT NULL DEFAULT 0
);

CREATE TABLE request_audit (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id BIGINT NOT NULL,
  auditor_id BIGINT NOT NULL,
  action VARCHAR(32) NOT NULL,
  comment VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE allocation (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  total_distance_km DECIMAL(10,2),
  confirmed_at TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE allocation_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  allocation_id BIGINT NOT NULL,
  request_item_id BIGINT NOT NULL,
  warehouse_id BIGINT NOT NULL,
  item_batch_id BIGINT NOT NULL,
  qty_allocated INT NOT NULL
);

CREATE TABLE delivery_task (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  request_id BIGINT NOT NULL,
  warehouse_id BIGINT,
  courier_id BIGINT,
  status VARCHAR(32) NOT NULL,
  planned_distance_km DECIMAL(10,2),
  planned_eta_min INT,
  route_json CLOB,
  started_at TIMESTAMP,
  finished_at TIMESTAMP,
  signed_at TIMESTAMP,
  sign_remark VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE delivery_trace (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  task_id BIGINT NOT NULL,
  status VARCHAR(32) NOT NULL,
  operator_id BIGINT,
  remark VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
