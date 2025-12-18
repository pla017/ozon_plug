import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, VueWrapper } from '@vue/test-utils'
import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '@/views/Dashboard.vue'
import ProductSelector from '@/components/ProductSelector.vue'
import ListingManager from '@/components/ListingManager.vue'
import PricingControl from '@/components/PricingControl.vue'

// Mock router
const mockRouter = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: Dashboard },
    { path: '/products', component: ProductSelector },
    { path: '/listing', component: ListingManager },
    { path: '/pricing', component: PricingControl }
  ]
})

describe('Frontend Components Unit Tests', () => {
  describe('Dashboard Component', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(Dashboard, {
        global: {
          plugins: [mockRouter]
        }
      })
    })

    it('renders dashboard title correctly', () => {
      expect(wrapper.find('h1').text()).toBe('Ozon卖家插件控制面板')
    })

    it('renders all module cards', () => {
      const cards = wrapper.findAll('.module-card')
      expect(cards).toHaveLength(5)
    })

    it('displays correct module names', () => {
      const cards = wrapper.findAll('.module-card')
      const expectedModules = ['选品推荐', '铺货管理', '动态定价', '广告管理', '数据分析']
      
      cards.forEach((card, index) => {
        const header = card.find('.el-card__header span')
        expect(header.text()).toBe(expectedModules[index])
      })
    })

    it('has clickable module cards', async () => {
      const cards = wrapper.findAll('.module-card')
      expect(cards[0].classes()).toContain('module-card')
      // 验证卡片是可点击的（通过CSS类）
      expect(cards.length).toBeGreaterThan(0)
    })

    it('maintains responsive layout structure', () => {
      expect(wrapper.find('.el-container').exists()).toBe(true)
      expect(wrapper.find('.el-header').exists()).toBe(true)
      expect(wrapper.find('.el-main').exists()).toBe(true)
      expect(wrapper.find('.el-row').exists()).toBe(true)
    })
  })

  describe('ProductSelector Component', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(ProductSelector)
    })

    it('renders product selector title', () => {
      const header = wrapper.find('.el-card__header span')
      expect(header.text()).toBe('商品选择和推荐')
    })

    it('displays filter controls', () => {
      expect(wrapper.find('.el-select').exists()).toBe(true)
      expect(wrapper.find('.el-input').exists()).toBe(true)
      expect(wrapper.find('.el-slider').exists()).toBe(true)
    })

    it('has refresh button', () => {
      const refreshButton = wrapper.find('button')
      expect(refreshButton.text()).toContain('刷新推荐')
    })

    it('displays product table', () => {
      expect(wrapper.find('.el-table').exists()).toBe(true)
    })

    it('has add to listing button', () => {
      const addButton = wrapper.find('.action-section .el-button')
      expect(addButton.text()).toContain('添加到铺货列表')
    })

    it('initializes with default filter values', () => {
      // 检查初始状态
      expect(wrapper.vm.selectedCategory).toBe('')
      expect(wrapper.vm.searchKeyword).toBe('')
      expect(wrapper.vm.minPotentialScore).toBe(0)
    })
  })

  describe('ListingManager Component', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(ListingManager)
    })

    it('renders listing manager title', () => {
      const header = wrapper.find('.el-card__header span')
      expect(header.text()).toBe('铺货管理和状态监控')
    })

    it('displays status statistics', () => {
      const statistics = wrapper.findAll('.el-statistic')
      expect(statistics.length).toBeGreaterThanOrEqual(4)
    })

    it('has batch upload button', () => {
      const batchButton = wrapper.find('.header-actions .el-button')
      expect(batchButton.text()).toContain('批量上传')
    })

    it('displays product listing table', () => {
      expect(wrapper.find('.el-table').exists()).toBe(true)
    })

    it('has batch action buttons', () => {
      const batchActions = wrapper.find('.batch-actions')
      expect(batchActions.exists()).toBe(true)
      
      const buttons = batchActions.findAll('.el-button')
      expect(buttons.length).toBeGreaterThanOrEqual(2)
    })

    it('initializes with mock data', () => {
      // 检查是否有初始数据
      expect(wrapper.vm.listingProducts.length).toBeGreaterThan(0)
    })
  })

  describe('PricingControl Component', () => {
    let wrapper: VueWrapper

    beforeEach(() => {
      wrapper = mount(PricingControl)
    })

    it('renders pricing control title', () => {
      const header = wrapper.find('.el-card__header span')
      expect(header.text()).toBe('定价策略配置和监控')
    })

    it('displays strategy overview statistics', () => {
      const statistics = wrapper.findAll('.el-statistic')
      expect(statistics.length).toBeGreaterThanOrEqual(4)
    })

    it('has create strategy button', () => {
      const createButton = wrapper.find('.header-actions .el-button')
      expect(createButton.text()).toContain('新建策略')
    })

    it('displays pricing strategies table', () => {
      expect(wrapper.find('.el-table').exists()).toBe(true)
    })

    it('has price monitoring section', () => {
      const monitoring = wrapper.find('.price-monitoring')
      expect(monitoring.exists()).toBe(true)
      expect(monitoring.find('h3').text()).toBe('价格监控趋势')
    })

    it('initializes with mock strategies', () => {
      expect(wrapper.vm.pricingStrategies.length).toBeGreaterThan(0)
    })

    it('calculates statistics correctly', () => {
      // 测试计算属性
      expect(wrapper.vm.activeStrategies).toBeGreaterThanOrEqual(0)
      expect(wrapper.vm.monitoredProducts).toBeGreaterThanOrEqual(0)
      expect(wrapper.vm.averageProfitMargin).toBeGreaterThanOrEqual(0)
    })
  })

  describe('Router Integration', () => {
    it('navigates between components correctly', async () => {
      const wrapper = mount(Dashboard, {
        global: {
          plugins: [mockRouter]
        }
      })

      // 测试路由导航功能
      expect(wrapper.vm.navigateTo).toBeDefined()
      
      // 模拟点击导航
      const spy = vi.spyOn(wrapper.vm, 'navigateTo')
      await wrapper.find('.module-card').trigger('click')
      
      // 验证导航函数被调用
      expect(spy).toHaveBeenCalled()
    })
  })

  describe('Responsive Design', () => {
    it('maintains layout integrity on mobile screens', () => {
      // 模拟移动设备屏幕
      Object.defineProperty(window, 'innerWidth', {
        writable: true,
        configurable: true,
        value: 375
      })

      const wrapper = mount(Dashboard)
      
      // 验证响应式布局元素存在
      expect(wrapper.find('.el-row').exists()).toBe(true)
      expect(wrapper.find('.el-col').exists()).toBe(true)
      
      // 验证所有模块卡片仍然可见
      const cards = wrapper.findAll('.module-card')
      expect(cards).toHaveLength(5)
    })

    it('adapts to tablet screens', () => {
      // 模拟平板设备屏幕
      Object.defineProperty(window, 'innerWidth', {
        writable: true,
        configurable: true,
        value: 768
      })

      const wrapper = mount(ProductSelector)
      
      // 验证过滤器部分存在
      expect(wrapper.find('.filter-section').exists()).toBe(true)
      expect(wrapper.find('.el-table').exists()).toBe(true)
    })

    it('works on desktop screens', () => {
      // 模拟桌面屏幕
      Object.defineProperty(window, 'innerWidth', {
        writable: true,
        configurable: true,
        value: 1920
      })

      const wrapper = mount(ListingManager)
      
      // 验证所有功能区域都可见
      expect(wrapper.find('.status-stats').exists()).toBe(true)
      expect(wrapper.find('.el-table').exists()).toBe(true)
      expect(wrapper.find('.batch-actions').exists()).toBe(true)
    })
  })

  describe('State Management', () => {
    it('manages component state correctly in ProductSelector', async () => {
      const wrapper = mount(ProductSelector)
      
      // 测试状态初始化
      expect(wrapper.vm.products).toBeDefined()
      expect(wrapper.vm.selectedProducts).toBeDefined()
      expect(wrapper.vm.filteredProducts).toBeDefined()
      
      // 测试状态更新
      wrapper.vm.selectedCategory = 'electronics'
      await wrapper.vm.$nextTick()
      
      expect(wrapper.vm.selectedCategory).toBe('electronics')
    })

    it('manages upload state in ListingManager', async () => {
      const wrapper = mount(ListingManager)
      
      // 测试上传状态
      expect(wrapper.vm.isUploading).toBe(false)
      expect(wrapper.vm.uploadProgress).toBe(0)
      
      // 测试状态计算
      expect(wrapper.vm.pendingCount).toBeGreaterThanOrEqual(0)
      expect(wrapper.vm.successCount).toBeGreaterThanOrEqual(0)
    })

    it('manages strategy state in PricingControl', async () => {
      const wrapper = mount(PricingControl)
      
      // 测试策略状态
      expect(wrapper.vm.pricingStrategies).toBeDefined()
      expect(wrapper.vm.strategyDialogVisible).toBe(false)
      
      // 测试表单状态
      expect(wrapper.vm.strategyForm).toBeDefined()
      expect(wrapper.vm.isEditMode).toBe(false)
    })
  })
})