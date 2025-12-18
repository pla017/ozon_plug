import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import ListingService from '@/api/services/listingService'
import { ListingUploadRequest, ListingUploadResponse } from '@/api/types'
import { ElMessage } from 'element-plus'

export const useListingStore = defineStore('listing', () => {
  // 状态
  const batches = ref<ListingUploadResponse[]>([])
  const currentBatch = ref<ListingUploadResponse | null>(null)
  const loading = ref(false)
  const uploadStats = ref({
    totalUploads: 0,
    successfulUploads: 0,
    failedUploads: 0,
    successRate: 0,
    averageUploadTime: 0
  })

  // 分页状态
  const pagination = ref({
    page: 0,
    size: 20,
    totalCount: 0
  })

  // 筛选状态
  const filters = ref({
    status: ''
  })

  // 计算属性
  const hasBatches = computed(() => batches.value.length > 0)
  const activeBatches = computed(() => 
    batches.value.filter(batch => 
      batch.status === 'PENDING' || batch.status === 'PROCESSING'
    )
  )
  const completedBatches = computed(() => 
    batches.value.filter(batch => batch.status === 'COMPLETED')
  )
  const failedBatches = computed(() => 
    batches.value.filter(batch => batch.status === 'FAILED')
  )

  // 上传商品到Ozon平台
  const uploadProducts = async (request: ListingUploadRequest) => {
    try {
      loading.value = true
      const response = await ListingService.uploadProducts(request)
      
      // 添加到批次列表
      batches.value.unshift(response)
      currentBatch.value = response
      
      // 开始轮询批次状态
      pollBatchStatus(response.batchId)
      
      ElMessage.success(`已启动商品上传，批次ID: ${response.batchId}`)
      return response
    } catch (error) {
      console.error('上传商品失败:', error)
      ElMessage.error('上传商品失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 获取批次状态
  const fetchBatchStatus = async (batchId: string) => {
    try {
      const response = await ListingService.getBatchStatus(batchId)
      
      // 更新批次列表中的状态
      const index = batches.value.findIndex(batch => batch.batchId === batchId)
      if (index !== -1) {
        batches.value[index] = response
      }
      
      // 如果是当前批次，更新当前批次状态
      if (currentBatch.value?.batchId === batchId) {
        currentBatch.value = response
      }
      
      return response
    } catch (error) {
      console.error('获取批次状态失败:', error)
      throw error
    }
  }

  // 轮询批次状态
  const pollBatchStatus = async (batchId: string) => {
    try {
      const batch = await fetchBatchStatus(batchId)
      
      if (batch.status === 'COMPLETED') {
        ElMessage.success(`批次 ${batchId} 上传完成，成功: ${batch.successCount}，失败: ${batch.failureCount}`)
      } else if (batch.status === 'FAILED') {
        ElMessage.error(`批次 ${batchId} 上传失败`)
      } else if (batch.status === 'PROCESSING' || batch.status === 'PENDING') {
        // 继续轮询
        setTimeout(() => pollBatchStatus(batchId), 3000)
      }
    } catch (error) {
      console.error('轮询批次状态失败:', error)
    }
  }

  // 获取所有批次
  const fetchBatches = async (params?: {
    page?: number
    size?: number
    status?: string
  }) => {
    try {
      loading.value = true
      const response = await ListingService.getBatches({
        ...filters.value,
        ...params,
        page: params?.page ?? pagination.value.page,
        size: params?.size ?? pagination.value.size
      })
      
      batches.value = response.batches
      pagination.value.totalCount = response.totalCount
    } catch (error) {
      console.error('获取批次列表失败:', error)
      ElMessage.error('获取批次列表失败')
    } finally {
      loading.value = false
    }
  }

  // 重试失败的上传
  const retryFailedUploads = async (batchId: string) => {
    try {
      loading.value = true
      const response = await ListingService.retryFailedUploads(batchId)
      
      // 更新批次状态
      const index = batches.value.findIndex(batch => batch.batchId === batchId)
      if (index !== -1) {
        batches.value[index] = response
      }
      
      // 开始轮询新的状态
      pollBatchStatus(batchId)
      
      ElMessage.success('已重新启动失败的上传')
    } catch (error) {
      console.error('重试上传失败:', error)
      ElMessage.error('重试上传失败')
    } finally {
      loading.value = false
    }
  }

  // 取消批次
  const cancelBatch = async (batchId: string) => {
    try {
      loading.value = true
      await ListingService.cancelBatch(batchId)
      
      // 从批次列表中移除
      const index = batches.value.findIndex(batch => batch.batchId === batchId)
      if (index !== -1) {
        batches.value.splice(index, 1)
      }
      
      // 如果是当前批次，清空当前批次
      if (currentBatch.value?.batchId === batchId) {
        currentBatch.value = null
      }
      
      ElMessage.success('批次已取消')
    } catch (error) {
      console.error('取消批次失败:', error)
      ElMessage.error('取消批次失败')
    } finally {
      loading.value = false
    }
  }

  // 获取上传统计
  const fetchUploadStats = async (dateRange?: {
    startDate: string
    endDate: string
  }) => {
    try {
      uploadStats.value = await ListingService.getUploadStats(dateRange)
    } catch (error) {
      console.error('获取上传统计失败:', error)
    }
  }

  // 验证商品数据
  const validateProductData = async (productIds: number[]) => {
    try {
      loading.value = true
      const response = await ListingService.validateProductData(productIds)
      
      if (response.invalidProducts.length > 0) {
        ElMessage.warning(`发现 ${response.invalidProducts.length} 个商品数据不完整`)
      } else {
        ElMessage.success('所有商品数据验证通过')
      }
      
      return response
    } catch (error) {
      console.error('验证商品数据失败:', error)
      ElMessage.error('验证商品数据失败')
      throw error
    } finally {
      loading.value = false
    }
  }

  // 更新筛选条件
  const updateFilters = (newFilters: Partial<typeof filters.value>) => {
    filters.value = { ...filters.value, ...newFilters }
    fetchBatches()
  }

  // 重置筛选条件
  const resetFilters = () => {
    filters.value = {
      status: ''
    }
    fetchBatches()
  }

  // 设置当前批次
  const setCurrentBatch = (batch: ListingUploadResponse | null) => {
    currentBatch.value = batch
  }

  // 清空批次列表
  const clearBatches = () => {
    batches.value = []
    currentBatch.value = null
  }

  return {
    // 状态
    batches,
    currentBatch,
    loading,
    uploadStats,
    pagination,
    filters,
    
    // 计算属性
    hasBatches,
    activeBatches,
    completedBatches,
    failedBatches,
    
    // 方法
    uploadProducts,
    fetchBatchStatus,
    fetchBatches,
    retryFailedUploads,
    cancelBatch,
    fetchUploadStats,
    validateProductData,
    updateFilters,
    resetFilters,
    setCurrentBatch,
    clearBatches
  }
})