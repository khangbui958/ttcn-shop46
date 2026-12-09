package com.nhom46.shop.service;

import com.nhom46.shop.dto.CheckoutRequest;
import com.nhom46.shop.entity.CartItem;
import com.nhom46.shop.entity.Order;
import com.nhom46.shop.entity.OrderItem;
import com.nhom46.shop.entity.Product;
import com.nhom46.shop.entity.User;
import com.nhom46.shop.repository.CartItemRepository;
import com.nhom46.shop.repository.OrderRepository;
import com.nhom46.shop.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    public static final Set<String> PAYMENT_METHODS = Set.of("COD", "BANK_TRANSFER");
    public static final Set<String> STATUSES = Set.of("NEW", "CONFIRMED", "SHIPPING", "DONE", "CANCELLED");

    private final OrderRepository orderRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, CartItemRepository cartItemRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
    }

    /** Tao don hang tu gio hang hien tai, tru kho, roi lam trong gio. */
    @Transactional
    public Order checkout(String email, CheckoutRequest req) {
        User u = user(email);
        List<CartItem> cart = cartItemRepository.findByUserId(u.getId());
        if (cart.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giỏ hàng đang trống");
        }

        Order order = new Order();
        order.setUser(u);
        order.setReceiverName(req.receiverName().trim());
        order.setPhone(req.phone().trim());
        order.setShippingAddress(req.shippingAddress().trim());
        order.setStatus("NEW");
        String payment = req.paymentMethod() == null || req.paymentMethod().isBlank()
                ? "COD" : req.paymentMethod().trim().toUpperCase();
        if (!PAYMENT_METHODS.contains(payment)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Phương thức thanh toán không hợp lệ. Hợp lệ: " + PAYMENT_METHODS);
        }
        order.setPaymentMethod(payment);
        order.setNote(req.note() == null || req.note().isBlank() ? null : req.note().trim());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart) {
            Product p = ci.getProduct();
            if (!Boolean.TRUE.equals(p.getActive())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Sản phẩm \"" + p.getName() + "\" đã ngừng bán");
            }
            if (p.getStock() < ci.getQuantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Sản phẩm \"" + p.getName() + "\" chỉ còn " + p.getStock() + " trong kho");
            }
            p.setStock(p.getStock() - ci.getQuantity());

            OrderItem oi = new OrderItem();
            oi.setProduct(p);
            oi.setQuantity(ci.getQuantity());
            oi.setUnitPrice(p.getPrice());
            order.addItem(oi);

            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }
        order.setTotalAmount(total);

        Order saved = orderRepository.save(order);
        cartItemRepository.deleteAll(cart);
        return saved;
    }

    @Transactional(readOnly = true)
    public List<Order> myOrders(String email) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user(email).getId());
    }

    @Transactional(readOnly = true)
    public Order getOrder(String email, Long id) {
        User u = user(email);
        Order o = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        boolean isOwner = o.getUser().getId().equals(u.getId());
        if (!isOwner && !"ADMIN".equals(u.getRole())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng");
        }
        return o;
    }

    @Transactional(readOnly = true)
    public List<Order> allOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    /** Khach tu huy don cua minh khi don con o trang thai NEW (hoan lai ton kho). */
    @Transactional
    public Order cancelMyOrder(String email, Long id) {
        User u = user(email);
        Order o = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        if (!o.getUser().getId().equals(u.getId())) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng");
        }
        if (!"NEW".equals(o.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Chỉ có thể hủy đơn khi đơn đang ở trạng thái mới (NEW)");
        }
        return updateStatus(id, "CANCELLED");
    }

    /** ADMIN doi trang thai. Huy don thi hoan lai ton kho. */
    @Transactional
    public Order updateStatus(Long id, String status) {
        String newStatus = status.trim().toUpperCase();
        if (!STATUSES.contains(newStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Trạng thái không hợp lệ. Hợp lệ: " + STATUSES);
        }
        Order o = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        if ("CANCELLED".equals(o.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Đơn đã hủy, không thể đổi trạng thái");
        }
        if ("CANCELLED".equals(newStatus)) {
            for (OrderItem oi : o.getItems()) {
                Product p = oi.getProduct();
                p.setStock(p.getStock() + oi.getQuantity());
            }
        }
        o.setStatus(newStatus);
        return orderRepository.save(o);
    }

    private User user(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập lại"));
    }
}
