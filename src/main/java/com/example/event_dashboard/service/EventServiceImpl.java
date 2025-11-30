////package com.example.event_dashboard.service;
////
////
////import com.example.event_dashboard.model.Event;
////import com.example.event_dashboard.repository.EventRepository;
////import org.springframework.beans.factory.annotation.Autowired;
////import org.springframework.stereotype.Service;
////
////import jakarta.persistence.EntityNotFoundException;
////import java.util.HashMap;
////import java.util.List;
////import java.util.Map;
////import java.util.Optional;
////
////@Service 
////// Marks this class as a Spring Service
////
////public class EventServiceImpl implements EventService {
////
////    private final EventRepository eventRepository;
////
////    @Autowired // Injects EventRepository
////    public EventServiceImpl(EventRepository eventRepository) {
////        this.eventRepository = eventRepository;
////    }
////
////    @Override
////    public List<Event> getAllEvents() {
////        return eventRepository.findAll();
////    }
////
////    @Override
////    public Optional<Event> getEventById(Long id) {
////        return eventRepository.findById(id);
////    }
////
////    @Override
////    public Event createEvent(Event event) {
////        // Ensure that a new event is always active by default if not specified
////        if (event.getId() != null && eventRepository.existsById(event.getId())) {
////            throw new IllegalArgumentException("Event with ID " + event.getId() + " already exists. Use PUT for updates.");
////        }
////        event.setActive(true); // New events are active by default
////        return eventRepository.save(event);
////    }
////
////    @Override
////    public Event updateEvent(Long id, Event eventDetails) {
////        Event existingEvent = eventRepository.findById(id)
////                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id)); // If event not found, throw exception
////
////        // Update fields individually, rather than overwriting the whole object,
////        // to preserve other properties (like 'active' status) if not provided in details.
////        existingEvent.setName(eventDetails.getName() != null ? eventDetails.getName() : existingEvent.getName());
////        existingEvent.setDate(eventDetails.getDate() != null ? eventDetails.getDate() : existingEvent.getDate());
////        existingEvent.setLocation(eventDetails.getDate() != null ? eventDetails.getLocation() : existingEvent.getLocation());
////        existingEvent.setPrice(eventDetails.getPrice() != null ? eventDetails.getPrice() : existingEvent.getPrice());
////        existingEvent.setDescription(eventDetails.getDescription() != null ? eventDetails.getDescription() : existingEvent.getDescription());
////        existingEvent.setImageUrl(eventDetails.getImageUrl() != null ? eventDetails.getImageUrl() : existingEvent.getImageUrl());
////        // Do not update active status here, use toggleEventActiveStatus specifically for that
////
////        return eventRepository.save(existingEvent);
////    }
////
////    @Override
////    public void deleteEvent(Long id) {
////        if (!eventRepository.existsById(id)) {
////            throw new EntityNotFoundException("Event not found with id: " + id);
////        }
////        eventRepository.deleteById(id);
////    }
////
////    @Override
////    public Event toggleEventActiveStatus(Long id) {
////        Event existingEvent = eventRepository.findById(id)
////                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));
////        existingEvent.setActive(!existingEvent.isActive()); // Toggle the active status
////        return eventRepository.save(existingEvent);
////    }
////
////    @Override
////    public Map<String, Long> getEventStatistics() {
////        long totalEvents = eventRepository.count();
////        long activeEvents = eventRepository.findByActiveTrue().size(); // Get count of active events
////
////        Map<String, Long> statistics = new HashMap<>();
////        statistics.put("totalEvents", totalEvents);
////        statistics.put("activeEvents", activeEvents);
////        return statistics;
////    }
////    
////    
////    
////    
////
////    // NEW: Implementation for searching events by name
////    @Override
////    public List<Event> searchEventsByName(String name) {
////        // You might want to add validation here, e.g., if name is null or empty
////        if (name == null || name.trim().isEmpty()) {
////            return eventRepository.findAll(); // Return all if search term is empty
////        }
////        return eventRepository.findByNameContainingIgnoreCase(name);
////    }
////}
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//
//package com.example.event_dashboard.service;
//
//
//import com.example.event_dashboard.model.Event;
//import com.example.event_dashboard.repository.EventRepository;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//import org.springframework.data.domain.Sort; // For sorting
//import org.springframework.data.jpa.domain.Specification; // For complex dynamic queries if needed
//
//import jakarta.persistence.EntityNotFoundException;
//import jakarta.persistence.criteria.Predicate; // For Specification
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//@Service
//public class EventServiceImpl implements EventService {
//
//    private final EventRepository eventRepository;
//
//    @Autowired
//    public EventServiceImpl(EventRepository eventRepository) {
//        this.eventRepository = eventRepository;
//    }
//
//    @Override
//    public List<Event> getAllEvents() {
//        return eventRepository.findAll(Sort.by(Sort.Direction.ASC, "date")); // Default sort by date
//    }
//
//    @Override
//    public Optional<Event> getEventById(Long id) {
//        return eventRepository.findById(id);
//    }
//
//    @Override
//    public Event createEvent(Event event) {
//        if (event.getId() != null && eventRepository.existsById(event.getId())) {
//            throw new IllegalArgumentException("Event with ID " + event.getId() + " already exists. Use PUT for updates.");
//        }
//        event.setActive(true); // New events are active by default
//        return eventRepository.save(event);
//    }
//
//    @Override
//    public Event updateEvent(Long id, Event eventDetails) {
//        Event existingEvent = eventRepository.findById(id)
//                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));
//
//        existingEvent.setName(eventDetails.getName() != null ? eventDetails.getName() : existingEvent.getName());
//        existingEvent.setDate(eventDetails.getDate() != null ? eventDetails.getDate() : existingEvent.getDate());
//        existingEvent.setLocation(eventDetails.getLocation() != null ? eventDetails.getLocation() : existingEvent.getLocation());
//        existingEvent.setPrice(eventDetails.getPrice() != null ? eventDetails.getPrice() : existingEvent.getPrice());
//        existingEvent.setDescription(eventDetails.getDescription() != null ? eventDetails.getDescription() : existingEvent.getDescription());
//        existingEvent.setImageUrl(eventDetails.getImageUrl() != null ? eventDetails.getImageUrl() : existingEvent.getImageUrl());
//        // NEW: Update category and difficulty
//        existingEvent.setCategory(eventDetails.getCategory() != null ? eventDetails.getCategory() : existingEvent.getCategory());
//        existingEvent.setDifficulty(eventDetails.getDifficulty() != null ? eventDetails.getDifficulty() : existingEvent.getDifficulty());
//
//        return eventRepository.save(existingEvent);
//    }
//
//    @Override
//    public void deleteEvent(Long id) {
//        if (!eventRepository.existsById(id)) {
//            throw new EntityNotFoundException("Event not found with id: " + id);
//        }
//        eventRepository.deleteById(id);
//    }
//
//    @Override
//    public Event toggleEventActiveStatus(Long id) {
//        Event existingEvent = eventRepository.findById(id)
//                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));
//        existingEvent.setActive(!existingEvent.isActive());
//        return eventRepository.save(existingEvent);
//    }
//
//    @Override
//    public Map<String, Long> getEventStatistics() {
//        long totalEvents = eventRepository.count();
//        long activeEvents = eventRepository.findByActiveTrue().size();
//
//        Map<String, Long> statistics = new HashMap<>();
//        statistics.put("totalEvents", totalEvents);
//        statistics.put("activeEvents", activeEvents);
//        return statistics;
//    }
//
//    // UPDATED/NEW: Generic method for filtering events
//    @Override
//    public List<Event> filterEvents(String name, String category, String difficulty, Boolean active) {
//        // Using JpaSpecificationExecutor for dynamic query building, it's more flexible than just method names for complex combinations.
//        // Make sure your EventRepository extends JpaSpecificationExecutor<Event> as well.
//        // For now, let's keep it simple with direct repository calls and combine manually.
//        // If parameters are empty/null, they are ignored.
//
//        // Initialize with all events
//        List<Event> events = eventRepository.findAll(Sort.by(Sort.Direction.ASC, "date"));
//
//        // Apply filters sequentially
//        if (name != null && !name.trim().isEmpty()) {
//            events = events.stream()
//                    .filter(event -> event.getName().toLowerCase().contains(name.toLowerCase()))
//                    .toList();
//        }
//        if (category != null && !category.trim().isEmpty() && !category.equalsIgnoreCase("All")) {
//            events = events.stream()
//                    .filter(event -> event.getCategory().equalsIgnoreCase(category))
//                    .toList();
//        }
//        if (difficulty != null && !difficulty.trim().isEmpty() && !difficulty.equalsIgnoreCase("All")) {
//            events = events.stream()
//                    .filter(event -> event.getDifficulty().equalsIgnoreCase(difficulty))
//                    .toList();
//        }
//        if (active != null) {
//            events = events.stream()
//                    .filter(event -> event.isActive() == active)
//                    .toList();
//        }
//
//        return events;
//    }
//}








