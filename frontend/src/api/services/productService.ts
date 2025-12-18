import apiClient, { ApiResponse, PageResponse } from '../index'
import { Product, ProductRecommendation, ProductScrapeRequest } from '../types'

export class ProductService {
  // 获取商品推荐
  static async getRecommendations(params?: {
    category?: string
    limit?: number
    minScore?: number
  }): Promise<ProductRecommendation> {
    const response = await apiClient.get<ApiResponse<ProductRecommendation>>('/products/recommendations', {
      params
    })
    return response.data.data
  }

  // 获取商品列表
  static async getProducts(params?: {
    page?: number
    size?: number
    category?: string
    status?: string
    search?: string
  }): Promise<PageResponse<Product>> {
    const response = await apiClient.get<ApiResponse<PageResponse<Product>>>('/products', {
      params
    })
    return response.data.data
  }

  // 获取单个商品详情
  static async getProduct(id: number): Promise<Product> {
    const response = await apiClient.get<ApiResponse<Product>>(`/products/${id}`)
    return response.data.data
  }

  // 启动商品抓取
  static async scrapeProducts(request: ProductScrapeRequest): Promise<{ taskId: string }> {
    const response = await apiClient.post<ApiResponse<{ taskId: string }>>('/products/scrape', request)
    return response.data.data
  }

  // 获取抓取任务状态
  static async getScrapeStatus(taskId: string): Promise<{
    status: 'PENDING' | 'RUNNING' | 'COMPLETED' | 'FAILED'
    progress: number
    totalProducts: number
    scrapedProducts: number
    errors: string[]
  }> {
    const response = await apiClient.get(`/products/scrape/${taskId}/status`)
    return response.data.data
  }

  // 更新商品状态
  static async updateProductStatus(id: number, status: string): Promise<Product> {
    const response = await apiClient.patch<ApiResponse<Product>>(`/products/${id}/status`, { status })
    return response.data.data
  }

  // 批量更新商品状态
  static async batchUpdateStatus(productIds: number[], status: string): Promise<{ updatedCount: number }> {
    const response = await apiClient.patch<ApiResponse<{ updatedCount: number }>>('/products/batch/status', {
      productIds,
      status
    })
    return response.data.data
  }

  // 获取商品类别列表
  static async getCategories(): Promise<string[]> {
    const response = await apiClient.get<ApiResponse<string[]>>('/products/categories')
    return response.data.data
  }
}

export default ProductService