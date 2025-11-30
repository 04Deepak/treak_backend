////package com.example.event_dashboard.service;
////
////import com.example.event_dashboard.model.Event;
////import java.util.List;
////import java.util.Map;
////import java.util.Optional;
////
////public interface EventService {
////    List<Event> getAllEvents();
////    Optional<Event> getEventById(Long id);
////    Event createEvent(Event event);
////    Event updateEvent(Long id, Event eventDetails);
////    void deleteEvent(Long id);
////    Event toggleEventActiveStatus(Long id);
////    Map<String, Long> getEventStatistics();
////    
////    // NEW: Method for searching events by name
////    List<Event> searchEventsByName(String name);
////}
//
//
//
//
//
//package com.example.event_dashboard.service;
//
//import com.example.event_dashboard.model.Event;
//import java.util.List;
//import java.util.Map;
//import java.util.Optional;
//
//public interface EventService {
//    List<Event> getAllEvents();
//    Optional<Event> getEventById(Long id);
//    Event createEvent(Event event);
//    Event updateEvent(Long id, Event eventDetails);
//    void deleteEvent(Long id);
//    Event toggleEventActiveStatus(Long id);
//    Map<String, Long> getEventStatistics();
//
//    // UPDATED/NEW: Generic method for filtering events with optional parameters
//    // Pass null or empty string if a parameter is not used for filtering
//    List<Event> filterEvents(String name, String category, String difficulty, Boolean active);
//}




package com.example.event_dashboard.service;

import com.example.event_dashboard.model.Event;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EventService {
    List<Event> getAllEvents();
    Optional<Event> getEventById(Long id);
    Event createEvent(Event event);
    Event updateEvent(Long id, Event eventDetails);
    void deleteEvent(Long id);
    Event toggleEventActiveStatus(Long id);
    Map<String, Long> getEventStatistics();
    List<Event> filterEvents(String name, String category, String difficulty, Boolean active);
}