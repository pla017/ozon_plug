import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { WebSocketMessage } from '@/api/types'
import { useNotificationStore } from './notificationStore'
import { ElMessage } from 'element-plus'

export const useWebSocketStore = defineStore('websocket', () => {
  // 状态
  const socket = ref<WebSocket | null>(null)
  const isConnected = ref(false)
  const isConnecting = ref(false)
  const reconnectAttempts = ref(0)
  const maxReconnectAttempts = ref(5)
  const reconnectInterval = ref(5000) // 5秒
  const lastMessage = ref<WebSocketMessage | null>(null)
  const messageHistory = ref<WebSocketMessage[]>([])
  const subscriptions = ref<Map<string, Set<(data: any) => void>>>(new Map())

  // WebSocket配置
  const wsUrl = ref(import.meta.env.VITE_WS_URL || 'ws://localhost:8080/ws')
  const heartbeatInterval = ref(30000) // 30秒心跳
  const heartbeatTimer = ref<number | null>(null)

  // 计算属性
  const connectionStatus = computed(() => {
    if (isConnecting.value) return 'connecting'
    if (isConnected.value) return 'connected'
    return 'disconnected'
  })

  const canReconnect = computed(() => 
    reconnectAttempts.value < maxReconnectAttempts.value
  )

  // 连接WebSocket
  const connect = () => {
    if (socket.value?.readyState === WebSocket.OPEN) {
      console.log('WebSocket已连接')
      return
    }

    if (isConnecting.value) {
      console.log('WebSocket正在连接中')
      return
    }

    try {
      isConnecting.value = true
      
      // 添加认证token到URL
      const token = localStorage.getItem('auth_token')
      const url = token ? `${wsUrl.value}?token=${token}` : wsUrl.value
      
      socket.value = new WebSocket(url)

      socket.value.onopen = handleOpen
      socket.value.onmessage = handleMessage
      socket.value.onclose = handleClose
      socket.value.onerror = handleError

    } catch (error) {
      console.error('WebSocket连接失败:', error)
      isConnecting.value = false
      ElMessage.error('WebSocket连接失败')
    }
  }

  // 断开连接
  const disconnect = () => {
    if (socket.value) {
      socket.value.close(1000, 'User initiated disconnect')
    }
    
    stopHeartbeat()
    isConnected.value = false
    isConnecting.value = false
    reconnectAttempts.value = 0
  }

  // 处理连接打开
  const handleOpen = () => {
    console.log('WebSocket连接已建立')
    isConnected.value = true
    isConnecting.value = false
    reconnectAttempts.value = 0
    
    startHeartbeat()
    ElMessage.success('实时连接已建立')
  }

  // 处理消息接收
  const handleMessage = (event: MessageEvent) => {
    try {
      const message: WebSocketMessage = JSON.parse(event.data)
      
      // 处理心跳响应
      if (message.type === 'PONG') {
        return
      }
      
      lastMessage.value = message
      messageHistory.value.unshift(message)
      
      // 限制消息历史长度
      if (messageHistory.value.length > 1000) {
        messageHistory.value = messageHistory.value.slice(0, 1000)
      }
      
      // 分发消息给订阅者
      distributeMessage(message)
      
      // 处理通知消息
      if (message.type === 'NOTIFICATION') {
        const notificationStore = useNotificationStore()
        notificationStore.handleWebSocketNotification(message.data)
      }
      
    } catch (error) {
      console.error('解析WebSocket消息失败:', error)
    }
  }

  // 处理连接关闭
  const handleClose = (event: CloseEvent) => {
    console.log('WebSocket连接已关闭:', event.code, event.reason)
    isConnected.value = false
    isConnecting.value = false
    
    stopHeartbeat()
    
    // 如果不是用户主动断开，尝试重连
    if (event.code !== 1000 && canReconnect.value) {
      scheduleReconnect()
    }
  }

  // 处理连接错误
  const handleError = (error: Event) => {
    console.error('WebSocket连接错误:', error)
    isConnecting.value = false
    
    if (reconnectAttempts.value === 0) {
      ElMessage.error('WebSocket连接错误')
    }
  }

  // 安排重连
  const scheduleReconnect = () => {
    if (!canReconnect.value) {
      ElMessage.error('WebSocket重连次数已达上限')
      return
    }

    reconnectAttempts.value++
    const delay = reconnectInterval.value * Math.pow(2, reconnectAttempts.value - 1) // 指数退避
    
    console.log(`${delay / 1000}秒后尝试第${reconnectAttempts.value}次重连`)
    
    setTimeout(() => {
      if (!isConnected.value) {
        connect()
      }
    }, delay)
  }

  // 发送消息
  const sendMessage = (type: string, data: any) => {
    if (!isConnected.value || !socket.value) {
      console.warn('WebSocket未连接，无法发送消息')
      return false
    }

    try {
      const message: WebSocketMessage = {
        type,
        data,
        timestamp: new Date().toISOString()
      }
      
      socket.value.send(JSON.stringify(message))
      return true
    } catch (error) {
      console.error('发送WebSocket消息失败:', error)
      return false
    }
  }

  // 订阅消息类型
  const subscribe = (messageType: string, callback: (data: any) => void) => {
    if (!subscriptions.value.has(messageType)) {
      subscriptions.value.set(messageType, new Set())
    }
    
    subscriptions.value.get(messageType)!.add(callback)
    
    // 返回取消订阅函数
    return () => {
      const callbacks = subscriptions.value.get(messageType)
      if (callbacks) {
        callbacks.delete(callback)
        if (callbacks.size === 0) {
          subscriptions.value.delete(messageType)
        }
      }
    }
  }

  // 分发消息给订阅者
  const distributeMessage = (message: WebSocketMessage) => {
    const callbacks = subscriptions.value.get(message.type)
    if (callbacks) {
      callbacks.forEach(callback => {
        try {
          callback(message.data)
        } catch (error) {
          console.error('WebSocket消息回调执行失败:', error)
        }
      })
    }
  }

  // 启动心跳
  const startHeartbeat = () => {
    stopHeartbeat()
    
    heartbeatTimer.value = window.setInterval(() => {
      if (isConnected.value) {
        sendMessage('PING', { timestamp: Date.now() })
      }
    }, heartbeatInterval.value)
  }

  // 停止心跳
  const stopHeartbeat = () => {
    if (heartbeatTimer.value) {
      clearInterval(heartbeatTimer.value)
      heartbeatTimer.value = null
    }
  }

  // 获取连接统计
  const getConnectionStats = () => {
    return {
      isConnected: isConnected.value,
      reconnectAttempts: reconnectAttempts.value,
      messageCount: messageHistory.value.length,
      subscriptionCount: subscriptions.value.size,
      lastMessageTime: lastMessage.value?.timestamp
    }
  }

  // 清空消息历史
  const clearMessageHistory = () => {
    messageHistory.value = []
    lastMessage.value = null
  }

  // 获取指定类型的消息
  const getMessagesByType = (type: string) => {
    return messageHistory.value.filter(msg => msg.type === type)
  }

  // 重置重连计数
  const resetReconnectAttempts = () => {
    reconnectAttempts.value = 0
  }

  // 更新WebSocket URL
  const updateWebSocketUrl = (newUrl: string) => {
    const wasConnected = isConnected.value
    
    if (wasConnected) {
      disconnect()
    }
    
    wsUrl.value = newUrl
    
    if (wasConnected) {
      setTimeout(connect, 1000)
    }
  }

  return {
    // 状态
    socket,
    isConnected,
    isConnecting,
    reconnectAttempts,
    maxReconnectAttempts,
    reconnectInterval,
    lastMessage,
    messageHistory,
    wsUrl,
    heartbeatInterval,
    
    // 计算属性
    connectionStatus,
    canReconnect,
    
    // 方法
    connect,
    disconnect,
    sendMessage,
    subscribe,
    getConnectionStats,
    clearMessageHistory,
    getMessagesByType,
    resetReconnectAttempts,
    updateWebSocketUrl
  }
})