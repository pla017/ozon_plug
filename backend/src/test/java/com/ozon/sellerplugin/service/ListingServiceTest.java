package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.BatchProductUploadResponse;
import com.ozon.sellerplugin.dto.ProductUploadResponse;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.impl.ListingServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * 铺货系统单元测试
 * 测试数据格式化逻辑、批量上传和状态更新、错误处理和重试机制
 * 验证需求: 2.1, 2.4
 */
@ExtendWith(MockitoExtension.class)
class ListingServiceTest {
    
    @Mock
    private OzonApiService ozonApiService;
    
    @Mock
    private ProductRepository productRepository;
    
    private ListingServiceImpl listingService;
    
    @BeforeEach
    void setUp() {
        listingService = new ListingServiceImpl(ozonApiService, productRepository);
    }
    
    @Test
    void testDataFormattingLogic() {
        // 测试数据格式化逻辑
        Product product = createTestProduct();
        
        Object formattedData = listingService.formatProductForOzon(product);
        
        assertThat(formattedData).isNotNull();
        assertThat(formattedData).isInstanceOf(Map.class);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) formattedData;
        
        // 验证必需字段
        assertThat(dataMap).containsKey("name");
        assertThat(dataMap).containsKey("description");
        assertThat(dataMap).containsKey("price");
        assertThat(dataMap).containsKey("category_id");
        assertThat(dataMap).containsKey("images");
        assertThat(dataMap).containsKey("attributes");
        assertThat(dataMap).containsKey("stock");
        assertThat(dataMap).containsKey("visible");
        
        // 验证字段值
        assertThat(dataMap.get("name")).isEqualTo(product.getTitle());
        assertThat(dataMap.get("description")).isEqualTo(product.getDescription());
        assertThat(dataMap.get("price")).isEqualTo(product.getPrice().toString());
        assertThat(dataMap.get("category_id")).isEqualTo(product.getCategory());
        assertThat(dataMap.get("stock")).isEqualTo(100);
        assertThat(dataMap.get("visible")).isEqualTo(true);
        
        // 验证图片处理
        @SuppressWarnings("unchecked")
        List<String> images = (List<String>) dataMap.get("images");
        assertThat(images).hasSize(1);
        assertThat(images.get(0)).isEqualTo(product.getImageUrl());
        
