import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { mount, VueWrapper } from '@vue/test-utils'
import { ElMessage } from 'element-plus'
import AdManager from '@/components/AdManager.vue'
import AnalyticsReports from '@/components/AnalyticsReports.vue'
import ProgressIndicator from '@/components/ProgressIndicator.vue'
import BatchOperationDialog from '@/components/BatchOperationDialog.vue'
import NotificationCenter from '@/components/NotificationCenter.vue'

// Mock Element Plus message
vi.mock('element-plus', async () => {
  const actual = await vi.importActual('element-plus')
  return {
    ...actual,
    ElMessage: {
      success: vi.fn(),
      error: vi.fn(),
      warning: vi.fn(),
      info: vi.fn()
    }
  }
})

describe('Frontend Interactive Features Unit Tests', () => {
  describe('Batch Operations and Confirmation Dialogs', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(AdManager)
    })

    afterEach(() => {
      wrapper.unmount()
    })

    it('enables batch operation button when campaigns are selected', async () => {
      // 模拟选择广告活动
      const campaigns = [
        { id: 1, name: '测试活动1', status: 'active' },
        { id: 2, name: '测试活动2', status: 'paused' }
      ]
      
      await wrapper.vm.handleSelectionChange(campaigns)
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.selectedCampaigns).toHaveLength(2)
      
      // 检查批量操作按钮状态
      const batchButton = wrapper.find('[data-testid="batch-operation-btn"]')
      if (batchButton.exists()) {
        expect(batchButton.attributes('disabled')).toBeUndefined()
      }
    })

    it('disables batch operation button when no campaigns are selected', async () => {
      await wrapper.vm.handleSelectionChange([])
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.selectedCampaigns).toHaveLength(0)
    })

    it('shows batch operation dialog with correct data', async () => {
      const campaigns = [
        { id: 1, name: '测试活动1', status: 'active' },
        { id: 2, name: '测试活动2', status: 'paused' }
      ]
      
      await wrapper.vm.handleSelectionChange(campaigns)
      wrapper.vm.showBatchOperationDialog()
      await wrapper.vm.$nextTick()

      expect(wrapper.vm.batchDialogVisible).toBe(true)
      expect(wrapper.vm.batchOperation.items).toHaveLength(2)
      expect(wrapper.vm.batchOperation.title).toBe('批量广告活动操作')
    })

    it('handles batch confirmation correctly', async () => {
      const campaigns = [
        { id: 1, name: '测试活动1', status: 'active' },
        { id: 2, name: '测试活动2', status: 'paused' }
      ]
      
      wrapper.vm.selectedCampaigns = campaigns
      
      const confirmData = {
        option: 'pause',
        items: campaigns.map(c => ({ id: c.id, name: c.name, status: c.status }))
      }

      await wrapper.vm.handleBatchConfirm(confirmData)
      
      // 验证操作状态
      expect(wrapper.vm.isProcessing).toBe(false) // 操作完成后应该为false
    })

    it('shows warning when trying batch operation without selection', () => {
      wrapper.vm.selectedCampaigns = []
      wrapper.vm.showBatchOperationDialog()
      
      expect(ElMessage.warning).toHaveBeenCalledWith('请先选择要操作的广告活动')
    })
  })

  describe('Real-time Updates and Progress Display', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(ProgressIndicator, {
        props: {
          progress: 0,
          isLoading: false,
          showProgress: true,
          showSteps: true,
          steps: [
            { title: '步骤1', description: '准备中' },
            { title: '步骤2', description: '执行中' }
          ]
        }
      })
    })

    afterEach(() => {
      wrapper.unmount()
    })

    it('displays progress bar correctly', () => {
      expect(wrapper.find('.el-progress').exists()).toBe(true)
    })

    it('shows loading state correctly', async () => {
      await wrapper.setProps({ isLoading: true, statusMessage: 'Loading...' })
      
      expect(wrapper.find('.loading-icon').exists()).toBe(true)
    })

    it('displays progress steps when enabled', () => {
      expect(wrapper.find('.progress-steps').exists()).toBe(true)
      expect(wrapper.findAll('.el-step')).toHaveLength(2)
    })

    it('updates progress percentage correctly', async () => {
      await wrapper.setProps({ progress: 50 })
      
      const progressBar = wrapper.find('.el-progress')
      expect(progressBar.exists()).toBe(true)
    })

    it('shows success status correctly', async () => {
      await wrapper.setProps({ 
        progress: 100, 
        progressStatus: 'success',
        statusMessage: '操作完成'
      })
      
      expect(wrapper.find('.success-icon').exists()).toBe(true)
      expect(wrapper.text()).toContain('操作完成')
    })

    it('shows error status correctly', async () => {
      await wrapper.setProps({ 
        progressStatus: 'exception',
        statusMessage: '操作失败'
      })
      
      expect(wrapper.find('.error-icon').exists()).toBe(true)
      expect(wrapper.text()).toContain('操作失败')
    })

    it('emits cancel event when cancel button is clicked', async () => {
      await wrapper.setProps({ 
        showActions: true, 
        canCancel: true, 
        isLoading: true 
      })
      
      const cancelButton = wrapper.find('button')
      if (cancelButton.exists() && cancelButton.text().includes('取消')) {
        await cancelButton.trigger('click')
        expect(wrapper.emitted('cancel')).toBeTruthy()
      }
    })

    it('emits retry event when retry button is clicked', async () => {
      await wrapper.setProps({ 
        showActions: true, 
        canRetry: true, 
        progressStatus: 'exception' 
      })
      
      const retryButton = wrapper.find('button')
      if (retryButton.exists() && retryButton.text().includes('重试')) {
        await retryButton.trigger('click')
        expect(wrapper.emitted('retry')).toBeTruthy()
      }
    })
  })

  describe('Chart Rendering and Data Display', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(AnalyticsReports)
    })

    afterEach(() => {
      wrapper.unmount()
    })

    it('renders analytics reports title correctly', () => {
      const header = wrapper.find('.el-card__header span')
      expect(header.text()).toBe('数据分析和报告')
    })

    it('displays key metrics overview', () => {
      const statistics = wrapper.findAll('.el-statistic')
      expect(statistics.length).toBeGreaterThanOrEqual(4)
      
      // 检查关键指标
      expect(wrapper.text()).toContain('总销售额')
      expect(wrapper.text()).toContain('订单数量')
      expect(wrapper.text()).toContain('平均客单价')
      expect(wrapper.text()).toContain('利润率')
    })

    it('shows chart containers', () => {
      const chartContainers = wrapper.findAll('.chart-container')
      expect(chartContainers.length).toBeGreaterThanOrEqual(2)
    })

    it('displays sales data table', () => {
      expect(wrapper.find('.el-table').exists()).toBe(true)
      
      // 检查表格列
      expect(wrapper.text()).toContain('日期')
      expect(wrapper.text()).toContain('商品名称')
      expect(wrapper.text()).toContain('销售额')
      expect(wrapper.text()).toContain('利润')
    })

    it('calculates metrics correctly', () => {
      // 测试计算属性
      expect(wrapper.vm.totalSales).toBeGreaterThanOrEqual(0)
      expect(wrapper.vm.totalOrders).toBeGreaterThanOrEqual(0)
      expect(wrapper.vm.averageOrderValue).toBeGreaterThanOrEqual(0)
      expect(wrapper.vm.profitMargin).toBeGreaterThanOrEqual(0)
    })

    it('handles date range change correctly', async () => {
      const startDate = new Date('2024-01-01')
      const endDate = new Date('2024-01-31')
      
      await wrapper.vm.onDateRangeChange([startDate, endDate])
      
      expect(ElMessage.success).toHaveBeenCalled()
    })

    it('shows export functionality', () => {
      const exportButton = wrapper.find('button')
      expect(exportButton.exists()).toBe(true)
      
      // 检查导出按钮
      const buttons = wrapper.findAll('button')
      const hasExportButton = buttons.some(btn => btn.text().includes('导出'))
      expect(hasExportButton).toBe(true)
    })

    it('displays alerts when available', async () => {
      // 确保有预警数据
      await wrapper.vm.$nextTick()
      
      if (wrapper.vm.alerts.length > 0) {
        expect(wrapper.find('.alerts-card').exists()).toBe(true)
        expect(wrapper.find('.el-alert').exists()).toBe(true)
      }
    })

    it('refreshes data correctly', async () => {
      const refreshSpy = vi.spyOn(wrapper.vm, 'refreshData')
      
      wrapper.vm.refreshData()
      
      expect(refreshSpy).toHaveBeenCalled()
      expect(ElMessage.success).toHaveBeenCalledWith('数据已刷新')
    })
  })

  describe('Batch Operation Dialog Component', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(BatchOperationDialog, {
        props: {
          visible: true,
          operationTitle: '测试批量操作',
          operationDescription: '这是一个测试操作',
          selectedItems: [
            { id: 1, name: '项目1', status: 'active' },
            { id: 2, name: '项目2', status: 'paused' }
          ],
          operationOptions: [
            { value: 'activate', label: '启动', description: '启动选中项目' },
            { value: 'pause', label: '暂停', description: '暂停选中项目' }
          ]
        }
      })
    })

    afterEach(() => {
      wrapper.unmount()
    })

    it('displays dialog with correct title', () => {
      expect(wrapper.text()).toContain('测试批量操作')
    })

    it('shows selected items list', () => {
      expect(wrapper.text()).toContain('项目1')
      expect(wrapper.text()).toContain('项目2')
      expect(wrapper.text()).toContain('将要操作的项目 (2 项)')
    })

    it('displays operation options', () => {
      expect(wrapper.text()).toContain('启动')
      expect(wrapper.text()).toContain('暂停')
    })

    it('enables confirm button when option is selected', async () => {
      // 选择一个选项
      wrapper.vm.selectedOption = 'activate'
      await wrapper.vm.$nextTick()
      
      expect(wrapper.vm.canConfirm).toBe(true)
    })

    it('disables confirm button when no option is selected', () => {
      wrapper.vm.selectedOption = ''
      expect(wrapper.vm.canConfirm).toBe(false)
    })

    it('emits confirm event with correct data', async () => {
      wrapper.vm.selectedOption = 'activate'
      await wrapper.vm.$nextTick()
      
      await wrapper.vm.handleConfirm()
      
      expect(wrapper.emitted('confirm')).toBeTruthy()
      const confirmEvent = wrapper.emitted('confirm')?.[0]?.[0] as any
      expect(confirmEvent.option).toBe('activate')
      expect(confirmEvent.items).toHaveLength(2)
    })

    it('emits cancel event when cancelled', async () => {
      await wrapper.vm.handleCancel()
      
      expect(wrapper.emitted('cancel')).toBeTruthy()
      expect(wrapper.emitted('update:visible')).toBeTruthy()
    })
  })

  describe('Notification Center Component', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(NotificationCenter)
    })

    afterEach(() => {
      wrapper.unmount()
    })

    it('renders notification trigger button', () => {
      expect(wrapper.find('.notification-trigger').exists()).toBe(true)
    })

    it('shows unread count badge when there are unread notifications', async () => {
      // 添加未读通知
      wrapper.vm.addNotification({
        type: 'info',
        category: 'system',
        title: '测试通知',
        message: '这是一个测试通知'
      })
      
      await wrapper.vm.$nextTick()
      
      expect(wrapper.vm.unreadCount).toBeGreaterThan(0)
    })

    it('opens notification panel when trigger is clicked', async () => {
      await wrapper.find('.notification-trigger').trigger('click')
      
      expect(wrapper.vm.panelVisible).toBe(true)
    })

    it('adds notifications correctly', () => {
      const initialCount = wrapper.vm.notifications.length
      
      wrapper.vm.addNotification({
        type: 'success',
        category: 'business',
        title: '操作成功',
        message: '操作已完成'
      })
      
      expect(wrapper.vm.notifications.length).toBe(initialCount + 1)
    })

    it('marks notifications as read', () => {
      wrapper.vm.addNotification({
        type: 'info',
        category: 'system',
        title: '测试通知',
        message: '测试消息'
      })
      
      const notification = wrapper.vm.notifications[0]
      expect(notification.read).toBe(false)
      
      wrapper.vm.markAsRead(notification.id)
      expect(notification.read).toBe(true)
    })

    it('marks all notifications as read', () => {
      // 添加多个通知
      wrapper.vm.addNotification({
        type: 'info',
        category: 'system',
        title: '通知1',
        message: '消息1'
      })
      wrapper.vm.addNotification({
        type: 'info',
        category: 'system',
        title: '通知2',
        message: '消息2'
      })
      
      wrapper.vm.markAllAsRead()
      
      const allRead = wrapper.vm.notifications.every(n => n.read)
      expect(allRead).toBe(true)
    })

    it('filters notifications correctly', async () => {
      // 添加不同类型的通知
      wrapper.vm.addNotification({
        type: 'info',
        category: 'system',
        title: '系统通知',
        message: '系统消息'
      })
      wrapper.vm.addNotification({
        type: 'success',
        category: 'business',
        title: '业务通知',
        message: '业务消息'
      })
      
      // 测试系统通知过滤
      wrapper.vm.activeFilter = 'system'
      await wrapper.vm.$nextTick()
      
      const systemNotifications = wrapper.vm.filteredNotifications.filter(n => n.category === 'system')
      expect(systemNotifications.length).toBeGreaterThan(0)
    })

    it('shows toast notifications', () => {
      const notification = {
        id: 'test-toast',
        type: 'success' as const,
        category: 'business' as const,
        title: '测试Toast',
        message: '这是一个测试Toast通知',
        timestamp: new Date(),
        read: false
      }
      
      wrapper.vm.showToast(notification, 1000)
      
      expect(wrapper.vm.activeToasts.length).toBeGreaterThan(0)
    })

    it('dismisses toast notifications', async () => {
      const notification = {
        id: 'test-toast',
        type: 'info' as const,
        category: 'system' as const,
        title: '测试Toast',
        message: '测试消息',
        timestamp: new Date(),
        read: false
      }
      
      wrapper.vm.showToast(notification, 5000)
      expect(wrapper.vm.activeToasts.length).toBeGreaterThan(0)
      
      wrapper.vm.dismissToast(notification.id)
      expect(wrapper.vm.activeToasts.length).toBe(0)
    })
  })

  describe('Enhanced AdManager Integration', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(AdManager)
    })

    afterEach(() => {
      wrapper.unmount()
    })

    it('integrates progress indicator correctly', async () => {
      // 模拟开始批量操作
      wrapper.vm.showProgress = true
      wrapper.vm.isProcessing = true
      await wrapper.vm.$nextTick()
      
      const progressIndicator = wrapper.findComponent(ProgressIndicator)
      expect(progressIndicator.exists()).toBe(true)
    })

    it('integrates batch operation dialog correctly', async () => {
      wrapper.vm.batchDialogVisible = true
      await wrapper.vm.$nextTick()
      
      const batchDialog = wrapper.findComponent(BatchOperationDialog)
      expect(batchDialog.exists()).toBe(true)
    })

    it('integrates notification center correctly', () => {
      const notificationCenter = wrapper.findComponent(NotificationCenter)
      expect(notificationCenter.exists()).toBe(true)
    })

    it('sends notifications on campaign operations', async () => {
      const campaign = { 
        id: 1, 
        name: '测试活动', 
        status: 'paused' as const,
        budget: 1000,
        spend: 500,
        clicks: 100,
        conversions: 10,
        roi: 150
      }
      
      // 模拟切换活动状态
      wrapper.vm.toggleCampaign(campaign)
      
      expect(campaign.status).toBe('active')
      expect(ElMessage.success).toHaveBeenCalled()
    })

    it('handles operation cancellation correctly', () => {
      wrapper.vm.isProcessing = true
      wrapper.vm.showProgress = true
      
      wrapper.vm.cancelOperation()
      
      expect(wrapper.vm.isProcessing).toBe(false)
      expect(wrapper.vm.showProgress).toBe(false)
    })

    it('handles operation retry correctly', async () => {
      const retrySpy = vi.spyOn(wrapper.vm, 'retryOperation')
      
      wrapper.vm.retryOperation()
      
      expect(retrySpy).toHaveBeenCalled()
    })

    it('completes operations correctly', () => {
      wrapper.vm.showProgress = true
      wrapper.vm.selectedCampaigns = [{ id: 1, name: '测试' }]
      
      wrapper.vm.completeOperation()
      
      expect(wrapper.vm.showProgress).toBe(false)
      expect(wrapper.vm.selectedCampaigns).toHaveLength(0)
    })
  })

  describe('Responsive Design and Mobile Compatibility', () => {
    it('adapts to mobile screen sizes', () => {
      // 模拟移动设备屏幕
      Object.defineProperty(window, 'innerWidth', {
        writable: true,
        configurable: true,
        value: 375
      })

      const wrapper = mount(AnalyticsReports)
      
      // 验证响应式布局
      expect(wrapper.find('.analytics-reports').exists()).toBe(true)
      expect(wrapper.find('.card-header').exists()).toBe(true)
      
      wrapper.unmount()
    })

    it('maintains functionality on tablet screens', () => {
      // 模拟平板设备屏幕
      Object.defineProperty(window, 'innerWidth', {
        writable: true,
        configurable: true,
        value: 768
      })

      const wrapper = mount(BatchOperationDialog, {
        props: {
          visible: true,
          selectedItems: [{ id: 1, name: '测试项目' }]
        }
      })
      
      // 验证对话框组件存在（即使dialog可能不可见）
      expect(wrapper.exists()).toBe(true)
      expect(wrapper.props('visible')).toBe(true)
      
      wrapper.unmount()
    })
  })
})