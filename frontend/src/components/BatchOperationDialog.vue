<template>
  <el-dialog
    v-model="dialogVisible"
    :title="dialogTitle"
    :width="dialogWidth"
    :before-close="handleClose"
    class="batch-operation-dialog"
  >
    <!-- 操作确认内容 -->
    <div class="dialog-content">
      <div class="operation-summary">
        <el-icon class="warning-icon"><WarningFilled /></el-icon>
        <div class="summary-text">
          <h3>{{ operationTitle }}</h3>
          <p>{{ operationDescription }}</p>
        </div>
      </div>

      <!-- 选中项目列表 -->
      <div v-if="selectedItems.length > 0" class="selected-items">
        <h4>将要操作的项目 ({{ selectedItems.length }} 项):</h4>
        <div class="items-list">
          <div 
            v-for="item in displayItems" 
            :key="item.id" 
            class="item-row"
          >
            <el-icon><Document /></el-icon>
            <span class="item-name">{{ item.name }}</span>
            <el-tag v-if="item.status" :type="getStatusType(item.status)" size="small">
              {{ item.status }}
            </el-tag>
          </div>
          <div v-if="selectedItems.length > maxDisplayItems" class="more-items">
            还有 {{ selectedItems.length - maxDisplayItems }} 个项目...
          </div>
        </div>
      </div>

      <!-- 操作选项 -->
      <div v-if="operationOptions.length > 0" class="operation-options">
        <h4>操作选项:</h4>
        <el-radio-group v-model="selectedOption" class="options-group">
          <el-radio 
            v-for="option in operationOptions" 
            :key="option.value" 
            :value="option.value"
            class="option-item"
          >
            <div class="option-content">
              <span class="option-title">{{ option.label }}</span>
              <span class="option-description">{{ option.description }}</span>
            </div>
          </el-radio>
        </el-radio-group>
      </div>

      <!-- 风险提示 -->
      <el-alert
        v-if="riskLevel !== 'low'"
        :title="riskTitle"
        :description="riskDescription"
        :type="riskLevel === 'high' ? 'error' : 'warning'"
        :closable="false"
        class="risk-alert"
      />

      <!-- 确认输入 -->
      <div v-if="requireConfirmation" class="confirmation-input">
        <p>请输入 <strong>{{ confirmationText }}</strong> 来确认此操作:</p>
        <el-input
          v-model="confirmationInput"
          :placeholder="`请输入 ${confirmationText}`"
          class="confirm-input"
        />
      </div>
    </div>

    <!-- 对话框按钮 -->
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel">取消</el-button>
        <el-button 
          type="primary" 
          :disabled="!canConfirm"
          :loading="isProcessing"
          @click="handleConfirm"
        >
          {{ confirmButtonText }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { WarningFilled, Document } from '@element-plus/icons-vue'

interface SelectedItem {
  id: string | number
  name: string
  status?: string
  [key: string]: any
}

interface OperationOption {
  value: string
  label: string
  description?: string
}

interface Props {
  visible?: boolean
  operationType?: string
  operationTitle?: string
  operationDescription?: string
  selectedItems?: SelectedItem[]
  operationOptions?: OperationOption[]
  riskLevel?: 'low' | 'medium' | 'high'
  riskTitle?: string
  riskDescription?: string
  requireConfirmation?: boolean
  confirmationText?: string
  confirmButtonText?: string
  dialogWidth?: string
  maxDisplayItems?: number
  isProcessing?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  visible: false,
  operationType: 'batch',
  operationTitle: '批量操作确认',
  operationDescription: '您确定要执行此批量操作吗？',
  selectedItems: () => [],
  operationOptions: () => [],
  riskLevel: 'low',
  riskTitle: '操作风险提示',
  riskDescription: '此操作可能会影响多个项目，请谨慎操作。',
  requireConfirmation: false,
  confirmationText: '确认',
  confirmButtonText: '确认执行',
  dialogWidth: '600px',
  maxDisplayItems: 5,
  isProcessing: false
})

const emit = defineEmits<{
  'update:visible': [value: boolean]
  confirm: [data: { option?: string; items: SelectedItem[] }]
  cancel: []
}>()

// 响应式数据
const dialogVisible = ref(props.visible)
const selectedOption = ref('')
const confirmationInput = ref('')