        // 验证属性
        @SuppressWarnings("unchecked")
        Map<String, Object> attributes = (Map<String, Object>) dataMap.get("attributes");
        assertThat(attributes).containsKey("potential_score");
        assertThat(attributes).containsKey("scraped_at");
        assertThat(attributes.get("potential_score")).isEqualTo(product.getPotentialScore());
    }
    
    @Test
    void testDataFormattingWithNullImageUrl() {
        // 测试空图片URL的处理
        Product product = createTestProduct();
        product.setImageUrl(null);
        
        Object formattedData = listingService.formatProductForOzon(product);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) formattedData;
        
        @SuppressWarnings("unchecked")
        List<String> images = (List<String>) dataMap.get("images");
        assertThat(images).isEmpty();
    }
    
    @Test
    void testDataFormattingWithEmptyImageUrl() {
        // 测试空白图片URL的处理
        Product product = createTestProduct();
        product.setImageUrl("   ");
        
        Object formattedData = listingService.formatProductForOzon(product);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) formattedData;
        
        @SuppressWarnings("unchecked")
        List<String> images = (List<String>) dataMap.get("images");
        assertThat(images).isEmpty();
    }
    
    @Test
    void testSingleProductListingSuccess() {
        // 测试单个商品铺货成功
        Product product = createTestProduct();
        ProductUploadResponse mockResponse = createSuccessResponse();
        
        when(ozonApiService.uploadProduct(product)).thenReturn(mockResponse);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        
        ProductUploadResponse result = listingService.listProduct(product);
        
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProductId()).isEqualTo("test-product-id");
        
        verify(ozonApiService).uploadProduct(product);
        verify(productRepository).save(argThat(p -> p.getStatus() == ProductStatus.LISTED));
    }
    
    @Test
    void testSingleProductListingFailure() {
        // 测试单个商品铺货失败
        Product product = createTestProduct();
        ProductUploadResponse mockResponse = createFailureResponse();
        
        when(ozonApiService.uploadProduct(product)).thenReturn(mockResponse);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        
        ProductUploadResponse result = listingService.listProduct(product);
        
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("API错误");
        
        verify(ozonApiService).uploadProduct(product);
        verify(productRepository).save(argThat(p -> p.getStatus() == ProductStatus.ERROR));
    }
    
    @Test
    void testInvalidProductStatus() {
        // 测试无效商品状态
        Product product = createTestProduct();
        product.setStatus(ProductStatus.LISTED); // 已经铺货的商品
        
        ProductUploadResponse result = listingService.listProduct(product);
        
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("商品状态不允许铺货");
        assertThat(result.getErrorCode()).isEqualTo("INVALID_STATUS");
        
        verify(ozonApiService, never()).uploadProduct(any());
        verify(productRepository, never()).save(any());
    }
    
    @Test
    void testBatchProductListing() {
        // 测试批量商品铺货
        List<Product> products = Arrays.asList(
                createTestProduct("商品1"),
                createTestProduct("商品2"),
                createTestProduct("商品3")
        );
        
        ProductUploadResponse successResponse = createSuccessResponse();
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(successResponse);
        when(productRepository.save(any(Product.class))).thenReturn(new Product());
        
        BatchProductUploadResponse result = listingService.listProducts(products);
        
        assertThat(result).isNotNull();
        assertThat(result.getTotalCount()).isEqualTo(3);
        assertThat(result.getSuccessCount()).isEqualTo(3);
        assertThat(result.getFailureCount()).isEqualTo(0);
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getMessage()).contains("批量铺货全部成功");
        
        verify(ozonApiService, times(3)).uploadProduct(any(Product.class));
        verify(productRepository, times(3)).save(any(Product.class));
    }
    
    @Test
    void testBatchProductListingPartialFailure() {
        // 测试批量商品铺货部分失败
        List<Product> products = Arrays.asList(
                createTestProduct("商品1"),
                createTestProduct("商品2")
        );
        
        ProductUploadResponse successResponse = createSuccessResponse();
        ProductUploadResponse failureResponse = createFailureResponse();
        
        when(ozonApiService.uploadProduct(any(Product.class)))
                .thenReturn(successResponse)
                .thenReturn(failureResponse);
        when(productRepository.save(any(Product.class))).thenReturn(new Product());
        
        BatchProductUploadResponse result = listingService.listProducts(products);
        
        assertThat(result).isNotNull();
        assertThat(result.getTotalCount()).isEqualTo(2);
        assertThat(result.getSuccessCount()).isEqualTo(1);
        assertThat(result.getFailureCount()).isEqualTo(1);
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("批量铺货部分成功");
        
        verify(ozonApiService, times(2)).uploadProduct(any(Product.class));
        verify(productRepository, times(2)).save(any(Product.class));
    }
    
    @Test
    void testBatchProductListingAllFailure() {
        // 测试批量商品铺货全部失败
        List<Product> products = Arrays.asList(
                createTestProduct("商品1"),
                createTestProduct("商品2")
        );
        
        ProductUploadResponse failureResponse = createFailureResponse();
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(failureResponse);
        when(productRepository.save(any(Product.class))).thenReturn(new Product());
        
        BatchProductUploadResponse result = listingService.listProducts(products);
        
        assertThat(result).isNotNull();
        assertThat(result.getTotalCount()).isEqualTo(2);
        assertThat(result.getSuccessCount()).isEqualTo(0);
        assertThat(result.getFailureCount()).isEqualTo(2);
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("批量铺货全部失败");
    }
    
    @Test
    void testRetryListingSuccess() {
        // 测试重试铺货成功
        Long productId = 1L;
        Product product = createTestProduct();
        ProductUploadResponse successResponse = createSuccessResponse();
        
        when(productRepository.findById(productId)).thenReturn(Optional.of(product));
        when(ozonApiService.uploadProduct(product)).thenReturn(successResponse);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        
        ProductUploadResponse result = listingService.retryListing(productId);
        
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        
        verify(productRepository).findById(productId);
        // 验证保存了两次：一次设置为READY_TO_LIST，一次设置为LISTED
        verify(productRepository, times(2)).save(any(Product.class));
        verify(ozonApiService).uploadProduct(product);
    }
    
    @Test
    void testRetryListingProductNotFound() {
        // 测试重试铺货商品不存在
        Long productId = 999L;
        
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        
        ProductUploadResponse result = listingService.retryListing(productId);
        
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("商品不存在");
        assertThat(result.getErrorCode()).isEqualTo("PRODUCT_NOT_FOUND");
        
        verify(productRepository).findById(productId);
        verify(ozonApiService, never()).uploadProduct(any());
    }
    
    @Test
    void testExceptionHandling() {
        // 测试异常处理
        Product product = createTestProduct();
        
        when(ozonApiService.uploadProduct(product)).thenThrow(new RuntimeException("网络异常"));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        
        ProductUploadResponse result = listingService.listProduct(product);
        
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("铺货异常");
        assertThat(result.getErrorCode()).isEqualTo("LISTING_EXCEPTION");
        
        verify(ozonApiService).uploadProduct(product);
        verify(productRepository).save(argThat(p -> p.getStatus() == ProductStatus.ERROR));
    }
    
    @Test
    void testListingProgressTracking() {
        // 测试铺货进度跟踪
        String batchId = "test-batch-id";
        
        // 初始进度应该为0
        int initialProgress = listingService.getListingProgress(batchId);
        assertThat(initialProgress).isEqualTo(0);
        
        // 不存在的批次ID也应该返回0
        int nonExistentProgress = listingService.getListingProgress("non-existent");
        assertThat(nonExistentProgress).isEqualTo(0);
    }
    
    // 辅助方法
    
    private Product createTestProduct() {
        return createTestProduct("测试商品");
    }
    
    private Product createTestProduct(String title) {
        Product product = new Product();
        product.setId(1L);
        product.setTitle(title);
        product.setDescription("测试商品描述");
        product.setPrice(new BigDecimal("99.99"));
        product.setCategory("测试类别");
        product.setImageUrl("https://example.com/image.jpg");
        product.setPotentialScore(85.5);
        product.setScrapedAt(LocalDateTime.now());
        product.setStatus(ProductStatus.READY_TO_LIST);
        return product;
    }
    
    private ProductUploadResponse createSuccessResponse() {
        ProductUploadResponse response = new ProductUploadResponse();
        response.setSuccess(true);
        response.setProductId("test-product-id");
        response.setMessage("上传成功");
        return response;
    }
    
    private ProductUploadResponse createFailureResponse() {
        ProductUploadResponse response = new ProductUploadResponse();
        response.setSuccess(false);
        response.setMessage("API错误");
        response.setErrorCode("API_ERROR");
        return response;
    }
}