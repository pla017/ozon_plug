<template>
  <div class="notification-center">
    <!-- 通知触发按钮 -->
    <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
      <el-button 
        circle 
        :type="hasUnread ? 'primary' : 'default'"
        @click="togglePanel"
        class="notification-trigger"
      >
        <el-icon><Bell /></el-icon>
      </el-button>
    </el-badge>

    <!-- 通知面板 -->
    <el-drawer
      v-model="panelVisible"
      title="通知中心"
      direction="rtl"
      size="400px"
      class="notification-drawer"
    >
      <template #header>
        <div class="drawer-header">
          <span>通知中心</span>
          <div class="header-actions">
            <el-button 
              v-if="hasUnread" 
              size="small" 
              type="primary" 
              text 
              @click="markAllAsRead"
            >
              全部已读
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              text 
              @click="clearAll"
            >
              清空
            </el-button>
          </div>
        </div>
      </template>

      <!-- 通知过滤器 -->
      <div class="notification-filters">
        <el-radio-group v-model="activeFilter" size="small">
          <el-radio-button value="all">全部</el-radio-button>
          <el-radio-button value="unread">未读</el-radio-button>
          <el-radio-button value="system">系统</el-radio-button>
          <el-radio-button value="business">业务</el-radio-button>
        </el-radio-group>
      </div>

      <!-- 通知列表 -->
      <div class="notifications-list">
        <div 
          v-for="notification in filteredNotifications" 
          :key="notification.id"
          :class="['notification-item', { 'unread': !notification.read }]"
          @click="markAsRead(notification.id)"
        >
          <div class="notification-icon">
            <el-icon 
              :class="getIconClass(notification.type)"
              :color="getIconColor(notification.type)"
            >
              <component :is="getIconComponent(notification.type)" />
            </el-icon>
          </div>
          
          <div class="notification-content">
            <div class="notification-title">{{ notification.title }}</div>
            <div class="notification-message">{{ notification.message }}</div>
            <div class="notification-meta">
              <span class="notification-time">{{ formatTime(notification.timestamp) }}</span>
              <el-tag 
                :type="getTypeColor(notification.type)" 
                size="small"
                class="notification-tag"
              >
                {{ getTypeText(notification.type) }}
              </el-tag>
            </div>
          </div>

          <div class="notification-actions">
            <el-button 
              v-if="notification.actionable"
              size="small" 
              type="primary" 
              text
              @click.stop="handleAction(notification)"
            >
              处理
            </el-button>
            <el-button 
              size="small" 
              type="danger" 
              text
              @click.stop="removeNotification(notification.id)"
            >
              删除
            </el-button>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-if="filteredNotifications.length === 0" class="empty-state">
          <el-icon size="48" color="#c0c4cc"><BellSlash /></el-icon>
          <p>暂无通知</p>
        </div>
      </div>
    </el-drawer>

    <!-- 浮动通知 -->
    <transition-group name="toast" tag="div" class="toast-container">
      <div
        v-for="toast in activeToasts"
        :key="toast.id"
        :class="['toast-notification', `toast-${toast.type}`]"
      >
        <el-icon class="toast-icon">
          <component :is="getIconComponent(toast.type)" />
        </el-icon>
        <div class="toast-content">
          <div class="toast-title">{{ toast.title }}</div>
          <div class="toast-message">{{ toast.message }}</div>
        </div>
        <el-button 
          size="small" 
          text 
          @click="dismissToast(toast.id)"
          class="toast-close"
        >
          <el-icon><Close /></el-icon>
        </el-button>
      </div>
    </transition-group>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { 
  Bell, 
  BellSlash, 
  Close, 
  InfoFilled, 
  SuccessFilled, 
  WarningFilled, 
  CircleCloseFilled 
} from '@element-plus/icons-vue'

interface Notification {
  id: string
  type: 'info' | 'success' | 'warning' | 'error'
  category: 'system' | 'business'
  title: string
  message: string
  timestamp: Date
  read: boolean
  actionable?: boolean
  persistent?: boolean
}

