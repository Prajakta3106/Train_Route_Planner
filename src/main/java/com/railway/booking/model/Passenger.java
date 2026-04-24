package com.railway.booking.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Passenger {
    private String name;
    private String category; // NORMAL, DISABILITY, PASS

    public double getDiscount() {
        if ("DISABILITY".equals(category)) return 0.5;
        if ("PASS".equals(category)) return 1.0;
        return 0;
    }
}
