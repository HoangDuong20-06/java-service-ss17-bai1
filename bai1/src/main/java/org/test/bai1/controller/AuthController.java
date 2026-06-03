package org.test.bai1.controller;

import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.test.bai1.JwtTokenProvider;

import java.util.HashMap;
import java.util.Map;

@RestController
public class AuthController {

    @Autowired
    private JwtTokenProvider tokenProvider;
    @GetMapping("/api/login")
    public Map<String, String> login() {
        Long userId = 123L;
        String role = "USER";
        String email = "user@movieticket.com";

        String token = tokenProvider.generateToken(userId, role, email);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Đăng nhập thành công!");
        response.put("accessToken", token);
        return response; // Trả về dạng JSON hiển thị trên màn hình
    }
    @GetMapping("/api/verify")
    public Map<String, Object> verifyToken(@RequestParam String token) {
        Map<String, Object> response = new HashMap<>();
        try {
            Claims claims = tokenProvider.getClaimsFromJWT(token);

            response.put("status", "Vé hợp lệ!");
            response.put("subject", claims.getSubject());
            response.put("userId", claims.get("userId"));
            response.put("roles", claims.get("roles"));
        } catch (Exception e) {
            response.put("status", "Vé không hợp lệ hoặc đã hết hạn!");
            response.put("error", e.getMessage());
        }
        return response;
    }
}
