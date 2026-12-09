package com.nhom46.shop.controller;

import com.nhom46.shop.dto.LoginRequest;
import com.nhom46.shop.dto.RegisterRequest;
import com.nhom46.shop.dto.UpdateProfileRequest;
import com.nhom46.shop.entity.User;
import com.nhom46.shop.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public User register(@Valid @RequestBody RegisterRequest req) {
        return authService.register(req);
    }

    @PostMapping("/login")
    public User login(@Valid @RequestBody LoginRequest req,
                      HttpServletRequest request, HttpServletResponse response) {
        return authService.login(req, request, response);
    }

    @PostMapping("/logout")
    public Map<String, String> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return Map.of("message", "Đã đăng xuất");
    }

    /** Thong tin nguoi dang dang nhap (frontend dung de biet da login chua, role la gi). */
    @GetMapping("/me")
    public User me(Authentication authentication) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Chưa đăng nhập");
        }
        return authService.getByEmail(authentication.getName());
    }

    /** Nguoi dung tu cap nhat ho so (ho ten, SDT, dia chi). Email khong doi duoc. */
    @PutMapping("/me")
    public User updateMe(Authentication authentication, @Valid @RequestBody UpdateProfileRequest req) {
        if (authentication == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Chưa đăng nhập");
        }
        return authService.updateProfile(authentication.getName(), req);
    }
}
