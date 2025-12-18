<template>
  <div class="listing-manager">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>铺货管理和状态监控</span>
          <div class="header-actions">
            <el-button type="success" @click="startBatchUpload" :disabled="uploadQueue.length === 0">
              <el-icon><Upload /></el-icon>
              批量上传 ({{ uploadQueue.length }})
            </el-button>
            <el-button @click="refreshStatus">
              <el-icon><Refresh /></el-icon>
              刷新状态
            </el-button>
          </div>
        </div>
      </template>

      <!-- 上传进度监控 -->
      <div v-if="isUploading" class="upload-progress">
        <el-alert
          title="正在批量上传商品"
          type="info"
          :closable="false"
          show-icon
        >
          <template #default>
            <el-progress
              :percentage="uploadProgress"
              :status="uploadStatus"
            />
            <p>{{ uploadStatusText }}</p>
          </template>
        </el-alert>
      </div>

      <!-- 状态统计 -->
      <el-row :gutter="20" class="status-stats">
        <el-col :span="6">
          <el-statistic title="待上传" :value="pendingCount" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="上传中" :value="uploadingCount" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="已成功" :value="successCount" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="失败" :value="failedCount" />
        </el-col>
      </el-row>

      <!-- 商品列表 -->
      <el-table
        :data="listingProducts"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="商品标题" min-width="200" />
        <el-table-column prop="category" label="类别" width="120" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="uploadedAt" label="上传时间" width="180">
          <template #default="scope">
            {{ scope.row.uploadedAt || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button
              v-if="scope.row.status === 'pending'"
              size="small"
              type="primary"
              @click="uploadSingle(scope.row)"
            >
              上传
            </el-button>
            <el-button
              v-if="scope.row.status === 'failed'"
              size="small"
              type="warning"
              @click="retryUpload(scope.row)"
            >
              重试
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="removeFromQueue(scope.row)"
            >
              移除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 批量操作 -->
      <div class="batch-actions">
        <el-button
          type="danger"
          :disabled="selectedItems.length === 0"
          @click="batchRemove"
        >
          批量移除 ({{ selectedItems.length }})
        </el-button>
        <el-button
          type="warning"
          :disabled="!hasFailedItems"
          @click="retryAllFailed"
        >
          重试所有失败项
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Refresh } from '@element-plus/icons-vue'

interface ListingProduct {
  id: number
  title: string
  category: string
  price: number
  status: 'pending' | 'uploading' | 'success' | 'failed'
  uploadedAt?: string
  errorMessage?: string
}

// 响应式数据
const listingProducts = ref<ListingProduct[]>([])
const selectedItems = ref<ListingProduct[]>([])
const isUploading = ref(false)
const uploadProgress = ref(0)
const uploadStatus = ref<'success' | 'exception' | undefined>()
const uploadStatusText = ref('')

// 计算属性
const uploadQueue = computed(() => 
  listingProducts.value.filter(p => p.status === 'pending')
)

const pendingCount = computed(() => 
  listingProducts.value.filter(p => p.status === 'pending').length
)

const uploadingCount = computed(() => 
  listingProducts.value.filter(p => p.status === 'uploading').length
)

const successCount = computed(() => 
  listingProducts.value.filter(p => p.status === 'success').length
)

const failedCount = computed(() => 
  listingProducts.value.filter(p => p.status === 'failed').length
)

const hasFailedItems = computed(() => failedCount.value > 0)

// 方法
const refreshStatus = async () => {
  try {
    // 模拟API调用获取最新状态
    ElMessage.success('状态已刷新')
  } catch (error) {
    ElMessage.error('刷新状态失败')
  }
}

const startBatchUpload = async () => {
  if (uploadQueue.value.length === 0) return

  try {
    await ElMessageBox.confirm(
      `确定要上传 ${uploadQueue.value.length} 个商品吗？`,
      '批量上传确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    isUploading.value = true
    uploadProgress.value = 0
    uploadStatus.value = undefined

    const totalItems = uploadQueue.value.length
    let completedItems = 0

    for (const product of uploadQueue.value) {
      product.status = 'uploading'
      uploadStatusText.value = `正在上传: ${product.title}`

      // 模拟上传过程
      await new Promise(resolve => setTimeout(resolve, 1000))

      // 模拟成功/失败
      const success = Math.random() > 0.2 // 80%成功率
      if (success) {
        product.status = 'success'
        product.uploadedAt = new Date().toLocaleString()
      } else {
        product.status = 'failed'
        product.errorMessage = '上传失败：网络错误'
      }

      completedItems++
      uploadProgress.value = Math.round((completedItems / totalItems) * 100)
    }

    isUploading.value = false
    uploadStatus.value = failedCount.value > 0 ? 'exception' : 'success'
    uploadStatusText.value = `上传完成：成功 ${successCount.value} 个，失败 ${failedCount.value} 个`
    
    ElMessage.success('批量上传完成')
  } catch {
    isUploading.value = false
    ElMessage.info('已取消上传')
  }
}

const uploadSingle = async (product: ListingProduct) => {
  product.status = 'uploading'
  
  try {
    // 模拟单个上传
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    const success = Math.random() > 0.1 // 90%成功率
    if (success) {
      product.status = 'success'
      product.uploadedAt = new Date().toLocaleString()
      ElMessage.success(`${product.title} 上传成功`)
    } else {
      product.status = 'failed'
      product.errorMessage = '上传失败：API错误'
      ElMessage.error(`${product.title} 上传失败`)
    }
  } catch (error) {
    product.status = 'failed'
    ElMessage.error('上传过程中发生错误')
  }
}

const retryUpload = (product: ListingProduct) => {
  product.status = 'pending'
  product.errorMessage = undefined
  uploadSingle(product)
}

const retryAllFailed = () => {
  const failedItems = listingProducts.value.filter(p => p.status === 'failed')
  failedItems.forEach(item => {
    item.status = 'pending'
    item.errorMessage = undefined
  })
  ElMessage.success(`已重置 ${failedItems.length} 个失败项目`)
}

const removeFromQueue = (product: ListingProduct) => {
  const index = listingProducts.value.findIndex(p => p.id === product.id)
  if (index > -1) {
    listingProducts.value.splice(index, 1)
    ElMessage.success('已移除商品')
  }
}

const batchRemove = async () => {
  try {
    await ElMessageBox.confirm(
      `确定要移除选中的 ${selectedItems.value.length} 个商品吗？`,
      '批量移除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    selectedItems.value.forEach(item => {
      const index = listingProducts.value.findIndex(p => p.id === item.id)
      if (index > -1) {
        listingProducts.value.splice(index, 1)
      }
    })

    selectedItems.value = []
    ElMessage.success('批量移除完成')
  } catch {
    ElMessage.info('已取消移除')
  }
}

const handleSelectionChange = (selection: ListingProduct[]) => {
  selectedItems.value = selection
}

const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    pending: 'info',
    uploading: 'warning',
    success: 'success',
    failed: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    pending: '待上传',
    uploading: '上传中',
    success: '已成功',
    failed: '失败'
  }
  return textMap[status] || status
}

// 生命周期
onMounted(() => {
  // 模拟初始数据
  listingProducts.value = [
    { id: 1, title: '智能手机保护壳', category: 'electronics', price: 29.99, status: 'pending' },
    { id: 2, title: '运动蓝牙耳机', category: 'electronics', price: 89.99, status: 'success', uploadedAt: '2024-01-15 10:30:00' },
    { id: 3, title: '时尚女士手表', category: 'fashion', price: 159.99, status: 'failed', errorMessage: '网络错误' }
  ]
})
</script>

<style scoped>
.listing-manager {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.upload-progress {
  margin-bottom: 20px;
}

.status-stats {
  margin-bottom: 20px;
}

.batch-actions {
  margin-top: 20px;
  text-align: right;
}

.batch-actions .el-button {
  margin-left: 10px;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    gap: 10px;
  }
  
  .header-actions {
    width: 100%;
    justify-content: center;
  }
  
  .status-stats .el-col {
    margin-bottom: 10px;
  }
}
</style>