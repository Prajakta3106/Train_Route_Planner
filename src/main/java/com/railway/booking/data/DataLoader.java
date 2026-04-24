package com.railway.booking.data;

import com.railway.booking.model.Station;
import com.railway.booking.model.Train;
import com.railway.booking.repository.StationRepository;
import com.railway.booking.repository.TrainRepository;
import com.railway.booking.service.RoutePlannerService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class DataLoader {

    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    private final RoutePlannerService routePlannerService;

    public DataLoader(StationRepository stationRepository, TrainRepository trainRepository, RoutePlannerService routePlannerService) {
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
        this.routePlannerService = routePlannerService;
    }

    @PostConstruct
    public void loadData() {
        List<Station> stations;
        if (stationRepository.count() == 0) {
            List<String> stationNames = Arrays.asList(
                    "Pune", "Daund", "Ahilyanagar", "Kopargaon", "Manmad", 
                    "Bhusawal", "Jalgaon", "Akola", "Murtizapur", "Badnera", 
                    "Amravati", "Wardha", "Nagpur", "Nashik", "Mumbai", 
                    "Kolhapur", "Solapur", "Latur", "Parbhani", "Nanded"
            );
            stations = stationNames.stream()
                    .map(Station::new)
                    .collect(Collectors.toList());
            stationRepository.saveAll(stations);
        } else {
            stations = stationRepository.findAll();
        }
        
        Map<String, Station> stMap = stations.stream()
                .collect(Collectors.toMap(Station::getName, s -> s));

        // Load edges into the graph (Map<Station, List<Route>>)
        routePlannerService.addEdge(stMap.get("Pune"), stMap.get("Daund"), 75, 100);
        routePlannerService.addEdge(stMap.get("Daund"), stMap.get("Ahilyanagar"), 85, 120);
        routePlannerService.addEdge(stMap.get("Ahilyanagar"), stMap.get("Kopargaon"), 110, 150);
        routePlannerService.addEdge(stMap.get("Kopargaon"), stMap.get("Manmad"), 45, 60);
        routePlannerService.addEdge(stMap.get("Manmad"), stMap.get("Bhusawal"), 184, 250);
        routePlannerService.addEdge(stMap.get("Bhusawal"), stMap.get("Akola"), 140, 200);
        routePlannerService.addEdge(stMap.get("Akola"), stMap.get("Badnera"), 79, 110);
        routePlannerService.addEdge(stMap.get("Badnera"), stMap.get("Wardha"), 95, 130);
        routePlannerService.addEdge(stMap.get("Wardha"), stMap.get("Nagpur"), 79, 100);
        
        routePlannerService.addEdge(stMap.get("Pune"), stMap.get("Nashik"), 212, 300);
        routePlannerService.addEdge(stMap.get("Nashik"), stMap.get("Manmad"), 73, 100);

        // Missing Core Links
        routePlannerService.addEdge(stMap.get("Pune"), stMap.get("Mumbai"), 150, 200);
        routePlannerService.addEdge(stMap.get("Nashik"), stMap.get("Mumbai"), 167, 250);
        routePlannerService.addEdge(stMap.get("Pune"), stMap.get("Kolhapur"), 230, 350);
        routePlannerService.addEdge(stMap.get("Bhusawal"), stMap.get("Jalgaon"), 24, 30);
        routePlannerService.addEdge(stMap.get("Akola"), stMap.get("Murtizapur"), 38, 50);
        routePlannerService.addEdge(stMap.get("Murtizapur"), stMap.get("Badnera"), 41, 60);
        routePlannerService.addEdge(stMap.get("Badnera"), stMap.get("Amravati"), 10, 15);
        routePlannerService.addEdge(stMap.get("Pune"), stMap.get("Amravati"), 711, 1000);

        // Nanded Route
        routePlannerService.addEdge(stMap.get("Daund"), stMap.get("Solapur"), 187, 250);
        routePlannerService.addEdge(stMap.get("Solapur"), stMap.get("Latur"), 120, 150);
        routePlannerService.addEdge(stMap.get("Latur"), stMap.get("Parbhani"), 130, 160);
        routePlannerService.addEdge(stMap.get("Parbhani"), stMap.get("Nanded"), 70, 100);

        boolean loadTrains = trainRepository.count() == 0;

        if (loadTrains) {
            // Direct Trains
            trainRepository.save(new Train("Deccan Queen", "Pune", "Mumbai", 200, 350, 150));
            trainRepository.save(new Train("Pune-Amravati Express", "Pune", "Amravati", 400, 1000, 711));
        }

        // Intelligent Sub-route expansion for long distance trains
        String[] mahaRoute = {"Kolhapur", "Pune", "Daund", "Ahilyanagar", "Kopargaon", "Manmad", "Bhusawal", "Akola", "Murtizapur", "Badnera", "Wardha", "Nagpur"};
        double[] mahaDistances = {230, 75, 85, 110, 45, 184, 140, 38, 41, 95, 79};
        double[] mahaFares = {350, 100, 120, 150, 60, 250, 200, 50, 60, 130, 100};
        addLongRouteTrain("Maharashtra Express", mahaRoute, mahaDistances, mahaFares, 300, stMap, loadTrains);

        String[] nandedRoute = {"Pune", "Daund", "Solapur", "Latur", "Parbhani", "Nanded"};
        double[] nandedDistances = {75, 187, 120, 130, 70};
        double[] nandedFares = {100, 250, 150, 160, 100};
        addLongRouteTrain("Nanded Express", nandedRoute, nandedDistances, nandedFares, 250, stMap, loadTrains);

        if (loadTrains) {
            // Mock Trains for Segments to ensure multi-leg routing works smoothly
            trainRepository.save(new Train("Pune-Daund Pass", "Pune", "Daund", 150, 100, 75));
            trainRepository.save(new Train("Daund-Ahil Pass", "Daund", "Ahilyanagar", 150, 120, 85));
            trainRepository.save(new Train("Ahil-Kop Pass", "Ahilyanagar", "Kopargaon", 150, 150, 110));
            trainRepository.save(new Train("Kop-Manmad Exp", "Kopargaon", "Manmad", 200, 60, 45));
            trainRepository.save(new Train("Manmad-Bhusawal Exp", "Manmad", "Bhusawal", 250, 250, 184));
            trainRepository.save(new Train("Bhusawal-Akola Exp", "Bhusawal", "Akola", 200, 200, 140));
            trainRepository.save(new Train("Akola-Badnera Pass", "Akola", "Badnera", 100, 110, 79));
            trainRepository.save(new Train("Badnera-Wardha Exp", "Badnera", "Wardha", 150, 130, 95));
            trainRepository.save(new Train("Wardha-Nagpur Exp", "Wardha", "Nagpur", 250, 100, 79));
            
            trainRepository.save(new Train("Pune-Nashik Shivneri", "Pune", "Nashik", 50, 300, 212));
            trainRepository.save(new Train("Nashik-Manmad Pass", "Nashik", "Manmad", 150, 100, 73));
            
            // Nanded Route Trains
            trainRepository.save(new Train("Daund-Solapur Exp", "Daund", "Solapur", 200, 250, 187));
            trainRepository.save(new Train("Solapur-Latur Pass", "Solapur", "Latur", 150, 150, 120));
            trainRepository.save(new Train("Latur-Parbhani Exp", "Latur", "Parbhani", 100, 160, 130));
            trainRepository.save(new Train("Parbhani-Nanded Pass", "Parbhani", "Nanded", 250, 100, 70));

            // Missing Core Link Trains
            trainRepository.save(new Train("Pune-Mumbai Intercity", "Pune", "Mumbai", 300, 200, 150));
            trainRepository.save(new Train("Nashik-Mumbai Exp", "Nashik", "Mumbai", 250, 250, 167));
            trainRepository.save(new Train("Pune-Kolhapur Mahalaxmi", "Pune", "Kolhapur", 200, 350, 230));
            trainRepository.save(new Train("Bhusawal-Jalgaon Shuttle", "Bhusawal", "Jalgaon", 150, 30, 24));
            trainRepository.save(new Train("Akola-Murtizapur Pass", "Akola", "Murtizapur", 150, 50, 38));
            trainRepository.save(new Train("Murtizapur-Badnera Pass", "Murtizapur", "Badnera", 150, 60, 41));
            trainRepository.save(new Train("Badnera-Amravati Shuttle", "Badnera", "Amravati", 100, 15, 10));
        }
    }

    private void addLongRouteTrain(String trainName, String[] stations, double[] distances, double[] fares, int availableSeats, Map<String, Station> stMap, boolean loadTrains) {
        for (int i = 0; i < stations.length; i++) {
            for (int j = i + 1; j < stations.length; j++) {
                double totalDist = 0;
                double totalFare = 0;
                for (int k = i; k < j; k++) {
                    totalDist += distances[k];
                    totalFare += fares[k];
                }
                if (loadTrains) {
                    trainRepository.save(new Train(trainName, stations[i], stations[j], availableSeats, totalFare, totalDist));
                }
                routePlannerService.addEdge(stMap.get(stations[i]), stMap.get(stations[j]), totalDist, totalFare);
            }
        }
    }
}
