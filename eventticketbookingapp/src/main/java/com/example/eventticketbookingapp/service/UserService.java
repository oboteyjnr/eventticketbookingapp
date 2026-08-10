package com.example.eventticketbookingapp.service;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.eventticketbookingapp.exception.BadRequestException;
import com.example.eventticketbookingapp.exception.ResourceNotFoundException;
import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.repository.UserRepository;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public Optional<User> findById(Long id) {
		return userRepository.findById(id);
	}

	public Optional<User> findByEmail(String email) {
		return userRepository.findByEmail(email);
	}

	public User registerUser(User user) {
		return saveUser(user, false);
	}

	public User createUserForAdmin(User user) {
		return saveUser(user, true);
	}

	private User saveUser(User user, boolean allowAdminRole) {
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		String normalizedRole = normalizeRole(user.getRole());
		if (allowAdminRole) {
			user.setRole(normalizedRole);
		} else {
			user.setRole("USER");
		}
		return userRepository.save(user);
	}

	private String normalizeRole(String role) {
		if (role == null || role.isBlank()) {
			return "USER";
		}
		String normalized = role.trim().toUpperCase(Locale.ROOT);
		return "ADMIN".equals(normalized) ? "ADMIN" : "USER";
	}

	public User updateUser(Long id, User details) {
		User existingUser = userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
		existingUser.setFirstName(details.getFirstName());
		existingUser.setLastName(details.getLastName());
		existingUser.setEmail(details.getEmail());
		if (details.getPassword() != null && !details.getPassword().isBlank()) {
			existingUser.setPassword(passwordEncoder.encode(details.getPassword()));
		}
		if (details.getRole() != null && !details.getRole().isBlank()) {
			existingUser.setRole(details.getRole());
		}
		existingUser.setEnabled(details.getEnabled());
		return userRepository.save(existingUser);
	}

	public void deleteUser(Long id) {
		userRepository.deleteById(id);
	}

	public User authenticate(String email, String rawPassword) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new BadRequestException("Invalid email or password"));
		if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
			throw new BadRequestException("Invalid email or password");
		}
		return user;
	}
}