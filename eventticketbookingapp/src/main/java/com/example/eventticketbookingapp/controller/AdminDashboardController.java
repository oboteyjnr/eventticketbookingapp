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
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {

	private final EventRepository eventRepository;
	private final BookingRepository bookingRepository;
	private final UserRepository userRepository;

	public AdminDashboardController(EventRepository eventRepository, BookingRepository bookingRepository, UserRepository userRepository) {
		this.eventRepository = eventRepository;
		this.bookingRepository = bookingRepository;
		this.userRepository = userRepository;
	}

	@GetMapping
	public Map<String, Object> dashboard() {
		Map<String, Object> dashboard = new LinkedHashMap<>();
		dashboard.put("eventCount", eventRepository.count());
		dashboard.put("bookingCount", bookingRepository.count());
		dashboard.put("userCount", userRepository.count());
		return dashboard;
	}
}