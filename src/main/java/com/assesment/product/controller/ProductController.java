package com.assesment.product.controller;

import com.assesment.product.dto.ApiResponse;
import com.assesment.product.dto.ItemRequest;
import com.assesment.product.dto.ItemResponse;
import com.assesment.product.dto.ProductRequest;
import com.assesment.product.dto.ProductResponse;
import com.assesment.product.service.ItemService;
import com.assesment.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Tag(name = "Product", description = "Product management endpoints")
public class ProductController {

    private final ProductService productService;
    private final ItemService itemService;

    @GetMapping
    @Operation(summary = "Get all products", description = "Returns a paginated list of all products")
    public ResponseEntity<ApiResponse<Page<ProductResponse>>> getAllProducts(
            @PageableDefault(size = 10) Pageable pageable) {
        Page<ProductResponse> products = productService.getAllProducts(pageable);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", description = "Returns a single product by its ID")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.success(product));
    }

    @PostMapping
    @Operation(summary = "Create a new product", description = "Creates a new product (authentication required)")
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(
            @Valid @RequestBody ProductRequest request) {
        ProductResponse product = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", product));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a product", description = "Updates an existing product (authentication required)")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse product = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.success("Product updated successfully", product));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product", description = "Deletes a product by ID (authentication required)")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
    }

    // ---- Item endpoints nested under Product ----

    @GetMapping("/{id}/items")
    @Operation(summary = "Get items for a product", description = "Returns a paginated list of items for a product")
    public ResponseEntity<ApiResponse<Page<ItemResponse>>> getItemsByProduct(
            @PathVariable Long id,
            @PageableDefault(size = 10) Pageable pageable) {
        Page<ItemResponse> items = itemService.getItemsByProductId(id, pageable);
        return ResponseEntity.ok(ApiResponse.success(items));
    }

    @PostMapping("/{id}/items")
    @Operation(summary = "Add item to a product", description = "Adds a new item to a product (authentication required)")
    public ResponseEntity<ApiResponse<ItemResponse>> addItemToProduct(
            @PathVariable Long id,
            @Valid @RequestBody ItemRequest request) {
        ItemResponse item = itemService.createItem(id, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Item added successfully", item));
    }

    @DeleteMapping("/{productId}/items/{itemId}")
    @Operation(summary = "Delete an item", description = "Deletes an item from a product (authentication required)")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable Long productId,
            @PathVariable Long itemId) {
        itemService.deleteItem(productId, itemId);
        return ResponseEntity.ok(ApiResponse.success("Item deleted successfully", null));
    }
}
