package com.example.eventticketbookingapp.service;

import com.example.eventticketbookingapp.model.Booking;
import com.example.eventticketbookingapp.model.Event;
import com.example.eventticketbookingapp.model.User;
import com.example.eventticketbookingapp.exception.BadRequestException;
import com.example.eventticketbookingapp.exception.ResourceNotFoundException;
import com.example.eventticketbookingapp.repository.BookingRepository;
import com.example.eventticketbookingapp.repository.EventRepository;
import com.example.eventticketbookingapp.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookingService {

	private final BookingRepository bookingRepository;
	private final EventRepository eventRepository;
	private final UserRepository userRepository;

	public BookingService(BookingRepository bookingRepository,
						 EventRepository eventRepository,
						 UserRepository userRepository) {
		this.bookingRepository = bookingRepository;
		this.eventRepository = eventRepository;
		this.userRepository = userRepository;
	}

	public List<Booking> getAllBookings() {
		return bookingRepository.findAll();
	}

	public Booking getBookingById(Long id) {
		return bookingRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
	}

	public List<Booking> getBookingsByUserId(Long userId) {
		return bookingRepository.findByUserId(userId);
	}

	@Transactional
	public Booking createBooking(Booking booking) {
		Event event = eventRepository.findById(booking.getEventId())
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + booking.getEventId()));
		User user = userRepository.findById(booking.getUserId())
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + booking.getUserId()));

		Integer quantity = booking.getQuantity();
		if (quantity == null) {
			quantity = 1;
		}
		Integer availableTickets = event.getAvailableTickets();
		if (availableTickets == null || availableTickets < quantity) {
			throw new BadRequestException("Not enough tickets available for event: " + event.getId());
		}

		event.setAvailableTickets(availableTickets - quantity);
		eventRepository.save(event);

		BigDecimal price = event.getTicketPrice() == null ? BigDecimal.ZERO : event.getTicketPrice();
		booking.setQuantity(quantity);
		booking.setTotalPrice(price.multiply(BigDecimal.valueOf(quantity.longValue())));
		if (booking.getStatus() == null || booking.getStatus().isBlank()) {
			booking.setStatus("CONFIRMED");
		}
		booking.setEventId(event.getId());
		booking.setUserId(user.getId());
		return bookingRepository.save(booking);
	}

	public Booking updateBooking(Long id, Booking details) {
		Booking existingBooking = getBookingById(id);
		existingBooking.setQuantity(details.getQuantity());
		existingBooking.setStatus(details.getStatus());
		existingBooking.setTotalPrice(details.getTotalPrice());
		return bookingRepository.save(existingBooking);
	}

	public void deleteBooking(Long id) {
		bookingRepository.deleteById(id);
	}
}