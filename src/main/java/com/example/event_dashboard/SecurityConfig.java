//////////package com.example.event_dashboard; // Ensure this matches your project's base package
//////////
//////////import org.springframework.context.annotation.Bean;
//////////import org.springframework.context.annotation.Configuration;
//////////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//////////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//////////import org.springframework.security.web.SecurityFilterChain;
//////////import org.springframework.security.web.util.matcher.AntPathRequestMatcher; // Import AntPathRequestMatcher
//////////
//////////@Configuration
//////////@EnableWebSecurity
//////////public class SecurityConfig {
//////////
//////////    @Bean
//////////    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//////////        http
//////////            // IMPORTANT FOR DEVELOPMENT: Completely disable CSRF.
//////////            // This is generally NOT recommended for production web applications
//////////            // that handle browser-based forms, but it simplifies H2 console setup.
//////////            .csrf(csrf -> csrf.disable())
//////////
//////////            // Allow frames for H2 console (it uses frames for its UI)
//////////            .headers(headers -> headers
//////////                .frameOptions(frameOptions -> frameOptions.sameOrigin())
//////////            )
//////////            .authorizeHttpRequests(authorize -> authorize
//////////                // Permit all requests to the H2 console path and its sub-paths
//////////                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
//////////                // Permit all requests to your API endpoints for development
//////////                .requestMatchers(new AntPathRequestMatcher("/api/events/**")).permitAll()
//////////                // Permit all other requests by default during development
//////////                // In a production app, you would change this to .anyRequest().authenticated()
//////////                // and configure specific authentication for your APIs.
//////////                .anyRequest().permitAll()
//////////            )
//////////            // Disable Spring Security's default form login
//////////            .formLogin(form -> form.disable())
//////////            // Disable Spring Security's default HTTP Basic authentication
//////////            .httpBasic(httpBasic -> httpBasic.disable());
//////////
//////////        return http.build();
//////////    }
//////////}
////////
////////
////////
////////
////////
////////
////////
//////////
//////////
//////////package com.example.event_dashboard;
//////////
//////////import org.springframework.context.annotation.Bean;
//////////import org.springframework.context.annotation.Configuration;
//////////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//////////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//////////import org.springframework.security.core.userdetails.User;
//////////import org.springframework.security.core.userdetails.UserDetails;
//////////import org.springframework.security.core.userdetails.UserDetailsService;
//////////import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//////////import org.springframework.security.crypto.password.PasswordEncoder;
//////////import org.springframework.security.provisioning.InMemoryUserDetailsManager;
//////////import org.springframework.security.web.SecurityFilterChain;
//////////import org.springframework.security.web.util.matcher.AntPathRequestMatcher; // Import this
//////////
//////////import static org.springframework.security.config.Customizer.withDefaults;
//////////
//////////@Configuration
//////////@EnableWebSecurity
//////////public class SecurityConfig {
//////////
//////////    // 1. Password Encoder
//////////    @Bean
//////////    public PasswordEncoder passwordEncoder() {
//////////        return new BCryptPasswordEncoder();
//////////    }
//////////
//////////    // 2. In-Memory User Details Service (for testing/development)
//////////    @Bean
//////////    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
//////////        UserDetails admin = User.builder()
//////////            .username("admin")
//////////            .password(passwordEncoder.encode("adminpass")) // Encode the password
//////////            .roles("ADMIN") // Assign the ADMIN role
//////////            .build();
//////////
//////////        // Optional: A 'user' user, though not strictly needed for this plan's login
//////////        // UserDetails user = User.builder()
//////////        //     .username("user")
//////////        //     .password(passwordEncoder.encode("userpass"))
//////////        //     .roles("USER")
//////////        //     .build();
//////////
//////////        return new InMemoryUserDetailsManager(admin); // , user);
//////////    }
//////////
//////////    // 3. Security Filter Chain - Authorization Rules
//////////    @Bean
//////////    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//////////        http
//////////            // Configure authorization for different request matchers
//////////            .authorizeHttpRequests(authorize -> authorize
//////////                // Publicly accessible pages for users and login
//////////                .requestMatchers(new AntPathRequestMatcher("/")).permitAll() // Root path (e.g., direct to user page)
//////////                .requestMatchers(new AntPathRequestMatcher("/user.html")).permitAll() // Public user view
//////////                .requestMatchers(new AntPathRequestMatcher("/js/user-script.js")).permitAll() // User's JS
//////////                .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll() // All CSS files are public
//////////
//////////                // Spring Security's default login page
//////////                .requestMatchers(new AntPathRequestMatcher("/login")).permitAll()
//////////                .requestMatchers(new AntPathRequestMatcher("/login.html")).permitAll() // Our custom login HTML
//////////
//////////                // H2 Console (Development Only!)
//////////                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
//////////
//////////                // API Endpoints:
//////////                // GET requests for events are public (read-only for users)
//////////                .requestMatchers(new AntPathRequestMatcher("/api/events", "GET")).permitAll()
//////////                // All other API methods (POST, PUT, DELETE, PATCH) require ADMIN role
//////////                .requestMatchers(new AntPathRequestMatcher("/api/events/**")).hasRole("ADMIN")
//////////
//////////                // Admin specific pages/resources
//////////                .requestMatchers(new AntPathRequestMatcher("/admin.html")).hasRole("ADMIN")
//////////                .requestMatchers(new AntPathRequestMatcher("/js/admin-script.js")).hasRole("ADMIN")
//////////
//////////                // All other requests require authentication (default catch-all)
//////////                .anyRequest().authenticated()
//////////            )
//////////            // Form Login Configuration
//////////            .formLogin(form -> form
//////////                .loginPage("/login.html") // Use our custom login page
//////////                .loginProcessingUrl("/login") // Default URL for login form submission
//////////                .defaultSuccessUrl("/admin.html", true) // Redirect to admin page after successful login
//////////                .permitAll() // Ensure login page itself is accessible
//////////            )
//////////            // Logout Configuration
//////////            .logout(logout -> logout
//////////                .logoutRequestMatcher(new AntPathRequestMatcher("/logout")) // URL to trigger logout
//////////                .logoutSuccessUrl("/user.html") // Redirect after successful logout
//////////                .permitAll()
//////////            )
//////////            // CSRF Configuration
//////////            .csrf(csrf -> csrf
//////////                // Disable CSRF for H2 Console and our API endpoints (common for REST APIs)
//////////                .ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**"))
//////////                .ignoringRequestMatchers(new AntPathRequestMatcher("/api/events/**"))
//////////                .ignoringRequestMatchers(new AntPathRequestMatcher("/login")) 
//////////            )
//////////            // Header Configuration (for H2 Console frames)
//////////            .headers(headers -> headers
//////////                .frameOptions(frameOptions -> frameOptions.sameOrigin())
//////////            );
//////////
//////////        return http.build();
//////////    }
//////////}
////////
////////
////////
////////
////////
////////
////////
////////
////////
////////
////////
////////
////////
////////
////////package com.example.event_dashboard;
////////
////////import org.springframework.context.annotation.Bean;
////////import org.springframework.context.annotation.Configuration;
////////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
////////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
////////import org.springframework.security.core.userdetails.User;
////////import org.springframework.security.core.userdetails.UserDetails;
////////import org.springframework.security.core.userdetails.UserDetailsService;
////////import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
////////import org.springframework.security.crypto.password.PasswordEncoder;
////////import org.springframework.security.provisioning.InMemoryUserDetailsManager;
////////import org.springframework.security.web.SecurityFilterChain;
////////import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
////////
////////@Configuration
////////@EnableWebSecurity
////////public class SecurityConfig {
////////
////////    @Bean
////////    public PasswordEncoder passwordEncoder() {
////////        return new BCryptPasswordEncoder();
////////    }
////////
////////    @Bean
////////    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
////////        UserDetails admin = User.builder()
////////            .username("admin")
////////            .password(passwordEncoder.encode("adminpass"))
////////            .roles("ADMIN")
////////            .build();
////////        return new InMemoryUserDetailsManager(admin);
////////    }
////////
////////    @Bean
////////    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
////////        http
////////            .authorizeHttpRequests(authorize -> authorize
////////                .requestMatchers(new AntPathRequestMatcher("/")).permitAll()
////////                .requestMatchers(new AntPathRequestMatcher("/index.html")).permitAll()
////////                .requestMatchers(new AntPathRequestMatcher("/js/index-script.js")).permitAll()
////////                .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll()
////////
////////                .requestMatchers(new AntPathRequestMatcher("/login")).permitAll()
////////                .requestMatchers(new AntPathRequestMatcher("/login.html")).permitAll()
////////
////////                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
////////
////////                // API Endpoints:
////////                .requestMatchers(new AntPathRequestMatcher("/api/events", "GET")).permitAll()
////////                .requestMatchers(new AntPathRequestMatcher("/api/events/dashboard/statistics", "GET")).permitAll()
////////                // NEW: Permit GET requests to the search endpoint
////////                .requestMatchers(new AntPathRequestMatcher("/api/events/search", "GET")).permitAll()
////////                .requestMatchers(new AntPathRequestMatcher("/api/events/**")).hasRole("ADMIN")
////////
////////                .requestMatchers(new AntPathRequestMatcher("/admin.html")).hasRole("ADMIN")
////////                .requestMatchers(new AntPathRequestMatcher("/js/admin-script.js")).hasRole("ADMIN")
////////
////////                .anyRequest().authenticated()
////////            )
////////            .formLogin(form -> form
////////                .loginPage("/login.html")
////////                .loginProcessingUrl("/login")
////////                .defaultSuccessUrl("/admin.html", true)
////////                .permitAll()
////////            )
////////            .logout(logout -> logout
////////                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
////////                .logoutSuccessUrl("/")
////////                .permitAll()
////////            )
////////            .csrf(csrf -> csrf
////////                .ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**"))
////////                .ignoringRequestMatchers(new AntPathRequestMatcher("/api/events/**"))
////////                .ignoringRequestMatchers(new AntPathRequestMatcher("/login"))
////////            )
////////            .headers(headers -> headers
////////                .frameOptions(frameOptions -> frameOptions.sameOrigin())
////////            );
////////
////////        return http.build();
////////    }
////////}
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////
//////package com.example.event_dashboard;
//////
//////import org.springframework.context.annotation.Bean;
//////import org.springframework.context.annotation.Configuration;
//////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//////import org.springframework.security.core.userdetails.User;
//////import org.springframework.security.core.userdetails.UserDetails;
//////import org.springframework.security.core.userdetails.UserDetailsService;
//////import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//////import org.springframework.security.crypto.password.PasswordEncoder;
//////import org.springframework.security.provisioning.InMemoryUserDetailsManager;
//////import org.springframework.security.web.SecurityFilterChain;
//////import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
//////
//////@Configuration
//////@EnableWebSecurity
//////public class SecurityConfig {
//////
//////    @Bean
//////    public PasswordEncoder passwordEncoder() {
//////        return new BCryptPasswordEncoder();
//////    }
//////
//////    @Bean
//////    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
//////        UserDetails admin = User.builder()
//////            .username("admin")
//////            .password(passwordEncoder.encode("adminpass"))
//////            .roles("ADMIN")
//////            .build();
//////        return new InMemoryUserDetailsManager(admin);
//////    }
//////
//////    @Bean
//////    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//////        http
//////            .authorizeHttpRequests(authorize -> authorize
//////                // Publicly accessible pages for users and login
//////                .requestMatchers(new AntPathRequestMatcher("/")).permitAll() // Root path (now points to index.html if served by Spring Boot)
//////                .requestMatchers(new AntPathRequestMatcher("/index.html")).permitAll() // Public user view
//////                .requestMatchers(new AntPathRequestMatcher("/js/index-script.js")).permitAll() // User's JS
//////                .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll() // All CSS files are public
//////
//////                // Spring Security's default login page
//////                .requestMatchers(new AntPathRequestMatcher("/login")).permitAll()
//////                .requestMatchers(new AntPathRequestMatcher("/login.html")).permitAll() // Our custom login HTML
//////
//////                // H2 Console (Development Only!)
//////                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
//////
//////                // API Endpoints:
//////                // GET requests for events are public (read-only for users)
//////                .requestMatchers(new AntPathRequestMatcher("/api/events", "GET")).permitAll()
//////                // GET requests for dashboard statistics are public
//////                .requestMatchers(new AntPathRequestMatcher("/api/events/dashboard/statistics", "GET")).permitAll()
//////                // Permit GET requests to the search endpoint
//////                .requestMatchers(new AntPathRequestMatcher("/api/events/search", "GET")).permitAll()
//////                // All other API methods (POST, PUT, DELETE, PATCH) require ADMIN role
//////                .requestMatchers(new AntPathRequestMatcher("/api/events/**")).hasRole("ADMIN")
//////
//////
//////                // Admin specific pages/resources
//////                .requestMatchers(new AntPathRequestMatcher("/admin.html")).hasRole("ADMIN")
//////                .requestMatchers(new AntPathRequestMatcher("/js/admin-script.js")).hasRole("ADMIN")
//////
//////                // All other requests require authentication (default catch-all)
//////                .anyRequest().authenticated()
//////            )
//////            // Form Login Configuration
//////            .formLogin(form -> form
//////                .loginPage("/login.html") // Use our custom login page
//////                .loginProcessingUrl("/login") // Default URL for login form submission
//////                .defaultSuccessUrl("/admin.html", true) // Redirect to admin page after successful login
//////                .permitAll() // Ensure login page itself is accessible
//////            )
//////            // Logout Configuration
//////            .logout(logout -> logout
//////                .logoutRequestMatcher(new AntPathRequestMatcher("/logout")) // URL to trigger logout
//////                .logoutSuccessUrl("/") // Redirect to the root (index.html) after successful logout
//////                .permitAll()
//////            )
//////            // CSRF Configuration
//////            .csrf(csrf -> csrf
//////                // Disable CSRF for H2 Console and our API endpoints (common for REST APIs)
//////                .ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**"))
//////                .ignoringRequestMatchers(new AntPathRequestMatcher("/api/events/**"))
//////                .ignoringRequestMatchers(new AntPathRequestMatcher("/login"))
//////            )
//////            // Header Configuration (for H2 Console frames)
//////            .headers(headers -> headers
//////                .frameOptions(frameOptions -> frameOptions.sameOrigin())
//////            );
//////
//////        return http.build();
//////    }
//////}
////
////
////
////
////
////
////
////
////
////
////
////
////
////
////
////
////package com.example.event_dashboard;
////
////import org.springframework.context.annotation.Bean;
////import org.springframework.context.annotation.Configuration;
////import org.springframework.security.config.annotation.web.builders.HttpSecurity;
////import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
////import org.springframework.security.core.userdetails.User;
////import org.springframework.security.core.userdetails.UserDetails;
////import org.springframework.security.core.userdetails.UserDetailsService;
////import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
////import org.springframework.security.crypto.password.PasswordEncoder;
////import org.springframework.security.provisioning.InMemoryUserDetailsManager;
////import org.springframework.security.web.SecurityFilterChain;
////import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
////
////@Configuration
////@EnableWebSecurity
////public class SecurityConfig {
////
////    @Bean
////    public PasswordEncoder passwordEncoder() {
////        return new BCryptPasswordEncoder();
////    }
////
////    @Bean
////    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
////        UserDetails admin = User.builder()
////            .username("admin")
////            .password(passwordEncoder.encode("adminpass"))
////            .roles("ADMIN")
////            .build();
////        return new InMemoryUserDetailsManager(admin);
////    }
////
////    @Bean
////    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
////        http
////            .authorizeHttpRequests(authorize -> authorize
////                // Publicly accessible pages for users and login
////                .requestMatchers(new AntPathRequestMatcher("/")).permitAll()
////                .requestMatchers(new AntPathRequestMatcher("/index.html")).permitAll()
////                .requestMatchers(new AntPathRequestMatcher("/js/index-script.js")).permitAll()
////                .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll()
////
////                // Spring Security's default login page
////                .requestMatchers(new AntPathRequestMatcher("/login")).permitAll()
////                .requestMatchers(new AntPathRequestMatcher("/login.html")).permitAll()
////
////                // H2 Console (Development Only!)
////                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
////
////                // API Endpoints:
////                // All GET requests to /api/events (which now includes search/filter) are public
////                .requestMatchers(new AntPathRequestMatcher("/api/events", "GET")).permitAll()
////                // GET requests for dashboard statistics are public
////                .requestMatchers(new AntPathRequestMatcher("/api/events/dashboard/statistics", "GET")).permitAll()
////                // The /api/events/search endpoint is now removed, so remove its specific rule
////
////                // All other API methods (POST, PUT, DELETE, PATCH) on /api/events/** require ADMIN role
////                .requestMatchers(new AntPathRequestMatcher("/api/events/**")).hasRole("ADMIN")
////
////
////                // Admin specific pages/resources
////                .requestMatchers(new AntPathRequestMatcher("/admin.html")).hasRole("ADMIN")
////                .requestMatchers(new AntPathRequestMatcher("/js/admin-script.js")).hasRole("ADMIN")
////
////                // All other requests require authentication (default catch-all)
////                .anyRequest().authenticated()
////            )
////            // Form Login Configuration
////            .formLogin(form -> form
////                .loginPage("/login.html")
////                .loginProcessingUrl("/login")
////                .defaultSuccessUrl("/admin.html", true)
////                .permitAll()
////            )
////            // Logout Configuration
////            .logout(logout -> logout
////                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
////                .logoutSuccessUrl("/")
////                .permitAll()
////            )
////            // CSRF Configuration
////            .csrf(csrf -> csrf
////                // Disable CSRF for H2 Console and our API endpoints (common for REST APIs)
////                .ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**"))
////                .ignoringRequestMatchers(new AntPathRequestMatcher("/api/events/**"))
////                .ignoringRequestMatchers(new AntPathRequestMatcher("/login"))
////            )
////            // Header Configuration (for H2 Console frames)
////            .headers(headers -> headers
////                .frameOptions(frameOptions -> frameOptions.sameOrigin())
////            );
////
////        return http.build();
////    }
////}
//
//
//package com.example.event_dashboard;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.core.userdetails.User;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.provisioning.InMemoryUserDetailsManager;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
//
//@Configuration
//@EnableWebSecurity
//public class SecurityConfig {
//
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//        return new BCryptPasswordEncoder();
//    }
//
//    @Bean
//    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
//        UserDetails admin = User.builder()
//            .username("admin")
//            .password(passwordEncoder.encode("adminpass"))
//            .roles("ADMIN")
//            .build();
//        return new InMemoryUserDetailsManager(admin);
//    }
//
//    @Bean
//    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
//        http
//            .authorizeHttpRequests(authorize -> authorize
//                .requestMatchers(new AntPathRequestMatcher("/")).permitAll()
//                .requestMatchers(new AntPathRequestMatcher("/index.html")).permitAll()
//                .requestMatchers(new AntPathRequestMatcher("/js/index-script.js")).permitAll()
//                .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll()
//
//                .requestMatchers(new AntPathRequestMatcher("/login")).permitAll()
//                .requestMatchers(new AntPathRequestMatcher("/login.html")).permitAll()
//
//                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()
//
//                // API Endpoints:
//                .requestMatchers(new AntPathRequestMatcher("/api/events", "GET")).permitAll()
//                .requestMatchers(new AntPathRequestMatcher("/api/events/dashboard/statistics", "GET")).permitAll()
//                .requestMatchers(new AntPathRequestMatcher("/api/events/search", "GET")).permitAll() // Removed in controller, but harmless
//                .requestMatchers(new AntPathRequestMatcher("/api/events/**")).hasRole("ADMIN")
//
//
//                // Admin specific pages/resources
//                .requestMatchers(new AntPathRequestMatcher("/admin.html")).hasRole("ADMIN")
//                .requestMatchers(new AntPathRequestMatcher("/js/admin-script.js")).hasRole("ADMIN")
//
//                .anyRequest().authenticated()
//            )
//            .formLogin(form -> form
//                .loginPage("/login.html")
//                .loginProcessingUrl("/login")
//                .defaultSuccessUrl("/admin.html", true)
//                .permitAll()
//            )
//            .logout(logout -> logout
//                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
//                .logoutSuccessUrl("/")
//                .permitAll()
//            )
//            .csrf(csrf -> csrf
//                .ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**"))
//                .ignoringRequestMatchers(new AntPathRequestMatcher("/api/events/**"))
//                .ignoringRequestMatchers(new AntPathRequestMatcher("/login"))
//            )
//            .headers(headers -> headers
//                .frameOptions(frameOptions -> frameOptions.sameOrigin())
//            );
//
//        return http.build();
//    }
//}








