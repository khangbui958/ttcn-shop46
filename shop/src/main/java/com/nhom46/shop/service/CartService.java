package com.nhom46.shop.service;

import com.nhom46.shop.dto.CartAddRequest;
import com.nhom46.shop.dto.CartItemResponse;
import com.nhom46.shop.dto.CartResponse;
import com.nhom46.shop.dto.CartUpdateRequest;
import com.nhom46.shop.entity.CartItem;
import com.nhom46.shop.entity.Product;
import com.nhom46.shop.entity.User;
import com.nhom46.shop.repository.CartItemRepository;
import com.nhom46.shop.repository.ProductRepository;
import com.nhom46.shop.repository.UserRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CartService {

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository,
                       UserRepository userRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {
        return build(user(email).getId());
    }

    @Transactional
    public CartResponse addItem(String email, CartAddRequest req) {
        User u = user(email);
        Product p = productRepository.findById(req.productId())
                .filter(x -> Boolean.TRUE.equals(x.getActive()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
        CartItem item = cartItemRepository.findByUserIdAndProductId(u.getId(), p.getId()).orElse(null);
        int newQty = req.quantity() + (item == null ? 0 : item.getQuantity());
        checkStock(p, newQty);
        if (item == null) {
            item = new CartItem();
            item.setUser(u);
            item.setProduct(p);
        }
        item.setQuantity(newQty);
        cartItemRepository.save(item);
        return build(u.getId());
    }

    @Transactional
    public CartResponse updateItem(String email, Long itemId, CartUpdateRequest req) {
        User u = user(email);
        CartItem item = ownedItem(u, itemId);
        checkStock(item.getProduct(), req.quantity());
        item.setQuantity(req.quantity());
        cartItemRepository.save(item);
        return build(u.getId());
    }

    @Transactional
    public CartResponse removeItem(String email, Long itemId) {
        User u = user(email);
        cartItemRepository.delete(ownedItem(u, itemId));
        return build(u.getId());
    }

    @Transactional
    public CartResponse clear(String email) {
        User u = user(email);
        cartItemRepository.deleteAll(cartItemRepository.findByUserId(u.getId()));
        return build(u.getId());
    }

    private CartResponse build(Long userId) {
        List<CartItemResponse> items = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int totalQty = 0;
        for (CartItem ci : cartItemRepository.findByUserId(userId)) {
            BigDecimal line = ci.getProduct().getPrice().multiply(BigDecimal.valueOf(ci.getQuantity()));
            items.add(new CartItemResponse(ci.getId(), ci.getProduct(), ci.getQuantity(), line));
            total = total.add(line);
            totalQty += ci.getQuantity();
        }
        return new CartResponse(items, totalQty, total);
    }

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập lại"));
    }

    private CartItem ownedItem(User u, Long itemId) {
        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy mục trong giỏ"));
        if (!item.getUser().getId().equals(u.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy mục trong giỏ");
        }
        return item;
    }

    private void checkStock(Product p, int qty) {
        if (p.getStock() < qty) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Sản phẩm \"" + p.getName() + "\" chỉ còn " + p.getStock() + " trong kho");
        }
    }
}
