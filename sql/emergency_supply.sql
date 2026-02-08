/*
 Navicat Premium Data Transfer

 Source Server         : lll
 Source Server Type    : MySQL
 Source Server Version : 80032 (8.0.32)
 Source Host           : localhost:3306
 Source Schema         : emergency_supply

 Target Server Type    : MySQL
 Target Server Version : 80032 (8.0.32)
 File Encoding         : 65001

 Date: 08/02/2026 17:54:28
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for allocation
-- ----------------------------
DROP TABLE IF EXISTS `allocation`;
CREATE TABLE `allocation`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'PLANNED' COMMENT 'PLANNED/CONFIRMED/CANCELLED',
  `total_distance_km` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '总距离',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `confirmed_at` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alloc_req`(`request_id` ASC, `status` ASC) USING BTREE,
  CONSTRAINT `fk_alloc_req` FOREIGN KEY (`request_id`) REFERENCES `request` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分配结果表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of allocation
-- ----------------------------
INSERT INTO `allocation` VALUES (1, 1, 'CONFIRMED', 0.50, '2026-02-07 17:53:00', NULL);
INSERT INTO `allocation` VALUES (2, 6, 'CONFIRMED', 0.00, '2026-02-07 19:55:16', '2026-02-07 19:55:25');
INSERT INTO `allocation` VALUES (3, 2, 'CONFIRMED', 0.00, '2026-02-08 17:44:08', '2026-02-08 17:44:19');
INSERT INTO `allocation` VALUES (4, 4, 'CONFIRMED', 0.00, '2026-02-08 17:44:12', '2026-02-08 17:44:20');
INSERT INTO `allocation` VALUES (5, 5, 'CONFIRMED', 0.00, '2026-02-08 17:44:13', '2026-02-08 17:44:20');
INSERT INTO `allocation` VALUES (6, 7, 'PLANNED', 0.30, '2026-02-08 17:44:14', NULL);
INSERT INTO `allocation` VALUES (7, 9, 'CONFIRMED', 0.52, '2026-02-08 17:44:16', '2026-02-08 17:44:22');

-- ----------------------------
-- Table structure for allocation_item
-- ----------------------------
DROP TABLE IF EXISTS `allocation_item`;
CREATE TABLE `allocation_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `allocation_id` bigint NOT NULL,
  `request_item_id` bigint NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `item_batch_id` bigint NOT NULL,
  `qty_allocated` int NOT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_ai_ri`(`request_item_id` ASC) USING BTREE,
  INDEX `fk_ai_wh`(`warehouse_id` ASC) USING BTREE,
  INDEX `fk_ai_batch`(`item_batch_id` ASC) USING BTREE,
  INDEX `idx_alloc_item`(`allocation_id` ASC) USING BTREE,
  CONSTRAINT `fk_ai_alloc` FOREIGN KEY (`allocation_id`) REFERENCES `allocation` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_ai_batch` FOREIGN KEY (`item_batch_id`) REFERENCES `item_batch` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_ai_ri` FOREIGN KEY (`request_item_id`) REFERENCES `request_item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_ai_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '分配明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of allocation_item
-- ----------------------------
INSERT INTO `allocation_item` VALUES (1, 1, 1, 1, 1, 10);
INSERT INTO `allocation_item` VALUES (2, 2, 6, 1, 1, 5);
INSERT INTO `allocation_item` VALUES (3, 3, 2, 1, 1, 5);
INSERT INTO `allocation_item` VALUES (4, 4, 4, 1, 1, 5);
INSERT INTO `allocation_item` VALUES (5, 5, 5, 1, 1, 5);
INSERT INTO `allocation_item` VALUES (6, 6, 7, 1, 1, 385);
INSERT INTO `allocation_item` VALUES (7, 7, 10, 1, 1, 300);

-- ----------------------------
-- Table structure for courier_location
-- ----------------------------
DROP TABLE IF EXISTS `courier_location`;
CREATE TABLE `courier_location`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `courier_id` bigint NOT NULL,
  `latitude` decimal(10, 6) NOT NULL COMMENT '纬度',
  `longitude` decimal(10, 6) NOT NULL COMMENT '经度',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_courier`(`courier_id` ASC) USING BTREE,
  CONSTRAINT `fk_cl_user` FOREIGN KEY (`courier_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '配送员位置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of courier_location
-- ----------------------------

-- ----------------------------
-- Table structure for delivery_task
-- ----------------------------
DROP TABLE IF EXISTS `delivery_task`;
CREATE TABLE `delivery_task`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `warehouse_id` bigint NULL DEFAULT NULL COMMENT '仓库ID（按仓库拆分任务时使用）',
  `courier_id` bigint NULL DEFAULT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'CREATED' COMMENT 'CREATED/ASSIGNED/STARTED/DELIVERED/SIGNED',
  `planned_distance_km` decimal(10, 2) NULL DEFAULT 0.00,
  `planned_eta_min` int NULL DEFAULT 0 COMMENT '预计配送时间(分钟)',
  `route_json` json NULL COMMENT '路线数据',
  `started_at` datetime NULL DEFAULT NULL,
  `finished_at` datetime NULL DEFAULT NULL,
  `signed_at` datetime NULL DEFAULT NULL,
  `sign_remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_dt_req`(`request_id` ASC) USING BTREE,
  INDEX `fk_dt_courier`(`courier_id` ASC) USING BTREE,
  INDEX `idx_delivery_status`(`status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_delivery_task_warehouse`(`warehouse_id` ASC) USING BTREE,
  CONSTRAINT `fk_dt_courier` FOREIGN KEY (`courier_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_dt_req` FOREIGN KEY (`request_id`) REFERENCES `request` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '配送任务表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of delivery_task
-- ----------------------------
INSERT INTO `delivery_task` VALUES (1, 1, 1, 4, 'DELIVERED', 0.50, 10, NULL, '2026-02-07 18:40:29', '2026-02-07 20:13:11', NULL, NULL, '2026-01-25 21:54:53');
INSERT INTO `delivery_task` VALUES (2, 6, 1, 4, 'SIGNED', 0.00, 10, NULL, '2026-02-07 19:59:52', '2026-02-07 19:59:52', '2026-02-07 20:00:00', NULL, '2026-02-07 19:59:21');

-- ----------------------------
-- Table structure for delivery_trace
-- ----------------------------
DROP TABLE IF EXISTS `delivery_trace`;
CREATE TABLE `delivery_trace`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `task_id` bigint NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '状态节点',
  `operator_id` bigint NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_trace_task`(`task_id` ASC) USING BTREE,
  CONSTRAINT `fk_trace_task` FOREIGN KEY (`task_id`) REFERENCES `delivery_task` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '配送轨迹表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of delivery_trace
-- ----------------------------
INSERT INTO `delivery_trace` VALUES (1, 1, 'STARTED', 4, 'Delivery started', '2026-02-07 17:38:45');
INSERT INTO `delivery_trace` VALUES (2, 1, 'STARTED', 4, 'Delivery started', '2026-02-07 18:02:56');
INSERT INTO `delivery_trace` VALUES (3, 1, 'STARTED', 4, 'Delivery started', '2026-02-07 18:07:29');
INSERT INTO `delivery_trace` VALUES (4, 1, 'STARTED', 4, 'Delivery started', '2026-02-07 18:15:31');
INSERT INTO `delivery_trace` VALUES (5, 1, 'STARTED', 4, 'Delivery started', '2026-02-07 18:35:26');
INSERT INTO `delivery_trace` VALUES (6, 1, 'STARTED', 4, '配送已开始', '2026-02-07 18:40:29');
INSERT INTO `delivery_trace` VALUES (7, 2, 'CREATED', NULL, 'Delivery task created (split by warehouse)', '2026-02-07 19:59:21');
INSERT INTO `delivery_trace` VALUES (8, 2, 'ASSIGNED', 4, '分配配送员', '2026-02-07 19:59:30');
INSERT INTO `delivery_trace` VALUES (9, 2, 'STARTED', 4, '配送已开始', '2026-02-07 19:59:52');
INSERT INTO `delivery_trace` VALUES (10, 2, 'DELIVERED', 4, '送达', '2026-02-07 19:59:52');
INSERT INTO `delivery_trace` VALUES (11, 2, 'SIGNED', 5, NULL, '2026-02-07 20:00:00');
INSERT INTO `delivery_trace` VALUES (12, 1, 'DELIVERED', 4, '送达', '2026-02-07 20:13:11');

-- ----------------------------
-- Table structure for evaluation_item
-- ----------------------------
DROP TABLE IF EXISTS `evaluation_item`;
CREATE TABLE `evaluation_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `run_id` bigint NOT NULL,
  `warehouse_id` bigint NOT NULL,
  `item_id` bigint NOT NULL,
  `item_batch_id` bigint NOT NULL,
  `qty` int NOT NULL,
  `expire_date` date NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_ei_wh`(`warehouse_id` ASC) USING BTREE,
  INDEX `fk_ei_item`(`item_id` ASC) USING BTREE,
  INDEX `fk_ei_batch`(`item_batch_id` ASC) USING BTREE,
  INDEX `idx_eval_item_run`(`run_id` ASC) USING BTREE,
  CONSTRAINT `fk_ei_batch` FOREIGN KEY (`item_batch_id`) REFERENCES `item_batch` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_ei_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_ei_run` FOREIGN KEY (`run_id`) REFERENCES `evaluation_run` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_ei_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评估明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluation_item
-- ----------------------------

-- ----------------------------
-- Table structure for evaluation_run
-- ----------------------------
DROP TABLE IF EXISTS `evaluation_run`;
CREATE TABLE `evaluation_run`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `algo_type` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'BASELINE_SINGLE_NEAREST/BASELINE_SINGLE_FEFO/SMART_MULTI_NEAR_FEFO',
  `fulfillment_rate` decimal(5, 4) NULL DEFAULT 0.0000 COMMENT '满足率',
  `total_distance_km` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '总配送距离',
  `warehouses_used` int NULL DEFAULT 0 COMMENT '使用仓库数',
  `near_expiry_qty` int NULL DEFAULT 0 COMMENT '临期出库数量',
  `metrics_json` json NULL COMMENT '完整指标JSON',
  `plan_json` json NULL COMMENT '分配计划JSON',
  `explain_json` json NULL COMMENT '解释说明JSON',
  `created_by` bigint NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_eval_request`(`request_id` ASC, `algo_type` ASC) USING BTREE,
  INDEX `idx_eval_created`(`created_at` ASC) USING BTREE,
  CONSTRAINT `fk_eval_req` FOREIGN KEY (`request_id`) REFERENCES `request` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 15 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '评估运行表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of evaluation_run
-- ----------------------------
INSERT INTO `evaluation_run` VALUES (1, 6, 'BASELINE_SINGLE_NEAREST', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 6, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\"], \"reasonCodes\": [\"SINGLE_WH\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-07 20:02:02');
INSERT INTO `evaluation_run` VALUES (2, 6, 'BASELINE_SINGLE_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 6, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\", \"FEFO临期优先\"], \"reasonCodes\": [\"SINGLE_WH\", \"FEFO\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-07 20:02:02');
INSERT INTO `evaluation_run` VALUES (3, 6, 'SMART_MULTI_NEAR_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 6, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"近仓优先：中心应急仓库（0.0km）\"], \"reasonCodes\": [\"NEAR\"], \"allocatedQty\": 5, \"requestedQty\": 5}], \"actionSuggestions\": []}', NULL, '2026-02-07 20:02:02');
INSERT INTO `evaluation_run` VALUES (4, 6, 'BASELINE_SINGLE_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 6, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\", \"FEFO临期优先\"], \"reasonCodes\": [\"SINGLE_WH\", \"FEFO\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-07 20:02:02');
INSERT INTO `evaluation_run` VALUES (5, 6, 'BASELINE_SINGLE_NEAREST', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 6, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\"], \"reasonCodes\": [\"SINGLE_WH\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-07 20:02:02');
INSERT INTO `evaluation_run` VALUES (6, 6, 'SMART_MULTI_NEAR_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 6, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"近仓优先：中心应急仓库（0.0km）\"], \"reasonCodes\": [\"NEAR\"], \"allocatedQty\": 5, \"requestedQty\": 5}], \"actionSuggestions\": []}', NULL, '2026-02-07 20:02:02');
INSERT INTO `evaluation_run` VALUES (7, 1, 'SMART_MULTI_NEAR_FEFO', 1.0000, 0.22, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.21977123929146256, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 10, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.21977123929146256}, \"requestId\": 1, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"近仓优先：中心应急仓库（0.2km）\"], \"reasonCodes\": [\"NEAR\"], \"allocatedQty\": 10, \"requestedQty\": 10}], \"actionSuggestions\": []}', NULL, '2026-02-08 17:23:10');
INSERT INTO `evaluation_run` VALUES (8, 2, 'BASELINE_SINGLE_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 2, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\", \"FEFO临期优先\"], \"reasonCodes\": [\"SINGLE_WH\", \"FEFO\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-08 17:44:18');
INSERT INTO `evaluation_run` VALUES (9, 2, 'BASELINE_SINGLE_NEAREST', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 2, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\"], \"reasonCodes\": [\"SINGLE_WH\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-08 17:44:18');
INSERT INTO `evaluation_run` VALUES (10, 2, 'SMART_MULTI_NEAR_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 2, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"近仓优先：中心应急仓库（0.0km）\"], \"reasonCodes\": [\"NEAR\"], \"allocatedQty\": 5, \"requestedQty\": 5}], \"actionSuggestions\": []}', NULL, '2026-02-08 17:44:18');
INSERT INTO `evaluation_run` VALUES (11, 2, 'BASELINE_SINGLE_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 2, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\", \"FEFO临期优先\"], \"reasonCodes\": [\"SINGLE_WH\", \"FEFO\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-08 17:45:42');
INSERT INTO `evaluation_run` VALUES (12, 2, 'BASELINE_SINGLE_NEAREST', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 2, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\"], \"reasonCodes\": [\"SINGLE_WH\", \"FULL\"], \"allocatedQty\": 5, \"requestedQty\": 5}]}', NULL, '2026-02-08 17:45:42');
INSERT INTO `evaluation_run` VALUES (13, 2, 'SMART_MULTI_NEAR_FEFO', 1.0000, 0.00, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 5, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.0}, \"requestId\": 2, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"近仓优先：中心应急仓库（0.0km）\"], \"reasonCodes\": [\"NEAR\"], \"allocatedQty\": 5, \"requestedQty\": 5}], \"actionSuggestions\": []}', NULL, '2026-02-08 17:45:42');
INSERT INTO `evaluation_run` VALUES (14, 1, 'BASELINE_SINGLE_NEAREST', 1.0000, 0.22, 1, 0, '{\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.21977123929146256, \"estimatedDeliveryTimeMin\": 10}', '[{\"qty\": 10, \"itemId\": 1, \"batchId\": 1, \"batchNo\": \"BATCH-202601\", \"expireDate\": \"2028-01-01\", \"warehouseId\": 1, \"warehouseName\": \"中心应急仓库\"}]', '{\"summary\": {\"warehousesUsed\": 1, \"fulfillmentRate\": 1.0, \"nearExpiryUsageQty\": 0, \"estimatedDistanceKm\": 0.21977123929146256}, \"requestId\": 1, \"itemExplains\": [{\"itemId\": 1, \"reasons\": [\"仅使用最近仓库\"], \"reasonCodes\": [\"SINGLE_WH\", \"FULL\"], \"allocatedQty\": 10, \"requestedQty\": 10}]}', NULL, '2026-02-08 17:46:05');

-- ----------------------------
-- Table structure for item
-- ----------------------------
DROP TABLE IF EXISTS `item`;
CREATE TABLE `item`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_id` bigint NOT NULL,
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `unit` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '单位：瓶/箱/个...',
  `spec` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '规格',
  `safety_stock` int NOT NULL DEFAULT 0 COMMENT '安全库存',
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_item_cat`(`category_id` ASC) USING BTREE,
  CONSTRAINT `fk_item_cat` FOREIGN KEY (`category_id`) REFERENCES `item_category` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '物资表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of item
-- ----------------------------
INSERT INTO `item` VALUES (1, 1, '一次性医用口罩', '盒', '50只/盒', 100, NULL, 1, '2026-01-25 21:54:53');
INSERT INTO `item` VALUES (2, 1, 'N95口罩', '盒', '50只/盒', 100, '', 1, '2026-01-25 22:41:15');

-- ----------------------------
-- Table structure for item_batch
-- ----------------------------
DROP TABLE IF EXISTS `item_batch`;
CREATE TABLE `item_batch`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `item_id` bigint NOT NULL,
  `batch_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `production_date` date NULL DEFAULT NULL,
  `expire_date` date NULL DEFAULT NULL,
  `supplier` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `unit_cost` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '单位成本',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_item_batch`(`item_id` ASC, `batch_no` ASC) USING BTREE,
  CONSTRAINT `fk_batch_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '物资批次表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of item_batch
-- ----------------------------
INSERT INTO `item_batch` VALUES (1, 1, 'BATCH-202601', '2026-01-01', '2028-01-01', '振德医疗', 15.00, '2026-01-25 21:54:53');

-- ----------------------------
-- Table structure for item_category
-- ----------------------------
DROP TABLE IF EXISTS `item_category`;
CREATE TABLE `item_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `parent_id` bigint NULL DEFAULT NULL,
  `sort_order` int NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '物资分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of item_category
-- ----------------------------
INSERT INTO `item_category` VALUES (1, '防护用品', NULL, 1, '2026-01-25 21:54:53');

-- ----------------------------
-- Table structure for job_run_log
-- ----------------------------
DROP TABLE IF EXISTS `job_run_log`;
CREATE TABLE `job_run_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `job_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `started_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `finished_at` datetime NULL DEFAULT NULL,
  `success` tinyint NULL DEFAULT NULL COMMENT '1成功 0失败 NULL运行中',
  `scan_count` int NULL DEFAULT NULL,
  `output_count` int NULL DEFAULT NULL,
  `error_msg` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `trace_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_job_time`(`job_name` ASC, `started_at` ASC) USING BTREE,
  INDEX `idx_job_success`(`success` ASC, `started_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '定时任务运行日志' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of job_run_log
-- ----------------------------

-- ----------------------------
-- Table structure for location
-- ----------------------------
DROP TABLE IF EXISTS `location`;
CREATE TABLE `location`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'DORM/BUILDING/COMMUNITY/OTHER',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '纬度',
  `longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '经度',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '地点表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of location
-- ----------------------------
INSERT INTO `location` VALUES (1, '中心应急仓库', 'BUILDING', '科学大道136号后勤综合楼', 34.811500, 113.509800, '2026-01-25 21:54:53');
INSERT INTO `location` VALUES (2, '第一教学楼', 'BUILDING', '核心教学区', 34.813000, 113.512000, '2026-01-25 21:54:53');
INSERT INTO `location` VALUES (3, '1号宿舍楼', 'DORM', '学生生活区东侧', 34.812600, 113.511800, '2026-01-25 21:54:53');
INSERT INTO `location` VALUES (4, '逸夫图书馆', '公共设施', '科学校区图书馆', 34.814200, 113.509800, '2026-01-25 22:38:24');
INSERT INTO `location` VALUES (5, '清苑餐厅', '餐厅', '科学校区东餐厅', 34.814500, 113.514200, '2026-01-25 22:38:24');
INSERT INTO `location` VALUES (6, '莘苑餐厅', '餐厅', '科学校区西餐厅', 34.818000, 113.505500, '2026-01-25 22:38:24');
INSERT INTO `location` VALUES (7, '体育馆', '公共设施', '科学校区体育中心', 34.812500, 113.513000, '2026-01-25 22:38:24');
INSERT INTO `location` VALUES (8, '经济与管理学院', '教学楼', '科学校区学院楼', 34.814200, 113.511000, '2026-01-25 22:38:24');
INSERT INTO `location` VALUES (9, '2号宿舍楼', '宿舍', '科学校区学生公寓区', 34.812400, 113.510600, '2026-01-25 22:38:24');
INSERT INTO `location` VALUES (10, '3号宿舍楼', '宿舍', '科学校区学生公寓区', 34.811800, 113.509200, '2026-01-25 22:38:24');

-- ----------------------------
-- Table structure for request
-- ----------------------------
DROP TABLE IF EXISTS `request`;
CREATE TABLE `request`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `requester_id` bigint NOT NULL,
  `requester_location_id` bigint NOT NULL,
  `priority` tinyint NOT NULL DEFAULT 2 COMMENT '1高 2中 3低',
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
  `note` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `submitted_at` datetime NULL DEFAULT NULL,
  `approved_at` datetime NULL DEFAULT NULL,
  `allocated_at` datetime NULL DEFAULT NULL,
  `closed_at` datetime NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_req_loc`(`requester_location_id` ASC) USING BTREE,
  INDEX `idx_req_status_time`(`status` ASC, `created_at` ASC) USING BTREE,
  INDEX `idx_req_user`(`requester_id` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_req_loc` FOREIGN KEY (`requester_location_id`) REFERENCES `location` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_req_user` FOREIGN KEY (`requester_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '需求单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of request
-- ----------------------------
INSERT INTO `request` VALUES (1, 5, 3, 1, 'DELIVERED', '宿舍急需口罩', '2026-01-25 10:00:00', NULL, NULL, NULL, '2026-01-25 21:54:53', '2026-02-07 20:13:11');
INSERT INTO `request` VALUES (2, 5, 1, 2, 'PICKING', 'auto-test', '2026-02-07 21:25:11', '2026-02-08 17:33:45', '2026-02-08 17:44:08', NULL, '2026-02-07 19:46:58', '2026-02-08 17:44:19');
INSERT INTO `request` VALUES (3, 5, 1, 2, 'REJECTED', 'auto-test', '2026-02-07 21:25:15', NULL, NULL, NULL, '2026-02-07 19:52:50', '2026-02-08 17:33:51');
INSERT INTO `request` VALUES (4, 5, 1, 2, 'PICKING', 'auto-test', '2026-02-07 21:25:16', '2026-02-08 17:34:16', '2026-02-08 17:44:12', NULL, '2026-02-07 19:53:48', '2026-02-08 17:44:20');
INSERT INTO `request` VALUES (5, 5, 1, 2, 'PICKING', 'auto-test', '2026-02-07 19:54:37', '2026-02-08 17:33:43', '2026-02-08 17:44:13', NULL, '2026-02-07 19:54:37', '2026-02-08 17:44:20');
INSERT INTO `request` VALUES (6, 5, 1, 2, 'CLOSED', 'auto-test', '2026-02-07 19:54:52', '2026-02-07 19:55:07', '2026-02-07 19:55:16', '2026-02-07 20:00:00', '2026-02-07 19:54:52', '2026-02-07 20:00:00');
INSERT INTO `request` VALUES (7, 5, 4, 2, 'ALLOCATED', '', '2026-02-08 17:34:37', '2026-02-08 17:35:10', '2026-02-08 17:44:14', NULL, '2026-02-08 17:34:37', '2026-02-08 17:44:14');
INSERT INTO `request` VALUES (8, 5, 4, 2, 'REJECTED', '', '2026-02-08 17:40:27', NULL, NULL, NULL, '2026-02-08 17:40:27', '2026-02-08 17:42:45');
INSERT INTO `request` VALUES (9, 5, 5, 2, 'PICKING', '', '2026-02-08 17:42:17', '2026-02-08 17:42:28', '2026-02-08 17:44:16', NULL, '2026-02-08 17:42:17', '2026-02-08 17:44:22');

-- ----------------------------
-- Table structure for request_audit
-- ----------------------------
DROP TABLE IF EXISTS `request_audit`;
CREATE TABLE `request_audit`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `auditor_id` bigint NOT NULL,
  `action` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'APPROVE/REJECT',
  `comment` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_aud_req`(`request_id` ASC) USING BTREE,
  INDEX `fk_aud_user`(`auditor_id` ASC) USING BTREE,
  CONSTRAINT `fk_aud_req` FOREIGN KEY (`request_id`) REFERENCES `request` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_aud_user` FOREIGN KEY (`auditor_id`) REFERENCES `sys_user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '审批记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of request_audit
-- ----------------------------
INSERT INTO `request_audit` VALUES (1, 6, 2, 'APPROVE', 'ok', '2026-02-07 19:55:07');
INSERT INTO `request_audit` VALUES (2, 5, 2, 'APPROVE', '', '2026-02-08 17:33:43');
INSERT INTO `request_audit` VALUES (3, 2, 2, 'APPROVE', '', '2026-02-08 17:33:45');
INSERT INTO `request_audit` VALUES (4, 3, 2, 'REJECT', '库存不足', '2026-02-08 17:33:51');
INSERT INTO `request_audit` VALUES (5, 4, 2, 'APPROVE', '', '2026-02-08 17:34:16');
INSERT INTO `request_audit` VALUES (6, 7, 2, 'APPROVE', '', '2026-02-08 17:35:10');
INSERT INTO `request_audit` VALUES (10, 9, 2, 'APPROVE', '', '2026-02-08 17:42:28');
INSERT INTO `request_audit` VALUES (13, 8, 2, 'REJECT', '物资不足', '2026-02-08 17:42:45');

-- ----------------------------
-- Table structure for request_item
-- ----------------------------
DROP TABLE IF EXISTS `request_item`;
CREATE TABLE `request_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `request_id` bigint NOT NULL,
  `item_id` bigint NOT NULL,
  `qty_requested` int NOT NULL COMMENT '申请数量',
  `qty_approved` int NOT NULL DEFAULT 0 COMMENT '批准数量',
  `qty_allocated` int NOT NULL DEFAULT 0 COMMENT '分配数量',
  `qty_delivered` int NOT NULL DEFAULT 0 COMMENT '已送达数量',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_ri_item`(`item_id` ASC) USING BTREE,
  INDEX `idx_req_item`(`request_id` ASC, `item_id` ASC) USING BTREE,
  CONSTRAINT `fk_ri_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_ri_req` FOREIGN KEY (`request_id`) REFERENCES `request` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '需求单明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of request_item
-- ----------------------------
INSERT INTO `request_item` VALUES (1, 1, 1, 10, 10, 10, 0);
INSERT INTO `request_item` VALUES (2, 2, 1, 5, 5, 5, 0);
INSERT INTO `request_item` VALUES (3, 3, 1, 5, 0, 0, 0);
INSERT INTO `request_item` VALUES (4, 4, 1, 5, 5, 5, 0);
INSERT INTO `request_item` VALUES (5, 5, 1, 5, 5, 5, 0);
INSERT INTO `request_item` VALUES (6, 6, 1, 5, 5, 5, 5);
INSERT INTO `request_item` VALUES (7, 7, 1, 9999, 9999, 385, 0);
INSERT INTO `request_item` VALUES (8, 8, 2, 7, 0, 0, 0);
INSERT INTO `request_item` VALUES (9, 8, 1, 999, 0, 0, 0);
INSERT INTO `request_item` VALUES (10, 9, 1, 300, 300, 300, 0);

-- ----------------------------
-- Table structure for request_location_fix_backup
-- ----------------------------
DROP TABLE IF EXISTS `request_location_fix_backup`;
CREATE TABLE `request_location_fix_backup`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `batch_no` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `request_id` bigint NOT NULL,
  `old_location_id` bigint NOT NULL,
  `old_location_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `new_location_id` bigint NOT NULL,
  `new_location_name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `request_created_at` datetime NULL DEFAULT NULL,
  `backup_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_batch_no`(`batch_no` ASC) USING BTREE,
  INDEX `idx_request_id`(`request_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '需求单地点修复备份' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of request_location_fix_backup
-- ----------------------------

-- ----------------------------
-- Table structure for stock
-- ----------------------------
DROP TABLE IF EXISTS `stock`;
CREATE TABLE `stock`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `warehouse_id` bigint NOT NULL,
  `item_batch_id` bigint NOT NULL,
  `qty_available` int NOT NULL DEFAULT 0 COMMENT '可用数量',
  `qty_reserved` int NOT NULL DEFAULT 0 COMMENT '预占数量',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_stock`(`warehouse_id` ASC, `item_batch_id` ASC) USING BTREE,
  INDEX `fk_stock_batch`(`item_batch_id` ASC) USING BTREE,
  CONSTRAINT `fk_stock_batch` FOREIGN KEY (`item_batch_id`) REFERENCES `item_batch` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_stock_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_available` CHECK (`qty_available` >= 0),
  CONSTRAINT `chk_reserved` CHECK (`qty_reserved` >= 0)
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of stock
-- ----------------------------
INSERT INTO `stock` VALUES (1, 1, 1, 70, 0, '2026-02-08 17:44:29');

-- ----------------------------
-- Table structure for stock_txn
-- ----------------------------
DROP TABLE IF EXISTS `stock_txn`;
CREATE TABLE `stock_txn`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `warehouse_id` bigint NOT NULL,
  `item_batch_id` bigint NOT NULL,
  `txn_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'IN/OUT/RESERVE/RELEASE/ADJUST',
  `qty` int NOT NULL,
  `ref_type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'REQUEST/DELIVERY/ADJUST',
  `ref_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID',
  `operator_id` bigint NULL DEFAULT NULL,
  `remark` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_txn_wh`(`warehouse_id` ASC) USING BTREE,
  INDEX `fk_txn_batch`(`item_batch_id` ASC) USING BTREE,
  INDEX `idx_txn_time`(`created_at` ASC, `txn_type` ASC) USING BTREE,
  INDEX `idx_txn_ref`(`ref_type` ASC, `ref_id` ASC) USING BTREE,
  CONSTRAINT `fk_txn_batch` FOREIGN KEY (`item_batch_id`) REFERENCES `item_batch` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_txn_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '库存流水表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of stock_txn
-- ----------------------------
INSERT INTO `stock_txn` VALUES (1, 1, 1, 'OUT', 10, 'REQUEST', 1, 4, '配送出库', '2026-02-07 18:02:56');
INSERT INTO `stock_txn` VALUES (2, 1, 1, 'OUT', 10, 'REQUEST', 1, 4, '配送出库', '2026-02-07 18:07:29');
INSERT INTO `stock_txn` VALUES (3, 1, 1, 'OUT', 10, 'REQUEST', 1, 4, '配送出库', '2026-02-07 18:15:31');
INSERT INTO `stock_txn` VALUES (4, 1, 1, 'OUT', 10, 'REQUEST', 1, 4, '配送出库', '2026-02-07 18:35:26');
INSERT INTO `stock_txn` VALUES (5, 1, 1, 'OUT', 10, 'REQUEST', 1, 4, '配送出库', '2026-02-07 18:40:29');
INSERT INTO `stock_txn` VALUES (6, 1, 1, 'RESERVE', 5, 'REQUEST', 6, 3, '鍒嗛厤纭棰勫崰', '2026-02-07 19:55:25');
INSERT INTO `stock_txn` VALUES (7, 1, 1, 'OUT', 5, 'REQUEST', 6, 4, '配送出库', '2026-02-07 19:59:52');
INSERT INTO `stock_txn` VALUES (8, 1, 1, 'RESERVE', 5, 'REQUEST', 2, 3, '鍒嗛厤纭棰勫崰', '2026-02-08 17:44:19');
INSERT INTO `stock_txn` VALUES (9, 1, 1, 'RESERVE', 5, 'REQUEST', 5, 3, '鍒嗛厤纭棰勫崰', '2026-02-08 17:44:20');
INSERT INTO `stock_txn` VALUES (10, 1, 1, 'RESERVE', 5, 'REQUEST', 4, 3, '鍒嗛厤纭棰勫崰', '2026-02-08 17:44:20');
INSERT INTO `stock_txn` VALUES (11, 1, 1, 'RESERVE', 300, 'REQUEST', 9, 3, '鍒嗛厤纭棰勫崰', '2026-02-08 17:44:22');
INSERT INTO `stock_txn` VALUES (12, 1, 1, 'OUT', 5, 'REQUEST_OUT', 2, 3, 'MANUAL_OUTBOUND', '2026-02-08 17:44:26');
INSERT INTO `stock_txn` VALUES (13, 1, 1, 'OUT', 5, 'REQUEST_OUT', 4, 3, 'MANUAL_OUTBOUND', '2026-02-08 17:44:27');
INSERT INTO `stock_txn` VALUES (14, 1, 1, 'OUT', 5, 'REQUEST_OUT', 5, 3, 'MANUAL_OUTBOUND', '2026-02-08 17:44:28');
INSERT INTO `stock_txn` VALUES (15, 1, 1, 'OUT', 300, 'REQUEST_OUT', 9, 3, 'MANUAL_OUTBOUND', '2026-02-08 17:44:29');

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NULL DEFAULT NULL,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `operation` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '操作名称',
  `method` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '请求参数',
  `time` bigint NULL DEFAULT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `status` tinyint NOT NULL DEFAULT 1,
  `error_msg` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `result` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_log_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_log_time`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 47 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------
INSERT INTO `sys_log` VALUES (1, NULL, 'admin', '保存物资', 'com.bishe.emergency.controller.ItemAdminController.save()', '[{\"id\":2,\"categoryId\":1,\"name\":\"N95口罩\",\"unit\":\"盒\",\"spec\":\"50只/盒\",\"safetyStock\":100,\"remark\":\"\",\"status\":1}]', 18, '0:0:0:0:0:0:0:1', 1, NULL, NULL, '2026-01-25 22:41:15');
INSERT INTO `sys_log` VALUES (2, NULL, 'requester01', '创建需求单', 'com.bishe.emergency.controller.RequestController.create()', '[{\"requesterLocationId\":1,\"priority\":2,\"note\":\"auto-test\",\"items\":[{\"itemId\":1,\"qtyRequested\":5}]},{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 31, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":3,\"timestamp\":\"2026-02-07T19:52:50.7478352\"}', '2026-02-07 19:52:50');
INSERT INTO `sys_log` VALUES (3, NULL, 'admin', 'Detect low stock', 'com.bishe.emergency.controller.WarningController.detectLowStock()', '[]', 15, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:52:51.2298176\"}', '2026-02-07 19:52:51');
INSERT INTO `sys_log` VALUES (4, NULL, 'admin', 'Detect expiring stock', 'com.bishe.emergency.controller.WarningController.detectExpiring()', '[]', 6, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:52:51.2733294\"}', '2026-02-07 19:52:51');
INSERT INTO `sys_log` VALUES (5, NULL, 'requester01', '创建需求单', 'com.bishe.emergency.controller.RequestController.create()', '[{\"requesterLocationId\":1,\"priority\":2,\"note\":\"auto-test\",\"items\":[{\"itemId\":1,\"qtyRequested\":5}]},{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 5, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":4,\"timestamp\":\"2026-02-07T19:53:48.6337126\"}', '2026-02-07 19:53:48');
INSERT INTO `sys_log` VALUES (6, NULL, 'requester01', '创建需求单', 'com.bishe.emergency.controller.RequestController.create()', '[{\"requesterLocationId\":1,\"priority\":2,\"note\":\"auto-test\",\"items\":[{\"itemId\":1,\"qtyRequested\":5}]},{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 8, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":5,\"timestamp\":\"2026-02-07T19:54:37.639928\"}', '2026-02-07 19:54:37');
INSERT INTO `sys_log` VALUES (7, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[5,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 14, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:54:37.6877053\"}', '2026-02-07 19:54:37');
INSERT INTO `sys_log` VALUES (8, NULL, 'wh01', '执行智能分配', 'com.bishe.emergency.controller.AllocationController.allocate()', '[5]', 8, '0:0:0:0:0:0:0:1', 0, 'Invalid status', NULL, '2026-02-07 19:54:37');
INSERT INTO `sys_log` VALUES (9, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[5,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 6, '0:0:0:0:0:0:0:1', 0, 'Resource not found', NULL, '2026-02-07 19:54:37');
INSERT INTO `sys_log` VALUES (10, NULL, 'requester01', '创建需求单', 'com.bishe.emergency.controller.RequestController.create()', '[{\"requesterLocationId\":1,\"priority\":2,\"note\":\"auto-test\",\"items\":[{\"itemId\":1,\"qtyRequested\":5}]},{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 8, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":6,\"timestamp\":\"2026-02-07T19:54:52.6653898\"}', '2026-02-07 19:54:52');
INSERT INTO `sys_log` VALUES (11, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[6,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 6, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:54:52.6875431\"}', '2026-02-07 19:54:52');
INSERT INTO `sys_log` VALUES (12, NULL, 'wh01', '执行智能分配', 'com.bishe.emergency.controller.AllocationController.allocate()', '[6]', 33, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"id\":2,\"requestId\":6,\"status\":\"PLANNED\",\"totalDistanceKm\":0.0,\"createdAt\":\"2026-02-07T19:55:16\",\"items\":[{\"id\":2,\"warehouseId\":1,\"warehouseName\":\"中心应急仓库\",\"itemId\":1,\"itemName\":\"一次性医用口罩\",\"unit\":\"盒\",\"itemBatchId\":1,\"batchNo\":\"BATCH-202601\",\"expireDate\":\"2028-01-01\",\"qtyAllocated\":5}]},\"timestamp\":\"2026-02-07T19:55:16.1989119\"}', '2026-02-07 19:55:16');
INSERT INTO `sys_log` VALUES (13, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[6,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 17, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:55:25.2746561\"}', '2026-02-07 19:55:25');
INSERT INTO `sys_log` VALUES (14, NULL, 'wh01', '创建配送任务', 'com.bishe.emergency.controller.DeliveryController.create()', '[6]', 43, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":2,\"timestamp\":\"2026-02-07T19:59:21.4684705\"}', '2026-02-07 19:59:21');
INSERT INTO `sys_log` VALUES (15, NULL, 'wh01', '分配配送员', 'com.bishe.emergency.controller.DeliveryController.assign()', '[2,4]', 19, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:59:30.8504668\"}', '2026-02-07 19:59:30');
INSERT INTO `sys_log` VALUES (16, NULL, 'courier01', '开始配送', 'com.bishe.emergency.controller.DeliveryController.start()', '[2,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"courier01\",\"authorities\":[{\"authority\":\"ROLE_COURIER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 26, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:59:52.0859449\"}', '2026-02-07 19:59:52');
INSERT INTO `sys_log` VALUES (17, NULL, 'courier01', '完成配送', 'com.bishe.emergency.controller.DeliveryController.finish()', '[2,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"courier01\",\"authorities\":[{\"authority\":\"ROLE_COURIER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 27, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T19:59:52.1456214\"}', '2026-02-07 19:59:52');
INSERT INTO `sys_log` VALUES (18, NULL, 'requester01', '签收配送', 'com.bishe.emergency.controller.DeliveryController.sign()', '[2,null,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 25, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T20:00:00.2283239\"}', '2026-02-07 20:00:00');
INSERT INTO `sys_log` VALUES (19, NULL, 'courier01', '完成配送', 'com.bishe.emergency.controller.DeliveryController.finish()', '[1,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"courier01\",\"authorities\":[{\"authority\":\"ROLE_COURIER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 31, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T20:13:11.8762505\"}', '2026-02-07 20:13:11');
INSERT INTO `sys_log` VALUES (20, NULL, 'admin', '新增用户', 'com.bishe.emergency.controller.SysUserController.create()', '[{\"username\":\"benuela\",\"password\":\"123456\",\"realName\":\"六月题库\",\"phone\":\"18637215849\",\"status\":1,\"roles\":[\"ADMIN\"]}]', 131, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T21:14:32.6062123\"}', '2026-02-07 21:14:32');
INSERT INTO `sys_log` VALUES (21, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[2,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 13, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T21:25:11.3750994\"}', '2026-02-07 21:25:11');
INSERT INTO `sys_log` VALUES (22, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[3,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 14, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T21:25:15.0576235\"}', '2026-02-07 21:25:15');
INSERT INTO `sys_log` VALUES (23, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[4,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 8, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"timestamp\":\"2026-02-07T21:25:16.8676855\"}', '2026-02-07 21:25:16');
INSERT INTO `sys_log` VALUES (24, NULL, 'admin', 'Detect expiring stock', 'com.bishe.emergency.controller.WarningController.detectExpiring()', '[]', 9, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"scanCount\":0,\"outputCount\":0},\"traceId\":\"c86e81372ab64de895ad5d51f94b8d0a\",\"timestamp\":\"2026-02-08T17:23:14.6788911\"}', '2026-02-08 17:23:14');
INSERT INTO `sys_log` VALUES (25, NULL, 'admin', 'Detect low stock', 'com.bishe.emergency.controller.WarningController.detectLowStock()', '[]', 7, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"scanCount\":1,\"outputCount\":0},\"traceId\":\"95efe271d03a42e599f8d72a8865dcaf\",\"timestamp\":\"2026-02-08T17:23:15.0389068\"}', '2026-02-08 17:23:15');
INSERT INTO `sys_log` VALUES (26, NULL, 'requester01', '创建需求单', 'com.bishe.emergency.controller.RequestController.create()', '[{\"requesterLocationId\":4,\"priority\":2,\"note\":\"\",\"items\":[{\"itemId\":1,\"qtyRequested\":9999}]},{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 13, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":7,\"traceId\":\"7abfa356fdf14963bfd65458952096a2\",\"timestamp\":\"2026-02-08T17:34:37.3589896\"}', '2026-02-08 17:34:37');
INSERT INTO `sys_log` VALUES (27, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[7,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 8, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"traceId\":\"68d94f9547414ab3bfa6f1340ef49ea3\",\"timestamp\":\"2026-02-08T17:34:37.4103536\"}', '2026-02-08 17:34:37');
INSERT INTO `sys_log` VALUES (28, NULL, 'requester01', '创建需求单', 'com.bishe.emergency.controller.RequestController.create()', '[{\"requesterLocationId\":4,\"priority\":2,\"note\":\"\",\"items\":[{\"itemId\":2,\"qtyRequested\":7},{\"itemId\":1,\"qtyRequested\":999}]},{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 31, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":8,\"traceId\":\"1299fb46f1e343b68292863128ed381d\",\"timestamp\":\"2026-02-08T17:40:27.5859526\"}', '2026-02-08 17:40:27');
INSERT INTO `sys_log` VALUES (29, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[8,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 11, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"traceId\":\"799de3d72aa14471b537acfba4f7ceb7\",\"timestamp\":\"2026-02-08T17:40:27.6440139\"}', '2026-02-08 17:40:27');
INSERT INTO `sys_log` VALUES (30, NULL, 'requester01', '创建需求单', 'com.bishe.emergency.controller.RequestController.create()', '[{\"requesterLocationId\":5,\"priority\":2,\"note\":\"\",\"items\":[{\"itemId\":1,\"qtyRequested\":300}]},{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 12, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":9,\"traceId\":\"7d44ffd86b154d7681284095e9634a9b\",\"timestamp\":\"2026-02-08T17:42:17.2889004\"}', '2026-02-08 17:42:17');
INSERT INTO `sys_log` VALUES (31, NULL, 'requester01', '提交需求单', 'com.bishe.emergency.controller.RequestController.submit()', '[9,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"requester01\",\"authorities\":[{\"authority\":\"ROLE_REQUESTER\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 9, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"traceId\":\"c34b2356febf4253adfc9232fa061c61\",\"timestamp\":\"2026-02-08T17:42:17.3225253\"}', '2026-02-08 17:42:17');
INSERT INTO `sys_log` VALUES (32, NULL, 'wh01', '执行智能分配', 'com.bishe.emergency.controller.AllocationController.allocate()', '[2]', 56, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"id\":3,\"requestId\":2,\"status\":\"PLANNED\",\"totalDistanceKm\":0.0,\"createdAt\":\"2026-02-08T17:44:08\",\"items\":[{\"id\":3,\"warehouseId\":1,\"warehouseName\":\"中心应急仓库\",\"itemId\":1,\"itemName\":\"一次性医用口罩\",\"unit\":\"盒\",\"itemBatchId\":1,\"batchNo\":\"BATCH-202601\",\"expireDate\":\"2028-01-01\",\"qtyAllocated\":5}]},\"traceId\":\"5219e793c9194f1ebeb0751f55ec9e51\",\"timestamp\":\"2026-02-08T17:44:08.6387936\"}', '2026-02-08 17:44:08');
INSERT INTO `sys_log` VALUES (33, NULL, 'wh01', '执行智能分配', 'com.bishe.emergency.controller.AllocationController.allocate()', '[4]', 37, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"id\":4,\"requestId\":4,\"status\":\"PLANNED\",\"totalDistanceKm\":0.0,\"createdAt\":\"2026-02-08T17:44:12\",\"items\":[{\"id\":4,\"warehouseId\":1,\"warehouseName\":\"中心应急仓库\",\"itemId\":1,\"itemName\":\"一次性医用口罩\",\"unit\":\"盒\",\"itemBatchId\":1,\"batchNo\":\"BATCH-202601\",\"expireDate\":\"2028-01-01\",\"qtyAllocated\":5}]},\"traceId\":\"a9b2442264a54d03aa6dc972069b60ee\",\"timestamp\":\"2026-02-08T17:44:12.1073459\"}', '2026-02-08 17:44:12');
INSERT INTO `sys_log` VALUES (34, NULL, 'wh01', '执行智能分配', 'com.bishe.emergency.controller.AllocationController.allocate()', '[5]', 32, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"id\":5,\"requestId\":5,\"status\":\"PLANNED\",\"totalDistanceKm\":0.0,\"createdAt\":\"2026-02-08T17:44:13\",\"items\":[{\"id\":5,\"warehouseId\":1,\"warehouseName\":\"中心应急仓库\",\"itemId\":1,\"itemName\":\"一次性医用口罩\",\"unit\":\"盒\",\"itemBatchId\":1,\"batchNo\":\"BATCH-202601\",\"expireDate\":\"2028-01-01\",\"qtyAllocated\":5}]},\"traceId\":\"fb48f8f3a078424194b5c60d75e4a61f\",\"timestamp\":\"2026-02-08T17:44:13.751033\"}', '2026-02-08 17:44:13');
INSERT INTO `sys_log` VALUES (35, NULL, 'wh01', '执行智能分配', 'com.bishe.emergency.controller.AllocationController.allocate()', '[7]', 47, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"id\":6,\"requestId\":7,\"status\":\"PLANNED\",\"totalDistanceKm\":0.3,\"createdAt\":\"2026-02-08T17:44:14\",\"items\":[{\"id\":6,\"warehouseId\":1,\"warehouseName\":\"中心应急仓库\",\"itemId\":1,\"itemName\":\"一次性医用口罩\",\"unit\":\"盒\",\"itemBatchId\":1,\"batchNo\":\"BATCH-202601\",\"expireDate\":\"2028-01-01\",\"qtyAllocated\":385}]},\"traceId\":\"81f5dc16599840f1a7a61b4012ecf348\",\"timestamp\":\"2026-02-08T17:44:14.9525767\"}', '2026-02-08 17:44:14');
INSERT INTO `sys_log` VALUES (36, NULL, 'wh01', '执行智能分配', 'com.bishe.emergency.controller.AllocationController.allocate()', '[9]', 33, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"id\":7,\"requestId\":9,\"status\":\"PLANNED\",\"totalDistanceKm\":0.52,\"createdAt\":\"2026-02-08T17:44:16\",\"items\":[{\"id\":7,\"warehouseId\":1,\"warehouseName\":\"中心应急仓库\",\"itemId\":1,\"itemName\":\"一次性医用口罩\",\"unit\":\"盒\",\"itemBatchId\":1,\"batchNo\":\"BATCH-202601\",\"expireDate\":\"2028-01-01\",\"qtyAllocated\":300}]},\"traceId\":\"3a2e6d7407f046629c9ad501241c0113\",\"timestamp\":\"2026-02-08T17:44:16.5000486\"}', '2026-02-08 17:44:16');
INSERT INTO `sys_log` VALUES (37, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[2,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 22, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"traceId\":\"f769a328f711426d97d096e4bda30e31\",\"timestamp\":\"2026-02-08T17:44:19.8143344\"}', '2026-02-08 17:44:19');
INSERT INTO `sys_log` VALUES (38, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[5,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 38, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"traceId\":\"f004821b88774a0ea2fe0feb31c6b986\",\"timestamp\":\"2026-02-08T17:44:20.2079\"}', '2026-02-08 17:44:20');
INSERT INTO `sys_log` VALUES (39, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[4,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 38, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"traceId\":\"9ceabf022cf043c2b00dafcbac2f3ca0\",\"timestamp\":\"2026-02-08T17:44:20.6044556\"}', '2026-02-08 17:44:20');
INSERT INTO `sys_log` VALUES (40, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[7,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 13, '0:0:0:0:0:0:0:1', 0, 'Stock not available', NULL, '2026-02-08 17:44:20');
INSERT INTO `sys_log` VALUES (41, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[7,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 12, '0:0:0:0:0:0:0:1', 0, 'Stock not available', NULL, '2026-02-08 17:44:21');
INSERT INTO `sys_log` VALUES (42, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[7,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 19, '0:0:0:0:0:0:0:1', 0, 'Stock not available', NULL, '2026-02-08 17:44:21');
INSERT INTO `sys_log` VALUES (43, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[9,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 22, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"traceId\":\"dce6647b54314333aca83881917223ed\",\"timestamp\":\"2026-02-08T17:44:22.3535819\"}', '2026-02-08 17:44:22');
INSERT INTO `sys_log` VALUES (44, NULL, 'wh01', '确认分配', 'com.bishe.emergency.controller.AllocationController.confirm()', '[7,{\"password\":\"$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e\",\"username\":\"wh01\",\"authorities\":[{\"authority\":\"ROLE_WAREHOUSE\"}],\"accountNonExpired\":true,\"accountNonLocked\":true,\"credentialsNonExpired\":true,\"enabled\":true}]', 17, '0:0:0:0:0:0:0:1', 0, 'Stock not available', NULL, '2026-02-08 17:44:23');
INSERT INTO `sys_log` VALUES (45, NULL, 'admin', 'Detect expiring stock', 'com.bishe.emergency.controller.WarningController.detectExpiring()', '[]', 10, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"scanCount\":0,\"outputCount\":0},\"traceId\":\"1502937ef8fc4e1ab78cb9658f4b94bc\",\"timestamp\":\"2026-02-08T17:45:59.1252689\"}', '2026-02-08 17:45:59');
INSERT INTO `sys_log` VALUES (46, NULL, 'admin', 'Detect low stock', 'com.bishe.emergency.controller.WarningController.detectLowStock()', '[]', 18, '0:0:0:0:0:0:0:1', 1, NULL, '{\"code\":\"200\",\"message\":\"操作成功\",\"data\":{\"scanCount\":1,\"outputCount\":1},\"traceId\":\"31147dc7c219499b9579b95f4666d4a4\",\"timestamp\":\"2026-02-08T17:46:00.2680955\"}', '2026-02-08 17:46:00');

-- ----------------------------
-- Table structure for sys_notification
-- ----------------------------
DROP TABLE IF EXISTS `sys_notification`;
CREATE TABLE `sys_notification`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `title` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '通知标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '通知内容',
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT 'SYSTEM' COMMENT '通知类型: SYSTEM/AUDIT/DELIVERY',
  `is_read` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否已读',
  `related_id` bigint NULL DEFAULT NULL COMMENT '关联业务ID',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_read`(`user_id` ASC, `is_read` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '站内通知表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_notification
-- ----------------------------
INSERT INTO `sys_notification` VALUES (1, 5, '配送已开始', '您的需求单 #1 的物资已开始配送，请注意查收', 'DELIVERY', 1, 1, '2026-02-07 17:38:45');
INSERT INTO `sys_notification` VALUES (2, 5, '配送已开始', '您的需求单 #1 的物资已开始配送，请注意查收', 'DELIVERY', 1, 1, '2026-02-07 18:02:56');
INSERT INTO `sys_notification` VALUES (3, 5, '配送已开始', '您的需求单 #1 的物资已开始配送，请注意查收', 'DELIVERY', 1, 1, '2026-02-07 18:07:29');
INSERT INTO `sys_notification` VALUES (4, 5, '配送已开始', '您的需求单 #1 的物资已开始配送，请注意查收', 'DELIVERY', 1, 1, '2026-02-07 18:15:31');
INSERT INTO `sys_notification` VALUES (5, 5, '配送已开始', '您的需求单 #1 的物资已开始配送，请注意查收', 'DELIVERY', 1, 1, '2026-02-07 18:35:26');
INSERT INTO `sys_notification` VALUES (6, 5, '配送已开始', '您的需求单 #1 的物资已开始配送，请注意查收', 'DELIVERY', 1, 1, '2026-02-07 18:40:29');
INSERT INTO `sys_notification` VALUES (7, 5, '需求审批通过', '您的需求单 #6 已审批通过，即将进入分配流程', 'REQUEST', 1, 6, '2026-02-07 19:55:07');
INSERT INTO `sys_notification` VALUES (8, 5, '物资分配成功', '您的需求单 #6 已完成物资分配，即将开始配送', 'ALLOCATION', 1, 6, '2026-02-07 19:55:25');
INSERT INTO `sys_notification` VALUES (9, 5, '物资拣货中', '您的需求单 #6 正在拣货，请耐心等待', 'REQUEST', 1, 6, '2026-02-07 19:55:25');
INSERT INTO `sys_notification` VALUES (10, 5, '配送已开始', '您的需求单 #6 的物资已开始配送，请注意查收', 'DELIVERY', 1, 6, '2026-02-07 19:59:52');
INSERT INTO `sys_notification` VALUES (11, 5, '物资已送达', '您的需求单 #6 的物资已送达，请尽快签收', 'DELIVERY', 1, 6, '2026-02-07 19:59:52');
INSERT INTO `sys_notification` VALUES (12, 5, '签收完成', '您的需求单 #6 已签收完成，感谢使用！', 'DELIVERY', 1, 6, '2026-02-07 20:00:00');
INSERT INTO `sys_notification` VALUES (13, 5, '物资已送达', '您的需求单 #1 的物资已送达，请尽快签收', 'DELIVERY', 1, 1, '2026-02-07 20:13:11');
INSERT INTO `sys_notification` VALUES (14, 5, '需求审批通过', '您的需求单 #5 已审批通过，即将进入分配流程', 'REQUEST', 1, 5, '2026-02-08 17:33:43');
INSERT INTO `sys_notification` VALUES (15, 5, '需求审批通过', '您的需求单 #2 已审批通过，即将进入分配流程', 'REQUEST', 1, 2, '2026-02-08 17:33:45');
INSERT INTO `sys_notification` VALUES (16, 5, '需求审批拒绝', '您的需求单 #3 未通过审批，请查看审批意见', 'REQUEST', 1, 3, '2026-02-08 17:33:51');
INSERT INTO `sys_notification` VALUES (17, 5, '需求审批通过', '您的需求单 #4 已审批通过，即将进入分配流程', 'REQUEST', 1, 4, '2026-02-08 17:34:16');
INSERT INTO `sys_notification` VALUES (18, 5, '需求审批通过', '您的需求单 #7 已审批通过，即将进入分配流程', 'REQUEST', 0, 7, '2026-02-08 17:35:10');
INSERT INTO `sys_notification` VALUES (19, 5, '需求审批通过', '您的需求单 #9 已审批通过，即将进入分配流程', 'REQUEST', 0, 9, '2026-02-08 17:42:28');
INSERT INTO `sys_notification` VALUES (20, 5, '需求审批拒绝', '您的需求单 #8 未通过审批，请查看审批意见', 'REQUEST', 0, 8, '2026-02-08 17:42:45');
INSERT INTO `sys_notification` VALUES (21, 5, '物资分配成功', '您的需求单 #2 已完成物资分配，即将开始配送', 'ALLOCATION', 0, 2, '2026-02-08 17:44:19');
INSERT INTO `sys_notification` VALUES (22, 5, '物资拣货中', '您的需求单 #2 正在拣货，请耐心等待', 'REQUEST', 0, 2, '2026-02-08 17:44:19');
INSERT INTO `sys_notification` VALUES (23, 5, '物资分配成功', '您的需求单 #5 已完成物资分配，即将开始配送', 'ALLOCATION', 0, 5, '2026-02-08 17:44:20');
INSERT INTO `sys_notification` VALUES (24, 5, '物资拣货中', '您的需求单 #5 正在拣货，请耐心等待', 'REQUEST', 0, 5, '2026-02-08 17:44:20');
INSERT INTO `sys_notification` VALUES (25, 5, '物资拣货中', '您的需求单 #4 正在拣货，请耐心等待', 'REQUEST', 0, 4, '2026-02-08 17:44:20');
INSERT INTO `sys_notification` VALUES (26, 5, '物资分配成功', '您的需求单 #4 已完成物资分配，即将开始配送', 'ALLOCATION', 0, 4, '2026-02-08 17:44:20');
INSERT INTO `sys_notification` VALUES (27, 5, '物资拣货中', '您的需求单 #9 正在拣货，请耐心等待', 'REQUEST', 0, 9, '2026-02-08 17:44:22');
INSERT INTO `sys_notification` VALUES (28, 5, '物资分配成功', '您的需求单 #9 已完成物资分配，即将开始配送', 'ALLOCATION', 0, 9, '2026-02-08 17:44:22');

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ADMIN/AUDITOR/WAREHOUSE/COURIER/REQUESTER',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '角色名称',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `code`(`code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统角色表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_role
-- ----------------------------
INSERT INTO `sys_role` VALUES (1, 'ADMIN', '系统管理员');
INSERT INTO `sys_role` VALUES (2, 'AUDITOR', '审批人');
INSERT INTO `sys_role` VALUES (3, 'WAREHOUSE', '仓库管理员');
INSERT INTO `sys_role` VALUES (4, 'COURIER', '配送员');
INSERT INTO `sys_role` VALUES (5, 'REQUESTER', '申领人');
INSERT INTO `sys_role` VALUES (6, 'AUDIO', '保洁员');

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `real_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e', '超级管理员', '18800000001', 1, '2026-01-25 21:54:53', '2026-02-01 00:21:56');
INSERT INTO `sys_user` VALUES (2, 'auditor01', '$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e', '审批老师-王', '18800000002', 1, '2026-01-25 21:54:53', '2026-02-01 00:21:56');
INSERT INTO `sys_user` VALUES (3, 'wh01', '$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e', '仓库经理-赵', '18800000004', 1, '2026-01-25 21:54:53', '2026-02-01 00:21:56');
INSERT INTO `sys_user` VALUES (4, 'courier01', '$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e', '配送员-小张', '18800000006', 1, '2026-01-25 21:54:53', '2026-02-01 00:21:56');
INSERT INTO `sys_user` VALUES (5, 'requester01', '$2a$10$jPL2r9wGiusIhHlsFg8M0.9r.94tzoFA9xBDF3sBSTj2FhS6V/M1e', '学生-张三', '18800000009', 1, '2026-01-25 21:54:53', '2026-02-01 00:21:56');
INSERT INTO `sys_user` VALUES (6, 'benuela', '$2a$10$Q4svLC5zD9gft/kFqICVjOENhYl5Yn984zNj.SEcQOUh3k/0B1Aey', '六月题库', '18637215849', 1, '2026-02-07 21:14:32', '2026-02-07 21:14:32');

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role`  (
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  PRIMARY KEY (`user_id`, `role_id`) USING BTREE,
  INDEX `fk_ur_role`(`role_id` ASC) USING BTREE,
  CONSTRAINT `fk_ur_role` FOREIGN KEY (`role_id`) REFERENCES `sys_role` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_ur_user` FOREIGN KEY (`user_id`) REFERENCES `sys_user` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户角色关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user_role
-- ----------------------------
INSERT INTO `sys_user_role` VALUES (1, 1);
INSERT INTO `sys_user_role` VALUES (6, 1);
INSERT INTO `sys_user_role` VALUES (2, 2);
INSERT INTO `sys_user_role` VALUES (3, 3);
INSERT INTO `sys_user_role` VALUES (4, 4);
INSERT INTO `sys_user_role` VALUES (5, 5);

-- ----------------------------
-- Table structure for warehouse
-- ----------------------------
DROP TABLE IF EXISTS `warehouse`;
CREATE TABLE `warehouse`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `location_id` bigint NOT NULL,
  `contact_name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `contact_phone` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_wh_loc`(`location_id` ASC) USING BTREE,
  CONSTRAINT `fk_wh_loc` FOREIGN KEY (`location_id`) REFERENCES `location` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '仓库表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of warehouse
-- ----------------------------
INSERT INTO `warehouse` VALUES (1, '中心应急仓库', 1, '赵经理', '18800000004', 1, '2026-01-25 21:54:53');

-- ----------------------------
-- Table structure for warning
-- ----------------------------
DROP TABLE IF EXISTS `warning`;
CREATE TABLE `warning`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `type` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'LOW_STOCK/EXPIRE_SOON',
  `level` tinyint NOT NULL DEFAULT 2 COMMENT '1高 2中 3低',
  `warehouse_id` bigint NULL DEFAULT NULL,
  `item_id` bigint NULL DEFAULT NULL,
  `item_batch_id` bigint NULL DEFAULT NULL,
  `message` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'OPEN' COMMENT 'OPEN/RESOLVED',
  `uniq_key` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '去重key',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `resolved_at` datetime NULL DEFAULT NULL,
  `resolved_by` bigint NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_warn_open`(`uniq_key` ASC, `status` ASC) USING BTREE,
  INDEX `fk_warn_wh`(`warehouse_id` ASC) USING BTREE,
  INDEX `fk_warn_item`(`item_id` ASC) USING BTREE,
  INDEX `fk_warn_batch`(`item_batch_id` ASC) USING BTREE,
  INDEX `idx_warn_status`(`status` ASC, `type` ASC, `created_at` ASC) USING BTREE,
  CONSTRAINT `fk_warn_batch` FOREIGN KEY (`item_batch_id`) REFERENCES `item_batch` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_warn_item` FOREIGN KEY (`item_id`) REFERENCES `item` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_warn_wh` FOREIGN KEY (`warehouse_id`) REFERENCES `warehouse` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '预警表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of warning
-- ----------------------------
INSERT INTO `warning` VALUES (1, 'LOW_STOCK', 2, 1, 1, NULL, 'Item [一次性医用口罩] available 70 below safety 100', 'OPEN', 'LOW_STOCK_1_1', '2026-02-08 17:46:00', NULL, NULL);

SET FOREIGN_KEY_CHECKS = 1;
