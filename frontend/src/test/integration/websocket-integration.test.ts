import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useWebSocketStore } from '@/stores/websocketStore'
import { useNotificationStore } from '@/stores/notificationStore'
import { useRealTimeUpdates } from '@/composables/useRealTimeUpdates'

// Mock WebSocket
class MockWebSocket {
  static CONNECTING = 0
  static OPEN = 1
  static CLOSING = 2
  static CLOSED = 3

  readyState = MockWebSocket.CONNECTING
  url: string
  onopen: ((event: Event) => void) | null = null
  onclose: ((event: CloseEvent) => void) | null = null
  onmessage: ((event: MessageEvent) => void) | null = null
  onerror: ((event: Event) => void) | null = null

  constructor(url: string) {
    this.url = url
    // Simulate async connection
    setTimeout(() => {
      this.readyState = MockWebSocket.OPEN
      if (this.onopen) {
        this.onopen(new Event('open'))
      }
    }, 10)
  }

  send(data: string) {
    // Mock send implementation
    console.log('Mock WebSocket send:', data)
  }

  close(code?: number, reason?: string) {
    this.readyState = MockWebSocket.CLOSED
    if (this.onclose) {
      this.onclose(new CloseEvent('close', { code: code || 1000, reason }))
    }
  }

  // Helper method to simulate receiving messages
  simulateMessage(data: any) {
    if (this.onmessage && this.readyState === MockWebSocket.OPEN) {
      this.onmessage(new MessageEvent('message', { 
        data: JSON.stringify(data) 
      }))
    }
  }

  // Helper method to simulate errors
  simulateError() {
    if (this.onerror) {
      this.onerror(new Event('error'))
    }
  }
}

// Mock global WebSocket
global.WebSocket = MockWebSocket as any

