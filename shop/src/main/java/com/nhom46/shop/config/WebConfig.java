package com.nhom46.shop.config;

import com.nhom46.shop.controller.AdminUploadController;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/** Dia chi dep cho cac trang giao dien + phuc vu anh san pham da upload. */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry r) {
        r.addViewController("/").setViewName("forward:/pages/index.html");
        r.addViewController("/search").setViewName("forward:/pages/search-results.html");
        r.addViewController("/search/image").setViewName("forward:/pages/image-search.html");
        r.addViewController("/product-detail").setViewName("forward:/pages/product-detail.html");
        r.addViewController("/login").setViewName("forward:/pages/login.html");
        r.addViewController("/register").setViewName("forward:/pages/register.html");
        r.addViewController("/cart").setViewName("forward:/pages/cart.html");
        r.addViewController("/checkout").setViewName("forward:/pages/checkout.html");
        r.addViewController("/user/profile").setViewName("forward:/pages/profile.html");
        r.addViewController("/user/order-detail").setViewName("forward:/pages/order-detail.html");
        r.addViewController("/admin/products").setViewName("forward:/admin/products.html");
        r.addViewController("/admin/orders").setViewName("forward:/admin/orders.html");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = AdminUploadController.UPLOAD_DIR.toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(location);
    }
}
