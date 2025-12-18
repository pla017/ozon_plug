import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { Notification } from '@/api/types'
import { ElNotification } from 'element-plus'

export const useNotificationStore = defineStore('notification', () => {
  // 状态
  const notifications = ref<Notification[]>([])
  const maxNotifications = ref(100) // 最大通知数量

  // 计算属性
  const unreadCount = computed(() => 
    notifications.value.filter(n => !n.read).length
  )
  const hasUnread = computed(() => unreadCount.value > 0)
  const recentNotifications = computed(() => 
    notifications.value.slice(0, 10)
  )
  const unreadNotifications = computed(() => 
    notifications.value.filter(n => !n.read)
  )

  // 添加通知
  const addNotification = (notification: Omit<Notification, 'id' | 'timestamp' | 'read'>) => {
    const newNotification: Notification = {
      ...notification,
      id: generateNotificationId(),
      timestamp: new Date().toISOString(),
      read: false
    }

    // 添加到列表开头
    notifications.value.unshift(newNotification)

    // 限制通知数量
    if (notifications.value.length > maxNotifications.value) {
      notifications.value = notifications.value.slice(0, maxNotifications.value)
    }

    // 显示系统通知
    showSystemNotification(newNotification)

    return newNotification
  }

  // 显示系统通知
  const showSystemNotification = (notification: Notification) => {
    const typeMap = {
      'INFO': 'info',
      'SUCCESS': 'success',
      'WARNING': 'warning',
      'ERROR': 'error'
    } as const

    ElNotification({
      title: notification.title,
      message: notification.message,
      type: typeMap[notification.type],
      duration: notification.type === 'ERROR' ? 0 : 4500, // 错误通知不自动关闭
      showClose: true
    })
  }

  // 生成通知ID
  const generateNotificationId = (): string => {
    return `notif_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
  }

  // 标记通知为已读
  const markAsRead = (id: string) => {
    const notification = notifications.value.find(n => n.id === id)
    if (notification) {
      notification.read = true
    }
  }

  // 标记所有通知为已读
  const markAllAsRead = () => {
    notifications.value.forEach(notification => {
      notification.read = true
    })
  }

  // 删除通知
  const removeNotification = (id: string) => {
    const index = notifications.value.findIndex(n => n.id === id)
    if (index !== -1) {
      notifications.value.splice(index, 1)
    }
  }

  // 清空所有通知
  const clearAllNotifications = () => {
    notifications.value = []
  }

  // 清空已读通知
  const clearReadNotifications = () => {
    notifications.value = notifications.value.filter(n => !n.read)
  }

  // 获取指定类型的通知
  const getNotificationsByType = (type: Notification['type']) => {
    return notifications.value.filter(n => n.type === type)
  }

  // 快捷方法：添加信息通知
  const info = (title: string, message: string) => {
    return addNotification({ type: 'INFO', title, message })
  }

  // 快捷方法：添加成功通知
  const success = (title: string, message: string) => {
    return addNotification({ type: 'SUCCESS', title, message })
  }

  // 快捷方法：添加警告通知
  const warning = (title: string, message: string) => {
    return addNotification({ type: 'WARNING', title, message })
  }

  // 快捷方法：添加错误通知
  const error = (title: string, message: string) => {
    return addNotification({ type: 'ERROR', title, message })
  }

  // 批量添加通知
  const addBatchNotifications = (notificationList: Array<Omit<Notification, 'id' | 'timestamp' | 'read'>>) => {
    const newNotifications = notificationList.map(notification => ({
      ...notification,
      id: generateNotificationId(),
      timestamp: new Date().toISOString(),
      read: false
    }))

    notifications.value.unshift(...newNotifications)

    // 限制通知数量
    if (notifications.value.length > maxNotifications.value) {
      notifications.value = notifications.value.slice(0, maxNotifications.value)
    }

    // 只显示最新的几个系统通知，避免过多弹窗
    newNotifications.slice(0, 3).forEach(showSystemNotification)

    return newNotifications
  }

  // 处理WebSocket通知消息
  const handleWebSocketNotification = (data: any) => {
    const { type, title, message } = data
    
    switch (type) {
      case 'LISTING_UPDATE':
        info('铺货更新', message || '商品铺货状态已更新')
        break
      case 'PRICE_UPDATE':
        info('价格更新', message || '商品价格已自动调整')
        break
      case 'AD_PERFORMANCE':
        info('广告效果', message || '广告效果数据已更新')
        break
      case 'SYSTEM_ALERT':
        warning('系统提醒', message || '系统状态提醒')
        break
      case 'ERROR_ALERT':
        error('错误提醒', message || '系统发生错误')
        break
      default:
        info(title || '通知', message || '收到新的通知')
    }
  }

  // 获取通知统计
  const getNotificationStats = () => {
    const stats = {
      total: notifications.value.length,
      unread: unreadCount.value,
      info: getNotificationsByType('INFO').length,
      success: getNotificationsByType('SUCCESS').length,
      warning: getNotificationsByType('WARNING').length,
      error: getNotificationsByType('ERROR').length
    }
    return stats
  }

  // 导出通知数据
  const exportNotifications = (format: 'json' | 'csv' = 'json') => {
    if (format === 'json') {
      const dataStr = JSON.stringify(notifications.value, null, 2)
      const dataBlob = new Blob([dataStr], { type: 'application/json' })
      
      const link = document.createElement('a')
      link.href = URL.createObjectURL(dataBlob)
      link.download = `notifications_${new Date().toISOString().split('T')[0]}.json`
      link.click()
    } else if (format === 'csv') {
      const csvHeader = 'ID,Type,Title,Message,Timestamp,Read\n'
      const csvData = notifications.value.map(n => 
        `"${n.id}","${n.type}","${n.title}","${n.message}","${n.timestamp}","${n.read}"`
      ).join('\n')
      
      const dataBlob = new Blob([csvHeader + csvData], { type: 'text/csv' })
      
      const link = document.createElement('a')
      link.href = URL.createObjectURL(dataBlob)
      link.download = `notifications_${new Date().toISOString().split('T')[0]}.csv`
      link.click()
    }
  }

  return {
    // 状态
    notifications,
    maxNotifications,
    
    // 计算属性
    unreadCount,
    hasUnread,
    recentNotifications,
    unreadNotifications,
    
    // 方法
    addNotification,
    markAsRead,
    markAllAsRead,
    removeNotification,
    clearAllNotifications,
    clearReadNotifications,
    getNotificationsByType,
    info,
    success,
    warning,
    error,
    addBatchNotifications,
    handleWebSocketNotification,
    getNotificationStats,
    exportNotifications
  }
})