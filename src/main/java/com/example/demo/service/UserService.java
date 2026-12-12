package com.example.demo.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.UserRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;

	public UserService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	public List<UserResponse> getAllUsers() {
		return userRepository.findAll()
				.stream()
				.map(this::toResponse)
				.toList();
	}

	public UserResponse getUserById(Long id) {
		return toResponse(findUserOrThrow(id));
	}

	public UserResponse createUser(UserRequest request) {
		if (request.getName() == null || request.getName().isBlank()
				|| request.getEmail() == null || request.getEmail().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Name and email are required");
		}
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists: " + request.getEmail());
		}

		User user = new User(request.getName().trim(), request.getEmail().trim());
		return toResponse(userRepository.save(user));
	}

	public User findUserOrThrow(Long id) {
		return userRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(
						HttpStatus.NOT_FOUND, "User not found with id: " + id));
	}

	private UserResponse toResponse(User user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail());
	}
}
