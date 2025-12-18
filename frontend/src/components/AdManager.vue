<template>
  <div class="ad-manager">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>广告管理和优化</span>
          <div class="header-actions">
            <el-button type="primary" @click="createCampaign">
              <el-icon><Plus /></el-icon>
              创建广告活动
            </el-button>
            <el-button 
              type="success" 
              :disabled="selectedCampaigns.length === 0"
              @click="showBatchOperationDialog"
              data-testid="batch-operation-btn"
            >
              <el-icon><Operation /></el-icon>
              批量操作
            </el-button>
            <el-button @click="refreshData">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
          </div>
        </div>
      </template>

      <!-- 广告概览 -->
      <el-row :gutter="20" class="ad-overview">
        <el-col :span="6">
          <el-statistic title="活跃广告" :value="activeCampaigns" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="今日花费" :value="todaySpend" prefix="¥" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="平均ROI" :value="averageROI" suffix="%" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="总点击量" :value="totalClicks" />
        </el-col>
      </el-row>

      <!-- 广告活动列表 -->
      <el-table 
        :data="adCampaigns" 
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="name" label="活动名称" min-width="150" />
        <el-table-column prop="budget" label="预算" width="100">
          <template #default="scope">
            ¥{{ scope.row.budget }}
          </template>
        </el-table-column>
        <el-table-column prop="spend" label="已花费" width="100">
          <template #default="scope">
            ¥{{ scope.row.spend }}
          </template>
        </el-table-column>
        <el-table-column prop="clicks" label="点击量" width="100" />
        <el-table-column prop="conversions" label="转化量" width="100" />
        <el-table-column prop="roi" label="ROI" width="100">
          <template #default="scope">
            {{ scope.row.roi }}%
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="editCampaign(scope.row)">
              编辑
            </el-button>
            <el-button
              size="small"
              :type="scope.row.status === 'active' ? 'warning' : 'success'"
              @click="toggleCampaign(scope.row)"
            >
              {{ scope.row.status === 'active' ? '暂停' : '启动' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 实时进度指示器 -->
      <ProgressIndicator
        v-if="showProgress"
        :progress="operationProgress"
        :progress-status="progressStatus"
        :status-message="progressMessage"
        :is-loading="isProcessing"
        :show-steps="true"
        :steps="operationSteps"
        :current-step="currentStep"
        :show-actions="true"
        :can-cancel="true"
        :can-retry="progressStatus === 'exception'"
        @cancel="cancelOperation"
        @retry="retryOperation"
        @complete="completeOperation"
      />

      <!-- 批量操作确认对话框 -->
      <BatchOperationDialog
        v-model:visible="batchDialogVisible"
        :operation-title="batchOperation.title"
        :operation-description="batchOperation.description"
        :selected-items="batchOperation.items"
        :operation-options="batchOperation.options"
        :risk-level="batchOperation.riskLevel"
        :risk-description="batchOperation.riskDescription"
        :require-confirmation="batchOperation.requireConfirmation"
        :confirmation-text="batchOperation.confirmationText"
        :is-processing="isProcessing"
        @confirm="handleBatchConfirm"
        @cancel="handleBatchCancel"
      />

      <!-- 通知中心 -->
      <NotificationCenter ref="notificationCenter" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Refresh, Operation } from '@element-plus/icons-vue'
import ProgressIndicator from './ProgressIndicator.vue'
import BatchOperationDialog from './BatchOperationDialog.vue'
import NotificationCenter from './NotificationCenter.vue'

interface AdCampaign {
  id: number
  name: string
  budget: number
  spend: number
  clicks: number
  conversions: number
  roi: number
  status: 'active' | 'paused' | 'completed'
}

interface BatchOperation {
  title: string
  description: string
  items: any[]
  options: { value: string; label: string; description?: string }[]
  riskLevel: 'low' | 'medium' | 'high'
  riskDescription: string
  requireConfirmation: boolean
  confirmationText: string
}

interface OperationStep {
  title: string
  description?: string
  status?: 'wait' | 'process' | 'finish' | 'error'
}

// 响应式数据
const adCampaigns = ref<AdCampaign[]>([])
const selectedCampaigns = ref<AdCampaign[]>([])
const batchDialogVisible = ref(false)
const showProgress = ref(false)
const isProcessing = ref(false)
const operationProgress = ref(0)
const progressStatus = ref<'success' | 'exception' | 'warning' | ''>('')
const progressMessage = ref('')
const currentStep = ref(0)
const notificationCenter = ref()

const batchOperation = ref<BatchOperation>({
  title: '',
  description: '',
  items: [],
  options: [],
  riskLevel: 'low',
  riskDescription: '',
  requireConfirmation: false,
  confirmationText: ''
})

const operationSteps = ref<OperationStep[]>([
  { title: '准备操作', description: '验证选中的广告活动' },
  { title: '执行操作', description: '批量更新广告活动状态' },
  { title: '同步数据', description: '同步到Ozon平台' },
  { title: '完成操作', description: '更新本地数据' }
])

// 计算属性
const activeCampaigns = computed(() => 
  adCampaigns.value.filter(c => c.status === 'active').length
)

const todaySpend = computed(() => 
  adCampaigns.value.reduce((sum, c) => sum + c.spend, 0)
)

const averageROI = computed(() => {
  if (adCampaigns.value.length === 0) return 0
  const total = adCampaigns.value.reduce((sum, c) => sum + c.roi, 0)
  return Math.round((total / adCampaigns.value.length) * 10) / 10
})

const totalClicks = computed(() => 
  adCampaigns.value.reduce((sum, c) => sum + c.clicks, 0)
)

// 方法
const refreshData = () => {
  ElMessage.success('广告数据已刷新')
  
  // 发送通知
  if (notificationCenter.value) {
    notificationCenter.value.addNotification({
      type: 'info',
      category: 'system',
      title: '数据刷新',
      message: '广告数据已成功刷新'
    })
  }
}

const createCampaign = () => {
  ElMessage.info('创建广告活动功能')
}

const editCampaign = (campaign: AdCampaign) => {
  ElMessage.info(`编辑广告活动: ${campaign.name}`)
}

const toggleCampaign = (campaign: AdCampaign) => {
  const oldStatus = campaign.status
  campaign.status = campaign.status === 'active' ? 'paused' : 'active'
  const action = campaign.status === 'active' ? '启动' : '暂停'
  
  ElMessage.success(`广告活动已${action}`)
  
  // 发送通知
  if (notificationCenter.value) {
    notificationCenter.value.addNotification({
      type: 'success',
      category: 'business',
      title: `广告活动${action}`,
      message: `${campaign.name} 已${action}`,
      actionable: true
    })
  }
}

const handleSelectionChange = (selection: AdCampaign[]) => {
  selectedCampaigns.value = selection
}

const showBatchOperationDialog = () => {
  if (selectedCampaigns.value.length === 0) {
    ElMessage.warning('请先选择要操作的广告活动')
    return
  }

  batchOperation.value = {
    title: '批量广告活动操作',
    description: `您选择了 ${selectedCampaigns.value.length} 个广告活动，请选择要执行的操作：`,
    items: selectedCampaigns.value.map(campaign => ({
      id: campaign.id,
      name: campaign.name,
      status: campaign.status
    })),
    options: [
      {
        value: 'activate',
        label: '批量启动',
        description: '启动所有选中的广告活动'
      },
      {
        value: 'pause',
        label: '批量暂停',
        description: '暂停所有选中的广告活动'
      },
      {
        value: 'delete',
        label: '批量删除',
        description: '删除所有选中的广告活动（不可恢复）'
      }
    ],
    riskLevel: selectedCampaigns.value.length > 5 ? 'high' : 'medium',
    riskDescription: selectedCampaigns.value.length > 5 
      ? '您选择了大量广告活动，此操作可能会显著影响您的广告投放策略。'
      : '此批量操作将同时影响多个广告活动，请确认操作无误。',
    requireConfirmation: selectedCampaigns.value.length > 10,
    confirmationText: '确认批量操作'
  }

  batchDialogVisible.value = true
}

const handleBatchConfirm = async (data: { option?: string; items: any[] }) => {
  if (!data.option) return

  isProcessing.value = true
  showProgress.value = true
  operationProgress.value = 0
  progressStatus.value = ''
  progressMessage.value = '开始批量操作...'
  currentStep.value = 0

  try {
    // 模拟批量操作过程
    for (let i = 0; i < operationSteps.value.length; i++) {
      currentStep.value = i
      progressMessage.value = operationSteps.value[i].description || ''
      
      // 模拟操作延迟
      await new Promise(resolve => setTimeout(resolve, 1000))
      
      operationProgress.value = ((i + 1) / operationSteps.value.length) * 100
    }

    // 执行实际操作
    selectedCampaigns.value.forEach(campaign => {
      switch (data.option) {
        case 'activate':
          campaign.status = 'active'
          break
        case 'pause':
          campaign.status = 'paused'
          break
        case 'delete':
          const index = adCampaigns.value.findIndex(c => c.id === campaign.id)
          if (index > -1) {
            adCampaigns.value.splice(index, 1)
          }
          break
      }
    })

    progressStatus.value = 'success'
    progressMessage.value = '批量操作完成'
    
    // 发送成功通知
    if (notificationCenter.value) {
      notificationCenter.value.addNotification({
        type: 'success',
        category: 'business',
        title: '批量操作成功',
        message: `成功处理了 ${data.items.length} 个广告活动`,
        actionable: false
      })
    }

    ElMessage.success('批量操作完成')
    
  } catch (error) {
    progressStatus.value = 'exception'
    progressMessage.value = '操作失败，请重试'
    
    // 发送错误通知
    if (notificationCenter.value) {
      notificationCenter.value.addNotification({
        type: 'error',
        category: 'system',
        title: '批量操作失败',
        message: '批量操作过程中发生错误，请检查网络连接后重试',
        actionable: true
      })
    }
    
    ElMessage.error('批量操作失败')
  } finally {
    isProcessing.value = false
    batchDialogVisible.value = false
    
    // 3秒后隐藏进度指示器
    setTimeout(() => {
      showProgress.value = false
    }, 3000)
  }
}

const handleBatchCancel = () => {
  batchDialogVisible.value = false
}

const cancelOperation = () => {
  isProcessing.value = false
  showProgress.value = false
  progressMessage.value = '操作已取消'
  ElMessage.info('操作已取消')
}

const retryOperation = () => {
  // 重新执行批量操作
  if (selectedCampaigns.value.length > 0) {
    handleBatchConfirm({
      option: batchOperation.value.options[0]?.value,
      items: batchOperation.value.items
    })
  }
}

const completeOperation = () => {
  showProgress.value = false
  selectedCampaigns.value = []
}

const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    active: 'success',
    paused: 'warning',
    completed: 'info'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    active: '活跃',
    paused: '暂停',
    completed: '已完成'
  }
  return textMap[status] || status
}

// 生命周期
onMounted(() => {
  // 模拟初始数据
  adCampaigns.value = [
    {
      id: 1,
      name: '电子产品推广',
      budget: 1000,
      spend: 450,
      clicks: 1250,
      conversions: 45,
      roi: 180,
      status: 'active'
    },
    {
      id: 2,
      name: '服装类目广告',
      budget: 800,
      spend: 320,
      clicks: 890,
      conversions: 28,
      roi: 145,
      status: 'active'
    }
  ]
})
</script>

<style scoped>
.ad-manager {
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

.ad-overview {
  margin-bottom: 20px;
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
  
  .ad-overview .el-col {
    margin-bottom: 10px;
  }
}
</style>