interface ToastNotification extends Notification {
  duration?: number
}

// 响应式数据
const panelVisible = ref(false)
const activeFilter = ref<'all' | 'unread' | 'system' | 'business'>('all')
const notifications = ref<Notification[]>([])
const activeToasts = ref<ToastNotification[]>([])

// 计算属性
const unreadCount = computed(() => 
  notifications.value.filter(n => !n.read).length
)

const hasUnread = computed(() => unreadCount.value > 0)

const filteredNotifications = computed(() => {
  let filtered = notifications.value

  switch (activeFilter.value) {
    case 'unread':
      filtered = filtered.filter(n => !n.read)
      break
    case 'system':
      filtered = filtered.filter(n => n.category === 'system')
      break
    case 'business':
      filtered = filtered.filter(n => n.category === 'business')
      break
  }

  return filtered.sort((a, b) => b.timestamp.getTime() - a.timestamp.getTime())
})

// 方法
const togglePanel = () => {
  panelVisible.value = !panelVisible.value
}

const markAsRead = (id: string) => {
  const notification = notifications.value.find(n => n.id === id)
  if (notification) {
    notification.read = true
  }
}

const markAllAsRead = () => {
  notifications.value.forEach(n => n.read = true)
}

const clearAll = () => {
  notifications.value = []
}

const removeNotification = (id: string) => {
  const index = notifications.value.findIndex(n => n.id === id)
  if (index > -1) {
    notifications.value.splice(index, 1)
  }
}

const handleAction = (notification: Notification) => {
  // 处理通知的具体操作
  console.log('处理通知:', notification)
  markAsRead(notification.id)
}

const addNotification = (notification: Omit<Notification, 'id' | 'timestamp' | 'read'>) => {
  const newNotification: Notification = {
    ...notification,
    id: Date.now().toString(),
    timestamp: new Date(),
    read: false
  }
  
  notifications.value.unshift(newNotification)
  
  // 如果不是持久通知，也显示为浮动通知
  if (!notification.persistent) {
    showToast(newNotification)
  }
}

const showToast = (notification: Notification, duration = 5000) => {
  const toast: ToastNotification = {
    ...notification,
    duration
  }
  
  activeToasts.value.push(toast)
  
  // 自动移除
  setTimeout(() => {
    dismissToast(toast.id)
  }, duration)
}

const dismissToast = (id: string) => {
  const index = activeToasts.value.findIndex(t => t.id === id)
  if (index > -1) {
    activeToasts.value.splice(index, 1)
  }
}

const getIconComponent = (type: string) => {
  const iconMap = {
    info: InfoFilled,
    success: SuccessFilled,
    warning: WarningFilled,
    error: CircleCloseFilled
  }
  return iconMap[type as keyof typeof iconMap] || InfoFilled
}

const getIconClass = (type: string) => {
  return `notification-icon-${type}`
}

const getIconColor = (type: string) => {
  const colorMap = {
    info: '#409eff',
    success: '#67c23a',
    warning: '#e6a23c',
    error: '#f56c6c'
  }
  return colorMap[type as keyof typeof colorMap] || '#409eff'
}

const getTypeColor = (type: string) => {
  const typeMap = {
    info: 'info',
    success: 'success',
    warning: 'warning',
    error: 'danger'
  }
  return typeMap[type as keyof typeof typeMap] || 'info'
}

const getTypeText = (type: string) => {
  const textMap = {
    info: '信息',
    success: '成功',
    warning: '警告',
    error: '错误'
  }
  return textMap[type as keyof typeof textMap] || '信息'
}

const formatTime = (timestamp: Date) => {
  const now = new Date()
  const diff = now.getTime() - timestamp.getTime()
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (days > 0) return `${days}天前`
  if (hours > 0) return `${hours}小时前`
  if (minutes > 0) return `${minutes}分钟前`
  return '刚刚'
}

