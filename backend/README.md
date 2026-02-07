# 校园应急物资智能管理系统设计与实现

## 后端服务

基于Spring Boot 2.7 + MyBatis + MySQL构建的校园应急物资智能管理系统后端服务。

## 技术栈

- Spring Boot 2.7
- Spring Security + JWT
- MyBatis 3
- MySQL 8.0

## 核心功能

- 用户认证与权限管理
- 需求管理与审批流程
- 智能分配算法（多仓+距离优先+FEFO）
- 配送管理与配送员推荐
- 库存管理（入库/出库/预占/释放）
- 预警系统（低库存/临期/需求激增）
- 统计报表与Baseline对比评估

## 启动命令

```bash
mvn spring-boot:run
```

## API文档

- POST /api/auth/login - 登录
- GET /api/me - 获取当前用户
- POST /api/requests - 创建需求
- POST /api/allocations/requests/{id}/allocate - 智能分配
- GET /api/deliveries/{id}/recommend-couriers - 推荐配送员
- GET /api/statistics/* - 统计接口
- GET /api/warnings - 预警列表
- POST /api/evaluations/compare - 算法对比
