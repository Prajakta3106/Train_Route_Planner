package com.railway.booking.controller;

import com.railway.booking.model.*;
import com.railway.booking.repository.StationRepository;
import com.railway.booking.repository.UserRepository;
import com.railway.booking.service.BookingService;
import com.railway.booking.service.RoutePlannerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
@CrossOrigin("*")
public class ApiController {

    private final StationRepository stationRepository;
    private final RoutePlannerService routePlannerService;
    private final BookingService bookingService;
    private final UserRepository userRepository;

    public ApiController(StationRepository stationRepository, RoutePlannerService routePlannerService, BookingService bookingService, UserRepository userRepository) {
        this.stationRepository = stationRepository;
        this.routePlannerService = routePlannerService;
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    @GetMapping("/stations")
    public ResponseEntity<List<Station>> getStations() {
        return ResponseEntity.ok(stationRepository.findAll());
    }

    @GetMapping("/routes")
    public ResponseEntity<?> getRoutes(@RequestParam String source,
                                       @RequestParam String destination,
                                       @RequestParam String routeType) {
        if (source.equalsIgnoreCase(destination)) {
            return ResponseEntity.badRequest().body(Map.of("message", "Source and Destination cannot be the same."));
        }
        try {
            JourneySummary summary = routePlannerService.findRoute(source, destination, routeType);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/book")
    public ResponseEntity<?> bookTicket(@RequestBody BookingRequest request) {
        try {
            Passenger passenger = new Passenger(request.getPassengerName(), request.getCategory());
            Ticket ticket = bookingService.bookTicket(request.getTrainId(), passenger, request.getTrainClass(), request.getJourneyDate());
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/cancel")
    public ResponseEntity<?> cancelTicket(@RequestBody Map<String, String> request) {
        try {
            String pnr = request.get("pnr");
            Ticket ticket = bookingService.cancelTicket(pnr);
            return ResponseEntity.ok(ticket);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Username already exists"));
        }
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "Registration successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {
        Optional<User> existingUser = userRepository.findByUsername(user.getUsername());
        if (existingUser.isPresent() && existingUser.get().getPassword().equals(user.getPassword())) {
            return ResponseEntity.ok(Map.of("message", "Login successful", "username", user.getUsername()));
        }
        return ResponseEntity.status(401).body(Map.of("message", "Invalid username or password"));
    }
}

class BookingRequest {
    private String passengerName;
    private String category;
    private String trainClass;
    private Long trainId;
    private LocalDate journeyDate;

    // Getters and Setters
    public String getPassengerName() { return passengerName; }
    public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getTrainClass() { return trainClass; }
    public void setTrainClass(String trainClass) { this.trainClass = trainClass; }
    public Long getTrainId() { return trainId; }
    public void setTrainId(Long trainId) { this.trainId = trainId; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public void setJourneyDate(LocalDate journeyDate) { this.journeyDate = journeyDate; }
}
