<template>
  <div class="dashboard">
    <el-container>
      <el-header>
        <h1>Ozon卖家插件控制面板</h1>
      </el-header>
      <el-main>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="module-card" @click="navigateTo('/products')">
              <template #header>
                <span>选品推荐</span>
              </template>
              <p>智能商品推荐系统</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="module-card" @click="navigateTo('/listing')">
              <template #header>
                <span>铺货管理</span>
              </template>
              <p>批量商品上传管理</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="module-card" @click="navigateTo('/pricing')">
              <template #header>
                <span>动态定价</span>
              </template>
              <p>智能价格调整系统</p>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card class="module-card" @click="navigateTo('/ads')">
              <template #header>
                <span>广告管理</span>
              </template>
              <p>广告投放优化管理</p>
            </el-card>
          </el-col>
        </el-row>
        
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="6">
            <el-card class="module-card" @click="navigateTo('/analytics')">
              <template #header>
                <span>数据分析</span>
              </template>
              <p>销售数据分析和报告</p>
            </el-card>
          </el-col>
        </el-row>
      </el-main>
    </el-container>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

const navigateTo = (path: string) => {
  router.push(path)
}
</script>

<style scoped>
.dashboard {
  min-height: 100vh;
  background-color: #f5f5f5;
}

.el-header {
  background-color: #409eff;
  color: white;
  display: flex;
  align-items: center;
}

.el-header h1 {
  margin: 0;
}

.module-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.module-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
</style>