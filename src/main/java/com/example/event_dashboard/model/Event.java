////package com.example.event_dashboard.model;
////
////
////import jakarta.persistence.*;
////import lombok.AllArgsConstructor;
////import lombok.Data;
////import lombok.NoArgsConstructor;
////
////import java.time.LocalDateTime;
////
////@Entity
////@Table(name = "events") // Specifies the table name in the database
////@Data // Lombok: Generates getters, setters, toString, equals, and hashCode
////@NoArgsConstructor // Lombok: Generates a no-argument constructor
////@AllArgsConstructor // Lombok: Generates a constructor with all arguments
////public class Event {
////
////    @Id
////    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increments ID
////    private Long id;
////
////    @Column(nullable = false)
////    private String name;
////
////    @Column(nullable = false)
////    private LocalDateTime date; // Using LocalDateTime for date and time
////
////    @Column(nullable = false)
////    private String location;
////
////    private Double price;
////
////    @Column(length = 1000) // Increase length for description
////    private String description;
////    
////    @Column(name = "imageUrl", length = 1000)
////    private String imageUrl; // URL or path to an event image
////
////    private boolean active = true; // To toggle visibility on customer site
////
////    // You can add more fields as needed, e.g., category, capacity, organizer, etc.
////}
//
//
//
//
//
//
//package com.example.event_dashboard.model;
//
//
//import jakarta.persistence.*;
//import lombok.AllArgsConstructor;
//import lombok.Data;
//import lombok.NoArgsConstructor;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "events") // Specifies the table name in the database
//@Data // Lombok: Generates getters, setters, toString, equals, and hashCode
//@NoArgsConstructor // Lombok: Generates a no-argument constructor
//@AllArgsConstructor // Lombok: Generates a constructor with all arguments
//public class Event {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increments ID
//    private Long id;
//
//    @Column(nullable = false)
//    private String name;
//
//    @Column(nullable = false)
//    private LocalDateTime date; // Using LocalDateTime for date and time
//
//    @Column(nullable = false)
//    private String location;
//
//    private Double price;
//
//    @Column(length = 1000) // Increase length for description
//    private String description;
//
//    @Column(name = "imageUrl", length = 1000)
//    private String imageUrl; // URL or path to an event image
//
//    private boolean active = true; // To toggle visibility on customer site
//
//    // NEW FIELDS
//    @Column(nullable = false) // Category should ideally be required
//    private String category; // e.g., Fort, Waterfall, Peak, Corporate
//
//    @Column(nullable = false) // Difficulty should ideally be required
//    private String difficulty; // e.g., Easy, Moderate, Difficult
//
//    // You can add more fields as needed, e.g., capacity, organizer, etc.
//}







package com.example.event_dashboard.model;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "events") // Specifies the table name in the database
@Data // Lombok: Generates getters, setters, toString, equals, and hashCode
@NoArgsConstructor // Lombok: Generates a no-argument constructor
@AllArgsConstructor // Lombok: Generates a constructor with all arguments
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increments ID
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private LocalDateTime date; // Using LocalDateTime for date and time

    @Column(nullable = false)
    private String location;

    private Double price;

    @Column(length = 1000) // Increase length for description
    private String description;

    @Column(name = "imageUrl", length = 1000)
    private String imageUrl; // URL or path to an event image

    private boolean active = true; // To toggle visibility on customer site
    	
    @Column(nullable = false) // Category should ideally be required
    private String category; // e.g., Fort, Waterfall, Peak, Corporate

    @Column(nullable = false) // Difficulty should ideally be required
    private String difficulty; // e.g., Easy, Moderate, Difficult

    // NEW FIELD: Duration
    @Column(nullable = false) // Make duration required
    private String duration; // e.g., "1 Day", "2 Days / 1 Night"

    // You can add more fields as needed, e.g., capacity, organizer, etc.
}	