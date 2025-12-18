import axios, { AxiosInstance, AxiosRequestConfig, AxiosResponse, AxiosError } from 'axios'
import { ElMessage, ElNotification } from 'element-plus'

// API基础配置
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api'
const REQUEST_TIMEOUT = 30000

// 创建Axios实例
const apiClient: AxiosInstance = axios.create({
  baseURL: API_BASE_URL,
  timeout: REQUEST_TIMEOUT,
  headers: {
    'Content-Type': 'application/json',
    'Accept': 'application/json'
  }
})

// 请求拦截器
apiClient.interceptors.request.use(
  (config: AxiosRequestConfig) => {
    // 添加认证token
    const token = localStorage.getItem('auth_token')
    if (token && config.headers) {
      config.headers.Authorization = `Bearer ${token}`
    }

    // 添加请求ID用于追踪
    const requestId = generateRequestId()
    if (config.headers) {
      config.headers['X-Request-ID'] = requestId
    }

    // 记录请求日志
    console.log(`[API Request] ${config.method?.toUpperCase()} ${config.url}`, {
      requestId,
      data: config.data,
      params: config.params
    })

    return config
  },
  (error: AxiosError) => {
    console.error('[API Request Error]', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
apiClient.interceptors.response.use(
  (response: AxiosResponse) => {
    // 记录响应日志
    const requestId = response.config.headers?.['X-Request-ID']
    console.log(`[API Response] ${response.status} ${response.config.url}`, {
      requestId,
      data: response.data
    })

    return response
  },
  (error: AxiosError) => {
    const requestId = error.config?.headers?.['X-Request-ID']
    console.error(`[API Response Error] ${error.response?.status} ${error.config?.url}`, {
      requestId,
      error: error.response?.data
    })

    // 统一错误处理
    handleApiError(error)
    return Promise.reject(error)
  }
)

// 生成请求ID
function generateRequestId(): string {
  return `req_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`
}

// 统一错误处理
function handleApiError(error: AxiosError) {
  const status = error.response?.status
  const message = (error.response?.data as any)?.message || error.message

  switch (status) {
    case 401:
      // 未授权，清除token并跳转登录
      localStorage.removeItem('auth_token')
      ElMessage.error('登录已过期，请重新登录')
      // 这里可以添加路由跳转到登录页
      break
    
    case 403:
      ElMessage.error('权限不足，无法执行此操作')
      break
    
    case 404:
      ElMessage.error('请求的资源不存在')
      break
    
    case 429:
      ElMessage.warning('请求过于频繁，请稍后再试')
      break
    
    case 500:
      ElNotification.error({
        title: '服务器错误',
        message: '服务器内部错误，请联系管理员'
      })
      break
    
    case 502:
    case 503:
    case 504:
      ElNotification.error({
        title: '服务不可用',
        message: '服务暂时不可用，请稍后重试'
      })
      break
    
    default:
      if (error.code === 'ECONNABORTED') {
        ElMessage.error('请求超时，请检查网络连接')
      } else if (error.code === 'ERR_NETWORK') {
        ElMessage.error('网络连接失败，请检查网络设置')
      } else {
        ElMessage.error(message || '请求失败，请稍后重试')
      }
  }
}

// API响应类型定义
export interface ApiResponse<T = any> {
  success: boolean
  data: T
  message?: string
  code?: string
}

// 分页响应类型
export interface PageResponse<T = any> {
  content: T[]
  totalElements: number
  totalPages: number
  size: number
  number: number
  first: boolean
  last: boolean
}

// 导出API客户端
export default apiClient
export { API_BASE_URL, REQUEST_TIMEOUT }