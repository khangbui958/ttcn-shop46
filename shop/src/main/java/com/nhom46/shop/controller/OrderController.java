package com.nhom46.shop.controller;

import com.nhom46.shop.dto.CheckoutRequest;
import com.nhom46.shop.entity.Order;
import com.nhom46.shop.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /** Dat hang tu gio hang hien tai. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout(Authentication auth, @Valid @RequestBody CheckoutRequest req) {
        return orderService.checkout(auth.getName(), req);
    }

    @GetMapping
    public List<Order> myOrders(Authentication auth) {
        return orderService.myOrders(auth.getName());
    }

    /** Khach huy don cua minh (chi khi don dang NEW). */
    @PutMapping("/{id}/cancel")
    public Order cancel(Authentication auth, @PathVariable Long id) {
        return orderService.cancelMyOrder(auth.getName(), id);
    }

    @GetMapping("/{id}")
    public Order get(Authentication auth, @PathVariable Long id) {
        return orderService.getOrder(auth.getName(), id);
    }
}
