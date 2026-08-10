package com.example.eventticketbookingapp.controller;

import com.example.eventticketbookingapp.dto.CreateRequest;
import com.example.eventticketbookingapp.dto.EventDTO;
import com.example.eventticketbookingapp.dto.UpdateRequest;
import com.example.eventticketbookingapp.model.Event;
import com.example.eventticketbookingapp.service.EventService;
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
@RequestMapping("/events")
@Validated
public class EventController {

	private final EventService eventService;

	public EventController(EventService eventService) {
		this.eventService = eventService;
	}

	@GetMapping
	public List<EventDTO> getAllEvents() {
		return eventService.getAllEvents().stream().map(this::toDto).toList();
	}

	@GetMapping("/{id}")
	public ResponseEntity<EventDTO> getEventById(@PathVariable Long id) {
		return ResponseEntity.ok(toDto(eventService.getEventById(id)));
	}

	@PostMapping
	public ResponseEntity<EventDTO> createEvent(@RequestBody @Validated(CreateRequest.class) EventDTO eventDTO) {
		Event savedEvent = eventService.createEvent(toEntity(eventDTO));
		return ResponseEntity.status(HttpStatus.CREATED).body(toDto(savedEvent));
	}

	@PutMapping("/{id}")
	public ResponseEntity<EventDTO> updateEvent(@PathVariable Long id, @RequestBody @Validated(UpdateRequest.class) EventDTO eventDTO) {
		return ResponseEntity.ok(toDto(eventService.updateEvent(id, toEntity(eventDTO))));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteEvent(@PathVariable Long id) {
		eventService.deleteEvent(id);
		return ResponseEntity.noContent().build();
	}

	private EventDTO toDto(Event event) {
		EventDTO dto = new EventDTO();
		dto.setId(event.getId());
		dto.setName(event.getName());
		dto.setDescription(event.getDescription());
		dto.setLocation(event.getLocation());
		dto.setEventDateTime(event.getEventDateTime());
		dto.setTicketPrice(event.getTicketPrice());
		dto.setTotalTickets(event.getTotalTickets());
		dto.setAvailableTickets(event.getAvailableTickets());
		return dto;
	}

	private Event toEntity(EventDTO dto) {
		Event event = new Event();
		event.setId(dto.getId());
		event.setName(dto.getName());
		event.setDescription(dto.getDescription());
		event.setLocation(dto.getLocation());
		event.setEventDateTime(dto.getEventDateTime());
		event.setTicketPrice(dto.getTicketPrice());
		event.setTotalTickets(dto.getTotalTickets());
		event.setAvailableTickets(dto.getAvailableTickets());
		return event;
	}
}