// 模拟实时通知
const simulateRealTimeNotifications = () => {
  const sampleNotifications = [
    {
      type: 'success' as const,
      category: 'business' as const,
      title: '铺货成功',
      message: '成功上传 15 个商品到 Ozon 平台',
      actionable: true
    },
    {
      type: 'warning' as const,
      category: 'system' as const,
      title: '价格监控异常',
      message: '检测到竞争对手价格大幅下降，建议调整定价策略',
      actionable: true
    },
    {
      type: 'info' as const,
      category: 'business' as const,
      title: '广告活动更新',
      message: '电子产品推广活动 ROI 达到 180%',
      persistent: true
    }
  ]

  // 模拟定时推送通知
  let notificationIndex = 0
  const interval = setInterval(() => {
    if (notificationIndex < sampleNotifications.length) {
      addNotification(sampleNotifications[notificationIndex])
      notificationIndex++
    } else {
      clearInterval(interval)
    }
  }, 3000)

  return interval
}

// 暴露方法供外部调用
defineExpose({
  addNotification,
  showToast,
  markAllAsRead,
  clearAll
})

// 生命周期
let simulationInterval: number | null = null

onMounted(() => {
  // 初始化一些示例通知
  addNotification({
    type: 'info',
    category: 'system',
    title: '系统启动',
    message: 'Ozon 卖家插件已成功启动',
    persistent: true
  })

  // 开始模拟实时通知
  simulationInterval = simulateRealTimeNotifications()
})

onUnmounted(() => {
  if (simulationInterval) {
    clearInterval(simulationInterval)
  }
})
</script>

<style scoped>
.notification-center {
  position: relative;
}

.notification-badge {
  position: relative;
}

.notification-trigger {
  position: relative;
}

.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.header-actions {
  display: flex;
  gap: 8px;
}

.notification-filters {
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e4e7ed;
}

.notifications-list {
  height: calc(100vh - 200px);
  overflow-y: auto;
}

.notification-item {
  display: flex;
  gap: 12px;
  padding: 16px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.notification-item:hover {
  background-color: #f5f7fa;
}

.notification-item.unread {
  background-color: #ecf5ff;
  border-left: 3px solid #409eff;
}

.notification-icon {
  flex-shrink: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  font-size: 14px;
}

.notification-message {
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
  margin-bottom: 8px;
}

.notification-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notification-time {
  font-size: 12px;
  color: #909399;
}

.notification-tag {
  margin-left: 8px;
}

.notification-actions {
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-state p {
  margin: 12px 0 0 0;
}

/* 浮动通知样式 */
.toast-container {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 3000;
  pointer-events: none;
}

.toast-notification {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px;
  margin-bottom: 12px;
  background: white;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  border-left: 4px solid;
  min-width: 320px;
  max-width: 400px;
  pointer-events: auto;
}

.toast-success {
  border-left-color: #67c23a;
}

.toast-warning {
  border-left-color: #e6a23c;
}

.toast-error {
  border-left-color: #f56c6c;
}

.toast-info {
  border-left-color: #409eff;
}

.toast-icon {
  flex-shrink: 0;
  margin-top: 2px;
}

.toast-content {
  flex: 1;
  min-width: 0;
}

.toast-title {
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
  font-size: 14px;
}

.toast-message {
  color: #606266;
  font-size: 13px;
  line-height: 1.4;
}

.toast-close {
  flex-shrink: 0;
  padding: 0;
  width: 20px;
  height: 20px;
}

/* 动画 */
.toast-enter-active,
.toast-leave-active {
  transition: all 0.3s ease;
}

.toast-enter-from {
  opacity: 0;
  transform: translateX(100%);
}

.toast-leave-to {
  opacity: 0;
  transform: translateX(100%);
}

@media (max-width: 768px) {
  .notification-drawer {
    --el-drawer-size: 100vw;
  }
  
  .toast-container {
    left: 20px;
    right: 20px;
  }
  
  .toast-notification {
    min-width: auto;
    max-width: none;
  }
}
</style>