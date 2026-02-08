<template>
  <div class="layout">
    <el-container>
      <!-- 现代侧边栏 -->
      <el-aside :width="isCollapse ? '64px' : '240px'" class="modern-aside">
        <!-- Logo区域 -->
        <div class="logo-section" :class="{ collapsed: isCollapse }">
          <div class="logo-icon">
            <el-icon :size="28"><IconMenu /></el-icon>
          </div>
          <transition name="fade">
            <span v-if="!isCollapse" class="logo-text">应急物资系统</span>
          </transition>
        </div>

        <!-- 导航菜单 -->
        <el-scrollbar class="menu-scrollbar">
          <el-menu
            :default-active="activeMenu"
            :collapse="isCollapse"
            router
            :unique-opened="true"
            class="modern-menu"
          >
            <el-menu-item index="/dashboard">
              <el-icon><HomeFilled /></el-icon>
              <span>首页</span>
            </el-menu-item>

            <!-- 申领人菜单 -->
            <el-sub-menu index="request" v-if="userStore.isRequester">
              <template #title>
                <el-icon><Document /></el-icon>
                <span>需求管理</span>
              </template>
              <el-menu-item index="/request/create">创建需求</el-menu-item>
              <el-menu-item index="/request/mine">我的需求</el-menu-item>
            </el-sub-menu>

            <!-- 审批人菜单 -->
            <el-menu-item index="/audit/todo" v-if="userStore.isAuditor">
              <el-icon><Check /></el-icon>
              <span>待审批</span>
            </el-menu-item>

            <!-- 仓库管理员菜单 -->
            <el-sub-menu index="warehouse" v-if="userStore.isWarehouse || userStore.isAdmin">
              <template #title>
                <el-icon><Box /></el-icon>
                <span>仓库管理</span>
              </template>
              <el-menu-item index="/warehouse/stock">库存查询</el-menu-item>
              <el-menu-item index="/warehouse/inbound" v-if="userStore.isWarehouse">入库操作</el-menu-item>
              <el-menu-item index="/warehouse/allocation" v-if="userStore.isWarehouse || userStore.isAdmin">智能分配</el-menu-item>
            </el-sub-menu>

            <!-- 配送员菜单 -->
            <el-menu-item index="/delivery/tasks" v-if="userStore.isCourier || userStore.isWarehouse || userStore.isAdmin">
              <el-icon><Van /></el-icon>
              <span>配送任务</span>
            </el-menu-item>

            <!-- 管理员菜单 -->
            <el-menu-item index="/warning" v-if="userStore.isWarehouse || userStore.isAdmin">
              <el-icon><Warning /></el-icon>
              <span>预警中心</span>
            </el-menu-item>

            <el-menu-item index="/report" v-if="userStore.isAdmin">
              <el-icon><DataAnalysis /></el-icon>
              <span>报表看板</span>
            </el-menu-item>

            <!-- 系统管理菜单 -->
            <el-sub-menu index="admin" v-if="userStore.isAdmin">
              <template #title>
                <el-icon><Setting /></el-icon>
                <span>系统管理</span>
              </template>
              <el-menu-item index="/admin/users">用户管理</el-menu-item>
              <el-menu-item index="/admin/roles">角色管理</el-menu-item>
              <el-menu-item index="/admin/warehouses">仓库管理</el-menu-item>
              <el-menu-item index="/admin/items">物资管理</el-menu-item>
              <el-menu-item index="/admin/logs">操作日志</el-menu-item>
              <el-menu-item index="/admin/tools">运维工具</el-menu-item>
              <el-menu-item index="/admin/jobs">任务日志</el-menu-item>
            </el-sub-menu>
          </el-menu>
        </el-scrollbar>
      </el-aside>

      <el-container>
        <!-- 现代顶栏 -->
        <el-header class="modern-header">
          <div class="header-left">
            <el-icon class="collapse-btn" @click="isCollapse = !isCollapse" :size="20">
              <Expand v-if="isCollapse" />
              <Fold v-else />
            </el-icon>
            <el-breadcrumb separator="/" class="breadcrumb">
              <el-breadcrumb-item :to="{ path: '/' }">
                <el-icon><HomeFilled /></el-icon>
                首页
              </el-breadcrumb-item>
              <el-breadcrumb-item v-if="$route.meta.title">{{ $route.meta.title }}</el-breadcrumb-item>
            </el-breadcrumb>
          </div>

          <div class="header-right">
            <!-- 暗黑模式切换 -->
            <el-tooltip content="主题切换" placement="bottom">
              <div class="theme-toggle" @click="toggleDarkMode">
                <el-icon v-if="isDark"><Moon /></el-icon>
                <el-icon v-else><Sunny /></el-icon>
              </div>
            </el-tooltip>

            <!-- 通知铃铛 -->
            <el-popover placement="bottom" :width="360" trigger="click">
              <template #reference>
                <div class="notification-trigger">
                  <el-badge :value="unreadCount" :hidden="unreadCount === 0">
                    <el-icon :size="20"><Bell /></el-icon>
                  </el-badge>
                </div>
              </template>
              <div class="notification-panel">
                <div class="notification-header">
                  <span>消息通知</span>
                  <el-button link type="primary" @click="handleMarkAllRead" v-if="unreadCount > 0">
                    全部已读
                  </el-button>
                </div>
                <el-scrollbar max-height="400px">
                  <div v-if="notifications.length === 0" class="no-notification">
                    <el-icon :size="48"><BellFilled /></el-icon>
                    <p>暂无新通知</p>
                  </div>
                  <div v-else v-for="n in notifications" :key="n.id" 
                       class="notification-item" 
                       :class="{ unread: !n.isRead }" 
                       @click="handleNotificationClick(n)">
                    <div class="notification-dot" v-if="!n.isRead"></div>
                    <div class="notification-content">
                      <div class="notification-title">{{ n.title }}</div>
                      <div class="notification-text">{{ n.content }}</div>
                      <div class="notification-time">{{ n.createdAt }}</div>
                    </div>
                  </div>
                </el-scrollbar>
              </div>
            </el-popover>

            <!-- 用户信息 -->
            <el-dropdown>
              <div class="user-info">
                <el-avatar :size="36" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                  {{ userStore.realName?.charAt(0) }}
                </el-avatar>
                <span class="username">{{ userStore.realName }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item disabled>
                    <div style="display: flex; gap: 4px; flex-wrap: wrap;">
                      <el-tag size="small" v-for="role in userStore.roles" :key="role">
                        {{ getRoleName(role) }}
                      </el-tag>
                    </div>
                  </el-dropdown-item>
                  <el-dropdown-item divided @click="goProfile">
                    <el-icon><User /></el-icon> 个人中心
                  </el-dropdown-item>
                  <el-dropdown-item @click="handleLogout">
                    <el-icon><SwitchButton /></el-icon> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>

        <!-- 主内容区 -->
        <el-main class="modern-main">
          <router-view v-slot="{ Component }">
            <transition name="fade-transform" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { useDictStore } from '../stores/dict'
import { 
  Bell, BellFilled, Moon, Sunny, Menu as IconMenu, HomeFilled, Document, Check, Box, Van, Warning, 
  DataAnalysis, Setting, User, SwitchButton, Expand, Fold 
} from '@element-plus/icons-vue'
import { getNotifications, getUnreadCount, markAsRead, markAllAsRead } from '../api/notification'
import request from '../utils/request'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const dictStore = useDictStore()
const isCollapse = ref(false)
const activeMenu = computed(() => route.path)
const roleNameMap = ref({
  ADMIN: '管理员',
  AUDITOR: '审批员',
  WAREHOUSE: '仓库管理员',
  COURIER: '配送员',
  REQUESTER: '申领人'
})

const notifications = ref([])
const unreadCount = ref(0)
const isDark = ref(localStorage.getItem('theme') === 'dark')

const getRoleName = (role) => roleNameMap.value[role] || role

const toggleDarkMode = () => {
  isDark.value = !isDark.value
  if (isDark.value) {
    document.documentElement.classList.add('dark')
    localStorage.setItem('theme', 'dark')
  } else {
    document.documentElement.classList.remove('dark')
    localStorage.setItem('theme', 'light')
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const goProfile = () => {
  router.push('/profile')
}

const fetchNotifications = async () => {
  try {
    const [notifyRes, countRes] = await Promise.all([
      getNotifications(1, 10),
      getUnreadCount()
    ])
    notifications.value = notifyRes.data?.list || []
    unreadCount.value = countRes.data?.count || 0
  } catch (e) {
    console.error('Failed to load notifications', e)
  }
}

const handleNotificationClick = async (n) => {
  if (!n.isRead) {
    await markAsRead(n.id)
    n.isRead = true
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  }
}

const handleMarkAllRead = async () => {
  await markAllAsRead()
  notifications.value.forEach(n => n.isRead = true)
  unreadCount.value = 0
}

onMounted(async () => {
  if (!userStore.userId) {
    await userStore.fetchUserInfo()
  }

  if (userStore.isAdmin) {
    try {
      const res = await request.get('/admin/roles/list', { params: { pageNum: 1, pageSize: 200 } })
      const mapping = { ...roleNameMap.value }
      const roleList = res.data?.list || []
      if (Array.isArray(roleList)) {
        roleList.forEach(r => {
          mapping[r.code] = r.name
        })
      }
      roleNameMap.value = mapping
    } catch (e) {
      console.error('Failed to load roles', e)
    }
  }

  fetchNotifications()
  dictStore.loadDicts().catch(() => {})
  
  if (isDark.value) {
    document.documentElement.classList.add('dark')
  }
})
</script>

<style scoped>
.layout {
  height: 100vh;
  overflow: hidden;
}

/* 现代侧边栏 */
.modern-aside {
  background: var(--glass-bg-white) !important;
  backdrop-filter: var(--glass-blur);
  -webkit-backdrop-filter: var(--glass-blur);
  transition: width var(--duration-normal) var(--ease-in-out);
  border-right: 1px solid var(--glass-border);
  position: relative;
  z-index: 100;
  margin: var(--spacing-md);
  height: calc(100vh - var(--spacing-xl));
  border-radius: var(--radius-2xl);
  box-shadow: var(--shadow-glass);
}

.logo-section {
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--spacing-md);
  padding: 0 var(--spacing-md);
  border-bottom: 1px solid var(--glass-border);
}

.logo-icon {
  width: 42px;
  height: 42px;
  background: var(--gradient-primary);
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
  box-shadow: var(--shadow-primary);
}

.logo-text {
  color: var(--text-primary);
  font-size: var(--font-size-lg);
  font-weight: var(--font-weight-bold);
  white-space: nowrap;
  letter-spacing: 1px;
}

.menu-scrollbar {
  height: calc(100vh - 120px);
  padding: 0 var(--spacing-xs);
}

.modern-menu {
  border-right: none;
  background: transparent !important;
}

:deep(.modern-menu .el-menu-item),
:deep(.modern-menu .el-sub-menu__title) {
  height: 50px;
  line-height: 50px;
  color: var(--text-secondary);
  border-radius: var(--radius-lg);
  margin: 4px var(--spacing-sm);
  padding-left: 20px !important;
  transition: all var(--duration-normal);
}

:deep(.modern-menu .el-menu-item:hover),
:deep(.modern-menu .el-sub-menu__title:hover) {
  background: rgba(59, 130, 246, 0.1) !important;
  color: var(--color-primary);
}

:deep(.modern-menu .el-menu-item.is-active) {
  background: var(--gradient-primary) !important;
  color: white !important;
  box-shadow: var(--shadow-primary);
}

:deep(.modern-menu .el-sub-menu.is-active > .el-sub-menu__title) {
  color: var(--color-primary);
  font-weight: var(--font-weight-bold);
}

:deep(.modern-menu .el-icon) {
  color: inherit;
  font-size: 18px;
}

/* 现代顶栏 */
.modern-header {
  height: 64px;
  background: transparent;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--spacing-xl);
  position: relative;
  z-index: 99;
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--spacing-lg);
  background: var(--glass-bg-white);
  padding: 8px 16px;
  border-radius: var(--radius-full);
  backdrop-filter: blur(8px);
  border: 1px solid var(--glass-border);
  box-shadow: var(--shadow-sm);
}

