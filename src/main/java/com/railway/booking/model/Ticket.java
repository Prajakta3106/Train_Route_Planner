package com.railway.booking.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String pnr;
    private String passengerName;
    private String category;
    private String trainClass;
    private Long trainId;
    private String trainName;
    private String status; // BOOKED, CANCELLED
    private double finalFare;
    private LocalDate journeyDate;
    private String source;
    private String destination;
}
