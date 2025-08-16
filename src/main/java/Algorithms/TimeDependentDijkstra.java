package Algorithms;

import Objects.GTFSObj.Stop;
import java.time.LocalTime;
import java.util.*;
import Graph.*;

/**
 * Implementation of a time-dependent Dijkstra routing algorithm for public
 * transit.
 * It considers both walking and scheduled ride options, dynamically adjusting
 * based
 * on departure times from the stops and route schedules.
 */
public class TimeDependentDijkstra {

    private static final double WALKING_SPEED_KMPH = 5.0;
    private static final double WALKING_SPEED_M_PER_MIN = (WALKING_SPEED_KMPH * 1000) / 60.0;
    /**
     * Maximum distance (metres) that we allow a passenger to walk between two
     * GTFS stops when creating implicit "walk" edges. 2500m ≈ 30 min at 5 km/h.
     */
    private static final double MAX_WALK_DIST_METERS = 2500.0;

    // List of all stops parsed from the GTFS dataset.
    private List<Stop> stops;

    /**
     * Constructor.
     * 
     * @param stops A list of Stop objects from the GTFS dataset.
     */
    public TimeDependentDijkstra(List<Stop> stops) {
        this.stops = stops;
    }

    /**
     * Main entry point for the routing algorithm.
     * Computes the optimal route from start to end coordinates.
     * Uses a priority queue ordered by arrivalTime.
     *
     * @param startLat      starting latitude.
     * @param startLon      starting longitude.
     * @param endLat        destination latitude.
     * @param endLon        destination longitude.
     * @param departureTime in "HH:mm" format.
     *
     * @return a list of route step objects (as a List of Maps) as output.
     */
    public List<Map<String, Object>> findRoute(double startLat, double startLon, double endLat, double endLon,
            String departureTime) {

        // STEP 0: Check if direct walk is faster
        double walkDistance = RoutingUtils.distanceMeters(startLat, startLon, endLat, endLon);
        int walkDuration = Math.max(1, (int) Math.round(walkDistance / WALKING_SPEED_M_PER_MIN));

        // Create a direct walk route
        List<Map<String, Object>> walkOnlyRoute = new ArrayList<>();
        Map<String, Object> walkStep = new HashMap<>();
        walkStep.put("mode", "walk");
        walkStep.put("startTime", departureTime);
        walkStep.put("duration", walkDuration);
        walkStep.put("to", Map.of("lat", endLat, "lon", endLon));
        walkOnlyRoute.add(walkStep);

        // STEP 1: Find nearest stops to source and target coordinates
        Stop sourceStop = RoutingUtils.findNearestStop(stops, startLat, startLon);
        Stop targetStop = RoutingUtils.findNearestStop(stops, endLat, endLon);

        // If source and target are the same, return a trivial route (no travel needed)
        if (sourceStop != null && targetStop != null && sourceStop.getStopID().equals(targetStop.getStopID())) {
            Map<String, Object> step = new HashMap<>();
            step.put("mode", "walk");
            step.put("to", Map.of("lat", startLat, "lon", startLon));
            step.put("startTime", departureTime);
            step.put("duration", 1);
            return Arrays.asList(step);
        }

        // STEP 2: Initialize priority queue with source stop
        PriorityQueue<State> queue = new PriorityQueue<>(Comparator.comparingInt(s -> s.arrivalTime));
        Map<String, Integer> bestArrivalTimes = new HashMap<>();
        Map<String, State> previousStates = new HashMap<>();

        int departureMinutes = RoutingUtils.timeStringToMinutes(departureTime);

        // Get the transit graph
        queue.add(new State(sourceStop, departureMinutes, null, "walk", null, 0, 0, 0, 0));

        // STEP 3: Dijkstra loop
        while (!queue.isEmpty()) {
            State current = queue.poll();

            // If we already found a faster route to this stop, skip.
            if (bestArrivalTimes.containsKey(current.stop.getStopID()) &&
                    bestArrivalTimes.get(current.stop.getStopID()) <= current.arrivalTime) {
                continue;
            }
            bestArrivalTimes.put(current.stop.getStopID(), current.arrivalTime);
            previousStates.put(current.stop.getStopID(), current);

            // If we've reached the destination, break out.
            if (current.stop.getStopID().equals(targetStop.getStopID())) {
                break;
            }

            Graph graph = Graph.getGraph();
            Node graphNode = graph.getNodes().get(current.stop.getStopID());
            if (graphNode != null) {
                for (Edge edge : graphNode.getEdges().values()) {
                    // current time at this stop
                    LocalTime now = RoutingUtils.minutesToLocalTime(current.arrivalTime);
                    // find the next departure
                    LocalTime nextDep = edge.getNextDepartureTime(now);
                    if (nextDep == null) {
                        // no schedule => leave now
                        nextDep = now;
                    }

                    int departMin = RoutingUtils.alignToAbsoluteMinutes(current.arrivalTime, nextDep);

                    // Ensure weight query reflects the chosen departure.
                    double travelMinsD = edge.getWeightForTime(nextDep);
                    int arrivalMin = departMin + Math.max(1, (int) Math.ceil(travelMinsD));
                    int travelMins = arrivalMin - departMin;

                    Stop tgt = RoutingUtils.findStopById(stops, edge.getTargetId());
                    if (tgt != null) {
                        State next = new State(tgt, arrivalMin, current, "ride", edge,
                                travelMins, 0, 0, 0);
                        queue.add(next);
                    }
                }
            }
            for (Stop neigh : stops) {
                if (neigh == current.stop)
                    continue;

                // walk part

                double distMetres = RoutingUtils.distanceMeters(current.stop, neigh);
                if (distMetres > MAX_WALK_DIST_METERS)
                    continue; // prune far walks

                int walkMins = (int) Math.round(distMetres / WALKING_SPEED_M_PER_MIN);
                int departMin = current.arrivalTime; // leave immediately on foot
                int arrivalMin = departMin + walkMins;

                queue.add(new State(neigh, arrivalMin, current, "walk", null, walkMins, 0, 0, 0));
            }
        }

        // reconstruct route from destination back to source
        List<Map<String, Object>> routeSteps = new ArrayList<>();
        State current = previousStates.get(targetStop.getStopID());
        while (current != null && current.prev != null) {
            // Prepend each step to the route steps list.
            routeSteps.add(0, current.toRouteStep());
            current = current.prev;
        }

        routeSteps = RoutingUtils.compact(
                RoutingUtils.adjustRouteEndpoints(routeSteps, departureTime, startLat, startLon, endLat, endLon));

        routeSteps = RoutingUtils.normaliseWalkDurations(
                routeSteps, departureTime, startLat, startLon);

        // Compare walk-only with found route
        int transitDuration = 0;
        for (Map<String, Object> step : routeSteps) {
            transitDuration += (int) step.get("duration");
        }

        // If walking is faster or equal, use walk-only
        if (walkDuration <= transitDuration) {
            return walkOnlyRoute;
        }
        return routeSteps;
    }
}