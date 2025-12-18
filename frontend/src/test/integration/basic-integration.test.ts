import { describe, it, expect, beforeEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useProductStore, useNotificationStore, useWebSocketStore } from '@/stores'
import { useErrorHandler } from '@/composables/useErrorHandler'

describe('Basic Integration Tests', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  describe('Store Initialization', () => {
    it('should initialize product store with default state', () => {
      const productStore = useProductStore()
      
      expect(productStore.products).toEqual([])
      expect(productStore.selectedProducts).toEqual([])
      expect(productStore.loading).toBe(false)
      expect(productStore.hasProducts).toBe(false)
      expect(productStore.hasRecommendations).toBe(false)
    })

    it('should initialize notification store with default state', () => {
      const notificationStore = useNotificationStore()
      
      expect(notificationStore.notifications).toEqual([])
      expect(notificationStore.unreadCount).toBe(0)
      expect(notificationStore.hasUnread).toBe(false)
    })

    it('should initialize websocket store with default state', () => {
      const websocketStore = useWebSocketStore()
      
      expect(websocketStore.isConnected).toBe(false)
      expect(websocketStore.connectionStatus).toBe('disconnected')
      expect(websocketStore.messageHistory).toEqual([])
    })
  })

  describe('Product Store Operations', () => {
    it('should handle product selection', () => {
      const productStore = useProductStore()
      const testProduct = {
        id: 1,
        title: 'Test Product',
        description: 'Test Description',
        price: 100,
        category: 'Electronics',
        imageUrl: 'http://example.com/image.jpg',
        potentialScore: 85,
        scrapedAt: '2023-12-01T00:00:00Z',
        status: 'ACTIVE' as const
      }

      // Test selection
      productStore.selectProduct(testProduct)
      expect(productStore.selectedProducts).toHaveLength(1)
      expect(productStore.selectedProductIds).toContain(1)

      // Test deselection
      productStore.unselectProduct(1)
      expect(productStore.selectedProducts).toHaveLength(0)

      // Test toggle
      productStore.toggleProductSelection(testProduct)
      expect(productStore.selectedProducts).toHaveLength(1)
      
      productStore.toggleProductSelection(testProduct)
      expect(productStore.selectedProducts).toHaveLength(0)

      // Test clear selection
      productStore.selectProduct(testProduct)
      productStore.clearSelection()
      expect(productStore.selectedProducts).toHaveLength(0)
    })

    it('should handle filter updates', () => {
      const productStore = useProductStore()
      
      const newFilters = {
        category: 'Electronics',
        status: 'ACTIVE',
        search: 'test'
      }

      productStore.updateFilters(newFilters)
      
      expect(productStore.filters.category).toBe('Electronics')
      expect(productStore.filters.status).toBe('ACTIVE')
      expect(productStore.filters.search).toBe('test')

      productStore.resetFilters()
      expect(productStore.filters.category).toBe('')
      expect(productStore.filters.status).toBe('')
      expect(productStore.filters.search).toBe('')
    })
  })

  describe('Notification Store Operations', () => {
    it('should add and manage notifications', () => {
      const notificationStore = useNotificationStore()

      // Add notifications
      const infoNotif = notificationStore.info('Info Title', 'Info message')
      const successNotif = notificationStore.success('Success Title', 'Success message')
      const warningNotif = notificationStore.warning('Warning Title', 'Warning message')
      const errorNotif = notificationStore.error('Error Title', 'Error message')

      expect(notificationStore.notifications).toHaveLength(4)
      expect(notificationStore.unreadCount).toBe(4)
      expect(notificationStore.hasUnread).toBe(true)

      // Test notification properties
      expect(infoNotif.type).toBe('INFO')
      expect(successNotif.type).toBe('SUCCESS')
      expect(warningNotif.type).toBe('WARNING')
      expect(errorNotif.type).toBe('ERROR')
    })

    it('should handle read/unread state', () => {
      const notificationStore = useNotificationStore()
      
      const notification = notificationStore.info('Test', 'Test message')
      expect(notificationStore.unreadCount).toBe(1)

      notificationStore.markAsRead(notification.id)
      expect(notificationStore.unreadCount).toBe(0)

      // Add more notifications
      notificationStore.info('Test 2', 'Test message 2')
      notificationStore.info('Test 3', 'Test message 3')
      expect(notificationStore.unreadCount).toBe(2)

      notificationStore.markAllAsRead()
      expect(notificationStore.unreadCount).toBe(0)
    })

    it('should filter notifications by type', () => {
      const notificationStore = useNotificationStore()

      notificationStore.info('Info 1', 'Info message 1')
      notificationStore.info('Info 2', 'Info message 2')
      notificationStore.error('Error 1', 'Error message 1')
      notificationStore.success('Success 1', 'Success message 1')

      expect(notificationStore.getNotificationsByType('INFO')).toHaveLength(2)
      expect(notificationStore.getNotificationsByType('ERROR')).toHaveLength(1)
      expect(notificationStore.getNotificationsByType('SUCCESS')).toHaveLength(1)
      expect(notificationStore.getNotificationsByType('WARNING')).toHaveLength(0)
    })

    it('should handle batch notifications', () => {
      const notificationStore = useNotificationStore()

      const batchNotifications = [
        { type: 'INFO' as const, title: 'Info 1', message: 'Message 1' },
        { type: 'SUCCESS' as const, title: 'Success 1', message: 'Message 2' },
        { type: 'WARNING' as const, title: 'Warning 1', message: 'Message 3' }
      ]

      const addedNotifications = notificationStore.addBatchNotifications(batchNotifications)

      expect(addedNotifications).toHaveLength(3)
      expect(notificationStore.notifications).toHaveLength(3)
      expect(notificationStore.unreadCount).toBe(3)
    })
  })

  describe('Error Handler Integration', () => {
    it('should initialize with default state', () => {
      const { isLoading, error, retryCount } = useErrorHandler()
      
      expect(isLoading.value).toBe(false)
      expect(error.value).toBe(null)
      expect(retryCount.value).toBe(0)
    })

    it('should handle safe execution', async () => {
      const { safeExecute } = useErrorHandler()
      
      // Test successful operation
      const successResult = await safeExecute(async () => {
        return 'success'
      })
      
      expect(successResult).toBe('success')

      // Test failed operation
      const failResult = await safeExecute(async () => {
        throw new Error('Test error')
      }, { showMessage: false })
      
      expect(failResult).toBe(null)
    })

    it('should handle batch errors', () => {
      const { handleBatchErrors } = useErrorHandler()
      
      const results = [
        { success: true, item: 'item1' },
        { success: false, error: 'Error 1', item: 'item2' },
        { success: true, item: 'item3' },
        { success: false, error: 'Error 2', item: 'item4' }
      ]

      // This should not throw an error
      expect(() => {
        handleBatchErrors(results, '商品')
      }).not.toThrow()
    })

    it('should check network status', () => {
      const { checkNetworkStatus } = useErrorHandler()
      
      // Mock navigator.onLine
      Object.defineProperty(navigator, 'onLine', {
        writable: true,
        value: true
      })
      
      expect(checkNetworkStatus()).toBe(true)
      
      Object.defineProperty(navigator, 'onLine', {
        writable: true,
        value: false
      })
      
      expect(checkNetworkStatus()).toBe(false)
    })
  })

  describe('Cross-Store Communication', () => {
    it('should allow stores to work together', () => {
      const productStore = useProductStore()
      const notificationStore = useNotificationStore()

      // Select a product
      const testProduct = {
        id: 1,
        title: 'Test Product',
        description: 'Test Description',
        price: 100,
        category: 'Electronics',
        imageUrl: 'http://example.com/image.jpg',
        potentialScore: 85,
        scrapedAt: '2023-12-01T00:00:00Z',
        status: 'ACTIVE' as const
      }

      productStore.selectProduct(testProduct)
      
      // Add a notification about the selection
      notificationStore.success('商品选择', `已选择商品: ${testProduct.title}`)

      expect(productStore.selectedProducts).toHaveLength(1)
      expect(notificationStore.notifications).toHaveLength(1)
      expect(notificationStore.notifications[0].message).toContain(testProduct.title)
    })

    it('should maintain independent state', () => {
      const productStore1 = useProductStore()
      const productStore2 = useProductStore()

      // Both should reference the same store instance
      expect(productStore1).toBe(productStore2)

      const testProduct = {
        id: 1,
        title: 'Test Product',
        description: 'Test Description',
        price: 100,
        category: 'Electronics',
        imageUrl: 'http://example.com/image.jpg',
        potentialScore: 85,
        scrapedAt: '2023-12-01T00:00:00Z',
        status: 'ACTIVE' as const
      }

      productStore1.selectProduct(testProduct)
      
      expect(productStore2.selectedProducts).toHaveLength(1)
    })
  })

  describe('State Persistence', () => {
    it('should handle state updates correctly', () => {
      const productStore = useProductStore()
      
      // Test pagination state
      productStore.pagination.page = 2
      productStore.pagination.size = 50
      productStore.pagination.totalElements = 200
      
      expect(productStore.pagination.page).toBe(2)
      expect(productStore.pagination.size).toBe(50)
      expect(productStore.pagination.totalElements).toBe(200)

      // Test filter state
      productStore.filters.category = 'Electronics'
      productStore.filters.minScore = 80
      
      expect(productStore.filters.category).toBe('Electronics')
      expect(productStore.filters.minScore).toBe(80)
    })

    it('should handle computed properties correctly', () => {
      const productStore = useProductStore()
      
      expect(productStore.hasProducts).toBe(false)
      expect(productStore.selectedProductIds).toEqual([])

      // Add products to test computed properties
      productStore.products = [
        {
          id: 1,
          title: 'Product 1',
          description: 'Description 1',
          price: 100,
          category: 'Electronics',
          imageUrl: 'http://example.com/image1.jpg',
          potentialScore: 85,
          scrapedAt: '2023-12-01T00:00:00Z',
          status: 'ACTIVE'
        },
        {
          id: 2,
          title: 'Product 2',
          description: 'Description 2',
          price: 200,
          category: 'Books',
          imageUrl: 'http://example.com/image2.jpg',
          potentialScore: 75,
          scrapedAt: '2023-12-01T00:00:00Z',
          status: 'INACTIVE'
        }
      ]

      expect(productStore.hasProducts).toBe(true)

      // Select products
      productStore.selectProduct(productStore.products[0])
      productStore.selectProduct(productStore.products[1])

      expect(productStore.selectedProductIds).toEqual([1, 2])
    })
  })
})