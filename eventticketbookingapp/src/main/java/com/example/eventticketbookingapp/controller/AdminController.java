package com.example.eventticketbookingapp.controller;

import com.example.eventticketbookingapp.repository.BookingRepository;
import com.example.eventticketbookingapp.repository.EventRepository;
import com.example.eventticketbookingapp.repository.UserRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

	private final EventRepository eventRepository;
	private final BookingRepository bookingRepository;
	private final UserRepository userRepository;

	public AdminController(EventRepository eventRepository, BookingRepository bookingRepository, UserRepository userRepository) {
		this.eventRepository = eventRepository;
		this.bookingRepository = bookingRepository;
		this.userRepository = userRepository;
	}

	@GetMapping("/summary")
	public Map<String, Long> summary() {
		Map<String, Long> summary = new LinkedHashMap<>();
		summary.put("events", eventRepository.count());
		summary.put("bookings", bookingRepository.count());
		summary.put("users", userRepository.count());
		return summary;
	}
}