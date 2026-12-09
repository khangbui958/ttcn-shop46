package com.nhom46.shop.aiservice.service;

import com.nhom46.shop.aiservice.dto.ProductSuggestionDto;
import com.nhom46.shop.entity.Product;
import com.nhom46.shop.repository.ProductRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Primary
public class JpaProductDataProvider implements ProductDataProvider {

    private final ProductRepository productRepository;

    public JpaProductDataProvider(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public List<ProductSuggestionDto> findActiveProductsByCategory(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            return List.of();
        }
        return productRepository
                .findByActiveTrueAndCategory_CategoryCode(categoryName.trim().toLowerCase())
                .stream()
                .map(this::toDto)
                .toList();
    }

    private ProductSuggestionDto toDto(Product p) {
        return new ProductSuggestionDto(
                p.getId(),
                p.getName(),
                p.getPrice(),
                p.getImageUrl(),
                p.getCategory().getCategoryCode(),
                p.getDominantColor(),
                p.getStock() == null ? 0 : p.getStock(),
                "ACTIVE");
    }
}