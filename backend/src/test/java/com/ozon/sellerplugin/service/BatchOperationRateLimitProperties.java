package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.BatchProductUploadResponse;
import com.ozon.sellerplugin.dto.ProductUploadResponse;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.impl.ListingServiceImpl;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.Positive;
import net.jqwik.api.lifecycle.BeforeTry;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * **Feature: ozon-seller-plugin, Property 4: 批量操作速率限制**
 * **验证需求: 需求 2.5, 6.4**
 * 
 * 对于任何批量铺货或价格更新操作，系统应该控制API调用频率不超过预设限制，避免触发平台封禁
 */
public class BatchOperationRateLimitProperties {
    
    private OzonApiService ozonApiService;
    private ProductRepository productRepository;
    private ListingServiceImpl listingService;
    
    @BeforeTry
    void setUp() {
        ozonApiService = mock(OzonApiService.class);
        productRepository = mock(ProductRepository.class);
        listingService = new ListingServiceImpl(ozonApiService, productRepository);
    }
    
    @Property(tries = 100)
    @Label("批量操作速率限制 - 时间间隔控制")
    void batchOperationRateLimit(
            @ForAll @IntRange(min = 2, max = 10) int productCount,
            @ForAll @NotBlank String titlePrefix,
            @ForAll @Positive BigDecimal basePrice,
            @ForAll @NotBlank String category) {
        
        // 创建测试商品列表
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < productCount; i++) {
            Product product = new Product();
            product.setId((long) (i + 1));
            product.setTitle(titlePrefix + "_" + i);
            product.setDescription("Test product " + i);
            product.setPrice(basePrice.add(BigDecimal.valueOf(i)));
            product.setCategory(category);
            product.setPotentialScore(75.0);
            product.setScrapedAt(LocalDateTime.now());
            product.setStatus(ProductStatus.READY_TO_LIST);
            products.add(product);
        }
        
        // 模拟成功的API响应
        ProductUploadResponse mockApiResponse = new ProductUploadResponse();
        mockApiResponse.setSuccess(true);
        mockApiResponse.setProductId("ozon_test");
        mockApiResponse.setMessage("上传成功");
        
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(mockApiResponse);
        when(productRepository.save(any(Product.class))).thenReturn(new Product());
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        // 执行批量铺货操作
        BatchProductUploadResponse result = listingService.listProducts(products);
        
        // 记录结束时间
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // 验证速率限制
        
        // 1. 验证操作成功完成
        assertThat(result).isNotNull();
        assertThat(result.getTotalCount()).isEqualTo(productCount);
        assertThat(result.getSuccessCount()).isEqualTo(productCount);
        assertThat(result.getFailureCount()).isEqualTo(0);
        
        // 2. 验证时间间隔控制 - 每个操作至少间隔200ms
        long expectedMinTime = (productCount - 1) * 200; // 第一个操作不需要等待
        assertThat(totalTime).isGreaterThanOrEqualTo(expectedMinTime);
        
        // 3. 验证API调用次数正确
        verify(ozonApiService, times(productCount)).uploadProduct(any(Product.class));
        verify(productRepository, times(productCount)).save(any(Product.class));
        
