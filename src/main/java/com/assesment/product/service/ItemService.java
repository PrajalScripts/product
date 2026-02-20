package com.assesment.product.service;

import com.assesment.product.dto.ItemRequest;
import com.assesment.product.dto.ItemResponse;
import com.assesment.product.entity.Item;
import com.assesment.product.entity.Product;
import com.assesment.product.exception.ResourceNotFoundException;
import com.assesment.product.repository.ItemRepository;
import com.assesment.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final ProductRepository productRepository;

    public Page<ItemResponse> getItemsByProductId(Long productId, Pageable pageable) {
        verifyProductExists(productId);
        return itemRepository.findByProductId(productId, pageable).map(this::mapToResponse);
    }

    @Transactional
    public ItemResponse createItem(Long productId, ItemRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product", "id", productId));

        Item item = Item.builder()
                .product(product)
                .quantity(request.getQuantity())
                .build();
        Item saved = itemRepository.save(item);
        return mapToResponse(saved);
    }

    @Transactional
    public void deleteItem(Long productId, Long itemId) {
        verifyProductExists(productId);
        Item item = itemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item", "id", itemId));

        if (!item.getProduct().getId().equals(productId)) {
            throw new ResourceNotFoundException("Item", "id", itemId);
        }
        itemRepository.delete(item);
    }

    private void verifyProductExists(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product", "id", productId);
        }
    }

    private ItemResponse mapToResponse(Item item) {
        return ItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .quantity(item.getQuantity())
                .build();
    }
}
