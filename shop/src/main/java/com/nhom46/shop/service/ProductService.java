package com.nhom46.shop.service;

import com.nhom46.shop.dto.ProductRequest;
import com.nhom46.shop.entity.Category;
import com.nhom46.shop.entity.Product;
import com.nhom46.shop.repository.CategoryRepository;
import com.nhom46.shop.repository.ProductRepository;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
    }

    /** Loc theo categoryCode va/hoac tu khoa trong ten. Tham so nao null/rong thi bo qua. */
    public List<Product> search(String categoryCode, String keyword) {
        boolean hasCode = categoryCode != null && !categoryCode.isBlank();
        boolean hasKeyword = keyword != null && !keyword.isBlank();

        if (hasCode && hasKeyword) {
            return productRepository
                    .findByActiveTrueAndCategory_CategoryCodeAndNameContainingIgnoreCase(categoryCode, keyword);
        }
        if (hasCode) {
            return productRepository.findByActiveTrueAndCategory_CategoryCode(categoryCode);
        }
        if (hasKeyword) {
            return productRepository.findByActiveTrueAndNameContainingIgnoreCase(keyword);
        }
        return productRepository.findByActiveTrue();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Khong tim thay san pham id=" + id));
    }

    public Product create(ProductRequest req) {
        Product p = new Product();
        apply(p, req);
        return productRepository.save(p);
    }

    /** ADMIN: xem ca san pham dang an. */
    public List<Product> findAllForAdmin() {
        return productRepository.findAll(Sort.by("id"));
    }

    public Product update(Long id, ProductRequest req) {
        // ADMIN duoc sua ca san pham dang an (de bat hien thi lai)
        Product p = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm id=" + id));
        apply(p, req);
        return productRepository.save(p);
    }

    /** Xoa mem: an san pham, khong xoa that de don hang cu van con du lieu. */
    public void delete(Long id) {
        Product p = getById(id);
        p.setActive(false);
        productRepository.save(p);
    }

    private void apply(Product p, ProductRequest req) {
        Category c = categoryRepository.findByCategoryCode(req.categoryCode())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "categoryCode khong hop le: " + req.categoryCode()));
        p.setCategory(c);
        p.setName(req.name());
        p.setDescription(req.description());
        p.setPrice(req.price());
        p.setStock(req.stock());
        p.setDominantColor(req.dominantColor());
        p.setImageUrl(req.imageUrl());
        if (req.active() != null) {
            p.setActive(req.active());
        }
    }
}
