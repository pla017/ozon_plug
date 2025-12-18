package com.ozon.sellerplugin.controller;

import com.ozon.sellerplugin.dto.ProductUploadResponse;
import com.ozon.sellerplugin.model.Product;
import com.ozon.sellerplugin.model.ProductStatus;
import com.ozon.sellerplugin.repository.ProductRepository;
import com.ozon.sellerplugin.service.ListingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 铺货控制器集成测试
 * 测试API端点的基本功能
 */
@WebMvcTest(ListingController.class)
class ListingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ListingService listingService;

    @MockBean
    private ProductRepository productRepository;

    @Test
    void testUploadProductSuccess() throws Exception {
        // 准备测试数据
        Product product = createTestProduct();
        ProductUploadResponse response = createSuccessResponse();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(listingService.listProduct(any(Product.class))).thenReturn(response);

        // 执行测试
        mockMvc.perform(post("/api/listing/upload/1")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.productId").value("test-product-id"))
                .andExpect(jsonPath("$.message").value("上传成功"));
    }

    @Test
    void testUploadProductNotFound() throws Exception {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/listing/upload/999")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("商品不存在: 999"));
    }

    @Test
    void testFormatPreview() throws Exception {
        Product product = createTestProduct();
        java.util.Map<String, Object> formattedData = new java.util.HashMap<>();
        formattedData.put("name", "测试商品");
        formattedData.put("price", "99.99");
        formattedData.put("category_id", "测试类别");

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(listingService.formatProductForOzon(any(Product.class))).thenReturn(formattedData);

        mockMvc.perform(get("/api/listing/format-preview/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.productId").value(1))
                .andExpect(jsonPath("$.formattedData").exists());
    }

    @Test
    void testGetListingStats() throws Exception {
        when(productRepository.count()).thenReturn(10L);

        mockMvc.perform(get("/api/listing/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalProducts").value(10))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    private Product createTestProduct() {
        Product product = new Product();
        product.setId(1L);
        product.setTitle("测试商品");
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
}