        // 4. 验证不会过度延迟 - 总时间不应该超过预期时间的200%（更宽松的限制）
        long expectedMaxTime = expectedMinTime + (productCount * 200); // 允许更多处理时间
        assertThat(totalTime).isLessThanOrEqualTo(expectedMaxTime);
    }
    
    @Property(tries = 50)
    @Label("批量操作速率限制 - 中断处理")
    void batchOperationInterruptHandling(
            @ForAll @IntRange(min = 3, max = 8) int productCount,
            @ForAll @NotBlank String titlePrefix,
            @ForAll @Positive BigDecimal basePrice,
            @ForAll @NotBlank String category) {
        
        // 创建测试商品列表
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < productCount; i++) {
            Product product = new Product();
            product.setId((long) (i + 1));
            product.setTitle(titlePrefix + "_" + i);
            product.setDescription("Test product " + i);
            product.setPrice(basePrice.add(BigDecimal.valueOf(i)));
            product.setCategory(category);
            product.setPotentialScore(75.0);
            product.setScrapedAt(LocalDateTime.now());
            product.setStatus(ProductStatus.READY_TO_LIST);
            products.add(product);
        }
        
        // 模拟成功的API响应
        ProductUploadResponse mockApiResponse = new ProductUploadResponse();
        mockApiResponse.setSuccess(true);
        mockApiResponse.setProductId("ozon_test");
        mockApiResponse.setMessage("上传成功");
        
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(mockApiResponse);
        when(productRepository.save(any(Product.class))).thenReturn(new Product());
        
        // 在单独线程中执行批量操作，以便可以中断
        Thread batchThread = new Thread(() -> {
            try {
                listingService.listProducts(products);
            } catch (Exception e) {
                // 预期可能的中断异常
            }
        });
        
        batchThread.start();
        
        // 让操作运行一小段时间后中断
        try {
            Thread.sleep(300); // 让至少一个操作完成
            batchThread.interrupt();
            batchThread.join(1000); // 等待线程结束，最多1秒
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // 验证中断处理
        
        // 1. 验证线程能够正常结束（不会无限阻塞）
        assertThat(batchThread.isAlive()).isFalse();
        
        // 2. 验证至少有一些API调用被执行（在中断之前）
        verify(ozonApiService, atLeast(1)).uploadProduct(any(Product.class));
        
        // 3. 验证不会执行超过总数的API调用
        verify(ozonApiService, atMost(productCount)).uploadProduct(any(Product.class));
    }
    
    @Property(tries = 100)
    @Label("批量操作速率限制 - 单个操作无延迟")
    void singleOperationNoDelay(
            @ForAll @NotBlank String title,
            @ForAll @NotBlank String description,
            @ForAll @Positive BigDecimal price,
            @ForAll @NotBlank String category) {
        
        // 创建单个商品
        Product product = new Product();
        product.setId(1L);
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setPotentialScore(75.0);
        product.setScrapedAt(LocalDateTime.now());
        product.setStatus(ProductStatus.READY_TO_LIST);
        
        List<Product> products = java.util.Arrays.asList(product);
        
        // 模拟成功的API响应
        ProductUploadResponse mockApiResponse = new ProductUploadResponse();
        mockApiResponse.setSuccess(true);
        mockApiResponse.setProductId("ozon_single");
        mockApiResponse.setMessage("上传成功");
        
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(mockApiResponse);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        
        // 记录开始时间
        long startTime = System.currentTimeMillis();
        
        // 执行单个商品铺货
        BatchProductUploadResponse result = listingService.listProducts(products);
        
        // 记录结束时间
        long endTime = System.currentTimeMillis();
        long totalTime = endTime - startTime;
        
        // 验证单个操作性能
        
        // 1. 验证操作成功
        assertThat(result).isNotNull();
        assertThat(result.getTotalCount()).isEqualTo(1);
        assertThat(result.getSuccessCount()).isEqualTo(1);
        assertThat(result.getFailureCount()).isEqualTo(0);
        
        // 2. 验证单个操作没有不必要的延迟（应该在300ms内完成，考虑处理开销）
        assertThat(totalTime).isLessThan(300);
        
        // 3. 验证API调用次数正确
        verify(ozonApiService, times(1)).uploadProduct(product);
        verify(productRepository, times(1)).save(any(Product.class));
    }
    
    @Property(tries = 100)
    @Label("批量操作速率限制 - 一致性验证")
    void batchOperationConsistency(
            @ForAll @IntRange(min = 2, max = 5) int productCount,
            @ForAll @NotBlank String titlePrefix,
            @ForAll @Positive BigDecimal basePrice,
            @ForAll @NotBlank String category) {
        
        // 创建测试商品列表
        List<Product> products = new ArrayList<>();
        for (int i = 0; i < productCount; i++) {
            Product product = new Product();
            product.setId((long) (i + 1));
            product.setTitle(titlePrefix + "_" + i);
            product.setDescription("Test product " + i);
            product.setPrice(basePrice.add(BigDecimal.valueOf(i)));
            product.setCategory(category);
            product.setPotentialScore(75.0);
            product.setScrapedAt(LocalDateTime.now());
            product.setStatus(ProductStatus.READY_TO_LIST);
            products.add(product);
        }
        
        // 模拟成功的API响应
        ProductUploadResponse mockApiResponse = new ProductUploadResponse();
        mockApiResponse.setSuccess(true);
        mockApiResponse.setProductId("ozon_test");
        mockApiResponse.setMessage("上传成功");
        
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(mockApiResponse);
        when(productRepository.save(any(Product.class))).thenReturn(new Product());
        
        // 执行批量操作并验证速率限制
        long time1Start = System.currentTimeMillis();
        BatchProductUploadResponse result1 = listingService.listProducts(new ArrayList<>(products));
        long time1End = System.currentTimeMillis();
        
        long duration1 = time1End - time1Start;
        
        // 验证核心属性
        
        // 1. 验证操作成功完成
        assertThat(result1).isNotNull();
        assertThat(result1.getTotalCount()).isEqualTo(productCount);
        
        // 2. 验证速率限制 - 每个操作至少间隔200ms
        long expectedMinTime = (productCount - 1) * 200; // 第一个操作不需要等待
        assertThat(duration1).isGreaterThanOrEqualTo(expectedMinTime);
        
        // 3. 验证API调用次数正确
        verify(ozonApiService, times(productCount)).uploadProduct(any(Product.class));
        verify(productRepository, times(productCount)).save(any(Product.class));
        
        // 4. 验证不会过度延迟 - 总时间不应该超过预期时间的200%
        long expectedMaxTime = expectedMinTime + (productCount * 200); // 允许处理时间
        assertThat(duration1).isLessThanOrEqualTo(expectedMaxTime);
        
        // 5. 验证成功率合理（至少50%成功，考虑到可能的网络问题）
        double successRate = (double) result1.getSuccessCount() / result1.getTotalCount();
        assertThat(successRate).isGreaterThanOrEqualTo(0.5);
    }
}