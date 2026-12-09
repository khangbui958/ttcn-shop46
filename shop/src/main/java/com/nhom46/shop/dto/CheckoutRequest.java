package com.nhom46.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CheckoutRequest(
        @NotBlank(message = "Tên người nhận không được để trống") @Size(max = 100, message = "Tên người nhận tối đa 100 ký tự") String receiverName,
        @NotBlank(message = "Số điện thoại không được để trống") @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự") String phone,
        @NotBlank(message = "Địa chỉ giao hàng không được để trống") @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự") String shippingAddress,
        String paymentMethod,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự") String note) {
}
