<template>
  <div class="product-selector">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>商品选择和推荐</span>
          <el-button type="primary" @click="refreshRecommendations">
            <el-icon><Refresh /></el-icon>
            刷新推荐
          </el-button>
        </div>
      </template>
      
      <div class="filter-section">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-select v-model="selectedCategory" placeholder="选择商品类别" @change="filterProducts">
              <el-option
                v-for="category in categories"
                :key="category.value"
                :label="category.label"
                :value="category.value"
              />
            </el-select>
          </el-col>
          <el-col :span="8">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索商品关键词"
              @input="filterProducts"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
            </el-input>
          </el-col>
          <el-col :span="8">
            <el-slider
              v-model="minPotentialScore"
              :min="0"
              :max="100"
              show-input
              @change="filterProducts"
            />
            <span class="score-label">最低潜力评分</span>
          </el-col>
        </el-row>
      </div>

      <el-table
        :data="filteredProducts"
        style="width: 100%"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="title" label="商品标题" min-width="200" />
        <el-table-column prop="category" label="类别" width="120" />
        <el-table-column prop="price" label="价格" width="100">
          <template #default="scope">
            ¥{{ scope.row.price }}
          </template>
        </el-table-column>
        <el-table-column prop="potentialScore" label="潜力评分" width="120">
          <template #default="scope">
            <el-progress
              :percentage="scope.row.potentialScore"
              :color="getScoreColor(scope.row.potentialScore)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" @click="viewDetails(scope.row)">
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="action-section">
        <el-button
          type="primary"
          :disabled="selectedProducts.length === 0"
          @click="addToListing"
        >
          添加到铺货列表 ({{ selectedProducts.length }})
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Refresh, Search } from '@element-plus/icons-vue'

interface Product {
  id: number
  title: string
  category: string
  price: number
  potentialScore: number
  description?: string
}

interface Category {
  label: string
  value: string
}

// 响应式数据
const products = ref<Product[]>([])
const selectedProducts = ref<Product[]>([])
const selectedCategory = ref('')
const searchKeyword = ref('')
const minPotentialScore = ref(0)

// 商品类别选项
const categories = ref<Category[]>([
  { label: '全部类别', value: '' },
  { label: '电子产品', value: 'electronics' },
  { label: '服装配饰', value: 'fashion' },
  { label: '家居用品', value: 'home' },
  { label: '运动户外', value: 'sports' },
  { label: '美妆护肤', value: 'beauty' }
])

// 计算属性：过滤后的商品列表
const filteredProducts = computed(() => {
  return products.value.filter(product => {
    const categoryMatch = !selectedCategory.value || product.category === selectedCategory.value
    const keywordMatch = !searchKeyword.value || 
      product.title.toLowerCase().includes(searchKeyword.value.toLowerCase())
    const scoreMatch = product.potentialScore >= minPotentialScore.value
    
    return categoryMatch && keywordMatch && scoreMatch
  })
})

// 方法
const refreshRecommendations = async () => {
  try {
    // 模拟API调用
    const mockProducts: Product[] = [
      { id: 1, title: '智能手机保护壳', category: 'electronics', price: 29.99, potentialScore: 85 },
      { id: 2, title: '运动蓝牙耳机', category: 'electronics', price: 89.99, potentialScore: 92 },
      { id: 3, title: '时尚女士手表', category: 'fashion', price: 159.99, potentialScore: 78 },
      { id: 4, title: '家用空气净化器', category: 'home', price: 299.99, potentialScore: 88 },
      { id: 5, title: '瑜伽垫套装', category: 'sports', price: 45.99, potentialScore: 75 }
    ]
    
    products.value = mockProducts
    ElMessage.success('推荐商品已刷新')
  } catch (error) {
    ElMessage.error('刷新推荐失败')
  }
}

const filterProducts = () => {
  // 过滤逻辑已在计算属性中实现
}

const handleSelectionChange = (selection: Product[]) => {
  selectedProducts.value = selection
}

const getScoreColor = (score: number) => {
  if (score >= 80) return '#67c23a'
  if (score >= 60) return '#e6a23c'
  return '#f56c6c'
}

const viewDetails = (product: Product) => {
  ElMessage.info(`查看商品详情: ${product.title}`)
}

const addToListing = () => {
  if (selectedProducts.value.length > 0) {
    ElMessage.success(`已添加 ${selectedProducts.value.length} 个商品到铺货列表`)
    selectedProducts.value = []
  }
}

// 生命周期
onMounted(() => {
  refreshRecommendations()
})
</script>

<style scoped>
.product-selector {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-section {
  margin-bottom: 20px;
}

.score-label {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
  display: block;
}

.action-section {
  margin-top: 20px;
  text-align: right;
}

@media (max-width: 768px) {
  .filter-section .el-col {
    margin-bottom: 10px;
  }
  
  .card-header {
    flex-direction: column;
    gap: 10px;
  }
}
</style>