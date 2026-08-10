package com.example.eventticketbookingapp.repository;

import com.example.eventticketbookingapp.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}