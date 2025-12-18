import { createRouter, createWebHistory } from 'vue-router'
import Dashboard from '@/views/Dashboard.vue'
import ProductSelector from '@/components/ProductSelector.vue'
import ListingManager from '@/components/ListingManager.vue'
import PricingControl from '@/components/PricingControl.vue'
import AdManager from '@/components/AdManager.vue'
import AnalyticsReports from '@/components/AnalyticsReports.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Dashboard',
      component: Dashboard
    },
    {
      path: '/products',
      name: 'ProductSelector',
      component: ProductSelector
    },
    {
      path: '/listing',
      name: 'ListingManager',
      component: ListingManager
    },
    {
      path: '/pricing',
      name: 'PricingControl',
      component: PricingControl
    },
    {
      path: '/ads',
      name: 'AdManager',
      component: AdManager
    },
    {
      path: '/analytics',
      name: 'AnalyticsReports',
      component: AnalyticsReports
    }
  ]
})

export default router