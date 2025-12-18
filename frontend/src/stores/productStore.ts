import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import ProductService from '@/api/services/productService'
import { Product, ProductRecommendation, ProductScrapeRequest } from '@/api/types'
import { ElMessage } from 'element-plus'

export const useProductStore = defineStore('product', () => {
  // 状态
  const products = ref<Product[]>([])
  const recommendations = ref<ProductRecommendation | null>(null)
  const selectedProducts = ref<Product[]>([])
  const categories = ref<string[]>([])
  const loading = ref(false)
  const scrapeTask = ref<{
    taskId: string
    status: string
    progress: number
    totalProducts: number
    scrapedProducts: number
  } | null>(null)

  // 分页状态
  const pagination = ref({
    page: 0,
    size: 20,
    totalElements: 0,
    totalPages: 0
  })

  // 筛选状态
  const filters = ref({
    category: '',
    status: '',
    search: '',
    minScore: 0
  })

  // 计算属性
  const hasProducts = computed(() => products.value.length > 0)
  const hasRecommendations = computed(() => recommendations.value?.products.length > 0)
  const selectedProductIds = computed(() => selectedProducts.value.map(p => p.id))
  const isScrapingInProgress = computed(() => 
    scrapeTask.value?.status === 'RUNNING' || scrapeTask.value?.status === 'PENDING'
  )

  // 获取商品推荐
  const fetchRecommendations = async (params?: {
    category?: string
    limit?: number
    minScore?: number
  }) => {
    try {
      loading.value = true
      recommendations.value = await ProductService.getRecommendations(params)
    } catch (error) {
      console.error('获取商品推荐失败:', error)
      ElMessage.error('获取商品推荐失败')
    } finally {
      loading.value = false
    }
  }

  // 获取商品列表
  const fetchProducts = async (params?: {
    page?: number
    size?: number
    category?: string
    status?: string
    search?: string
  }) => {
    try {
      loading.value = true
      const response = await ProductService.getProducts({
        ...filters.value,
        ...params
      })
      
      products.value = response.content
      pagination.value = {
        page: response.number,
        size: response.size,
        totalElements: response.totalElements,
        totalPages: response.totalPages
      }
    } catch (error) {
      console.error('获取商品列表失败:', error)
      ElMessage.error('获取商品列表失败')
    } finally {
      loading.value = false
    }
  }

  // 获取商品详情
  const fetchProduct = async (id: number): Promise<Product | null> => {
    try {
      return await ProductService.getProduct(id)
    } catch (error) {
      console.error('获取商品详情失败:', error)
      ElMessage.error('获取商品详情失败')
      return null
    }
  }

  // 启动商品抓取
  const startScraping = async (request: ProductScrapeRequest) => {
    try {
      loading.value = true
      const response = await ProductService.scrapeProducts(request)
      scrapeTask.value = {
        taskId: response.taskId,
        status: 'PENDING',
        progress: 0,
        totalProducts: 0,
        scrapedProducts: 0
      }
      
      // 开始轮询任务状态
      pollScrapeStatus()
      ElMessage.success('商品抓取任务已启动')
    } catch (error) {
      console.error('启动商品抓取失败:', error)
      ElMessage.error('启动商品抓取失败')
    } finally {
      loading.value = false
    }
  }

  // 轮询抓取状态
  const pollScrapeStatus = async () => {
    if (!scrapeTask.value?.taskId) return

    try {
      const status = await ProductService.getScrapeStatus(scrapeTask.value.taskId)
      scrapeTask.value = {
        ...scrapeTask.value,
        ...status
      }

      if (status.status === 'COMPLETED') {
        ElMessage.success(`商品抓取完成，共抓取 ${status.scrapedProducts} 个商品`)
        // 刷新商品列表
        fetchProducts()
      } else if (status.status === 'FAILED') {
        ElMessage.error('商品抓取失败')
      } else {
        // 继续轮询
        setTimeout(pollScrapeStatus, 2000)
      }
    } catch (error) {
      console.error('获取抓取状态失败:', error)
    }
  }

  // 更新商品状态
  const updateProductStatus = async (id: number, status: string) => {
    try {
      const updatedProduct = await ProductService.updateProductStatus(id, status)
      const index = products.value.findIndex(p => p.id === id)
      if (index !== -1) {
        products.value[index] = updatedProduct
      }
      ElMessage.success('商品状态更新成功')
    } catch (error) {
      console.error('更新商品状态失败:', error)
      ElMessage.error('更新商品状态失败')
    }
  }

  // 批量更新商品状态
  const batchUpdateStatus = async (productIds: number[], status: string) => {
    try {
      loading.value = true
      const response = await ProductService.batchUpdateStatus(productIds, status)
      ElMessage.success(`成功更新 ${response.updatedCount} 个商品状态`)
      // 刷新商品列表
      fetchProducts()
    } catch (error) {
      console.error('批量更新商品状态失败:', error)
      ElMessage.error('批量更新商品状态失败')
    } finally {
      loading.value = false
    }
  }

  // 获取商品类别
  const fetchCategories = async () => {
    try {
      categories.value = await ProductService.getCategories()
    } catch (error) {
      console.error('获取商品类别失败:', error)
    }
  }

  // 选择商品
  const selectProduct = (product: Product) => {
    const index = selectedProducts.value.findIndex(p => p.id === product.id)
    if (index === -1) {
      selectedProducts.value.push(product)
    }
  }

  // 取消选择商品
  const unselectProduct = (productId: number) => {
    const index = selectedProducts.value.findIndex(p => p.id === productId)
    if (index !== -1) {
      selectedProducts.value.splice(index, 1)
    }
  }

  // 切换商品选择状态
  const toggleProductSelection = (product: Product) => {
    const index = selectedProducts.value.findIndex(p => p.id === product.id)
    if (index === -1) {
      selectedProducts.value.push(product)
    } else {
      selectedProducts.value.splice(index, 1)
    }
  }

  // 清空选择
  const clearSelection = () => {
    selectedProducts.value = []
  }

  // 全选当前页商品
  const selectAllCurrentPage = () => {
    products.value.forEach(product => {
      if (!selectedProducts.value.find(p => p.id === product.id)) {
        selectedProducts.value.push(product)
      }
    })
  }

  // 更新筛选条件
  const updateFilters = (newFilters: Partial<typeof filters.value>) => {
    filters.value = { ...filters.value, ...newFilters }
    fetchProducts()
  }

  // 重置筛选条件
  const resetFilters = () => {
    filters.value = {
      category: '',
      status: '',
      search: '',
      minScore: 0
    }
    fetchProducts()
  }

  return {
    // 状态
    products,
    recommendations,
    selectedProducts,
    categories,
    loading,
    scrapeTask,
    pagination,
    filters,
    
    // 计算属性
    hasProducts,
    hasRecommendations,
    selectedProductIds,
    isScrapingInProgress,
    
    // 方法
    fetchRecommendations,
    fetchProducts,
    fetchProduct,
    startScraping,
    updateProductStatus,
    batchUpdateStatus,
    fetchCategories,
    selectProduct,
    unselectProduct,
    toggleProductSelection,
    clearSelection,
    selectAllCurrentPage,
    updateFilters,
    resetFilters
  }
})