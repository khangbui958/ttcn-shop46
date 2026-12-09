package com.nhom46.shop.controller;

import com.nhom46.shop.dto.ProductRequest;
import com.nhom46.shop.entity.Product;
import com.nhom46.shop.service.ProductService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /** GET /api/products?categoryCode=t_shirt&q=den */
    @GetMapping
    public List<Product> list(@RequestParam(required = false) String categoryCode,
                              @RequestParam(required = false) String q) {
        return productService.search(categoryCode, q);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return productService.getById(id);
    }

    // 3 API duoi day chi ADMIN dung (da chan trong SecurityConfig)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody ProductRequest req) {
        return productService.create(req);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest req) {
        return productService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        productService.delete(id);
    }
}
