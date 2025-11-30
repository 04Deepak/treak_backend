////package com.example.event_dashboard.repository;
////
////import com.example.event_dashboard.model.Event;
////import org.springframework.data.jpa.repository.JpaRepository;
////import org.springframework.stereotype.Repository;
////
////import java.util.List;
////
////@Repository // Marks this interface as a Spring Data repository
////public interface EventRepository extends JpaRepository<Event, Long> {
////    // Spring Data JPA automatically provides methods like save(), findById(), findAll(), deleteById()
////
////    // Custom query method to find active events for dashboard statistics
////    List<Event> findByActiveTrue();
////
////    // Custom query method to find inactive events
////    List<Event> findByActiveFalse();
////
////    // You can add more custom query methods if needed, e.g., findByLocation(String location)
//// 
////
////    // NEW: Method to find events by name (case-insensitive, partial match)
////    List<Event> findByNameContainingIgnoreCase(String name);
////    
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
//package com.example.event_dashboard.repository;
//
//import com.example.event_dashboard.model.Event;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.stereotype.Repository;
//
//import java.util.List;
//
//@Repository
//public interface EventRepository extends JpaRepository<Event, Long> {
//    List<Event> findByActiveTrue();
//    List<Event> findByActiveFalse();
//
//    // Search by name (case-insensitive, partial match)
//    List<Event> findByNameContainingIgnoreCase(String name);
//
//    // Search by category
//    List<Event> findByCategory(String category);
//
//    // Search by difficulty
//    List<Event> findByDifficulty(String difficulty);
//
//    // Search by name AND category
//    List<Event> findByNameContainingIgnoreCaseAndCategory(String name, String category);
//
//    // Search by name AND difficulty
//    List<Event> findByNameContainingIgnoreCaseAndDifficulty(String name, String difficulty);
//
//    // Search by category AND difficulty
//    List<Event> findByCategoryAndDifficulty(String category, String difficulty);
//
//    // Search by name AND category AND difficulty
//    List<Event> findByNameContainingIgnoreCaseAndCategoryAndDifficulty(String name, String category, String difficulty);
//
//    // Filter by active status in combination with other searches (useful for frontend rendering)
//    List<Event> findByNameContainingIgnoreCaseAndActiveTrue(String name);
//    List<Event> findByCategoryAndActiveTrue(String category);
//    List<Event> findByDifficultyAndActiveTrue(String difficulty);
//    List<Event> findByNameContainingIgnoreCaseAndCategoryAndActiveTrue(String name, String category);
//    List<Event> findByNameContainingIgnoreCaseAndDifficultyAndActiveTrue(String name, String difficulty);
//    List<Event> findByCategoryAndDifficultyAndActiveTrue(String category, String difficulty);
//    List<Event> findByNameContainingIgnoreCaseAndCategoryAndDifficultyAndActiveTrue(String name, String category, String difficulty);
//
//    // Method to get all active events (already exists, but just for context)
//    // List<Event> findByActiveTrue();
//}





package com.example.event_dashboard.repository;

import com.example.event_dashboard.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByActiveTrue();
    List<Event> findByActiveFalse();
    List<Event> findByNameContainingIgnoreCase(String name);
    List<Event> findByCategory(String category);
    List<Event> findByDifficulty(String difficulty);
    List<Event> findByNameContainingIgnoreCaseAndCategory(String name, String category);
    List<Event> findByNameContainingIgnoreCaseAndDifficulty(String name, String difficulty);
    List<Event> findByCategoryAndDifficulty(String category, String difficulty);
    List<Event> findByNameContainingIgnoreCaseAndCategoryAndDifficulty(String name, String category, String difficulty);
    List<Event> findByNameContainingIgnoreCaseAndActiveTrue(String name);
    List<Event> findByCategoryAndActiveTrue(String category);
    List<Event> findByDifficultyAndActiveTrue(String difficulty);
    List<Event> findByNameContainingIgnoreCaseAndCategoryAndActiveTrue(String name, String category);
    List<Event> findByNameContainingIgnoreCaseAndDifficultyAndActiveTrue(String name, String difficulty);
    List<Event> findByCategoryAndDifficultyAndActiveTrue(String category, String difficulty);
    List<Event> findByNameContainingIgnoreCaseAndCategoryAndDifficultyAndActiveTrue(String name, String category, String difficulty);
}