package com.nhom46.shop.controller;

import com.nhom46.shop.dto.CartAddRequest;
import com.nhom46.shop.dto.CartResponse;
import com.nhom46.shop.dto.CartUpdateRequest;
import com.nhom46.shop.service.CartService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public CartResponse get(Authentication auth) {
        return cartService.getCart(auth.getName());
    }

    @PostMapping("/items")
    public CartResponse add(Authentication auth, @Valid @RequestBody CartAddRequest req) {
        return cartService.addItem(auth.getName(), req);
    }

    @PutMapping("/items/{itemId}")
    public CartResponse update(Authentication auth, @PathVariable Long itemId,
                               @Valid @RequestBody CartUpdateRequest req) {
        return cartService.updateItem(auth.getName(), itemId, req);
    }

    @DeleteMapping("/items/{itemId}")
    public CartResponse remove(Authentication auth, @PathVariable Long itemId) {
        return cartService.removeItem(auth.getName(), itemId);
    }

    @DeleteMapping
    public CartResponse clear(Authentication auth) {
        return cartService.clear(auth.getName());
    }
}