package com.example.event_dashboard.service;


import com.example.event_dashboard.model.Event;
import com.example.event_dashboard.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;

    @Autowired
    public EventServiceImpl(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Override
    public List<Event> getAllEvents() {
        return eventRepository.findAll(Sort.by(Sort.Direction.ASC, "date"));
    }

    @Override
    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    @Override
    public Event createEvent(Event event) {
        if (event.getId() != null && eventRepository.existsById(event.getId())) {
            throw new IllegalArgumentException("Event with ID " + event.getId() + " already exists. Use PUT for updates.");
        }
        event.setActive(true);
        return eventRepository.save(event);
    }

    @Override
    public Event updateEvent(Long id, Event eventDetails) {
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));

        existingEvent.setName(eventDetails.getName() != null ? eventDetails.getName() : existingEvent.getName());
        existingEvent.setDate(eventDetails.getDate() != null ? eventDetails.getDate() : existingEvent.getDate());
        existingEvent.setLocation(eventDetails.getLocation() != null ? eventDetails.getLocation() : existingEvent.getLocation());
        existingEvent.setPrice(eventDetails.getPrice() != null ? eventDetails.getPrice() : existingEvent.getPrice());
        existingEvent.setDescription(eventDetails.getDescription() != null ? eventDetails.getDescription() : existingEvent.getDescription());
        existingEvent.setImageUrl(eventDetails.getImageUrl() != null ? eventDetails.getImageUrl() : existingEvent.getImageUrl());
        existingEvent.setCategory(eventDetails.getCategory() != null ? eventDetails.getCategory() : existingEvent.getCategory());
        existingEvent.setDifficulty(eventDetails.getDifficulty() != null ? eventDetails.getDifficulty() : existingEvent.getDifficulty());
        existingEvent.setDuration(eventDetails.getDuration() != null ? eventDetails.getDuration() : existingEvent.getDuration()); // NEW: Update duration

        return eventRepository.save(existingEvent);
    }

    @Override
    public void deleteEvent(Long id) {
        if (!eventRepository.existsById(id)) {
            throw new EntityNotFoundException("Event not found with id: " + id);
        }
        eventRepository.deleteById(id);
    }

    @Override
    public Event toggleEventActiveStatus(Long id) {
        Event existingEvent = eventRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));
        existingEvent.setActive(!existingEvent.isActive());
        return eventRepository.save(existingEvent);
    }

    @Override
    public Map<String, Long> getEventStatistics() {
        long totalEvents = eventRepository.count();
        long activeEvents = eventRepository.findByActiveTrue().size();

        Map<String, Long> statistics = new HashMap<>();
        statistics.put("totalEvents", totalEvents);
        statistics.put("activeEvents", activeEvents);
        return statistics;
    }

    @Override
    public List<Event> filterEvents(String name, String category, String difficulty, Boolean active) {
        List<Event> events = eventRepository.findAll(Sort.by(Sort.Direction.ASC, "date"));

        if (name != null && !name.trim().isEmpty()) {
            events = events.stream()
                    .filter(event -> event.getName().toLowerCase().contains(name.toLowerCase()))
                    .toList();
        }
        if (category != null && !category.trim().isEmpty() && !category.equalsIgnoreCase("All")) {
            events = events.stream()
                    .filter(event -> event.getCategory().equalsIgnoreCase(category))
                    .toList();
        }
        if (difficulty != null && !difficulty.trim().isEmpty() && !difficulty.equalsIgnoreCase("All")) {
            events = events.stream()
                    .filter(event -> event.getDifficulty().equalsIgnoreCase(difficulty))
                    .toList();
        }
        if (active != null) {
            events = events.stream()
                    .filter(event -> event.isActive() == active)
                    .toList();
        }

        return events;
    }
}