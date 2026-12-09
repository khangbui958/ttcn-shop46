package com.nhom46.shop.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CartUpdateRequest(
        @NotNull(message = "Thiếu quantity") @Min(value = 1, message = "Số lượng tối thiểu là 1") Integer quantity) {
}