.collapse-btn {
  cursor: pointer;
  color: var(--text-secondary);
  transition: all var(--duration-fast);
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
}

.collapse-btn:hover {
  color: var(--color-primary);
  background: rgba(59, 130, 246, 0.1);
}

.breadcrumb {
  font-size: var(--font-size-sm);
}

:deep(.breadcrumb .el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: var(--text-primary);
  font-weight: var(--font-weight-bold);
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
  background: var(--glass-bg-white);
  padding: 6px 16px;
  border-radius: var(--radius-full);
  backdrop-filter: blur(8px);
  border: 1px solid var(--glass-border);
  box-shadow: var(--shadow-sm);
}

.theme-toggle, .notification-trigger {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  cursor: pointer;
  color: var(--text-secondary);
  transition: all var(--duration-fast);
}

.theme-toggle:hover, .notification-trigger:hover {
  background: rgba(59, 130, 246, 0.1);
  color: var(--color-primary);
}

.user-info {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
  cursor: pointer;
  padding: 4px 8px;
  border-radius: var(--radius-full);
  transition: all var(--duration-fast);
}

.user-info:hover {
  background: rgba(59, 130, 246, 0.1);
}

.username {
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  font-weight: var(--font-weight-medium);
}

/* 通知面板 */
.notification-panel {
  padding: 0;
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-gray-200);
  font-weight: var(--font-weight-semibold);
  color: var(--text-primary);
}

