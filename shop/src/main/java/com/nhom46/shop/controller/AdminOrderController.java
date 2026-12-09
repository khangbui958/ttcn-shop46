package com.nhom46.shop.controller;

import com.nhom46.shop.dto.StatusRequest;
import com.nhom46.shop.entity.Order;
import com.nhom46.shop.service.OrderService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

/** Chi ADMIN (da chan trong SecurityConfig: /api/admin/**). */
@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<Order> all() {
        return orderService.allOrders();
    }

    @PutMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return orderService.updateStatus(id, req.status());
    }
}
