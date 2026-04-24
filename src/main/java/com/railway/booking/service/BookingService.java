package com.railway.booking.service;

import com.railway.booking.model.Passenger;
import com.railway.booking.model.Ticket;
import com.railway.booking.model.Train;
import com.railway.booking.repository.TicketRepository;
import com.railway.booking.repository.TrainRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
public class BookingService {

    private final TicketRepository ticketRepository;
    private final TrainRepository trainRepository;

    public BookingService(TicketRepository ticketRepository, TrainRepository trainRepository) {
        this.ticketRepository = ticketRepository;
        this.trainRepository = trainRepository;
    }

    public Ticket bookTicket(Long trainId, Passenger passenger, String trainClass, LocalDate journeyDate) {
        Train train = trainRepository.findById(trainId)
                .orElseThrow(() -> new RuntimeException("Train not found"));

        if (train.getAvailableSeats() <= 0) {
            throw new RuntimeException("No seats available");
        }

        double discount = passenger.getDiscount();
        double finalFare = train.getBaseFare() * (1 - discount);

        train.setAvailableSeats(train.getAvailableSeats() - 1);
        trainRepository.save(train);

        Ticket ticket = new Ticket();
        ticket.setPnr(generatePNR());
        ticket.setPassengerName(passenger.getName());
        ticket.setCategory(passenger.getCategory());
        ticket.setTrainClass(trainClass);
        ticket.setTrainId(train.getId());
        ticket.setTrainName(train.getName());
        ticket.setStatus("BOOKED");
        ticket.setFinalFare(finalFare);
        ticket.setJourneyDate(journeyDate);
        ticket.setSource(train.getSource());
        ticket.setDestination(train.getDestination());

        return ticketRepository.save(ticket);
    }

    public Ticket cancelTicket(String pnr) {
        Ticket ticket = ticketRepository.findByPnr(pnr)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if ("CANCELLED".equals(ticket.getStatus())) {
            throw new RuntimeException("Ticket is already cancelled");
        }

        ticket.setStatus("CANCELLED");
        
        Optional<Train> trainOpt = trainRepository.findById(ticket.getTrainId());
        if(trainOpt.isPresent()) {
            Train train = trainOpt.get();
            train.setAvailableSeats(train.getAvailableSeats() + 1);
            trainRepository.save(train);
        }

        return ticketRepository.save(ticket);
    }

    private String generatePNR() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
