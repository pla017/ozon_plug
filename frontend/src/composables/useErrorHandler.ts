import { ref } from 'vue'
import { ElMessage, ElMessageBox, ElNotification } from 'element-plus'
import { AxiosError } from 'axios'

export interface ErrorHandlerOptions {
  showMessage?: boolean
  showNotification?: boolean
  logError?: boolean
  retryable?: boolean
  onRetry?: () => void | Promise<void>
}

export function useErrorHandler() {
  const isLoading = ref(false)
  const error = ref<Error | null>(null)
  const retryCount = ref(0)
  const maxRetries = ref(3)

  // 处理API错误
  const handleApiError = (
    err: AxiosError | Error,
    options: ErrorHandlerOptions = {}
  ) => {
    const {
      showMessage = true,
      showNotification = false,
      logError = true,
      retryable = false,
      onRetry
    } = options

    error.value = err

    if (logError) {
      console.error('API错误:', err)
    }

    let errorMessage = '操作失败，请稍后重试'
    let errorTitle = '错误'

    if (err instanceof AxiosError) {
      const status = err.response?.status
      const data = err.response?.data as any

      switch (status) {
        case 400:
          errorMessage = data?.message || '请求参数错误'
          errorTitle = '请求错误'
          break
        case 401:
          errorMessage = '登录已过期，请重新登录'
          errorTitle = '认证失败'
          break
        case 403:
          errorMessage = '权限不足，无法执行此操作'
          errorTitle = '权限错误'
          break
        case 404:
          errorMessage = '请求的资源不存在'
          errorTitle = '资源不存在'
          break
        case 409:
          errorMessage = data?.message || '数据冲突，请刷新后重试'
          errorTitle = '数据冲突'
          break
        case 422:
          errorMessage = data?.message || '数据验证失败'
          errorTitle = '验证错误'
          break
        case 429:
          errorMessage = '请求过于频繁，请稍后再试'
          errorTitle = '请求限制'
          break
        case 500:
          errorMessage = '服务器内部错误，请联系管理员'
          errorTitle = '服务器错误'
          break
        case 502:
        case 503:
        case 504:
          errorMessage = '服务暂时不可用，请稍后重试'
          errorTitle = '服务不可用'
          break
        default:
          errorMessage = data?.message || err.message || errorMessage
      }
    } else {
      errorMessage = err.message || errorMessage
    }

    // 显示错误消息
    if (showMessage) {
      if (retryable && onRetry && retryCount.value < maxRetries.value) {
        ElMessageBox.confirm(
          `${errorMessage}\n\n是否重试？`,
          errorTitle,
          {
            confirmButtonText: '重试',
            cancelButtonText: '取消',
            type: 'error'
          }
        ).then(() => {
          retry(onRetry)
        }).catch(() => {
          // 用户取消重试
        })
      } else {
        ElMessage.error(errorMessage)
      }
    }

    // 显示通知
    if (showNotification) {
      ElNotification.error({
        title: errorTitle,
        message: errorMessage,
        duration: 0 // 不自动关闭
      })
    }

    return {
      message: errorMessage,
      title: errorTitle,
      status: err instanceof AxiosError ? err.response?.status : undefined
    }
  }

  // 重试操作
  const retry = async (operation: () => void | Promise<void>) => {
    if (retryCount.value >= maxRetries.value) {
      ElMessage.error('重试次数已达上限')
      return
    }

    try {
      retryCount.value++
      isLoading.value = true
      await operation()
      
      // 重试成功，重置计数
      retryCount.value = 0
      error.value = null
      ElMessage.success('操作成功')
    } catch (err) {
      handleApiError(err as Error, {
        retryable: retryCount.value < maxRetries.value,
        onRetry: operation
      })
    } finally {
      isLoading.value = false
    }
  }

  // 安全执行异步操作
  const safeExecute = async <T>(
    operation: () => Promise<T>,
    options: ErrorHandlerOptions = {}
  ): Promise<T | null> => {
    try {
      isLoading.value = true
      error.value = null
      
      const result = await operation()
      return result
    } catch (err) {
      handleApiError(err as Error, options)
      return null
    } finally {
      isLoading.value = false
    }
  }

  // 批量操作错误处理
  const handleBatchErrors = (
    results: Array<{ success: boolean; error?: string; item?: any }>,
    itemName = '项目'
  ) => {
    const successCount = results.filter(r => r.success).length
    const failureCount = results.filter(r => !r.success).length
    
    if (failureCount === 0) {
      ElMessage.success(`所有${itemName}处理成功`)
    } else if (successCount === 0) {
      ElMessage.error(`所有${itemName}处理失败`)
    } else {
      ElMessage.warning(`${successCount}个${itemName}处理成功，${failureCount}个失败`)
      
      // 显示详细错误信息
      const errors = results
        .filter(r => !r.success)
        .map(r => r.error)
        .filter(Boolean)
      
      if (errors.length > 0) {
        ElNotification.error({
          title: '批量操作错误详情',
          message: errors.slice(0, 5).join('\n') + (errors.length > 5 ? '\n...' : ''),
          duration: 0
        })
      }
    }
  }

  // 网络状态检查
  const checkNetworkStatus = () => {
    if (!navigator.onLine) {
      ElMessage.error('网络连接已断开，请检查网络设置')
      return false
    }
    return true
  }

  // 清除错误状态
  const clearError = () => {
    error.value = null
    retryCount.value = 0
  }

  // 设置最大重试次数
  const setMaxRetries = (count: number) => {
    maxRetries.value = count
  }

  return {
    // 状态
    isLoading,
    error,
    retryCount,
    maxRetries,
    
    // 方法
    handleApiError,
    retry,
    safeExecute,
    handleBatchErrors,
    checkNetworkStatus,
    clearError,
    setMaxRetries
  }
}