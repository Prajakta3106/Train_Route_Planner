package com.railway.booking.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JourneySegment {
    private String source;
    private String destination;
    private double distance;
    private double fare;
    private List<Train> availableTrains;
}
