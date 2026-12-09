package com.nhom46.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @NotBlank(message = "Họ tên không được để trống") @Size(max = 100, message = "Họ tên tối đa 100 ký tự") String fullName,
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự") String phone,
        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự") String address) {
}
