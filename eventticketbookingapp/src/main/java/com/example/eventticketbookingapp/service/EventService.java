package com.example.eventticketbookingapp.service;

import com.example.eventticketbookingapp.model.Event;
import com.example.eventticketbookingapp.repository.EventRepository;
import com.example.eventticketbookingapp.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EventService {

	private final EventRepository eventRepository;

	public EventService(EventRepository eventRepository) {
		this.eventRepository = eventRepository;
	}

	public List<Event> getAllEvents() {
		return eventRepository.findAll();
	}

	public Event getEventById(Long id) {
		return eventRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Event not found with id: " + id));
	}

	public Event createEvent(Event event) {
		if (event.getAvailableTickets() == null) {
			event.setAvailableTickets(event.getTotalTickets());
		}
		return eventRepository.save(event);
	}

	public Event updateEvent(Long id, Event eventDetails) {
		Event existingEvent = getEventById(id);
		existingEvent.setName(eventDetails.getName());
		existingEvent.setDescription(eventDetails.getDescription());
		existingEvent.setLocation(eventDetails.getLocation());
		existingEvent.setEventDateTime(eventDetails.getEventDateTime());
		existingEvent.setTicketPrice(eventDetails.getTicketPrice());
		existingEvent.setTotalTickets(eventDetails.getTotalTickets());
		existingEvent.setAvailableTickets(eventDetails.getAvailableTickets());
		return eventRepository.save(existingEvent);
	}

	public void deleteEvent(Long id) {
		eventRepository.deleteById(id);
	}
}