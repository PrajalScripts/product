package com.assesment.product.service;

import com.assesment.product.dto.ItemRequest;
import com.assesment.product.dto.ItemResponse;
import com.assesment.product.entity.Item;
import com.assesment.product.entity.Product;
import com.assesment.product.exception.ResourceNotFoundException;
import com.assesment.product.repository.ItemRepository;
import com.assesment.product.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ItemService itemService;

    private Product product;
    private Item item;

    @BeforeEach
    void setUp() {
        product = Product.builder()
                .id(1L)
                .productName("Test Product")
                .createdBy("testuser")
                .build();

        item = Item.builder()
                .id(1L)
                .product(product)
                .quantity(10)
                .build();
    }

    @Test
    @DisplayName("Should return paginated items for a product")
    void getItemsByProductId_ShouldReturnItems() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Item> itemPage = new PageImpl<>(List.of(item));
        when(productRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findByProductId(1L, pageable)).thenReturn(itemPage);

        Page<ItemResponse> result = itemService.getItemsByProductId(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getQuantity()).isEqualTo(10);
    }

    @Test
    @DisplayName("Should throw when product not found for items")
    void getItemsByProductId_ShouldThrowWhenProductNotFound() {
        Pageable pageable = PageRequest.of(0, 10);
        when(productRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> itemService.getItemsByProductId(99L, pageable))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should create item under a product")
    void createItem_ShouldCreateSuccessfully() {
        ItemRequest request = new ItemRequest(5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(itemRepository.save(any(Item.class))).thenReturn(item);

        ItemResponse result = itemService.createItem(1L, request);

        assertThat(result).isNotNull();
        assertThat(result.getProductId()).isEqualTo(1L);
        assertThat(result.getQuantity()).isEqualTo(10);
    }

    @Test
    @DisplayName("Should throw when creating item for non-existent product")
    void createItem_ShouldThrowWhenProductNotFound() {
        ItemRequest request = new ItemRequest(5);
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> itemService.createItem(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should delete item from product")
    void deleteItem_ShouldDeleteSuccessfully() {
        when(productRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));

        itemService.deleteItem(1L, 1L);

        verify(itemRepository).delete(item);
    }

    @Test
    @DisplayName("Should throw when deleting item that doesn't belong to product")
    void deleteItem_ShouldThrowWhenItemNotInProduct() {
        Product otherProduct = Product.builder().id(2L).build();
        Item otherItem = Item.builder().id(2L).product(otherProduct).quantity(5).build();

        when(productRepository.existsById(1L)).thenReturn(true);
        when(itemRepository.findById(2L)).thenReturn(Optional.of(otherItem));

        assertThatThrownBy(() -> itemService.deleteItem(1L, 2L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
