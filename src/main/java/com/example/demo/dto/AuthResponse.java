package com.example.demo.dto;

// Không bao giờ trả password về client; chỉ trả JWT token và thông tin cơ bản
public record AuthResponse(String token, String email, String name, String role) {
}