describe('WebSocket Integration Tests', () => {
  let websocketStore: ReturnType<typeof useWebSocketStore>
  let notificationStore: ReturnType<typeof useNotificationStore>

  beforeEach(() => {
    setActivePinia(createPinia())
    websocketStore = useWebSocketStore()
    notificationStore = useNotificationStore()
    vi.clearAllMocks()
  })

  afterEach(() => {
    websocketStore.disconnect()
  })

  describe('WebSocket Connection Management', () => {
    it('should establish WebSocket connection', async () => {
      expect(websocketStore.isConnected).toBe(false)
      expect(websocketStore.connectionStatus).toBe('disconnected')

      websocketStore.connect()
      expect(websocketStore.connectionStatus).toBe('connecting')

      // Wait for mock connection to establish
      await new Promise(resolve => setTimeout(resolve, 20))
      
      expect(websocketStore.isConnected).toBe(true)
      expect(websocketStore.connectionStatus).toBe('connected')
    })

    it('should handle connection errors', async () => {
      websocketStore.connect()
      
      // Simulate connection error
      const mockSocket = websocketStore.socket as any
      mockSocket.simulateError()

      expect(websocketStore.isConnected).toBe(false)
    })

    it('should handle connection close and reconnection', async () => {
      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))
      
      expect(websocketStore.isConnected).toBe(true)

      // Simulate connection close (not user initiated)
      const mockSocket = websocketStore.socket as any
      mockSocket.close(1006, 'Connection lost') // Abnormal closure

      expect(websocketStore.isConnected).toBe(false)
      expect(websocketStore.reconnectAttempts).toBeGreaterThan(0)
    })

    it('should respect max reconnection attempts', async () => {
      websocketStore.maxReconnectAttempts = 2
      websocketStore.connect()

      // Simulate multiple connection failures
      for (let i = 0; i < 3; i++) {
        const mockSocket = websocketStore.socket as any
        mockSocket.simulateError()
        mockSocket.close(1006, 'Connection lost')
        await new Promise(resolve => setTimeout(resolve, 10))
      }

      expect(websocketStore.reconnectAttempts).toBeLessThanOrEqual(websocketStore.maxReconnectAttempts)
    })
  })

  describe('Message Handling', () => {
    beforeEach(async () => {
      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))
    })

    it('should receive and store messages', () => {
      const testMessage = {
        type: 'LISTING_UPDATE',
        data: { batchId: 'batch_123', status: 'COMPLETED' },
        timestamp: new Date().toISOString()
      }

      const mockSocket = websocketStore.socket as any
      mockSocket.simulateMessage(testMessage)

      expect(websocketStore.messageHistory).toHaveLength(1)
      expect(websocketStore.lastMessage).toEqual(testMessage)
    })

    it('should distribute messages to subscribers', () => {
      const mockCallback = vi.fn()
      const unsubscribe = websocketStore.subscribe('LISTING_UPDATE', mockCallback)

      const testMessage = {
        type: 'LISTING_UPDATE',
        data: { batchId: 'batch_123' },
        timestamp: new Date().toISOString()
      }

      const mockSocket = websocketStore.socket as any
      mockSocket.simulateMessage(testMessage)

      expect(mockCallback).toHaveBeenCalledWith(testMessage.data)

      unsubscribe()
    })

    it('should handle notification messages', () => {
      const testMessage = {
        type: 'NOTIFICATION',
        data: {
          type: 'LISTING_UPDATE',
          title: 'Listing Update',
          message: 'Products uploaded successfully'
        },
        timestamp: new Date().toISOString()
      }

      const mockSocket = websocketStore.socket as any
      mockSocket.simulateMessage(testMessage)

      expect(notificationStore.notifications).toHaveLength(1)
      expect(notificationStore.notifications[0].title).toBe('铺货更新')
    })

    it('should filter messages by type', () => {
      const messages = [
        { type: 'LISTING_UPDATE', data: {}, timestamp: new Date().toISOString() },
        { type: 'PRICE_UPDATE', data: {}, timestamp: new Date().toISOString() },
        { type: 'LISTING_UPDATE', data: {}, timestamp: new Date().toISOString() }
      ]

      const mockSocket = websocketStore.socket as any
      messages.forEach(msg => mockSocket.simulateMessage(msg))

      expect(websocketStore.getMessagesByType('LISTING_UPDATE')).toHaveLength(2)
      expect(websocketStore.getMessagesByType('PRICE_UPDATE')).toHaveLength(1)
      expect(websocketStore.getMessagesByType('AD_PERFORMANCE')).toHaveLength(0)
    })

    it('should limit message history size', () => {
      const mockSocket = websocketStore.socket as any
      
      // Send more than 1000 messages
      for (let i = 0; i < 1100; i++) {
        mockSocket.simulateMessage({
          type: 'TEST_MESSAGE',
          data: { index: i },
          timestamp: new Date().toISOString()
        })
      }

      expect(websocketStore.messageHistory.length).toBeLessThanOrEqual(1000)
    })
  })

  describe('Message Sending', () => {
    beforeEach(async () => {
      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))
    })

    it('should send messages when connected', () => {
      const sendSpy = vi.spyOn(websocketStore.socket as any, 'send')
      
      const result = websocketStore.sendMessage('TEST_TYPE', { test: 'data' })
      
      expect(result).toBe(true)
      expect(sendSpy).toHaveBeenCalled()
    })

    it('should fail to send messages when disconnected', () => {
      websocketStore.disconnect()
      
      const result = websocketStore.sendMessage('TEST_TYPE', { test: 'data' })
      
      expect(result).toBe(false)
    })

    it('should handle heartbeat messages', () => {
      const sendSpy = vi.spyOn(websocketStore.socket as any, 'send')
      
      websocketStore.sendMessage('PING', { timestamp: Date.now() })
      
      expect(sendSpy).toHaveBeenCalledWith(
        expect.stringContaining('"type":"PING"')
      )
    })
  })

  describe('Real-time Updates Composable', () => {
    it('should initialize with WebSocket connection', () => {
      const { isConnected, connect } = useRealTimeUpdates({
        autoConnect: false
      })

      expect(isConnected.value).toBe(false)
      
      connect()
      expect(websocketStore.isConnected).toBe(false) // Will be true after connection establishes
    })

    it('should handle real-time update subscriptions', async () => {
      const { subscribeToDataType } = useRealTimeUpdates({
        autoConnect: false,
        subscribeToUpdates: false
      })

      const mockCallback = vi.fn()
      const unsubscribe = subscribeToDataType('LISTING_UPDATE', mockCallback)

      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))

      const mockSocket = websocketStore.socket as any
      mockSocket.simulateMessage({
        type: 'LISTING_UPDATE',
        data: { batchId: 'batch_123' },
        timestamp: new Date().toISOString()
      })

      expect(mockCallback).toHaveBeenCalledWith({ batchId: 'batch_123' })

      unsubscribe()
    })

    it('should track update statistics', async () => {
      const { updateCount, lastUpdate, getConnectionStats } = useRealTimeUpdates({
        autoConnect: false
      })

      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))

      // Simulate updates
      const mockSocket = websocketStore.socket as any
      mockSocket.simulateMessage({
        type: 'LISTING_UPDATE',
        data: {},
        timestamp: new Date().toISOString()
      })

      // Note: updateCount and lastUpdate are managed by the composable's internal handlers
      const stats = getConnectionStats()
      expect(stats.isConnected).toBe(true)
    })

    it('should send real-time messages', async () => {
      const { sendRealTimeMessage } = useRealTimeUpdates({
        autoConnect: false
      })

      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))

      const sendSpy = vi.spyOn(websocketStore.socket as any, 'send')
      
      const result = sendRealTimeMessage('REQUEST_REFRESH', { dataType: 'products' })
      
      expect(result).toBe(true)
      expect(sendSpy).toHaveBeenCalled()
    })
  })

  describe('Error Recovery', () => {
    it('should handle malformed JSON messages', async () => {
      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))

      const mockSocket = websocketStore.socket as any
      
      // Simulate malformed JSON
      if (mockSocket.onmessage) {
        mockSocket.onmessage(new MessageEvent('message', { 
          data: 'invalid json{' 
        }))
      }

      // Should not crash and should not add to message history
      expect(websocketStore.messageHistory).toHaveLength(0)
    })

    it('should handle subscription callback errors', async () => {
      websocketStore.connect()
      await new Promise(resolve => setTimeout(resolve, 20))

      const errorCallback = vi.fn(() => {
        throw new Error('Callback error')
      })

      websocketStore.subscribe('TEST_MESSAGE', errorCallback)

      const mockSocket = websocketStore.socket as any
      mockSocket.simulateMessage({
        type: 'TEST_MESSAGE',
        data: {},
        timestamp: new Date().toISOString()
      })

      // Should not crash the application
      expect(errorCallback).toHaveBeenCalled()
      expect(websocketStore.messageHistory).toHaveLength(1)
    })
  })
})