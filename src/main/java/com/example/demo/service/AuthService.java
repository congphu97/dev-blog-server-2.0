package com.example.demo.service;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.JwtService;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
			JwtService jwtService, AuthenticationManager authenticationManager) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.authenticationManager = authenticationManager;
	}

	public AuthResponse register(AuthRequest request) {
		validateNotBlank(request.name(), "Name is required");
		validateNotBlank(request.email(), "Email is required");
		validateNotBlank(request.password(), "Password is required");

		String email = request.email().trim().toLowerCase();
		if (userRepository.existsByEmail(email)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already exists: " + email);
		}

		User user = new User(request.name().trim(), email);
		user.setPassword(passwordEncoder.encode(request.password())); // Băm mật khẩu 1 chiều bằng BCrypt
		user.setRole("USER");

		User saved = userRepository.save(user);
		String token = jwtService.generateToken(saved.getEmail(), saved.getRole());
		return new AuthResponse(token, saved.getEmail(), saved.getName(), saved.getRole());
	}

	public AuthResponse login(AuthRequest request) {
		validateNotBlank(request.email(), "Email is required");
		validateNotBlank(request.password(), "Password is required");

		String email = request.email().trim().toLowerCase();
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(email, request.password()));
		} catch (AuthenticationException ex) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sai email hoặc mật khẩu");
		}

		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
		String token = jwtService.generateToken(user.getEmail(), user.getRole());
		return new AuthResponse(token, user.getEmail(), user.getName(), user.getRole());
	}

	public AuthResponse getCurrentUser(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
		return new AuthResponse(null, user.getEmail(), user.getName(), user.getRole());
	}

	private void validateNotBlank(String value, String message) {
		if (value == null || value.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
		}
	}
}
