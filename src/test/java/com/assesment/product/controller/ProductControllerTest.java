package com.assesment.product.controller;

import com.assesment.product.dto.ProductRequest;
import com.assesment.product.dto.ProductResponse;
import com.assesment.product.dto.ItemResponse;
import com.assesment.product.security.JwtService;
import com.assesment.product.service.ItemService;
import com.assesment.product.service.ProductService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@AutoConfigureMockMvc
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ProductService productService;

    @MockitoBean
    private ItemService itemService;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private ProductResponse createSampleResponse() {
        return ProductResponse.builder()
                .id(1L)
                .productName("Test Product")
                .createdBy("testuser")
                .createdOn(LocalDateTime.now())
                .build();
    }

    @Test
    @DisplayName("GET /api/v1/products - should return paginated products")
    @WithMockUser
    void getAllProducts_ShouldReturnProducts() throws Exception {
        Page<ProductResponse> page = new PageImpl<>(List.of(createSampleResponse()));
        when(productService.getAllProducts(any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content[0].productName").value("Test Product"));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id} - should return product")
    @WithMockUser
    void getProductById_ShouldReturnProduct() throws Exception {
        when(productService.getProductById(1L)).thenReturn(createSampleResponse());

        mockMvc.perform(get("/api/v1/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("POST /api/v1/products - should create product when authenticated")
    void createProduct_ShouldCreateWhenAuthenticated() throws Exception {
        ProductRequest request = new ProductRequest("New Product");
        when(productService.createProduct(any(ProductRequest.class))).thenReturn(createSampleResponse());

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("POST /api/v1/products - should return 401 when unauthenticated")
    void createProduct_ShouldReturn401WhenUnauthenticated() throws Exception {
        ProductRequest request = new ProductRequest("New Product");

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("PUT /api/v1/products/{id} - should update product")
    void updateProduct_ShouldUpdateWhenAuthenticated() throws Exception {
        ProductRequest request = new ProductRequest("Updated Product");
        ProductResponse response = createSampleResponse();
        response.setProductName("Updated Product");
        when(productService.updateProduct(eq(1L), any(ProductRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.productName").value("Updated Product"));
    }

    @Test
    @WithMockUser(username = "testuser")
    @DisplayName("DELETE /api/v1/products/{id} - should delete product")
    void deleteProduct_ShouldDeleteWhenAuthenticated() throws Exception {
        mockMvc.perform(delete("/api/v1/products/1").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test
    @DisplayName("GET /api/v1/products/{id}/items - should return items")
    @WithMockUser
    void getItems_ShouldReturnItems() throws Exception {
        ItemResponse itemResponse = ItemResponse.builder()
                .id(1L).productId(1L).quantity(10).build();
        Page<ItemResponse> page = new PageImpl<>(List.of(itemResponse));
        when(itemService.getItemsByProductId(eq(1L), any(Pageable.class))).thenReturn(page);

        mockMvc.perform(get("/api/v1/products/1/items"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].quantity").value(10));
    }

    @Test
    @DisplayName("POST /api/v1/products - should return 400 for invalid request")
    @WithMockUser(username = "testuser")
    void createProduct_ShouldReturn400ForInvalidRequest() throws Exception {
        ProductRequest request = new ProductRequest("");

        mockMvc.perform(post("/api/v1/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
