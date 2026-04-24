package com.railway.booking.service;

import com.railway.booking.model.*;
import com.railway.booking.repository.StationRepository;
import com.railway.booking.repository.TrainRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class RoutePlannerService {

    private final StationRepository stationRepository;
    private final TrainRepository trainRepository;
    
    // Adjacency List to represent graph internally
    private final Map<Station, List<Route>> graph = new HashMap<>();

    public RoutePlannerService(StationRepository stationRepository, TrainRepository trainRepository) {
        this.stationRepository = stationRepository;
        this.trainRepository = trainRepository;
    }

    public void addEdge(Station source, Station destination, double distance, double fare) {
        graph.putIfAbsent(source, new ArrayList<>());
        graph.get(source).add(new Route(source, destination, distance, fare));
        // Add reverse edge for undirected graph if bidirectional
        graph.putIfAbsent(destination, new ArrayList<>());
        graph.get(destination).add(new Route(destination, source, distance, fare));
    }
    
    public Map<Station, List<Route>> getGraph() {
        return graph;
    }

    public JourneySummary findRoute(String sourceName, String destName, String routeType) {
        // Step 2: Multi-Leg Routing (Dijkstra)
        Station source = stationRepository.findByName(sourceName).orElseThrow();
        Station dest = stationRepository.findByName(destName).orElseThrow();

        Map<Station, Double> distances = new HashMap<>();
        Map<Station, Station> previousNodes = new HashMap<>();
        PriorityQueue<Station> queue = new PriorityQueue<>(Comparator.comparingDouble(distances::get));

        for (Station station : graph.keySet()) {
            distances.put(station, Double.MAX_VALUE);
        }
        distances.put(source, 0.0);
        queue.add(source);

        while (!queue.isEmpty()) {
            Station current = queue.poll();

            if (current.equals(dest)) {
                break; // Found the shortest path
            }

            if (graph.containsKey(current)) {
                for (Route edge : graph.get(current)) {
                    Station neighbor = edge.getDestination();
                    double weight = getWeight(edge, routeType);
                    double newDist = distances.get(current) + weight;

                    if (newDist < distances.get(neighbor)) {
                        distances.put(neighbor, newDist);
                        previousNodes.put(neighbor, current);
                        queue.add(neighbor);
                    }
                }
            }
        }

        List<Station> path = new ArrayList<>();
        Station current = dest;
        while (current != null) {
            path.add(current);
            current = previousNodes.get(current);
        }
        Collections.reverse(path);

        if (path.size() <= 1 || !path.get(0).equals(source)) {
            return new JourneySummary(false, new ArrayList<>(), 0, 0, 0, "0h", "Complete journey not available.");
        }

        // Step 3: Train Fetching for Segments
        List<JourneySegment> segments = new ArrayList<>();
        double totalDist = 0;
        double totalFare = 0;
        int totalStops = path.size() - 2;

        for (int i = 0; i < path.size() - 1; i++) {
            String sName = path.get(i).getName();
            String dName = path.get(i + 1).getName();
            List<Train> legTrains = trainRepository.findBySourceAndDestination(sName, dName);
            
            if (legTrains.isEmpty()) {
                // Check reverse direction since our mock database is sparse
                legTrains = trainRepository.findBySourceAndDestination(dName, sName);
            }
            
            if (legTrains.isEmpty()) {
                return new JourneySummary(false, new ArrayList<>(), 0, 0, 0, "0h", "Complete journey not available due to missing train in one or more segments");
            }
            
            // Assume we take the first train's distance and fare for the segment calculation
            Train firstLegTrain = legTrains.get(0);
            totalDist += firstLegTrain.getDistance();
            totalFare += firstLegTrain.getBaseFare();
            
            segments.add(new JourneySegment(sName, dName, firstLegTrain.getDistance(), firstLegTrain.getBaseFare(), legTrains));
        }

        boolean isDirect = (path.size() == 2);
        String message = isDirect ? "Direct trains available." : "Multi-leg journey found.";

        return new JourneySummary(isDirect, segments, totalDist, totalFare, totalStops, calculateTime(totalDist), message);
    }

    private double getWeight(Route route, String routeType) {
        if ("Shortest Distance".equals(routeType)) {
            return route.getDistance();
        } else if ("Least Stations".equals(routeType)) {
            return 1.0;
        } else if ("Cheapest Fare".equals(routeType)) {
            return route.getFare();
        }
        return route.getDistance(); // default
    }
    
    private String calculateTime(double distance) {
        // Assume avg speed 60 km/h
        int hours = (int) (distance / 60);
        int minutes = (int) ((distance % 60) / 60 * 60);
        return hours + "h " + minutes + "m";
    }
}
