package com.example.eventticketbookingapp.controller;

import com.example.eventticketbookingapp.dto.BookingDTO;
import com.example.eventticketbookingapp.dto.CreateRequest;
import com.example.eventticketbookingapp.dto.UpdateRequest;
import com.example.eventticketbookingapp.model.Booking;
import com.example.eventticketbookingapp.service.BookingService;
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

import java.util.List;

@RestController
@RequestMapping("/bookings")
@Validated
public class BookingController {

	private final BookingService bookingService;

	public BookingController(BookingService bookingService) {
		this.bookingService = bookingService;
	}

	@GetMapping
	public List<BookingDTO> getAllBookings() {
		return bookingService.getAllBookings().stream().map(this::toDto).toList();
	}

	@GetMapping("/{id}")
	public ResponseEntity<BookingDTO> getBookingById(@PathVariable Long id) {
		return ResponseEntity.ok(toDto(bookingService.getBookingById(id)));
	}

	@GetMapping("/user/{userId}")
	public List<BookingDTO> getBookingsByUserId(@PathVariable Long userId) {
		return bookingService.getBookingsByUserId(userId).stream().map(this::toDto).toList();
	}

	@PostMapping
	public ResponseEntity<BookingDTO> createBooking(@RequestBody @Validated(CreateRequest.class) BookingDTO bookingDTO) {
		Booking savedBooking = bookingService.createBooking(toEntity(bookingDTO));
		return ResponseEntity.status(HttpStatus.CREATED).body(toDto(savedBooking));
	}

	@PutMapping("/{id}")
	public ResponseEntity<BookingDTO> updateBooking(@PathVariable Long id, @RequestBody @Validated(UpdateRequest.class) BookingDTO bookingDTO) {
		return ResponseEntity.ok(toDto(bookingService.updateBooking(id, toEntity(bookingDTO))));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteBooking(@PathVariable Long id) {
		bookingService.deleteBooking(id);
		return ResponseEntity.noContent().build();
	}

	private BookingDTO toDto(Booking booking) {
		BookingDTO dto = new BookingDTO();
		dto.setId(booking.getId());
		dto.setEventId(booking.getEventId());
		dto.setUserId(booking.getUserId());
		dto.setQuantity(booking.getQuantity());
		dto.setTotalPrice(booking.getTotalPrice());
		dto.setStatus(booking.getStatus());
		dto.setBookedAt(booking.getBookedAt());
		return dto;
	}

	private Booking toEntity(BookingDTO dto) {
		Booking booking = new Booking();
		booking.setId(dto.getId());
		booking.setEventId(dto.getEventId());
		booking.setUserId(dto.getUserId());
		booking.setQuantity(dto.getQuantity());
		booking.setTotalPrice(dto.getTotalPrice());
		booking.setStatus(dto.getStatus());
		booking.setBookedAt(dto.getBookedAt());
		return booking;
	}
}