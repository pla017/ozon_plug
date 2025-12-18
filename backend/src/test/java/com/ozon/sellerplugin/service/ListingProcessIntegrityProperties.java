package com.ozon.sellerplugin.service;

import com.ozon.sellerplugin.dto.ProductUploadResponse;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.impl.ListingServiceImpl;
import net.jqwik.api.*;
import net.jqwik.api.constraints.NotBlank;
import net.jqwik.api.constraints.Positive;
import net.jqwik.api.lifecycle.BeforeTry;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * **Feature: ozon-seller-plugin, Property 3: 铺货流程完整性**
 * **验证需求: 需求 2.1, 2.2, 2.3**
 * 
 * 对于任何有效的商品数据，铺货操作应该正确格式化数据、成功上传到Ozon平台，并在本地数据库中更新相应的状态记录
 */
public class ListingProcessIntegrityProperties {
    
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
    @Label("铺货流程完整性 - 成功场景")
    void listingProcessIntegritySuccess(
            @ForAll @NotBlank String title,
            @ForAll @NotBlank String description,
            @ForAll @Positive BigDecimal price,
            @ForAll @NotBlank String category,
            @ForAll String imageUrl) {
        
        // 创建有效的商品数据
        Product product = new Product();
        product.setId(1L);
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setImageUrl(imageUrl);
        product.setPotentialScore(75.0);
        product.setScrapedAt(LocalDateTime.now());
        product.setStatus(ProductStatus.READY_TO_LIST);
        
        // 模拟成功的API响应
        ProductUploadResponse mockApiResponse = new ProductUploadResponse();
        mockApiResponse.setSuccess(true);
        mockApiResponse.setProductId("ozon_" + product.getId());
        mockApiResponse.setMessage("上传成功");
        
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(mockApiResponse);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        
        // 执行铺货操作
        ProductUploadResponse result = listingService.listProduct(product);
        
        // 验证铺货流程完整性
        
        // 1. 验证数据格式化正确性
        Object formattedData = listingService.formatProductForOzon(product);
        assertThat(formattedData).isNotNull();
        assertThat(formattedData).isInstanceOf(Map.class);
        
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) formattedData;
        assertThat(dataMap).containsKey("name");
        assertThat(dataMap).containsKey("description");
        assertThat(dataMap).containsKey("price");
        assertThat(dataMap).containsKey("category_id");
        assertThat(dataMap.get("name")).isEqualTo(title);
        assertThat(dataMap.get("price")).isEqualTo(price.toString());
        assertThat(dataMap.get("category_id")).isEqualTo(category);
        
        // 2. 验证API调用成功
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProductId()).isEqualTo("ozon_" + product.getId());
        
        // 3. 验证本地状态更新
        verify(ozonApiService, times(1)).uploadProduct(product);
        verify(productRepository, times(1)).save(argThat(p -> 
            p.getStatus() == ProductStatus.LISTED
        ));
    }
    
    @Property(tries = 100)
    @Label("铺货流程完整性 - 失败场景")
    void listingProcessIntegrityFailure(
            @ForAll @NotBlank String title,
            @ForAll @NotBlank String description,
            @ForAll @Positive BigDecimal price,
            @ForAll @NotBlank String category) {
        
        // 创建有效的商品数据
        Product product = new Product();
        product.setId(2L);
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setPotentialScore(50.0);
        product.setScrapedAt(LocalDateTime.now());
        product.setStatus(ProductStatus.READY_TO_LIST);
        
        // 模拟失败的API响应
        ProductUploadResponse mockApiResponse = new ProductUploadResponse();
        mockApiResponse.setSuccess(false);
        mockApiResponse.setMessage("API错误");
        mockApiResponse.setErrorCode("API_ERROR");
        
        when(ozonApiService.uploadProduct(any(Product.class))).thenReturn(mockApiResponse);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        
        // 执行铺货操作
        ProductUploadResponse result = listingService.listProduct(product);
        
        // 验证失败场景的完整性
        
        // 1. 验证数据格式化仍然正确
        Object formattedData = listingService.formatProductForOzon(product);
        assertThat(formattedData).isNotNull();
        
        // 2. 验证API调用失败被正确处理
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).isEqualTo("API错误");
        assertThat(result.getErrorCode()).isEqualTo("API_ERROR");
        
        // 3. 验证失败时状态更新为ERROR
        verify(ozonApiService, times(1)).uploadProduct(product);
        verify(productRepository, times(1)).save(argThat(p -> 
            p.getStatus() == ProductStatus.ERROR
        ));
    }
    
    @Property(tries = 100)
    @Label("铺货流程完整性 - 无效状态拒绝")
    void listingProcessIntegrityInvalidStatus(
            @ForAll @NotBlank String title,
            @ForAll @Positive BigDecimal price,
            @ForAll @NotBlank String category) {
        
        // 创建状态无效的商品
        Product product = new Product();
        product.setId(3L);
        product.setTitle(title);
        product.setPrice(price);
        product.setCategory(category);
        product.setStatus(ProductStatus.LISTED); // 已经铺货的商品不应该再次铺货
        
        // 执行铺货操作
        ProductUploadResponse result = listingService.listProduct(product);
        
        // 验证无效状态被正确拒绝
        assertThat(result).isNotNull();
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getMessage()).contains("商品状态不允许铺货");
        assertThat(result.getErrorCode()).isEqualTo("INVALID_STATUS");
        
        // 验证不会调用API和更新数据库
        verify(ozonApiService, never()).uploadProduct(any());
        verify(productRepository, never()).save(any());
    }
    
    @Property(tries = 100)
    @Label("数据格式化一致性")
    void dataFormattingConsistency(
            @ForAll @NotBlank String title,
            @ForAll @NotBlank String description,
            @ForAll @Positive BigDecimal price,
            @ForAll @NotBlank String category,
            @ForAll Double potentialScore) {
        
        // 创建商品
        Product product = new Product();
        product.setTitle(title);
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setPotentialScore(potentialScore);
        product.setScrapedAt(LocalDateTime.now());
        
        // 多次格式化应该产生一致的结果
        Object formatted1 = listingService.formatProductForOzon(product);
        Object formatted2 = listingService.formatProductForOzon(product);
        
        assertThat(formatted1).isEqualTo(formatted2);
        
        // 验证格式化数据包含所有必需字段
        @SuppressWarnings("unchecked")
        Map<String, Object> dataMap = (Map<String, Object>) formatted1;
        
        assertThat(dataMap).containsKeys("name", "description", "price", "category_id", "images", "attributes", "stock", "visible");
        assertThat(dataMap.get("name")).isEqualTo(title);
        assertThat(dataMap.get("description")).isEqualTo(description);
        assertThat(dataMap.get("price")).isEqualTo(price.toString());
        assertThat(dataMap.get("category_id")).isEqualTo(category);
        assertThat(dataMap.get("stock")).isEqualTo(100);
        assertThat(dataMap.get("visible")).isEqualTo(true);
    }
}