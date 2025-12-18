<template>
  <div class="progress-indicator">
    <!-- 进度条显示 -->
    <el-progress
      v-if="showProgress"
      :percentage="progress"
      :status="progressStatus"
      :stroke-width="strokeWidth"
      :show-text="showText"
      class="progress-bar"
    >
      <template #default="{ percentage }">
        <span class="progress-text">{{ progressText || `${percentage}%` }}</span>
      </template>
    </el-progress>

    <!-- 状态信息 -->
    <div v-if="statusMessage" class="status-message">
      <el-icon v-if="isLoading" class="loading-icon"><Loading /></el-icon>
      <el-icon v-else-if="progressStatus === 'success'" class="success-icon"><CircleCheck /></el-icon>
      <el-icon v-else-if="progressStatus === 'exception'" class="error-icon"><CircleClose /></el-icon>
      <el-icon v-else class="info-icon"><InfoFilled /></el-icon>
      <span class="message-text">{{ statusMessage }}</span>
    </div>

    <!-- 详细步骤显示 -->
    <el-collapse v-if="steps.length > 0 && showSteps" v-model="activeSteps" class="steps-collapse">
      <el-collapse-item title="查看详细步骤" name="steps">
        <el-steps :active="currentStep" direction="vertical" class="progress-steps">
          <el-step
            v-for="(step, index) in steps"
            :key="index"
            :title="step.title"
            :description="step.description"
            :status="getStepStatus(index)"
          >
            <template #icon>
              <el-icon v-if="getStepStatus(index) === 'process'"><Loading /></el-icon>
              <el-icon v-else-if="getStepStatus(index) === 'finish'"><Check /></el-icon>
              <el-icon v-else-if="getStepStatus(index) === 'error'"><Close /></el-icon>
            </template>
          </el-step>
        </el-steps>
      </el-collapse-item>
    </el-collapse>

    <!-- 操作按钮 -->
    <div v-if="showActions" class="action-buttons">
      <el-button v-if="canCancel && isLoading" @click="onCancel" type="warning" size="small">
        取消操作
      </el-button>
      <el-button v-if="canRetry && progressStatus === 'exception'" @click="onRetry" type="primary" size="small">
        重试
      </el-button>
      <el-button v-if="progressStatus === 'success'" @click="onComplete" type="success" size="small">
        完成
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { 
  Loading, 
  CircleCheck, 
  CircleClose, 
  InfoFilled, 
  Check, 
  Close 
} from '@element-plus/icons-vue'

interface ProgressStep {
  title: string
  description?: string
  status?: 'wait' | 'process' | 'finish' | 'error'
}

interface Props {
  progress?: number
  progressStatus?: 'success' | 'exception' | 'warning' | ''
  progressText?: string
  statusMessage?: string
  isLoading?: boolean
  showProgress?: boolean
  showText?: boolean
  showSteps?: boolean
  showActions?: boolean
  strokeWidth?: number
  steps?: ProgressStep[]
  currentStep?: number
  canCancel?: boolean
  canRetry?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  progress: 0,
  progressStatus: '',
  progressText: '',
  statusMessage: '',
  isLoading: false,
  showProgress: true,
  showText: true,
  showSteps: false,
  showActions: false,
  strokeWidth: 6,
  steps: () => [],
  currentStep: 0,
  canCancel: false,
  canRetry: false
})

const emit = defineEmits<{
  cancel: []
  retry: []
  complete: []
}>()

// 响应式数据
const activeSteps = ref<string[]>([])

// 计算属性
const getStepStatus = (index: number) => {
  if (index < props.currentStep) return 'finish'
  if (index === props.currentStep) return props.isLoading ? 'process' : 'wait'
  return 'wait'
}

// 方法
const onCancel = () => {
  emit('cancel')
}

const onRetry = () => {
  emit('retry')
}

const onComplete = () => {
  emit('complete')
}

// 监听进度变化
watch(() => props.progress, (newProgress) => {
  if (newProgress === 100 && props.progressStatus !== 'exception') {
    // 进度完成时的处理
  }
})
</script>

<style scoped>
.progress-indicator {
  padding: 16px;
  background: #fafafa;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
}

.progress-bar {
  margin-bottom: 12px;
}

.progress-text {
  font-size: 12px;
  color: #606266;
}

.status-message {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  font-size: 14px;
}

.loading-icon {
  animation: rotate 2s linear infinite;
  color: #409eff;
}

.success-icon {
  color: #67c23a;
}

.error-icon {
  color: #f56c6c;
}

.info-icon {
  color: #909399;
}

.message-text {
  color: #606266;
}

.steps-collapse {
  margin-bottom: 12px;
}

.progress-steps {
  margin-top: 12px;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

@keyframes rotate {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 480px) {
  .action-buttons {
    flex-direction: column;
  }
  
  .action-buttons .el-button {
    width: 100%;
  }
}
</style>