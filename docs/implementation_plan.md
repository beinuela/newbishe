# 应急物资管理系统 - 实现计划

## 技术栈

| 层次 | 技术 | 说明 |
|------|------|------|
| 后端 | SpringBoot 2.7 + Spring Security + JWT | 接口级权限 |
| 持久层 | MyBatis + MySQL 8.0 | 驼峰映射 |
| 前端 | Vue 3 + Vite + Element Plus + ECharts | 动态菜单 |

---

## 一、认证与权限规范

### 1.1 角色前缀规则
- 数据库存储：`ADMIN`, `AUDITOR`, `WAREHOUSE`, `COURIER`, `REQUESTER`
- 加载时转换：自动加前缀 → `ROLE_ADMIN`, `ROLE_AUDITOR`...
- 使用方式：`@PreAuthorize("hasRole('AUDITOR')")`

### 1.2 Security配置
- `POST /api/auth/login`：`permitAll()`
- 其他 `/api/**`：认证后访问
- CSRF：禁用（JWT 无状态）
- CORS：开启（允许前端端口）
- Session：`STATELESS`

### 1.3 JWT约定

| 项 | 值 |
|----|-----|
| Header | `Authorization: Bearer <token>` |
| 过期 | 24小时 |
| 密钥 | `application.yml: jwt.secret` |
| 401 | token过期/无效 |
| 403 | 角色不匹配 |

---

## 二、库存扣减规范

### 2.1 流程

| 操作 | 动作 | 流水类型 |
|------|------|----------|
| allocate | 只生成 allocation (不动库存) | - |
| confirm | `qty_available -= x`, `qty_reserved += x` | RESERVE |
| outbound | `qty_reserved -= x` | OUT |
| release | `qty_reserved -= x`, `qty_available += x` | RELEASE |

### 2.2 并发控制（条件更新）

```sql
UPDATE stock 
SET qty_available = qty_available - #{qty},
    qty_reserved = qty_reserved + #{qty}
WHERE id = #{id} AND qty_available >= #{qty}
-- 影响行数=0 → 抛 BIZ_4002 库存不足
```

---

## 三、状态机流转

| 接口 | 角色 | 前置状态 | 后置状态 |
|------|------|----------|----------|
| submit | REQUESTER | DRAFT | SUBMITTED |
| audit approve | AUDITOR | SUBMITTED | APPROVED |
| audit reject | AUDITOR | SUBMITTED | REJECTED |
| allocate | WAREHOUSE | APPROVED | ALLOCATED |
| confirm | WAREHOUSE | ALLOCATED | PICKING |
| delivery start | COURIER | PICKING | DELIVERING |
| delivery finish | COURIER | DELIVERING | DELIVERED |
| sign | REQUESTER | DELIVERED | CLOSED |

---

## 四、错误码

| 码 | 说明 |
|----|------|
| AUTH_401 | 未登录/Token失效 |
| AUTH_403 | 无权限 |
| BIZ_4001 | 状态非法 |
| BIZ_4002 | 库存不足 |
| BIZ_4003 | 重复操作 |
| BIZ_4004 | 参数校验失败 |
| SYS_500 | 系统异常 |

---

## 五、权限矩阵

| 模块 | API | 角色 |
|------|-----|------|
| 认证 | `POST /api/auth/login`, `GET /api/me` | 全部 |
| 需求 | `POST /api/requests`, `GET /api/requests/mine` | REQUESTER |
| 审批 | `GET /api/audit/todo`, `POST /api/audit/requests/{id}` | AUDITOR |
| 仓库 | `GET /api/stock/list`, `POST /api/stock/inbound` | WAREHOUSE |
| 分配 | `POST /api/allocations/requests/{id}/allocate` | WAREHOUSE |
| 配送 | `POST /api/deliveries/{id}/start` | COURIER |
| 预警 | `GET /api/warnings` | ADMIN/WAREHOUSE |

---

## 六、报表口径

| 指标 | 公式 |
|------|------|
| 满足率 | `delivered / requested` |
| 配送耗时 | `finish_time - start_time` |
| 库存可用 | `SUM(qty_available)` |
| 库存预占 | `SUM(qty_reserved)` |
