package com.example.eventticketbookingapp.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.eventticketbookingapp.dto.CreateRequest;
import com.example.eventticketbookingapp.dto.LoginRequestDTO;
import com.example.eventticketbookingapp.dto.UserDTO;
import com.example.eventticketbookingapp.exception.BadRequestException;
import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.security.JwtUtil;
import com.example.eventticketbookingapp.service.UserService;

@RestController
@RequestMapping("/auth")
@Validated
public class AuthController {

	private final UserService userService;
	private final JwtUtil jwtUtil;

	public AuthController(UserService userService, JwtUtil jwtUtil) {
		this.userService = userService;
		this.jwtUtil = jwtUtil;
	}

	@PostMapping("/register")
	public ResponseEntity<Map<String, Object>> register(@RequestBody @Validated(CreateRequest.class) UserDTO userDTO) {
		User savedUser = userService.registerUser(toEntity(userDTO));
		return ResponseEntity.status(HttpStatus.CREATED).body(successResponse(savedUser));
	}

	@PostMapping("/login")
	public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequestDTO loginRequestDTO) {
		User authenticatedUser = userService.authenticate(loginRequestDTO.getEmail(), loginRequestDTO.getPassword());
		return ResponseEntity.ok(successResponse(authenticatedUser));
	}

	@PostMapping("/admin/login")
	public ResponseEntity<Map<String, Object>> adminLogin(@RequestBody LoginRequestDTO loginRequestDTO) {
		User authenticatedUser = userService.authenticate(loginRequestDTO.getEmail(), loginRequestDTO.getPassword());
		if (!"ADMIN".equalsIgnoreCase(authenticatedUser.getRole())) {
			throw new BadRequestException("Admin account required");
		}
		return ResponseEntity.ok(successResponse(authenticatedUser));
	}

	private Map<String, Object> successResponse(User user) {
		Map<String, Object> response = new LinkedHashMap<>();
		response.put("token", jwtUtil.generateToken(user));
		response.put("user", toDto(user));
		return response;
	}

	private UserDTO toDto(User user) {
		UserDTO dto = new UserDTO();
		dto.setId(user.getId());
		dto.setFirstName(user.getFirstName());
		dto.setLastName(user.getLastName());
		dto.setEmail(user.getEmail());
		dto.setRole(user.getRole());
		dto.setEnabled(user.getEnabled());
		return dto;
	}

	private User toEntity(UserDTO dto) {
		User user = new User();
		user.setId(dto.getId());
		user.setFirstName(dto.getFirstName());
		user.setLastName(dto.getLastName());
		user.setEmail(dto.getEmail());
		user.setPassword(dto.getPassword());
		user.setRole(dto.getRole());
		user.setEnabled(dto.getEnabled());
		return user;
	}
}