.notification-item {
  display: flex;
  gap: var(--spacing-md);
  padding: var(--spacing-md) var(--spacing-lg);
  border-bottom: 1px solid var(--color-gray-100);
  cursor: pointer;
  transition: background var(--duration-fast);
  position: relative;
}

.notification-item:hover {
  background: var(--color-gray-50);
}

.notification-item.unread {
  background: rgba(102, 126, 234, 0.05);
}

.notification-dot {
  position: absolute;
  left: 8px;
  top: 50%;
  transform: translateY(-50%);
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--color-primary);
  animation: pulse 2s ease-in-out infinite;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-weight: var(--font-weight-medium);
  font-size: var(--font-size-sm);
  color: var(--text-primary);
  margin-bottom: 4px;
}

.notification-text {
  font-size: 12px;
  color: var(--text-secondary);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}

.notification-time {
  font-size: 11px;
  color: var(--text-tertiary);
}

.no-notification {
  text-align: center;
  padding: var(--spacing-3xl) var(--spacing-lg);
  color: var(--text-tertiary);
}

.no-notification .el-icon {
  color: var(--color-gray-300);
  margin-bottom: var(--spacing-md);
}

.no-notification p {
  font-size: var(--font-size-sm);
}

/* 主内容区 */
.modern-main {
  background: var(--gradient-bg-light);
  padding: 0;
  overflow-y: auto;
  height: calc(100vh - 64px);
}

/* 页面过渡动画 */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all var(--duration-normal) var(--ease-in-out);
}

.fade-transform-enter-from {
  opacity: 0;
  transform: translateY(10px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

/* Fade动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity var(--duration-fast);
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .username {
    display: none;
  }
  
  .breadcrumb {
    display: none;
  }
}
</style>
