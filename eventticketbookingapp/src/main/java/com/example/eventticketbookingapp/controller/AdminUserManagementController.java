package com.example.eventticketbookingapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.eventticketbookingapp.dto.CreateRequest;
import com.example.eventticketbookingapp.dto.UpdateRequest;
import com.example.eventticketbookingapp.dto.UserDTO;
import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.service.UserService;

@RestController
@RequestMapping("/admin/users")
@Validated
public class AdminUserManagementController {

	private final UserService userService;

	public AdminUserManagementController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping
	public List<UserDTO> getAllUsers() {
		return userService.getAllUsers().stream().map(this::toDto).toList();
	}

	@GetMapping("/{id}")
	public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
		return userService.findById(id)
				.map(user -> ResponseEntity.ok(toDto(user)))
				.orElse(ResponseEntity.notFound().build());
	}

	@PostMapping
	public ResponseEntity<UserDTO> createUser(@RequestBody @Validated(CreateRequest.class) UserDTO userDTO) {
		User savedUser = userService.createUserForAdmin(toEntity(userDTO));
		return ResponseEntity.status(HttpStatus.CREATED).body(toDto(savedUser));
	}

	@PutMapping("/{id}")
	public ResponseEntity<UserDTO> updateUser(@PathVariable Long id, @RequestBody @Validated(UpdateRequest.class) UserDTO userDTO) {
		return ResponseEntity.ok(toDto(userService.updateUser(id, toEntity(userDTO))));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
		userService.deleteUser(id);
		return ResponseEntity.noContent().build();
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