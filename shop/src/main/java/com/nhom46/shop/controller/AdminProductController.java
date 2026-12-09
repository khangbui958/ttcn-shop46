package com.nhom46.shop.controller;

import com.nhom46.shop.entity.Product;
import com.nhom46.shop.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Chi ADMIN (da chan trong SecurityConfig: /api/admin/**). Xem ca san pham dang an. */
@RestController
@RequestMapping("/api/admin/products")
public class AdminProductController {

    private final ProductService productService;

    public AdminProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> all() {
        return productService.findAllForAdmin();
    }
}
