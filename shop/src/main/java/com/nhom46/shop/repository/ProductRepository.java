package com.nhom46.shop.repository;

import com.nhom46.shop.entity.Product;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByActiveTrue();

    List<Product> findByActiveTrueAndCategory_CategoryCode(String categoryCode);

    List<Product> findByActiveTrueAndNameContainingIgnoreCase(String keyword);

    List<Product> findByActiveTrueAndCategory_CategoryCodeAndNameContainingIgnoreCase(
            String categoryCode, String keyword);
}
