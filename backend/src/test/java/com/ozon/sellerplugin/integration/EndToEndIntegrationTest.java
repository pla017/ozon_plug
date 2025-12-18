package com.ozon.sellerplugin.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ozon.sellerplugin.dto.*;
import com.ozon.sellerplugin.model.*;
import com.ozon.sellerplugin.repository.*;
import com.ozon.sellerplugin.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 端到端集成测试
 * 测试完整的选品到铺货流程、定价和广告管理工作流、数据分析和报告生成流程
 * 验证需求: 所有功能需求的集成
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@Transactional
class EndToEndIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private PricingStrategyRepository pricingStrategyRepository;

    @Autowired
    private AdCampaignRepository adCampaignRepository;

    @Autowired
    private PriceHistoryRepository priceHistoryRepository;

    @Autowired
    private CompetitorPriceRepository competitorPriceRepository;

    @MockBean
    private OzonApiService ozonApiService;

    @MockBean
    private ProductScrapingService productScrapingService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        objectMapper = new ObjectMapper();
        
        // 清理测试数据
        productRepository.deleteAll();
        pricingStrategyRepository.deleteAll();
        adCampaignRepository.deleteAll();
        priceHistoryRepository.deleteAll();
        competitorPriceRepository.deleteAll();
    }

    /**
     * 测试完整的选品到铺货流程
     * 1. 启动商品抓取
     * 2. 获取选品推荐
     * 3. 选择商品进行铺货
     * 4. 监控铺货状态
     */
    @Test
    void testCompleteProductSelectionToListingWorkflow() throws Exception {
        // Step 1: 启动商品抓取
        mockProductScrapingService();
        
        Map<String, Object> scrapeRequestMap = new HashMap<>();
        scrapeRequestMap.put("categories", Arrays.asList("Electronics", "Books"));
        scrapeRequestMap.put("maxProducts", 50);
        scrapeRequestMap.put("sources", Arrays.asList("source1", "source2"));
        String scrapeRequest = objectMapper.writeValueAsString(scrapeRequestMap);

        mockMvc.perform(post("/api/products/scrape")
                .contentType(MediaType.APPLICATION_JSON)
                .content(scrapeRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.taskId").exists());

        // Step 2: 创建测试商品数据（模拟抓取结果）
        List<Product> testProducts = createTestProducts();
        productRepository.saveAll(testProducts);

        // Step 3: 获取选品推荐
        mockMvc.perform(get("/api/products/recommendations")
                .param("category", "Electronics")
                .param("minScore", "80"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.products").isArray())
                .andExpect(jsonPath("$.data.totalCount").value(2));

        // Step 4: 选择商品进行铺货
        mockOzonApiService();
        
        Map<String, Object> uploadRequestMap = new HashMap<>();
        uploadRequestMap.put("productIds", Arrays.asList(1L, 2L));
        uploadRequestMap.put("batchSize", 10);
        String uploadRequest = objectMapper.writeValueAsString(uploadRequestMap);

        mockMvc.perform(post("/api/listing/upload")
                .contentType(MediaType.APPLICATION_JSON)
                .content(uploadRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.batchId").exists())
                .andExpect(jsonPath("$.data.totalProducts").value(2));

        // Step 5: 验证商品状态更新
        List<Product> updatedProducts = productRepository.findAll();
        assertThat(updatedProducts).hasSize(3);
        
        long listedCount = updatedProducts.stream()
            .mapToLong(p -> p.getStatus() == ProductStatus.LISTED ? 1 : 0)
            .sum();
        assertThat(listedCount).isEqualTo(2);
    }

    /**
     * 测试定价和广告管理工作流
     * 1. 创建定价策略
     * 2. 监控竞争对手价格
     * 3. 自动价格更新
     * 4. 创建广告活动
     * 5. 监控广告效果
     */
    @Test
    void testPricingAndAdvertisementWorkflow() throws Exception {
        // Step 1: 创建测试商品
        Product product = createTestProducts().get(0);
        product = productRepository.save(product);

        // Step 2: 创建定价策略
        Map<String, Object> pricingStrategyRequestMap = new HashMap<>();
        pricingStrategyRequestMap.put("productId", product.getId());
        pricingStrategyRequestMap.put("minPrice", 50.0);
        pricingStrategyRequestMap.put("maxPrice", 200.0);
        pricingStrategyRequestMap.put("minProfitMargin", 0.2);
        pricingStrategyRequestMap.put("rule", "COMPETITIVE");
        pricingStrategyRequestMap.put("autoUpdate", true);
        String pricingStrategyRequest = objectMapper.writeValueAsString(pricingStrategyRequestMap);

        mockMvc.perform(post("/api/pricing/strategies")
                .contentType(MediaType.APPLICATION_JSON)
                .content(pricingStrategyRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").exists());

        // Step 3: 添加竞争对手价格数据
        CompetitorPrice competitorPrice = new CompetitorPrice();
        competitorPrice.setProductId(product.getId());
        competitorPrice.setCompetitorName("竞争对手A");
        competitorPrice.setPrice(new BigDecimal("95.00"));
        competitorPrice.setProductUrl("https://competitor.com/product");
        competitorPrice.setScrapedAt(LocalDateTime.now());
        competitorPriceRepository.save(competitorPrice);

        // Step 4: 触发价格更新
        mockPriceUpdateService();
        
        Map<String, Object> priceUpdateRequestMap = new HashMap<>();
        priceUpdateRequestMap.put("productId", product.getId());
        priceUpdateRequestMap.put("newPrice", 90.0);
        priceUpdateRequestMap.put("reason", "竞争对手价格变化");
        String priceUpdateRequest = objectMapper.writeValueAsString(priceUpdateRequestMap);

        mockMvc.perform(put("/api/pricing/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(priceUpdateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.newPrice").value(90.0));

        // Step 5: 创建广告活动
        Map<String, Object> keyword1 = new HashMap<>();
        keyword1.put("keyword", "电子产品");
        keyword1.put("bid", 5.0);
        keyword1.put("status", "ACTIVE");
        
        Map<String, Object> keyword2 = new HashMap<>();
        keyword2.put("keyword", "智能设备");
        keyword2.put("bid", 4.5);
        keyword2.put("status", "ACTIVE");
        
        Map<String, Object> adCampaignRequestMap = new HashMap<>();
        adCampaignRequestMap.put("name", "测试广告活动");
        adCampaignRequestMap.put("budget", 1000.0);
        adCampaignRequestMap.put("startDate", "2023-12-01");
        adCampaignRequestMap.put("endDate", "2023-12-31");
        adCampaignRequestMap.put("status", "ACTIVE");
        adCampaignRequestMap.put("keywords", Arrays.asList(keyword1, keyword2));
        String adCampaignRequest = objectMapper.writeValueAsString(adCampaignRequestMap);

        mockMvc.perform(post("/api/ads/campaigns")
                .contentType(MediaType.APPLICATION_JSON)
                .content(adCampaignRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.name").value("测试广告活动"));

        // Step 6: 验证数据持久化
        List<PricingStrategy> strategies = pricingStrategyRepository.findAll();
        assertThat(strategies).hasSize(1);
        assertThat(strategies.get(0).getProductId()).isEqualTo(product.getId());

        List<AdCampaign> campaigns = adCampaignRepository.findAll();
        assertThat(campaigns).hasSize(1);
        assertThat(campaigns.get(0).getName()).isEqualTo("测试广告活动");

        List<PriceHistory> priceHistory = priceHistoryRepository.findAll();
        assertThat(priceHistory).hasSize(1);
        assertThat(priceHistory.get(0).getNewPrice()).isEqualTo(new BigDecimal("90.00"));
    }

    /**
     * 测试数据分析和报告生成流程
     * 1. 收集销售数据
     * 2. 生成分析报告
     * 3. 导出报告文件
     * 4. 异常检测和预警
     */
    @Test
    void testAnalyticsAndReportingWorkflow() throws Exception {
        // Step 1: 创建测试数据
        setupAnalyticsTestData();

        // Step 2: 获取销售数据
        mockMvc.perform(get("/api/analytics/sales")
                .param("startDate", "2023-12-01")
                .param("endDate", "2023-12-07")
                .param("granularity", "day"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());

        // Step 3: 获取产品分析
        mockMvc.perform(get("/api/analytics/products")
                .param("startDate", "2023-12-01")
                .param("endDate", "2023-12-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.topProducts").isArray())
                .andExpect(jsonPath("$.data.categoryPerformance").exists());

        // Step 4: 获取广告分析
        AdCampaign campaign = createTestAdCampaign();
        campaign = adCampaignRepository.save(campaign);

        mockAdPerformanceService();

        mockMvc.perform(get("/api/ads/campaigns/{id}/performance", campaign.getId())
                .param("startDate", "2023-12-01")
                .param("endDate", "2023-12-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());

        // Step 5: 导出分析报告
        Map<String, Object> exportRequestMap = new HashMap<>();
        exportRequestMap.put("startDate", "2023-12-01");
        exportRequestMap.put("endDate", "2023-12-07");
        exportRequestMap.put("format", "excel");
        exportRequestMap.put("sections", Arrays.asList("sales", "products", "ads"));
        String exportRequest = objectMapper.writeValueAsString(exportRequestMap);

        mockMvc.perform(post("/api/analytics/export")
                .contentType(MediaType.APPLICATION_JSON)
                .content(exportRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.downloadUrl").exists())
                .andExpect(jsonPath("$.data.fileName").exists());

        // Step 6: 测试异常检测
        mockMvc.perform(get("/api/analytics/anomalies")
                .param("startDate", "2023-12-01")
                .param("endDate", "2023-12-07"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.anomalies").isArray());
    }

    /**
     * 测试错误处理和恢复流程
     */
    @Test
    void testErrorHandlingAndRecoveryWorkflow() throws Exception {
        // Step 1: 测试API错误处理
        when(ozonApiService.uploadProduct(any())).thenThrow(new RuntimeException("API连接失败"));

        Product product = createTestProducts().get(0);
        product = productRepository.save(product);

        mockMvc.perform(post("/api/listing/upload/{id}", product.getId()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").exists());

        // Step 2: 测试重试机制
        when(ozonApiService.uploadProduct(any())).thenReturn(createSuccessUploadResponse());

        mockMvc.perform(post("/api/listing/retry/{id}", product.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Step 3: 验证错误状态恢复
        Product updatedProduct = productRepository.findById(product.getId()).orElse(null);
        assertThat(updatedProduct).isNotNull();
        assertThat(updatedProduct.getStatus()).isEqualTo(ProductStatus.LISTED);
    }

    /**
     * 测试实时数据更新流程
     */
    @Test
    void testRealTimeDataUpdateWorkflow() throws Exception {
        // Step 1: 创建测试数据
        Product product = createTestProducts().get(0);
        product = productRepository.save(product);

        // Step 2: 测试WebSocket连接状态
        mockMvc.perform(get("/api/websocket/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.connected").exists());

        // Step 3: 测试实时价格更新
        mockPriceUpdateService();

        Map<String, Object> priceUpdateRequestMap2 = new HashMap<>();
        priceUpdateRequestMap2.put("productId", product.getId());
        priceUpdateRequestMap2.put("newPrice", 120.0);
        priceUpdateRequestMap2.put("reason", "市场价格调整");
        String priceUpdateRequest = objectMapper.writeValueAsString(priceUpdateRequestMap2);

        mockMvc.perform(put("/api/pricing/update")
                .contentType(MediaType.APPLICATION_JSON)
                .content(priceUpdateRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        // Step 4: 验证实时通知
        mockMvc.perform(get("/api/notifications/recent")
                .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    // 辅助方法

    private List<Product> createTestProducts() {
        Product product1 = new Product();
        product1.setTitle("智能手机");
        product1.setDescription("高性能智能手机");
        product1.setPrice(new BigDecimal("999.99"));
        product1.setCategory("Electronics");
        product1.setImageUrl("https://example.com/phone.jpg");
        product1.setPotentialScore(95.0);
        product1.setScrapedAt(LocalDateTime.now());
        product1.setStatus(ProductStatus.READY_TO_LIST);

        Product product2 = new Product();
        product2.setTitle("无线耳机");
        product2.setDescription("降噪无线耳机");
        product2.setPrice(new BigDecimal("299.99"));
        product2.setCategory("Electronics");
        product2.setImageUrl("https://example.com/earphones.jpg");
        product2.setPotentialScore(88.0);
        product2.setScrapedAt(LocalDateTime.now());
        product2.setStatus(ProductStatus.READY_TO_LIST);

        Product product3 = new Product();
        product3.setTitle("编程书籍");
        product3.setDescription("Java编程指南");
        product3.setPrice(new BigDecimal("59.99"));
        product3.setCategory("Books");
        product3.setImageUrl("https://example.com/book.jpg");
        product3.setPotentialScore(75.0);
        product3.setScrapedAt(LocalDateTime.now());
        product3.setStatus(ProductStatus.READY_TO_LIST);

        return Arrays.asList(product1, product2, product3);
    }

    private AdCampaign createTestAdCampaign() {
        AdCampaign campaign = new AdCampaign();
        campaign.setName("测试广告活动");
        campaign.setBudget(new BigDecimal("1000.00"));
        campaign.setStartDate(LocalDate.of(2023, 12, 1));
        campaign.setEndDate(LocalDate.of(2023, 12, 31));
        campaign.setStatus(CampaignStatus.ACTIVE);
        return campaign;
    }

    private void mockProductScrapingService() {
        when(productScrapingService.scrapeProducts(anyString(), any(Integer.class))).thenReturn(createTestProducts());
    }

    private void mockOzonApiService() {
        when(ozonApiService.uploadProduct(any())).thenReturn(createSuccessUploadResponse());
    }

    private void mockPriceUpdateService() {
        PriceUpdateResponse response = new PriceUpdateResponse();
        response.setSuccess(true);
        response.setOldPrice(new BigDecimal("100.00"));
        response.setNewPrice(new BigDecimal("90.00"));
        
        when(ozonApiService.updatePrice(anyString(), any(BigDecimal.class))).thenReturn(response);
    }

    private void mockAdPerformanceService() {
        AdPerformanceResponse performance = new AdPerformanceResponse();
        performance.setCampaignId("1");
        performance.setImpressions(1000);
        performance.setClicks(50);
        performance.setConversions(5);
        performance.setRevenue(new BigDecimal("500.00"));
        performance.setRoi(new BigDecimal("5.0"));
        
        when(ozonApiService.getAdPerformance(anyString())).thenReturn(performance);
    }

    private ProductUploadResponse createSuccessUploadResponse() {
        ProductUploadResponse response = new ProductUploadResponse();
        response.setSuccess(true);
        response.setProductId("ozon_product_123");
        response.setMessage("上传成功");
        return response;
    }

    private void setupAnalyticsTestData() {
        // 这里可以添加销售数据、广告数据等测试数据的创建
        // 由于涉及到复杂的数据模型，这里简化处理
    }
}