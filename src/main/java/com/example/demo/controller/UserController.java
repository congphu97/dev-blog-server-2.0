package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.BlogResponse;
import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.service.BlogService;
import com.example.demo.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "User API", description = "Quản lý người dùng và bài viết theo tác giả")
@RestController
@RequestMapping("/api/users")
public class UserController {

	private final UserService userService;
	private final BlogService blogService;

	public UserController(UserService userService, BlogService blogService) {
		this.userService = userService;
		this.blogService = blogService;
	}

	@GetMapping
	public ResponseEntity<List<UserResponse>> getAllUsers() {
		return ResponseEntity.ok(userService.getAllUsers());
	}

	@GetMapping("/{id}")
	public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
		return ResponseEntity.ok(userService.getUserById(id));
	}

	@PostMapping
	public ResponseEntity<UserResponse> createUser(@RequestBody UserRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
	}

	// Lấy toàn bộ bài blog của 1 user (thể hiện quan hệ 1 User - nhiều Blog)
	@Operation(summary = "Lấy toàn bộ bài viết của 1 User (quan hệ 1-N)")
	@GetMapping("/{id}/blogs")
	public ResponseEntity<List<BlogResponse>> getBlogsByUser(@PathVariable Long id) {
		return ResponseEntity.ok(blogService.getBlogsByUserId(id));
	}
}
