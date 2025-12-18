import { ref, onMounted, onUnmounted } from 'vue'
import { useWebSocketStore } from '@/stores/websocketStore'
import { useNotificationStore } from '@/stores/notificationStore'

export interface RealTimeUpdateOptions {
  autoConnect?: boolean
  subscribeToNotifications?: boolean
  subscribeToUpdates?: boolean
}

export function useRealTimeUpdates(options: RealTimeUpdateOptions = {}) {
  const {
    autoConnect = true,
    subscribeToNotifications = true,
    subscribeToUpdates = true
  } = options

  const websocketStore = useWebSocketStore()
  const notificationStore = useNotificationStore()
  
  const isConnected = ref(false)
  const lastUpdate = ref<Date | null>(null)
  const updateCount = ref(0)
  const subscriptions = ref<Array<() => void>>([])

  // 连接状态监听
  const watchConnectionStatus = () => {
    const unwatch = websocketStore.$subscribe((mutation, state) => {
      isConnected.value = state.isConnected
    })
    subscriptions.value.push(unwatch)
  }

  // 订阅实时更新
  const subscribeToRealTimeUpdates = () => {
    if (!subscribeToUpdates) return

    // 订阅铺货更新
    const unsubscribeListing = websocketStore.subscribe('LISTING_UPDATE', (data) => {
      handleListingUpdate(data)
    })
    subscriptions.value.push(unsubscribeListing)

    // 订阅价格更新
    const unsubscribePrice = websocketStore.subscribe('PRICE_UPDATE', (data) => {
      handlePriceUpdate(data)
    })
    subscriptions.value.push(unsubscribePrice)

    // 订阅广告效果更新
    const unsubscribeAd = websocketStore.subscribe('AD_PERFORMANCE', (data) => {
      handleAdPerformanceUpdate(data)
    })
    subscriptions.value.push(unsubscribeAd)

    // 订阅系统通知
    if (subscribeToNotifications) {
      const unsubscribeNotification = websocketStore.subscribe('NOTIFICATION', (data) => {
        handleNotificationUpdate(data)
      })
      subscriptions.value.push(unsubscribeNotification)
    }
  }

  // 处理铺货更新
  const handleListingUpdate = (data: any) => {
    updateCount.value++
    lastUpdate.value = new Date()
    
    // 可以在这里触发相关store的数据刷新
    console.log('收到铺货更新:', data)
    
    // 发送自定义事件
    window.dispatchEvent(new CustomEvent('listing-update', { detail: data }))
  }

  // 处理价格更新
  const handlePriceUpdate = (data: any) => {
    updateCount.value++
    lastUpdate.value = new Date()
    
    console.log('收到价格更新:', data)
    
    // 发送自定义事件
    window.dispatchEvent(new CustomEvent('price-update', { detail: data }))
  }

  // 处理广告效果更新
  const handleAdPerformanceUpdate = (data: any) => {
    updateCount.value++
    lastUpdate.value = new Date()
    
    console.log('收到广告效果更新:', data)
    
    // 发送自定义事件
    window.dispatchEvent(new CustomEvent('ad-performance-update', { detail: data }))
  }

  // 处理通知更新
  const handleNotificationUpdate = (data: any) => {
    notificationStore.handleWebSocketNotification(data)
  }

  // 发送实时消息
  const sendRealTimeMessage = (type: string, data: any) => {
    return websocketStore.sendMessage(type, data)
  }

  // 请求数据刷新
  const requestDataRefresh = (dataType: string, params?: any) => {
    return sendRealTimeMessage('REQUEST_REFRESH', {
      dataType,
      params,
      timestamp: Date.now()
    })
  }

  // 订阅特定数据类型的更新
  const subscribeToDataType = (dataType: string, callback: (data: any) => void) => {
    const unsubscribe = websocketStore.subscribe(dataType, callback)
    subscriptions.value.push(unsubscribe)
    return unsubscribe
  }

  // 启动心跳监听
  const startHeartbeatMonitoring = () => {
    const heartbeatInterval = setInterval(() => {
      if (isConnected.value) {
        sendRealTimeMessage('HEARTBEAT', { timestamp: Date.now() })
      }
    }, 30000) // 30秒心跳

    const cleanup = () => clearInterval(heartbeatInterval)
    subscriptions.value.push(cleanup)
    
    return cleanup
  }

  // 获取连接统计
  const getConnectionStats = () => {
    return {
      isConnected: isConnected.value,
      updateCount: updateCount.value,
      lastUpdate: lastUpdate.value,
      ...websocketStore.getConnectionStats()
    }
  }

  // 重连
  const reconnect = () => {
    websocketStore.disconnect()
    setTimeout(() => {
      websocketStore.connect()
    }, 1000)
  }

  // 清理所有订阅
  const cleanup = () => {
    subscriptions.value.forEach(unsubscribe => {
      try {
        unsubscribe()
      } catch (error) {
        console.error('清理订阅失败:', error)
      }
    })
    subscriptions.value = []
  }

  // 初始化
  const initialize = () => {
    watchConnectionStatus()
    subscribeToRealTimeUpdates()
    
    if (autoConnect) {
      websocketStore.connect()
    }
  }

  // 生命周期钩子
  onMounted(() => {
    initialize()
  })

  onUnmounted(() => {
    cleanup()
  })

  return {
    // 状态
    isConnected,
    lastUpdate,
    updateCount,
    
    // 方法
    sendRealTimeMessage,
    requestDataRefresh,
    subscribeToDataType,
    startHeartbeatMonitoring,
    getConnectionStats,
    reconnect,
    cleanup,
    
    // WebSocket store 方法的代理
    connect: websocketStore.connect,
    disconnect: websocketStore.disconnect
  }
}