<template>
  <div class="analytics-reports">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>数据分析和报告</span>
          <div class="header-actions">
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              @change="onDateRangeChange"
            />
            <el-button type="primary" @click="exportReport">
              <el-icon><Download /></el-icon>
              导出报告
            </el-button>
            <el-button @click="refreshData">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
          </div>
        </div>
      </template>

      <!-- 关键指标概览 -->
      <el-row :gutter="20" class="metrics-overview">
        <el-col :span="6">
          <el-statistic title="总销售额" :value="totalSales" prefix="¥" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="订单数量" :value="totalOrders" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="平均客单价" :value="averageOrderValue" prefix="¥" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="利润率" :value="profitMargin" suffix="%" />
        </el-col>
      </el-row>

      <!-- 图表区域 -->
      <el-row :gutter="20" class="charts-section">
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>销售趋势</span>
            </template>
            <div class="chart-container" ref="salesTrendChart">
              <div class="mock-chart">
                <div class="chart-placeholder">
                  <el-icon size="48"><TrendCharts /></el-icon>
                  <p>销售趋势图表</p>
                  <p class="chart-note">（集成 ECharts 显示实际数据）</p>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card class="chart-card">
            <template #header>
              <span>商品类别分析</span>
            </template>
            <div class="chart-container" ref="categoryChart">
              <div class="mock-chart">
                <div class="chart-placeholder">
                  <el-icon size="48"><PieChart /></el-icon>
                  <p>类别分布图</p>
                  <p class="chart-note">（集成 ECharts 显示实际数据）</p>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 详细数据表格 -->
      <el-card class="data-table-card">
        <template #header>
          <span>详细销售数据</span>
        </template>
        <el-table :data="salesData" style="width: 100%">
          <el-table-column prop="date" label="日期" width="120" />
          <el-table-column prop="productName" label="商品名称" min-width="200" />
          <el-table-column prop="category" label="类别" width="120" />
          <el-table-column prop="sales" label="销售额" width="120">
            <template #default="scope">
              ¥{{ scope.row.sales }}
            </template>
          </el-table-column>
          <el-table-column prop="orders" label="订单数" width="100" />
          <el-table-column prop="profit" label="利润" width="120">
            <template #default="scope">
              ¥{{ scope.row.profit }}
            </template>
          </el-table-column>
          <el-table-column prop="profitMargin" label="利润率" width="100">
            <template #default="scope">
              {{ scope.row.profitMargin }}%
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 异常检测和预警 -->
      <el-card class="alerts-card" v-if="alerts.length > 0">
        <template #header>
          <span>智能预警</span>
        </template>
        <div class="alerts-list">
          <el-alert
            v-for="alert in alerts"
            :key="alert.id"
            :title="alert.title"
            :description="alert.description"
            :type="alert.type"
            :closable="false"
            class="alert-item"
          />
        </div>
      </el-card>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Download, Refresh, TrendCharts, PieChart } from '@element-plus/icons-vue'

interface SalesData {
  date: string
  productName: string
  category: string
  sales: number
  orders: number
  profit: number
  profitMargin: number
}

interface Alert {
  id: number
  title: string
  description: string
  type: 'success' | 'warning' | 'info' | 'error'
}

// 响应式数据
const dateRange = ref<[Date, Date] | null>(null)
const salesData = ref<SalesData[]>([])
const alerts = ref<Alert[]>([])

// 计算属性
const totalSales = computed(() => 
  salesData.value.reduce((sum, item) => sum + item.sales, 0)
)

const totalOrders = computed(() => 
  salesData.value.reduce((sum, item) => sum + item.orders, 0)
)

const averageOrderValue = computed(() => {
  if (totalOrders.value === 0) return 0
  return Math.round((totalSales.value / totalOrders.value) * 100) / 100
})

const profitMargin = computed(() => {
  if (totalSales.value === 0) return 0
  const totalProfit = salesData.value.reduce((sum, item) => sum + item.profit, 0)
  return Math.round((totalProfit / totalSales.value) * 10000) / 100
})

// 方法
const onDateRangeChange = (dates: [Date, Date] | null) => {
  if (dates) {
    ElMessage.success(`已选择时间范围: ${dates[0].toLocaleDateString()} - ${dates[1].toLocaleDateString()}`)
    // 这里应该根据日期范围重新加载数据
    loadSalesData()
  }
}

const exportReport = () => {
  ElMessage.success('报告导出功能')
  // 实际项目中会实现Excel/PDF导出
}

const refreshData = () => {
  loadSalesData()
  ElMessage.success('数据已刷新')
}

const loadSalesData = () => {
  // 模拟加载销售数据
  salesData.value = [
    {
      date: '2024-01-15',
      productName: '智能手机保护壳',
      category: '电子产品',
      sales: 1250,
      orders: 25,
      profit: 375,
      profitMargin: 30
    },
    {
      date: '2024-01-14',
      productName: '无线蓝牙耳机',
      category: '电子产品',
      sales: 2800,
      orders: 14,
      profit: 840,
      profitMargin: 30
    },
    {
      date: '2024-01-13',
      productName: '运动T恤',
      category: '服装',
      sales: 890,
      orders: 18,
      profit: 267,
      profitMargin: 30
    }
  ]

  // 模拟异常检测
  alerts.value = [
    {
      id: 1,
      title: '销售异常增长',
      description: '电子产品类别销售额较上周增长45%，建议增加库存',
      type: 'success'
    },
    {
      id: 2,
      title: '利润率下降',
      description: '服装类别利润率较上月下降8%，建议检查定价策略',
      type: 'warning'
    }
  ]
}

// 生命周期
onMounted(() => {
  // 设置默认日期范围（最近7天）
  const endDate = new Date()
  const startDate = new Date()
  startDate.setDate(endDate.getDate() - 7)
  dateRange.value = [startDate, endDate]
  
  loadSalesData()
})
</script>

<style scoped>
.analytics-reports {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.header-actions {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}

.metrics-overview {
  margin-bottom: 20px;
}

.charts-section {
  margin-bottom: 20px;
}

.chart-card {
  height: 400px;
}

.chart-container {
  height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.mock-chart {
  width: 100%;
  height: 100%;
  border: 2px dashed #dcdfe6;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-placeholder {
  text-align: center;
  color: #909399;
}

.chart-note {
  font-size: 12px;
  margin-top: 10px;
}

.data-table-card {
  margin-bottom: 20px;
}

.alerts-card {
  margin-bottom: 20px;
}

.alerts-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.alert-item {
  margin-bottom: 0;
}

@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: stretch;
  }
  
  .header-actions {
    justify-content: center;
  }
  
  .metrics-overview .el-col {
    margin-bottom: 10px;
  }
  
  .charts-section .el-col {
    margin-bottom: 20px;
  }
}

@media (max-width: 480px) {
  .header-actions {
    flex-direction: column;
    width: 100%;
  }
  
  .header-actions .el-date-picker {
    width: 100%;
  }
}
</style>