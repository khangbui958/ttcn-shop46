package com.nhom46.shop.dto;

import com.nhom46.shop.entity.Product;
import java.math.BigDecimal;

public record CartItemResponse(Long id, Product product, Integer quantity, BigDecimal lineTotal) {
}
