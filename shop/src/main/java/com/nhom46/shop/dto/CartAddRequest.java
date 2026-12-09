package com.nhom46.shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartAddRequest(
        @NotNull(message = "Thiếu productId") Long productId,
        @NotNull(message = "Thiếu quantity") @Min(value = 1, message = "Số lượng tối thiểu là 1") Integer quantity) {
}
