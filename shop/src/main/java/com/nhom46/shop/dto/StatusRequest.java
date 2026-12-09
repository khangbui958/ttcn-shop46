package com.nhom46.shop.dto;

import jakarta.validation.constraints.NotBlank;

public record StatusRequest(@NotBlank(message = "Thiếu status") String status) {
}
