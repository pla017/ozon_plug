import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import Dashboard from '@/views/Dashboard.vue'

describe('Dashboard.vue', () => {
  it('renders dashboard title correctly', () => {
    const wrapper = mount(Dashboard)
    expect(wrapper.find('h1').text()).toBe('Ozon卖家插件控制面板')
  })

  it('renders all module cards', () => {
    const wrapper = mount(Dashboard)
    const cards = wrapper.findAll('.module-card')
    expect(cards).toHaveLength(5)
  })
})