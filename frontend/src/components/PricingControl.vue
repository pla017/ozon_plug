<template>
  <div class="pricing-control">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>定价策略配置和监控</span>
          <div class="header-actions">
            <el-button type="primary" @click="createStrategy">
              <el-icon><Plus /></el-icon>
              新建策略
            </el-button>
            <el-button @click="refreshData">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
          </div>
        </div>
      </template>

      <!-- 策略概览 -->
      <el-row :gutter="20" class="strategy-overview">
        <el-col :span="6">
          <el-statistic title="活跃策略" :value="activeStrategies" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="监控商品" :value="monitoredProducts" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="今日调价" :value="todayPriceChanges" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="平均利润率" :value="averageProfitMargin" suffix="%" />
        </el-col>
      </el-row>

      <!-- 策略列表 -->
      <el-table :data="pricingStrategies" style="width: 100%">
        <el-table-column prop="name" label="策略名称" min-width="150" />
        <el-table-column prop="productCount" label="商品数量" width="100" />
        <el-table-column prop="minProfitMargin" label="最低利润率" width="120">
          <template #default="scope">
            {{ scope.row.minProfitMargin }}%
          </template>
        </el-table-column>
        <el-table-column prop="priceRange" label="价格范围" width="150">
          <template #default="scope">
            ¥{{ scope.row.minPrice }} - ¥{{ scope.row.maxPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="autoUpdate" label="自动更新" width="100">
          <template #default="scope">
            <el-switch
              v-model="scope.row.autoUpdate"
              @change="toggleAutoUpdate(scope.row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.status === 'active' ? 'success' : 'info'">
              {{ scope.row.status === 'active' ? '活跃' : '暂停' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" @click="editStrategy(scope.row)">
              编辑
            </el-button>
            <el-button size="small" @click="viewProducts(scope.row)">
              查看商品
            </el-button>
            <el-button
              size="small"
              type="danger"
              @click="deleteStrategy(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 价格监控图表 -->
      <div class="price-monitoring">
        <h3>价格监控趋势</h3>
        <div class="chart-container">
          <div class="mock-chart">
            <p>价格趋势图表区域</p>
            <p>（实际项目中会集成 ECharts 或其他图表库）</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 策略配置对话框 -->
    <el-dialog
      v-model="strategyDialogVisible"
      :title="isEditMode ? '编辑策略' : '新建策略'"
      width="600px"
    >
      <el-form
        ref="strategyFormRef"
        :model="strategyForm"
        :rules="strategyRules"
        label-width="120px"
      >
        <el-form-item label="策略名称" prop="name">
          <el-input v-model="strategyForm.name" placeholder="请输入策略名称" />
        </el-form-item>
        <el-form-item label="最低价格" prop="minPrice">
          <el-input-number
            v-model="strategyForm.minPrice"
            :min="0"
            :precision="2"
            placeholder="最低价格"
          />
        </el-form-item>
        <el-form-item label="最高价格" prop="maxPrice">
          <el-input-number
            v-model="strategyForm.maxPrice"
            :min="0"
            :precision="2"
            placeholder="最高价格"
          />
        </el-form-item>
        <el-form-item label="最低利润率" prop="minProfitMargin">
          <el-input-number
            v-model="strategyForm.minProfitMargin"
            :min="0"
            :max="100"
            :precision="1"
            placeholder="最低利润率(%)"
          />
        </el-form-item>
        <el-form-item label="调价规则" prop="rule">
          <el-select v-model="strategyForm.rule" placeholder="选择调价规则">
            <el-option label="跟随最低价" value="follow_lowest" />
            <el-option label="保持竞争优势" value="competitive" />
            <el-option label="固定利润率" value="fixed_margin" />
            <el-option label="动态调整" value="dynamic" />
          </el-select>
        </el-form-item>
        <el-form-item label="自动更新">
          <el-switch v-model="strategyForm.autoUpdate" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="strategyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveStrategy">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'

interface PricingStrategy {
  id: number
  name: string
  productCount: number
  minPrice: number
  maxPrice: number
  minProfitMargin: number
  rule: string
  autoUpdate: boolean
  status: 'active' | 'paused'
}

interface StrategyForm {
  name: string
  minPrice: number
  maxPrice: number
  minProfitMargin: number
  rule: string
  autoUpdate: boolean
}

// 响应式数据
const pricingStrategies = ref<PricingStrategy[]>([])
const strategyDialogVisible = ref(false)
const isEditMode = ref(false)
const editingStrategyId = ref<number | null>(null)

const strategyForm = ref<StrategyForm>({
  name: '',
  minPrice: 0,
  maxPrice: 0,
  minProfitMargin: 0,
  rule: '',
  autoUpdate: true
})

const strategyRules = {
  name: [
    { required: true, message: '请输入策略名称', trigger: 'blur' }
  ],
  minPrice: [
    { required: true, message: '请输入最低价格', trigger: 'blur' }
  ],
  maxPrice: [
    { required: true, message: '请输入最高价格', trigger: 'blur' }
  ],
  minProfitMargin: [
    { required: true, message: '请输入最低利润率', trigger: 'blur' }
  ],
  rule: [
    { required: true, message: '请选择调价规则', trigger: 'change' }
  ]
}

// 计算属性
const activeStrategies = computed(() => 
  pricingStrategies.value.filter(s => s.status === 'active').length
)

const monitoredProducts = computed(() => 
  pricingStrategies.value.reduce((sum, s) => sum + s.productCount, 0)
)

const todayPriceChanges = computed(() => 42) // 模拟数据

const averageProfitMargin = computed(() => {
  if (pricingStrategies.value.length === 0) return 0
  const total = pricingStrategies.value.reduce((sum, s) => sum + s.minProfitMargin, 0)
  return Math.round((total / pricingStrategies.value.length) * 10) / 10
})

// 方法
const refreshData = async () => {
  try {
    // 模拟API调用
    ElMessage.success('数据已刷新')
  } catch (error) {
    ElMessage.error('刷新数据失败')
  }
}

const createStrategy = () => {
  isEditMode.value = false
  editingStrategyId.value = null
  strategyForm.value = {
    name: '',
    minPrice: 0,
    maxPrice: 0,
    minProfitMargin: 0,
    rule: '',
    autoUpdate: true
  }
  strategyDialogVisible.value = true
}

const editStrategy = (strategy: PricingStrategy) => {
  isEditMode.value = true
  editingStrategyId.value = strategy.id
  strategyForm.value = {
    name: strategy.name,
    minPrice: strategy.minPrice,
    maxPrice: strategy.maxPrice,
    minProfitMargin: strategy.minProfitMargin,
    rule: strategy.rule,
    autoUpdate: strategy.autoUpdate
  }
  strategyDialogVisible.value = true
}

const saveStrategy = async () => {
  try {
    // 表单验证
    if (!strategyForm.value.name || !strategyForm.value.rule) {
      ElMessage.error('请填写必填字段')
      return
    }

    if (strategyForm.value.minPrice >= strategyForm.value.maxPrice) {
      ElMessage.error('最高价格必须大于最低价格')
      return
    }

    if (isEditMode.value && editingStrategyId.value) {
      // 编辑模式
      const index = pricingStrategies.value.findIndex(s => s.id === editingStrategyId.value)
      if (index > -1) {
        pricingStrategies.value[index] = {
          ...pricingStrategies.value[index],
          ...strategyForm.value
        }
      }
      ElMessage.success('策略更新成功')
    } else {
      // 新建模式
      const newStrategy: PricingStrategy = {
        id: Date.now(),
        ...strategyForm.value,
        productCount: 0,
        status: 'active'
      }
      pricingStrategies.value.push(newStrategy)
      ElMessage.success('策略创建成功')
    }

    strategyDialogVisible.value = false
  } catch (error) {
    ElMessage.error('保存策略失败')
  }
}

const deleteStrategy = async (strategy: PricingStrategy) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除策略 "${strategy.name}" 吗？`,
      '删除确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const index = pricingStrategies.value.findIndex(s => s.id === strategy.id)
    if (index > -1) {
      pricingStrategies.value.splice(index, 1)
      ElMessage.success('策略删除成功')
    }
  } catch {
    ElMessage.info('已取消删除')
  }
}

const toggleAutoUpdate = (strategy: PricingStrategy) => {
  ElMessage.success(`${strategy.name} 自动更新已${strategy.autoUpdate ? '开启' : '关闭'}`)
}

const viewProducts = (strategy: PricingStrategy) => {
  ElMessage.info(`查看策略 "${strategy.name}" 的商品列表`)
}

// 生命周期
onMounted(() => {
  // 模拟初始数据
  pricingStrategies.value = [
    {
      id: 1,
      name: '电子产品竞争策略',
      productCount: 25,
      minPrice: 10,
      maxPrice: 500,
      minProfitMargin: 15,
      rule: 'competitive',
      autoUpdate: true,
      status: 'active'
    },
    {
      id: 2,
      name: '服装固定利润策略',
      productCount: 18,
      minPrice: 20,
      maxPrice: 300,
      minProfitMargin: 25,
      rule: 'fixed_margin',
      autoUpdate: false,
      status: 'paused'
    }
  ]
})
</script>

<style scoped>
.pricing-control {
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

.strategy-overview {
  margin-bottom: 20px;
}

.price-monitoring {
  margin-top: 30px;
}

.price-monitoring h3 {
  margin-bottom: 15px;
  color: #303133;
}

.chart-container {
  height: 300px;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #fafafa;
}

.mock-chart {
  text-align: center;
  color: #909399;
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
  
  .strategy-overview .el-col {
    margin-bottom: 10px;
  }
}
</style>