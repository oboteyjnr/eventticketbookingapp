package com.example.eventticketbookingapp.service;

import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.exception.BadRequestException;
import com.example.eventticketbookingapp.exception.ResourceNotFoundException;
import com.example.eventticketbookingapp.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		if (user.getRole() == null || user.getRole().isBlank()) {
			user.setRole("USER");
		}
		return userRepository.save(user);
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