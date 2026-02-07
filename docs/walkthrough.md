# 应急物资管理系统 - 项目完成总结

## 项目结构

```
d:\Antigravity\newbishe\
├── sql/                           # 数据库脚本
│   ├── schema.sql                 # 建表（8张表+索引）
│   └── init-data.sql              # 初始化数据
├── backend/                       # SpringBoot 后端
│   ├── pom.xml
│   └── src/main/java/com/bishe/emergency/
│       ├── config/                # Security配置
│       ├── security/              # JWT认证
│       ├── controller/            # 6个控制器
│       ├── service/impl/          # 5个服务实现
│       ├── mapper/                # 8个Mapper
│       ├── domain/                # 实体/DTO/VO
│       ├── algorithm/             # 距离计算
│       └── common/                # 通用类
└── frontend/                      # Vue3 前端
    └── src/
        ├── router/                # 路由+权限守卫
        ├── stores/                # Pinia状态
        ├── api/                   # API接口
        └── views/                 # 12个页面
```

---

## 启动步骤

### 1. 数据库初始化

```sql
-- 在 MySQL 中执行
source d:/Antigravity/newbishe/sql/schema.sql
source d:/Antigravity/newbishe/sql/init-data.sql
```

### 2. 启动后端

```bash
cd d:/Antigravity/newbishe/backend
mvn spring-boot:run
# 启动在 http://localhost:8080
```

### 3. 启动前端

```bash
cd d:/Antigravity/newbishe/frontend
npm run dev
# 启动在 http://localhost:5173
```

---

## 演示账号

| 用户名 | 密码 | 角色 | 功能 |
|--------|------|------|------|
| admin | 123456 | 管理员 | 全部功能 |
| auditor | 123456 | 审批人 | 审批需求 |
| wh | 123456 | 仓库管理员 | 库存/分配/出库 |
| courier | 123456 | 配送员 | 配送任务 |
| requester | 123456 | 申领人 | 提交需求/签收 |

---

## 核心功能

### ✅ 智能分配算法

- **近仓库优先**：按 Haversine 距离排序
- **临期优先 (FEFO)**：按批次有效期排序
- **贪心分配**：遍历仓库逐个分配

### ✅ 库存并发控制

```sql
UPDATE stock SET qty_available = qty_available - ?
WHERE id = ? AND qty_available >= ?
-- 影响行数=0 则抛异常回滚
```

### ✅ 状态机校验

- 每个操作校验当前状态是否合法
- 幂等性：重复操作返回成功不重复扣减

### ✅ 权限控制

- Spring Security + JWT
- @PreAuthorize 接口级权限
- 前端路由守卫 + 菜单动态显示

---

## 完整业务流程

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   申领人     │────▶│   审批人     │────▶│ 仓库管理员   │
│  创建需求    │     │  审批通过    │     │  智能分配    │
│  提交需求    │     │             │     │  确认分配    │
└─────────────┘     └─────────────┘     │  生成配送    │
                                        └──────┬──────┘
                                               │
┌─────────────┐     ┌─────────────┐            │
│   申领人     │◀────│   配送员     │◀───────────┘
│    签收     │     │  开始配送    │
│    完成     │     │    送达     │
└─────────────┘     └─────────────┘
```

---

## 前端页面清单

| 页面 | 路径 | 角色 |
|------|------|------|
| 登录 | /login | 全部 |
| 首页 | /dashboard | 全部 |
| 创建需求 | /request/create | REQUESTER |
| 我的需求 | /request/mine | REQUESTER |
| 需求详情 | /request/:id | 全部 |
| 待审批 | /audit/todo | AUDITOR |
| 库存查询 | /warehouse/stock | WAREHOUSE |
| 入库操作 | /warehouse/inbound | WAREHOUSE |
| 智能分配 | /warehouse/allocation | WAREHOUSE |
| 配送任务 | /delivery/tasks | COURIER |
| 预警中心 | /warning | ADMIN/WAREHOUSE |
| 报表看板 | /report | ADMIN |
