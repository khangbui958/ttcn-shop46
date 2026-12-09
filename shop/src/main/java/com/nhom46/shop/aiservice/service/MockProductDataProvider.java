package com.nhom46.shop.aiservice.service;

import com.nhom46.shop.aiservice.dto.ProductSuggestionDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class MockProductDataProvider implements ProductDataProvider {

    private static final List<ProductSuggestionDto> SAMPLE_PRODUCTS = List.of(
            new ProductSuggestionDto(1L, "Áo thun cotton basic Đen", new BigDecimal("199000"),
                    "/images/products/ao-thun-den.jpg", "t_shirt", "Đen", 25, "ACTIVE"),
            new ProductSuggestionDto(2L, "Áo thun form rộng Trắng", new BigDecimal("219000"),
                    "/images/products/ao-thun-trang.jpg", "t_shirt", "Trắng", 18, "ACTIVE"),
            new ProductSuggestionDto(3L, "Áo thun cổ tròn Xanh dương", new BigDecimal("229000"),
                    "/images/products/ao-thun-xanh.jpg", "t_shirt", "Xanh dương", 12, "ACTIVE"),
            new ProductSuggestionDto(4L, "Áo thun thể thao Xám", new BigDecimal("249000"),
                    "/images/products/ao-thun-xam.jpg", "t_shirt", "Xám", 0, "ACTIVE"),

            new ProductSuggestionDto(5L, "Áo sơ mi Oxford Trắng", new BigDecimal("350000"),
                    "/images/products/so-mi-trang.jpg", "shirt", "Trắng", 20, "ACTIVE"),
            new ProductSuggestionDto(6L, "Áo sơ mi công sở Xanh dương", new BigDecimal("369000"),
                    "/images/products/so-mi-xanh.jpg", "shirt", "Xanh dương", 15, "ACTIVE"),
            new ProductSuggestionDto(7L, "Áo sơ mi lụa Đen", new BigDecimal("390000"),
                    "/images/products/so-mi-den.jpg", "shirt", "Đen", 9, "ACTIVE"),

            new ProductSuggestionDto(8L, "Quần jean ống đứng Xanh navy", new BigDecimal("490000"),
                    "/images/products/quan-jean-navy.jpg", "pants", "Xanh navy", 30, "ACTIVE"),
            new ProductSuggestionDto(9L, "Quần tây slim-fit Đen", new BigDecimal("450000"),
                    "/images/products/quan-tay-den.jpg", "pants", "Đen", 14, "ACTIVE"),
            new ProductSuggestionDto(10L, "Quần kaki ống suông Be", new BigDecimal("420000"),
                    "/images/products/quan-kaki-be.jpg", "pants", "Be", 11, "ACTIVE"),

            new ProductSuggestionDto(11L, "Áo khoác bomber Đen", new BigDecimal("650000"),
                    "/images/products/ao-khoac-den.jpg", "jacket", "Đen", 10, "ACTIVE"),
            new ProductSuggestionDto(12L, "Áo khoác kaki Xanh rêu", new BigDecimal("690000"),
                    "/images/products/ao-khoac-reu.jpg", "jacket", "Xanh rêu", 7, "ACTIVE"),
            new ProductSuggestionDto(13L, "Áo khoác denim Xanh dương", new BigDecimal("720000"),
                    "/images/products/ao-khoac-denim.jpg", "jacket", "Xanh dương", 16, "ACTIVE")
    );

    @Override
    public List<ProductSuggestionDto> findActiveProductsByCategory(String categoryName) {
        if (categoryName == null || categoryName.isBlank()) {
            return List.of();
        }
        String normalized = categoryName.trim().toLowerCase(Locale.ROOT);
        return SAMPLE_PRODUCTS.stream()
                .filter(p -> "ACTIVE".equalsIgnoreCase(p.getStatus()))
                .filter(p -> p.getCategoryName() != null
                        && p.getCategoryName().trim().toLowerCase(Locale.ROOT).equals(normalized))
                .map(p -> new ProductSuggestionDto(
                        p.getId(),
                        p.getProductName(),
                        p.getPrice(),
                        p.getImageUrl(),
                        p.getCategoryName(),
                        p.getDominantColor(),
                        p.getStockQuantity(),
                        p.getStatus()
                ))
                .toList();
    }
}
