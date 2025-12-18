# Ozon卖家插件设计文档

## 概述

Ozon卖家插件采用前后端分离的微服务架构，前端使用Vue3构建响应式用户界面，后端使用Spring Boot提供RESTful API服务。系统通过模块化设计实现选品、铺货、定价、广告管理和数据分析等核心功能，与Ozon平台API深度集成，为卖家提供全方位的电商运营解决方案。

## 架构

### 整体架构
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Vue3 前端     │    │  Spring Boot    │    │   Ozon API      │
│   - 用户界面    │◄──►│   后端服务      │◄──►│   - 商品管理    │
│   - 状态管理    │    │   - 业务逻辑    │    │   - 订单处理    │
│   - 路由管理    │    │   - API网关     │    │   - 广告投放    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                              │
                              ▼
                       ┌─────────────────┐
                       │   MySQL数据库   │
                       │   - 商品数据    │
                       │   - 用户数据    │
                       │   - 销售数据    │
                       └─────────────────┘
```

### 微服务架构
- **用户服务** (User Service): 用户认证、权限管理
- **商品服务** (Product Service): 商品信息管理、选品推荐
- **定价服务** (Pricing Service): 价格监控、动态定价
- **铺货服务** (Listing Service): 商品上传、同步管理
- **广告服务** (Advertisement Service): 广告活动管理、效果分析
- **数据服务** (Analytics Service): 数据收集、分析报告
- **网关服务** (Gateway Service): API路由、限流、认证

## 组件和接口

### 前端组件 (Vue3)

#### 核心组件
- **DashboardComponent**: 主控制面板，展示关键指标
- **ProductSelectorComponent**: 选品推荐界面
- **ListingManagerComponent**: 铺货管理界面
- **PricingControlComponent**: 定价策略配置
- **AdManagerComponent**: 广告活动管理
- **AnalyticsComponent**: 数据分析报告

#### 共享组件
- **DataTableComponent**: 可复用的数据表格
- **ChartComponent**: 图表展示组件
- **ProgressIndicatorComponent**: 进度指示器
- **NotificationComponent**: 通知提醒组件

### 后端服务接口

#### RESTful API端点
```
GET    /api/products/recommendations     # 获取选品推荐
POST   /api/products/scrape             # 启动商品抓取
POST   /api/listing/upload              # 上传商品到Ozon
GET    /api/pricing/competitors         # 获取竞争对手价格
PUT    /api/pricing/update              # 更新商品价格
GET    /api/ads/campaigns               # 获取广告活动
POST   /api/ads/create                  # 创建广告活动
GET    /api/analytics/sales             # 获取销售数据
GET    /api/analytics/reports           # 生成分析报告
```

#### Ozon API集成接口
```java
@Service
public interface OzonApiService {
    ProductUploadResponse uploadProduct(ProductData product);
    PriceUpdateResponse updatePrice(String productId, BigDecimal price);
    AdCampaignResponse createAdCampaign(AdCampaignRequest request);
    SalesDataResponse getSalesData(String dateRange);
}
```

## 数据模型

### 核心实体

#### 商品实体 (Product)
```java
@Entity
public class Product {
    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private String category;
    private String imageUrl;
    private Double potentialScore;  // 潜力评分
    private LocalDateTime scrapedAt;
    private ProductStatus status;
}
```

#### 定价策略实体 (PricingStrategy)
```java
@Entity
public class PricingStrategy {
    private Long id;
    private Long productId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Double minProfitMargin;
    private PricingRule rule;
    private Boolean autoUpdate;
}
```

#### 广告活动实体 (AdCampaign)
```java
@Entity
public class AdCampaign {
    private Long id;
    private String name;
    private BigDecimal budget;
    private LocalDate startDate;
    private LocalDate endDate;
    private CampaignStatus status;
    private List<AdKeyword> keywords;
}
```

### 数据库设计
- **products**: 商品信息表
- **pricing_strategies**: 定价策略表
- **price_history**: 价格历史表
- **ad_campaigns**: 广告活动表
- **sales_data**: 销售数据表
- **scraping_logs**: 抓取日志表

## 正确性属性

*属性是一个特征或行为，应该在系统的所有有效执行中保持为真——本质上，是关于系统应该做什么的正式声明。属性作为人类可读规范和机器可验证正确性保证之间的桥梁。*

### 属性反思

在分析所有可测试属性后，我识别出以下可以合并或优化的冗余属性：
- 属性2.2和2.3可以合并为一个综合的铺货流程属性
- 属性3.1、3.2和3.3可以合并为一个完整的定价更新流程属性
- 属性4.1和4.2可以合并为广告活动管理属性
- 属性6.1、6.2和6.3可以合并为API网关错误处理属性

### 核心属性

**属性 1: 商品数据抓取和存储一致性**
*对于任何*商品抓取请求，抓取完成后数据库中应该包含所有成功抓取的商品信息，且每个商品都应该有有效的潜力评分
**验证需求: 需求 1.1, 1.2**

**属性 2: 选品推荐排序正确性**
*对于任何*商品推荐列表，返回的商品应该按照潜力评分降序排列，且所有商品都应该属于用户指定的类别（如果有类别筛选）
**验证需求: 需求 1.3, 1.4**

**属性 3: 铺货流程完整性**
*对于任何*有效的商品数据，铺货操作应该正确格式化数据、成功上传到Ozon平台，并在本地数据库中更新相应的状态记录
**验证需求: 需求 2.1, 2.2, 2.3**

**属性 4: 批量操作速率限制**
*对于任何*批量铺货或价格更新操作，系统应该控制API调用频率不超过预设限制，避免触发平台封禁
**验证需求: 需求 2.5, 6.4**

**属性 5: 定价策略保护机制**
*对于任何*价格调整操作，新价格应该在用户设定的最低利润率范围内，且所有价格变更都应该被记录到历史表中
**验证需求: 需求 3.4, 3.5**

**属性 6: 定价引擎自动更新流程**
*对于任何*竞争对手价格变化，定价引擎应该根据预设策略计算新价格，通过API更新商品价格，并记录变更历史
**验证需求: 需求 3.1, 3.2, 3.3**

**属性 7: 广告ROI优化正确性**
*对于任何*广告活动，当效果数据更新时，关键词出价调整应该基于正确的ROI计算，且调整后的出价应该在预算范围内
**验证需求: 需求 4.3**

**属性 8: 预警通知触发准确性**
*对于任何*预警条件（广告预算不足、异常销售模式），系统应该在达到阈值时及时发送通知给相关用户
**验证需求: 需求 4.4, 5.5**

**属性 9: 数据分析时间过滤准确性**
*对于任何*时间范围查询，返回的销售数据应该完全在指定时间段内，且包含所有必需的业务指标（销售额、订单量、利润）
**验证需求: 需求 5.1, 5.2**

**属性 10: 报告导出格式完整性**
*对于任何*导出请求，生成的Excel或PDF文件应该包含所有分析数据，格式应该符合相应的文件标准
**验证需求: 需求 5.4**

**属性 11: API网关错误处理一致性**
*对于任何*API调用失败，网关应该记录详细错误日志、实施重试机制（如果是临时错误），并返回标准化的错误响应格式
**验证需求: 需求 6.2, 6.3**

**属性 12: 用户界面响应式适配**
*对于任何*屏幕尺寸和设备类型，用户界面应该正确适配并保持所有功能模块的完整性和可用性
**验证需求: 需求 7.5**

## 错误处理

### 网络错误处理
- **连接超时**: 实施指数退避重试机制，最大重试3次
- **API限流**: 检测429状态码，自动延迟后重试
- **认证失败**: 自动刷新访问令牌，重新发起请求

### 数据错误处理
- **数据格式错误**: 验证输入数据，记录错误并跳过无效记录
- **重复数据**: 实施幂等性检查，避免重复处理
- **数据丢失**: 实施事务回滚机制，确保数据一致性

### 业务逻辑错误处理
- **价格异常**: 设置价格合理性检查，防止异常定价
- **库存不足**: 实时检查库存状态，及时更新商品状态
- **广告预算超支**: 实施预算监控，自动暂停超支活动

## 测试策略

### 双重测试方法

本系统采用单元测试和基于属性的测试相结合的综合测试策略：

**单元测试**:
- 验证具体示例、边界条件和错误处理
- 测试组件间的集成点
- 覆盖关键业务逻辑的具体场景

**基于属性的测试**:
- 使用**fast-check**库进行JavaScript/TypeScript的属性测试
- 使用**jqwik**库进行Java Spring Boot的属性测试
- 每个属性测试配置为运行最少100次迭代
- 每个基于属性的测试必须使用以下格式标记：'**Feature: ozon-seller-plugin, Property {number}: {property_text}**'
- 每个正确性属性必须由单个基于属性的测试实现

**测试覆盖要求**:
- 单元测试覆盖率目标：80%以上
- 属性测试必须覆盖所有核心业务逻辑
- 集成测试验证与Ozon API的交互
- 端到端测试验证完整的用户工作流程

**测试数据生成**:
- 使用智能生成器创建符合业务规则的测试数据
- 生成边界值和异常情况的测试用例
- 模拟真实的Ozon API响应数据