// 计算属性
const dialogTitle = computed(() => {
  return `${props.operationTitle} - ${props.selectedItems.length} 项`
})

const displayItems = computed(() => {
  return props.selectedItems.slice(0, props.maxDisplayItems)
})

const canConfirm = computed(() => {
  // 检查是否需要选择操作选项
  if (props.operationOptions.length > 0 && !selectedOption.value) {
    return false
  }
  
  // 检查是否需要确认输入
  if (props.requireConfirmation && confirmationInput.value !== props.confirmationText) {
    return false
  }
  
  return props.selectedItems.length > 0 && !props.isProcessing
})

// 方法
const getStatusType = (status: string) => {
  const statusMap: Record<string, string> = {
    'active': 'success',
    'pending': 'warning',
    'failed': 'danger',
    'completed': 'info'
  }
  return statusMap[status] || 'info'
}

const handleClose = (done: () => void) => {
  if (props.isProcessing) {
    return // 处理中不允许关闭
  }
  handleCancel()
  done()
}

const handleCancel = () => {
  dialogVisible.value = false
  emit('update:visible', false)
  emit('cancel')
  resetForm()
}

const handleConfirm = () => {
  if (!canConfirm.value) return
  
  const confirmData = {
    option: selectedOption.value || undefined,
    items: props.selectedItems
  }
  
  emit('confirm', confirmData)
}

const resetForm = () => {
  selectedOption.value = ''
  confirmationInput.value = ''
}

// 监听器
watch(() => props.visible, (newValue) => {
  dialogVisible.value = newValue
  if (newValue) {
    resetForm()
    // 如果只有一个选项，自动选中
    if (props.operationOptions.length === 1) {
      selectedOption.value = props.operationOptions[0].value
    }
  }
})

watch(dialogVisible, (newValue) => {
  emit('update:visible', newValue)
})
</script>

<style scoped>
.batch-operation-dialog {
  --el-dialog-padding-primary: 20px;
}

.dialog-content {
  max-height: 60vh;
  overflow-y: auto;
}

.operation-summary {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 20px;
  padding: 16px;
  background: #fdf6ec;
  border-radius: 6px;
  border: 1px solid #faecd8;
}

.warning-icon {
  color: #e6a23c;
  font-size: 24px;
  margin-top: 2px;
}

.summary-text h3 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 16px;
}

.summary-text p {
  margin: 0;
  color: #606266;
  font-size: 14px;
}

.selected-items {
  margin-bottom: 20px;
}

.selected-items h4 {
  margin: 0 0 12px 0;
  color: #303133;
  font-size: 14px;
}

.items-list {
  max-height: 200px;
  overflow-y: auto;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  padding: 8px;
}

.item-row {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.item-row:hover {
  background-color: #f5f7fa;
}

.item-name {
  flex: 1;
  font-size: 14px;
  color: #606266;
}

.more-items {
  padding: 8px;
  text-align: center;
  color: #909399;
  font-size: 12px;
  font-style: italic;
}

.operation-options {
  margin-bottom: 20px;
}

.operation-options h4 {
  margin: 0 0 12px 0;
  color: #303133;
  font-size: 14px;
}

.options-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-item {
  margin-right: 0;
  padding: 12px;
  border: 1px solid #e4e7ed;
  border-radius: 6px;
  transition: all 0.2s;
}

.option-item:hover {
  border-color: #409eff;
  background-color: #f0f9ff;
}

.option-item.is-checked {
  border-color: #409eff;
  background-color: #ecf5ff;
}

.option-content {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.option-title {
  font-weight: 500;
  color: #303133;
}

.option-description {
  font-size: 12px;
  color: #909399;
}

.risk-alert {
  margin-bottom: 20px;
}

.confirmation-input {
  margin-bottom: 20px;
}

.confirmation-input p {
  margin: 0 0 8px 0;
  color: #606266;
  font-size: 14px;
}

.confirm-input {
  width: 100%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

@media (max-width: 768px) {
  .batch-operation-dialog {
    --el-dialog-width: 90vw;
  }
  
  .operation-summary {
    flex-direction: column;
    text-align: center;
  }
  
  .dialog-footer {
    flex-direction: column-reverse;
  }
  
  .dialog-footer .el-button {
    width: 100%;
  }
}
</style>