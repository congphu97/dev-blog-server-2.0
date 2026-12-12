package com.example.demo.dto;

// Dùng record của Java 21: tự sinh constructor, getter (name(), email(), password())
public record AuthRequest(String name, String email, String password) {
}
