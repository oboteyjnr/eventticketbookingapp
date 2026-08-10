package com.example.eventticketbookingapp.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EventDTO {

	private Long id;

	@NotBlank(message = "Event name is required", groups = {CreateRequest.class, UpdateRequest.class})
	private String name;

	private String description;

	@NotBlank(message = "Location is required", groups = {CreateRequest.class, UpdateRequest.class})
	private String location;

	@NotNull(message = "Event date and time is required", groups = {CreateRequest.class, UpdateRequest.class})
	@FutureOrPresent(message = "Event date and time must be in the present or future", groups = {CreateRequest.class, UpdateRequest.class})
	private LocalDateTime eventDateTime;

	@NotNull(message = "Ticket price is required", groups = {CreateRequest.class, UpdateRequest.class})
	@Positive(message = "Ticket price must be greater than zero", groups = {CreateRequest.class, UpdateRequest.class})
	private BigDecimal ticketPrice;

	@NotNull(message = "Total tickets is required", groups = {CreateRequest.class, UpdateRequest.class})
	@Positive(message = "Total tickets must be greater than zero", groups = {CreateRequest.class, UpdateRequest.class})
	private Integer totalTickets;
	private Integer availableTickets;

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public LocalDateTime getEventDateTime() {
		return eventDateTime;
	}

	public void setEventDateTime(LocalDateTime eventDateTime) {
		this.eventDateTime = eventDateTime;
	}

	public BigDecimal getTicketPrice() {
		return ticketPrice;
	}

	public void setTicketPrice(BigDecimal ticketPrice) {
		this.ticketPrice = ticketPrice;
	}

	public Integer getTotalTickets() {
		return totalTickets;
	}

	public void setTotalTickets(Integer totalTickets) {
		this.totalTickets = totalTickets;
	}

	public Integer getAvailableTickets() {
		return availableTickets;
	}

	public void setAvailableTickets(Integer availableTickets) {
		this.availableTickets = availableTickets;
	}
}