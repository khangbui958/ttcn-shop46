package com.nhom46.shop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Thiếu mã loại (categoryCode)") String categoryCode,
        @NotBlank(message = "Tên sản phẩm không được để trống") @Size(max = 200, message = "Tên sản phẩm tối đa 200 ký tự") String name,
        String description,
        @NotNull(message = "Thiếu giá") @DecimalMin(value = "0.0", message = "Giá không được âm") BigDecimal price,
        @NotNull(message = "Thiếu số lượng tồn") @Min(value = 0, message = "Tồn kho không được âm") Integer stock,
        @Size(max = 20, message = "Màu chủ đạo tối đa 20 ký tự") String dominantColor,
        @Size(max = 255, message = "Đường dẫn ảnh tối đa 255 ký tự") String imageUrl,
        Boolean active) {
}
