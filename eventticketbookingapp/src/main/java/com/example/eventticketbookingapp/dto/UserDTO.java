package com.example.eventticketbookingapp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UserDTO {

	private Long id;

	@NotBlank(message = "First name is required", groups = {CreateRequest.class, UpdateRequest.class})
	private String firstName;

	@NotBlank(message = "Last name is required", groups = {CreateRequest.class, UpdateRequest.class})
	private String lastName;

	@NotBlank(message = "Email is required", groups = {CreateRequest.class, UpdateRequest.class})
	@Email(message = "Email must be valid", groups = {CreateRequest.class, UpdateRequest.class})
	private String email;

	@NotBlank(message = "Password is required", groups = CreateRequest.class)
	@Size(min = 8, message = "Password must be at least 8 characters long", groups = CreateRequest.class)
	private String password;
	private String role;
	private Boolean enabled;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}

	public Boolean getEnabled() {
		return enabled;
	}

	public void setEnabled(Boolean enabled) {
		this.enabled = enabled;
	}
}