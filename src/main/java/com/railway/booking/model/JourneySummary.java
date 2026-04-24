package com.railway.booking.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JourneySummary {
    private boolean direct;
    private List<JourneySegment> segments;
    private double totalDistance;
    private double totalFare;
    private int totalStops;
    private String estimatedTime; // Simplified calculation
    private String message;
}