package com.example.event_dashboard;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails admin = User.builder()
            .username("admin")
            .password(passwordEncoder.encode("adminpass"))
            .roles("ADMIN")
            .build();
        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                // Publicly accessible static files and React app routes
                .requestMatchers(new AntPathRequestMatcher("/")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/index.html")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/js/index-script.js")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/css/**")).permitAll()
                // Assuming your React app's static files (from build) might also be served by Spring Boot if deployed together
                .requestMatchers(new AntPathRequestMatcher("/assets/**")).permitAll() // Common for React builds

                // Spring Security's default login page and our custom one
                .requestMatchers(new AntPathRequestMatcher("/login")).permitAll()
                .requestMatchers(new AntPathRequestMatcher("/login.html")).permitAll()

                // H2 Console (Development Only!)
                .requestMatchers(new AntPathRequestMatcher("/h2-console/**")).permitAll()

                // API Endpoints:
                // --- CRUCIAL CHANGE: Permit ALL GET requests to /api/events and any sub-paths ---
                // This single rule allows /api/events, /api/events/{id}, /api/events?name=abc, /api/events/dashboard/statistics
                // It must be at the top of the API rules.
                .requestMatchers(new AntPathRequestMatcher("/api/events/**", "GET")).permitAll()

                // All non-GET API methods (POST, PUT, DELETE, PATCH) on /api/events/** require ADMIN role
                // This rule must come AFTER the permitAll() GET rule for /api/events/**
                .requestMatchers(new AntPathRequestMatcher("/api/events/**")).hasRole("ADMIN")


                // Admin specific HTML/JS resources (require ADMIN role)
                .requestMatchers(new AntPathRequestMatcher("/admin.html")).hasRole("ADMIN")
                .requestMatchers(new AntPathRequestMatcher("/js/admin-script.js")).hasRole("ADMIN")

                // All other requests require authentication (default fallback)
                // This should catch any remaining paths not explicitly permitted
                .anyRequest().authenticated()
            )
            // Form Login Configuration
            .formLogin(form -> form
                .loginPage("/login.html") // Use our custom login page
                .loginProcessingUrl("/login") // Default URL for login form submission
                .defaultSuccessUrl("/admin.html", true) // Redirect to admin page after successful login
                .permitAll() // Ensure login page itself is accessible
            )
            // Logout Configuration
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout")) // URL to trigger logout
                .logoutSuccessUrl("/") // Redirect to the root (index.html) after successful logout
                .permitAll()
            )
            // CSRF Configuration
            .csrf(csrf -> csrf
                // Disable CSRF for H2 Console and our API endpoints (common for REST APIs)
                // Also explicitly ignore /login POST endpoint if using custom login.html without CSRF token
                .ignoringRequestMatchers(new AntPathRequestMatcher("/h2-console/**"))
                .ignoringRequestMatchers(new AntPathRequestMatcher("/api/events/**"))
                .ignoringRequestMatchers(new AntPathRequestMatcher("/login")) // Essential for custom login form
            )
            // Header Configuration (for H2 Console frames)
            .headers(headers -> headers
                .frameOptions(frameOptions -> frameOptions.sameOrigin())
            );

        return http.build();
    }
}