import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { 
  useProductStore, 
  useListingStore, 
  usePricingStore, 
  useAdStore, 
  useAnalyticsStore,
  useNotificationStore,
  useWebSocketStore
} from '@/stores'
import * as ProductService from '@/api/services/productService'
import * as ListingService from '@/api/services/listingService'

// Mock API services
vi.mock('@/api/services/productService')
vi.mock('@/api/services/listingService')
vi.mock('@/api/services/pricingService')
vi.mock('@/api/services/adService')
vi.mock('@/api/services/analyticsService')

describe('Store Integration Tests', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  describe('ProductStore Integration', () => {
    it('should fetch and store product recommendations', async () => {
      const mockRecommendations = {
        products: [
          {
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
        ],
        totalCount: 1,
        categories: ['Electronics']
      }

      vi.mocked(ProductService.default.getRecommendations).mockResolvedValue(mockRecommendations)

      const productStore = useProductStore()
      await productStore.fetchRecommendations()

      expect(productStore.recommendations).toEqual(mockRecommendations)
      expect(productStore.hasRecommendations).toBe(true)
      expect(productStore.loading).toBe(false)
    })

    it('should handle product selection correctly', () => {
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
      expect(productStore.selectedProductIds).not.toContain(1)

      // Test toggle
      productStore.toggleProductSelection(testProduct)
      expect(productStore.selectedProducts).toHaveLength(1)
      
      productStore.toggleProductSelection(testProduct)
      expect(productStore.selectedProducts).toHaveLength(0)
    })

    it('should manage scraping task state', async () => {
      const mockTaskResponse = { taskId: 'task_123' }
      const mockStatusResponse = {
        status: 'COMPLETED' as const,
        progress: 100,
        totalProducts: 50,
        scrapedProducts: 50,
        errors: []
      }

      vi.mocked(ProductService.default.scrapeProducts).mockResolvedValue(mockTaskResponse)
      vi.mocked(ProductService.default.getScrapeStatus).mockResolvedValue(mockStatusResponse)

      const productStore = useProductStore()
      
      await productStore.startScraping({
        categories: ['Electronics'],
        maxProducts: 50,
        sources: ['source1']
      })

      expect(productStore.scrapeTask?.taskId).toBe('task_123')
      expect(productStore.isScrapingInProgress).toBe(false) // Will be false after completion
    })
  })

  describe('ListingStore Integration', () => {
    it('should handle product upload workflow', async () => {
      const mockUploadResponse = {
        batchId: 'batch_123',
        totalProducts: 3,
        successCount: 0,
        failureCount: 0,
        status: 'PENDING' as const,
        errors: []
      }

      vi.mocked(ListingService.default.uploadProducts).mockResolvedValue(mockUploadResponse)

      const listingStore = useListingStore()
      
      const result = await listingStore.uploadProducts({
        productIds: [1, 2, 3],
        batchSize: 10
      })

      expect(result.batchId).toBe('batch_123')
      expect(listingStore.batches).toHaveLength(1)
      expect(listingStore.currentBatch?.batchId).toBe('batch_123')
    })

    it('should track batch status updates', async () => {
      const listingStore = useListingStore()
      
      // Add initial batch
      listingStore.batches.push({
        batchId: 'batch_123',
        totalProducts: 3,
        successCount: 0,
        failureCount: 0,
        status: 'PENDING',
        errors: []
      })

      const updatedBatch = {
        batchId: 'batch_123',
        totalProducts: 3,
        successCount: 2,
        failureCount: 1,
        status: 'COMPLETED' as const,
        errors: ['Product 3 failed validation']
      }

      vi.mocked(ListingService.default.getBatchStatus).mockResolvedValue(updatedBatch)

      await listingStore.fetchBatchStatus('batch_123')

      const batch = listingStore.batches.find(b => b.batchId === 'batch_123')
      expect(batch?.status).toBe('COMPLETED')
      expect(batch?.successCount).toBe(2)
      expect(batch?.failureCount).toBe(1)
    })

    it('should categorize batches by status', () => {
      const listingStore = useListingStore()
      
      listingStore.batches = [
        { batchId: 'batch_1', totalProducts: 5, successCount: 5, failureCount: 0, status: 'COMPLETED', errors: [] },
        { batchId: 'batch_2', totalProducts: 3, successCount: 0, failureCount: 0, status: 'PROCESSING', errors: [] },
        { batchId: 'batch_3', totalProducts: 2, successCount: 0, failureCount: 2, status: 'FAILED', errors: ['Error'] }
      ]

      expect(listingStore.completedBatches).toHaveLength(1)
      expect(listingStore.activeBatches).toHaveLength(1)
      expect(listingStore.failedBatches).toHaveLength(1)
    })
  })

  describe('NotificationStore Integration', () => {
    it('should add and manage notifications', () => {
      const notificationStore = useNotificationStore()

      // Add notifications
      notificationStore.info('Info Title', 'Info message')
      notificationStore.success('Success Title', 'Success message')
      notificationStore.warning('Warning Title', 'Warning message')
      notificationStore.error('Error Title', 'Error message')

      expect(notificationStore.notifications).toHaveLength(4)
      expect(notificationStore.unreadCount).toBe(4)
      expect(notificationStore.hasUnread).toBe(true)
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

    it('should handle WebSocket notifications', () => {
      const notificationStore = useNotificationStore()

      notificationStore.handleWebSocketNotification({
        type: 'LISTING_UPDATE',
        title: 'Listing Update',
        message: 'Products uploaded successfully'
      })

      expect(notificationStore.notifications).toHaveLength(1)
      expect(notificationStore.notifications[0].title).toBe('铺货更新')
    })
  })

  describe('WebSocketStore Integration', () => {
    it('should manage connection state', () => {
      const websocketStore = useWebSocketStore()

      expect(websocketStore.isConnected).toBe(false)
      expect(websocketStore.connectionStatus).toBe('disconnected')
    })

    it('should handle message subscriptions', () => {
      const websocketStore = useWebSocketStore()
      const mockCallback = vi.fn()

      const unsubscribe = websocketStore.subscribe('TEST_MESSAGE', mockCallback)
      
      // Simulate message distribution
      websocketStore.messageHistory.push({
        type: 'TEST_MESSAGE',
        data: { test: 'data' },
        timestamp: new Date().toISOString()
      })

      expect(typeof unsubscribe).toBe('function')
    })

    it('should track message history', () => {
      const websocketStore = useWebSocketStore()

      const message1 = {
        type: 'LISTING_UPDATE',
        data: { batchId: 'batch_1' },
        timestamp: new Date().toISOString()
      }

      const message2 = {
        type: 'PRICE_UPDATE',
        data: { productId: 1, newPrice: 150 },
        timestamp: new Date().toISOString()
      }

      websocketStore.messageHistory.push(message1, message2)

      expect(websocketStore.messageHistory).toHaveLength(2)
      expect(websocketStore.getMessagesByType('LISTING_UPDATE')).toHaveLength(1)
      expect(websocketStore.getMessagesByType('PRICE_UPDATE')).toHaveLength(1)
    })
  })

  describe('Cross-Store Integration', () => {
    it('should coordinate between product and listing stores', async () => {
      const productStore = useProductStore()
      const listingStore = useListingStore()

      // Select products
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
      expect(productStore.selectedProductIds).toContain(1)

      // Mock upload
      const mockUploadResponse = {
        batchId: 'batch_123',
        totalProducts: 1,
        successCount: 0,
        failureCount: 0,
        status: 'PENDING' as const,
        errors: []
      }

      vi.mocked(ListingService.default.uploadProducts).mockResolvedValue(mockUploadResponse)

      // Upload selected products
      await listingStore.uploadProducts({
        productIds: productStore.selectedProductIds
      })

      expect(listingStore.batches).toHaveLength(1)
      expect(listingStore.batches[0].totalProducts).toBe(1)
    })

    it('should handle real-time updates across stores', () => {
      const websocketStore = useWebSocketStore()
      const notificationStore = useNotificationStore()
      const listingStore = useListingStore()

      // Simulate WebSocket message for listing update
      const listingUpdateMessage = {
        type: 'LISTING_UPDATE',
        data: {
          batchId: 'batch_123',
          status: 'COMPLETED',
          successCount: 5,
          failureCount: 0
        },
        timestamp: new Date().toISOString()
      }

      websocketStore.messageHistory.push(listingUpdateMessage)

      // Simulate notification handling
      notificationStore.handleWebSocketNotification({
        type: 'LISTING_UPDATE',
        message: 'Batch batch_123 completed successfully'
      })

      expect(notificationStore.notifications).toHaveLength(1)
      expect(websocketStore.messageHistory).toHaveLength(1)
    })
  })
})