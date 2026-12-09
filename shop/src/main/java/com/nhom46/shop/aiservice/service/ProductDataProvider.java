package com.nhom46.shop.aiservice.service;

import com.nhom46.shop.aiservice.dto.ProductSuggestionDto;

import java.util.List;

/**
 * Interface tách biệt tầng dữ liệu sản phẩm để TV3 chạy thử độc lập với dữ liệu mẫu,
 * sau đó TV1/TV3 nối trực tiếp với ProductRepository (MySQL) khi ghép hệ thống.
 */
public interface ProductDataProvider {

    List<ProductSuggestionDto> findActiveProductsByCategory(String categoryName);
}
