package com.example.eventticketbookingapp.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookingDTO {

	private Long id;

	@NotNull(message = "Event id is required", groups = {CreateRequest.class, UpdateRequest.class})
	@Positive(message = "Event id must be positive", groups = {CreateRequest.class, UpdateRequest.class})
	private Long eventId;

	@NotNull(message = "User id is required", groups = {CreateRequest.class, UpdateRequest.class})
	@Positive(message = "User id must be positive", groups = {CreateRequest.class, UpdateRequest.class})
	private Long userId;

	@NotNull(message = "Quantity is required", groups = {CreateRequest.class, UpdateRequest.class})
	@Positive(message = "Quantity must be greater than zero", groups = {CreateRequest.class, UpdateRequest.class})
	private Integer quantity;
	private BigDecimal totalPrice;
	private String status;
	private LocalDateTime bookedAt;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Long getEventId() {
		return eventId;
	}

	public void setEventId(Long eventId) {
		this.eventId = eventId;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public BigDecimal getTotalPrice() {
		return totalPrice;
	}

	public void setTotalPrice(BigDecimal totalPrice) {
		this.totalPrice = totalPrice;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDateTime getBookedAt() {
		return bookedAt;
	}

	public void setBookedAt(LocalDateTime bookedAt) {
		this.bookedAt = bookedAt;
	}
}