import { describe, it, expect, beforeEach, afterEach, vi } from 'vitest'
import MockAdapter from 'axios-mock-adapter'
import apiClient from '@/api/index'
import { 
  ProductService, 
  ListingService, 
  PricingService, 
  AdService, 
  AnalyticsService 
} from '@/api/services'
import { Product, ListingUploadResponse, PricingStrategy } from '@/api/types'

describe('API Integration Tests', () => {
  let mockAxios: MockAdapter

  beforeEach(() => {
    mockAxios = new MockAdapter(apiClient)
  })

  afterEach(() => {
    mockAxios.restore()
  })

  describe('ProductService Integration', () => {
    it('should fetch product recommendations successfully', async () => {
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

      mockAxios.onGet('/products/recommendations').reply(200, {
        success: true,
        data: mockRecommendations
      })

      const result = await ProductService.getRecommendations()
      
      expect(result).toEqual(mockRecommendations)
      expect(result.products).toHaveLength(1)
      expect(result.products[0].title).toBe('Test Product')
    })

    it('should handle product scraping request', async () => {
      const scrapeRequest = {
        categories: ['Electronics'],
        maxProducts: 100,
        sources: ['source1', 'source2']
      }

      const mockResponse = { taskId: 'task_123' }

      mockAxios.onPost('/products/scrape').reply(200, {
        success: true,
        data: mockResponse
      })

      const result = await ProductService.scrapeProducts(scrapeRequest)
      
      expect(result.taskId).toBe('task_123')
    })

    it('should handle API errors gracefully', async () => {
      mockAxios.onGet('/products/recommendations').reply(500, {
        success: false,
        message: 'Internal Server Error'
      })

      await expect(ProductService.getRecommendations()).rejects.toThrow()
    })
  })

  describe('ListingService Integration', () => {
    it('should upload products successfully', async () => {
      const uploadRequest = {
        productIds: [1, 2, 3],
        batchSize: 10
      }

      const mockResponse: ListingUploadResponse = {
        batchId: 'batch_123',
        totalProducts: 3,
        successCount: 0,
        failureCount: 0,
        status: 'PENDING',
        errors: []
      }

      mockAxios.onPost('/listing/upload').reply(200, {
        success: true,
        data: mockResponse
      })

      const result = await ListingService.uploadProducts(uploadRequest)
      
      expect(result.batchId).toBe('batch_123')
      expect(result.totalProducts).toBe(3)
      expect(result.status).toBe('PENDING')
    })

    it('should fetch batch status', async () => {
      const batchId = 'batch_123'
      const mockResponse: ListingUploadResponse = {
        batchId,
        totalProducts: 3,
        successCount: 2,
        failureCount: 1,
        status: 'COMPLETED',
        errors: ['Product 3 validation failed']
      }

      mockAxios.onGet(`/listing/batch/${batchId}`).reply(200, {
        success: true,
        data: mockResponse
      })

      const result = await ListingService.getBatchStatus(batchId)
      
      expect(result.batchId).toBe(batchId)
      expect(result.successCount).toBe(2)
      expect(result.failureCount).toBe(1)
      expect(result.status).toBe('COMPLETED')
    })
  })

  describe('PricingService Integration', () => {
    it('should create pricing strategy', async () => {
      const strategy = {
        productId: 1,
        minPrice: 50,
        maxPrice: 200,
        minProfitMargin: 0.2,
        rule: 'COMPETITIVE' as const,
        autoUpdate: true
      }

      const mockResponse: PricingStrategy = {
        id: 1,
        ...strategy
      }

      mockAxios.onPost('/pricing/strategies').reply(200, {
        success: true,
        data: mockResponse
      })

      const result = await PricingService.createPricingStrategy(strategy)
      
      expect(result.id).toBe(1)
      expect(result.productId).toBe(1)
      expect(result.rule).toBe('COMPETITIVE')
    })

    it('should update product price', async () => {
      const priceUpdate = {
        productId: 1,
        newPrice: 150,
        reason: 'Competitor price change'
      }

      const mockResponse = {
        success: true,
        oldPrice: 100,
        newPrice: 150,
        updatedAt: '2023-12-01T12:00:00Z'
      }

      mockAxios.onPut('/pricing/update').reply(200, {
        success: true,
        data: mockResponse
      })

      const result = await PricingService.updatePrice(priceUpdate)
      
      expect(result.success).toBe(true)
      expect(result.oldPrice).toBe(100)
      expect(result.newPrice).toBe(150)
    })
  })

  describe('AdService Integration', () => {
    it('should create ad campaign', async () => {
      const campaign = {
        name: 'Test Campaign',
        budget: 1000,
        startDate: '2023-12-01',
        endDate: '2023-12-31',
        status: 'ACTIVE' as const,
        keywords: []
      }

      const mockResponse = {
        id: 1,
        ...campaign
      }

      mockAxios.onPost('/ads/campaigns').reply(200, {
        success: true,
        data: mockResponse
      })

      const result = await AdService.createCampaign(campaign)
      
      expect(result.id).toBe(1)
      expect(result.name).toBe('Test Campaign')
      expect(result.budget).toBe(1000)
    })

    it('should fetch campaign performance', async () => {
      const campaignId = 1
      const dateRange = {
        startDate: '2023-12-01',
        endDate: '2023-12-07'
      }

      const mockPerformance = [
        {
          campaignId: 1,
          impressions: 1000,
          clicks: 50,
          conversions: 5,
          spend: 100,
          revenue: 500,
          roi: 5.0,
          date: '2023-12-01'
        }
      ]

      mockAxios.onGet(`/ads/campaigns/${campaignId}/performance`).reply(200, {
        success: true,
        data: mockPerformance
      })

      const result = await AdService.getPerformance(campaignId, dateRange)
      
      expect(result).toHaveLength(1)
      expect(result[0].campaignId).toBe(1)
      expect(result[0].roi).toBe(5.0)
    })
  })

  describe('AnalyticsService Integration', () => {
    it('should fetch sales data', async () => {
      const params = {
        startDate: '2023-12-01',
        endDate: '2023-12-07',
        granularity: 'day' as const
      }

      const mockSalesData = [
        {
          date: '2023-12-01',
          revenue: 1000,
          orders: 10,
          profit: 200,
          averageOrderValue: 100
        }
      ]

      mockAxios.onGet('/analytics/sales').reply(200, {
        success: true,
        data: mockSalesData
      })

      const result = await AnalyticsService.getSalesData(params)
      
      expect(result).toHaveLength(1)
      expect(result[0].revenue).toBe(1000)
      expect(result[0].orders).toBe(10)
    })

    it('should export analytics report', async () => {
      const exportParams = {
        startDate: '2023-12-01',
        endDate: '2023-12-07',
        format: 'excel' as const,
        sections: ['sales', 'products', 'ads']
      }

      const mockResponse = {
        downloadUrl: 'http://example.com/report.xlsx',
        fileName: 'analytics_report_2023-12-01_2023-12-07.xlsx',
        expiresAt: '2023-12-08T00:00:00Z'
      }

      mockAxios.onPost('/analytics/export').reply(200, {
        success: true,
        data: mockResponse
      })

      const result = await AnalyticsService.exportReport(exportParams)
      
      expect(result.downloadUrl).toContain('report.xlsx')
      expect(result.fileName).toContain('analytics_report')
    })
  })

  describe('Error Handling Integration', () => {
    it('should handle network errors', async () => {
      mockAxios.onGet('/products/recommendations').networkError()

      await expect(ProductService.getRecommendations()).rejects.toThrow()
    })

    it('should handle timeout errors', async () => {
      mockAxios.onGet('/products/recommendations').timeout()

      await expect(ProductService.getRecommendations()).rejects.toThrow()
    })

    it('should handle 401 authentication errors', async () => {
      mockAxios.onGet('/products/recommendations').reply(401, {
        success: false,
        message: 'Unauthorized'
      })

      await expect(ProductService.getRecommendations()).rejects.toThrow()
    })

    it('should handle 429 rate limit errors', async () => {
      mockAxios.onGet('/products/recommendations').reply(429, {
        success: false,
        message: 'Too Many Requests'
      })

      await expect(ProductService.getRecommendations()).rejects.toThrow()
    })
  })

  describe('Request Interceptor Integration', () => {
    it('should add authentication token to requests', async () => {
      const token = 'test-token'
      localStorage.setItem('auth_token', token)

      mockAxios.onGet('/products/recommendations').reply((config) => {
        expect(config.headers?.Authorization).toBe(`Bearer ${token}`)
        return [200, { success: true, data: { products: [], totalCount: 0, categories: [] } }]
      })

      await ProductService.getRecommendations()
      
      localStorage.removeItem('auth_token')
    })

    it('should add request ID to headers', async () => {
      mockAxios.onGet('/products/recommendations').reply((config) => {
        expect(config.headers?.['X-Request-ID']).toMatch(/^req_\d+_[a-z0-9]+$/)
        return [200, { success: true, data: { products: [], totalCount: 0, categories: [] } }]
      })

      await ProductService.getRecommendations()
    })
  })
})