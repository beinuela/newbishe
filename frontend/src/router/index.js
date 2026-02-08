import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../stores/user'

// 路由配置
const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue'),
        meta: { requiresAuth: false }
    },
    {
        path: '/',
        component: () => import('../views/Layout.vue'),
        meta: { requiresAuth: true },
        children: [
            {
                path: '',
                redirect: '/dashboard'
            },
            {
                path: 'dashboard',
                name: 'Dashboard',
                component: () => import('../views/Dashboard.vue'),
                meta: { title: '首页' }
            },
            // 申领人路由
            {
                path: 'request/create',
                name: 'RequestCreate',
                component: () => import('../views/request/RequestCreate.vue'),
                meta: { title: '创建需求', roles: ['REQUESTER'] }
            },
            {
                path: 'request/mine',
                name: 'RequestMine',
                component: () => import('../views/request/RequestMine.vue'),
                meta: { title: '我的需求', roles: ['REQUESTER'] }
            },
            {
                path: 'request/:id',
                name: 'RequestDetail',
                component: () => import('../views/request/RequestDetail.vue'),
                meta: { title: '需求详情' }
            },
            // 审批人路由
            {
                path: 'audit/todo',
                name: 'AuditTodo',
                component: () => import('../views/audit/AuditTodo.vue'),
                meta: { title: '待审批', roles: ['AUDITOR'] }
            },
            // 仓库管理员路由
            {
                path: 'warehouse/stock',
                name: 'StockList',
                component: () => import('../views/warehouse/StockList.vue'),
                meta: { title: '库存查询', roles: ['WAREHOUSE', 'ADMIN'] }
            },
            {
                path: 'warehouse/inbound',
                name: 'StockInbound',
                component: () => import('../views/warehouse/StockInbound.vue'),
                meta: { title: '入库操作', roles: ['WAREHOUSE'] }
            },
            {
                path: 'warehouse/allocation',
                name: 'Allocation',
                component: () => import('../views/warehouse/Allocation.vue'),
                meta: { title: '智能分配', roles: ['WAREHOUSE', 'ADMIN'] }
            },
            // 配送员路由
            {
                path: 'delivery/tasks',
                name: 'DeliveryTasks',
                component: () => import('../views/delivery/DeliveryTasks.vue'),
                meta: { title: '配送任务', roles: ['COURIER', 'WAREHOUSE', 'ADMIN'] }
            },
            // 管理员路由
            {
                path: 'warning',
                name: 'Warning',
                component: () => import('../views/Warning.vue'),
                meta: { title: '预警中心', roles: ['WAREHOUSE', 'ADMIN'] }
            },
            {
                path: 'report',
                name: 'Report',
                component: () => import('../views/Report.vue'),
                meta: { title: '报表看板', roles: ['ADMIN'] }
            },
            {
                path: 'admin/users',
                name: 'UserManagement',
                component: () => import('../views/admin/UserManagement.vue'),
                meta: { title: '用户管理', roles: ['ADMIN'] }
            },
            {
                path: 'admin/warehouses',
                name: 'WarehouseManagement',
                component: () => import('../views/admin/WarehouseManagement.vue'),
                meta: { title: '仓库管理', roles: ['ADMIN'] }
            },
            {
                path: 'admin/items',
                name: 'ItemManagement',
                component: () => import('../views/admin/ItemManagement.vue'),
                meta: { title: '物资管理', roles: ['ADMIN'] }
            },
            {
                path: 'admin/roles',
                name: 'RoleManagement',
                component: () => import('../views/admin/RoleManagement.vue'),
                meta: { title: '角色管理', roles: ['ADMIN'] }
            },
            {
                path: 'admin/logs',
                name: 'LogManagement',
                component: () => import('../views/admin/LogManagement.vue'),
                meta: { title: '操作日志', roles: ['ADMIN'] }
            },
            {
                path: 'admin/tools',
                name: 'AdminTools',
                component: () => import('../views/admin/Tools.vue'),
                meta: { title: '运维工具', roles: ['ADMIN'] }
            },
            {
                path: 'admin/jobs',
                name: 'AdminJobs',
                component: () => import('../views/admin/JobRuns.vue'),
                meta: { title: '任务运行日志', roles: ['ADMIN'] }
            },
            // 个人中心
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('../views/Profile.vue'),
                meta: { title: '个人中心' }
            }
        ]
    },
    {
        path: '/:pathMatch(.*)*',
        redirect: '/login'
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach(async (to, from, next) => {
    const userStore = useUserStore()
    const token = localStorage.getItem('token')

    // 不需要认证的页面（登录页）
    if (to.meta.requiresAuth === false) {
        if (token) {
            // 有token时，尝试验证是否有效
            if (!userStore.userId) {
                try {
                    await userStore.fetchUserInfo()
                    next('/dashboard')
                } catch (e) {
                    // token无效，清除并留在登录页
                    userStore.logout()
                    next()
                }
            } else {
                next('/dashboard')
            }
        } else {
            next()
        }
        return
    }

    // 需要认证的页面
    if (!token) {
        next('/login')
        return
    }

    // 验证token并获取用户信息
    if (!userStore.userId) {
        try {
            await userStore.fetchUserInfo()
        } catch (e) {
            // token无效，清除并重定向到登录页
            userStore.logout()
            next('/login')
            return
        }
    }

    // 检查角色权限
    const requiredRoles = to.meta.roles
    if (requiredRoles && requiredRoles.length > 0) {
        const userRoles = userStore.roles || []
        const hasRole = requiredRoles.some(role => userRoles.includes(role))
        if (!hasRole) {
            next('/dashboard')
            return
        }
    }

    next()
})

export default router
