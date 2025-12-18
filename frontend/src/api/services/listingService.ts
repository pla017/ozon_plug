import apiClient, { ApiResponse } from '../index'
import { ListingUploadRequest, ListingUploadResponse } from '../types'

export class ListingService {
  // 上传商品到Ozon平台
  static async uploadProducts(request: ListingUploadRequest): Promise<ListingUploadResponse> {
    const response = await apiClient.post<ApiResponse<ListingUploadResponse>>('/listing/upload', request)
    return response.data.data
  }

  // 获取上传批次状态
  static async getBatchStatus(batchId: string): Promise<ListingUploadResponse> {
    const response = await apiClient.get<ApiResponse<ListingUploadResponse>>(`/listing/batch/${batchId}`)
    return response.data.data
  }

  // 获取所有上传批次
  static async getBatches(params?: {
    page?: number
    size?: number
    status?: string
  }): Promise<{
    batches: ListingUploadResponse[]
    totalCount: number
  }> {
    const response = await apiClient.get('/listing/batches', { params })
    return response.data.data
  }

  // 重试失败的上传
  static async retryFailedUploads(batchId: string): Promise<ListingUploadResponse> {
    const response = await apiClient.post<ApiResponse<ListingUploadResponse>>(`/listing/batch/${batchId}/retry`)
    return response.data.data
  }

  // 取消上传批次
  static async cancelBatch(batchId: string): Promise<{ success: boolean }> {
    const response = await apiClient.delete<ApiResponse<{ success: boolean }>>(`/listing/batch/${batchId}`)
    return response.data.data
  }

  // 获取上传统计信息
  static async getUploadStats(dateRange?: {
    startDate: string
    endDate: string
  }): Promise<{
    totalUploads: number
    successfulUploads: number
    failedUploads: number
    successRate: number
    averageUploadTime: number
  }> {
    const response = await apiClient.get('/listing/stats', {
      params: dateRange
    })
    return response.data.data
  }

  // 验证商品数据格式
  static async validateProductData(productIds: number[]): Promise<{
    validProducts: number[]
    invalidProducts: Array<{
      productId: number
      errors: string[]
    }>
  }> {
    const response = await apiClient.post('/listing/validate', { productIds })
    return response.data.data
  }
}

export default ListingService