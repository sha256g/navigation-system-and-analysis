package Algorithms;

import Graph.*;
import Objects.GTFSObj.Stop;

import java.time.LocalTime;
import java.util.*;

/**
 * AStar class implements the A* search algorithm to find the optimal path over
 * a graph of stops.
 * Computes the fatest route between two geographical coordinates.
 * It calculates walking (at a fixed speed of 5 km/h) or simulated public
 * transport routes between stops.
 */
public class AStar {

    private static final double WALKING_SPEED_KMPH = 5.0;
    private static final double WALKING_SPEED_M_PER_MIN = (WALKING_SPEED_KMPH * 1000) / 60.0;
    /**
     * Maximum distance (metres) that we allow a passenger to walk between two
     * GTFS stops when creating implicit "walk" edges. 2500 m ≈ 30 min at 5 km/h.
     */
    private static final double MAX_WALK_DIST_METERS = 2500.0;

    private List<Stop> stops;
    /** Graph implementation */
    private Graph graph;


    /**
     * Constructor to initialize the list of stops for routing.
     * 
     * @param stops List of available stops in the transport network.
     */
    public AStar(List<Stop> stops) {
        graph = Graph.getGraph();
        this.stops = stops;

    }

    /**
     * Main entry point for A* pathfinding.
     * 
     * @param startLat      starting latitude
     * @param startLon      starting longitude
     * @param endLat        destination latitude
     * @param endLon        destination longitude
     * @param departureTime desired departure time in "HH:mm" format
     * @return a list of steps in the path
     */
    public List<Map<String, Object>> findPath(double startLat, double startLon, double endLat, double endLon,
            String departureTime) {
        // Find the nearest start and end stops
        Stop startStop = RoutingUtils.findNearestStop(stops, startLat, startLon);
        Stop endStop = RoutingUtils.findNearestStop(stops, endLat, endLon);

        // If the start and end are the same, return no steps.
        if (startStop == null || endStop == null || startStop.getStopID().equals(endStop.getStopID())) {
            Map<String, Object> step = new HashMap<>();
            step.put("mode", "walk");
            step.put("to", Map.of("lat", startLat, "lon", startLon));
            step.put("startTime", departureTime);
            step.put("duration", 1);
            return Arrays.asList(step);
        }
        int departureMinutes = LocalTime.parse(departureTime).getHour() * 60 +
                LocalTime.parse(departureTime).getMinute();

        PriorityQueue<State> openList = new PriorityQueue<>(Comparator.comparingDouble(State::getFScore));
        Set<Stop> closedList = new HashSet<>();
        Map<Stop, State> allStates = new HashMap<>();

        State startState = new State(startStop, departureMinutes, null, "walk", null, heuristic(startStop, endStop), 0,
                0, 0);
        openList.add(startState);
        allStates.put(startStop, startState);

        while (!openList.isEmpty()) {
            State currentState = openList.poll();
            if (currentState.stop.equals(endStop)) {
                List<Map<String, Object>> routeSteps = reconstructPath(currentState);
                routeSteps = RoutingUtils.compact(RoutingUtils.adjustRouteEndpoints(routeSteps, departureTime, startLat,
                        startLon, endLat, endLon));
                return RoutingUtils.normaliseWalkDurations(
                        routeSteps, departureTime, startLat, startLon);

            }
            closedList.add(currentState.stop);

            // Explore transport edges
            Node sourceNode = graph.getNodes().get(currentState.stop.getStopID());
            if (sourceNode != null) {
                for (Edge edge : sourceNode.getEdges().values()) {
                    Stop neighbor = RoutingUtils.findStopById(stops, edge.getTargetId());
                    if (neighbor == null || closedList.contains(neighbor))
                        continue;
                    LocalTime now = RoutingUtils.minutesToLocalTime(currentState.arrivalTime);
                    LocalTime nextDep = edge.getNextDepartureTime(now);
                    if (nextDep == null)
                        continue;
                    int departMin = RoutingUtils.alignToAbsoluteMinutes(currentState.arrivalTime, nextDep);
                    double travelMinsD = edge.getWeightForTime(nextDep);
                    int arrivalMin = departMin + Math.max(1, (int) Math.ceil(travelMinsD));
                    int travelMins = arrivalMin - departMin;
                    int newGScore = currentState.gScore + (arrivalMin - currentState.arrivalTime);
                    int hScore = heuristic(neighbor, endStop);

                    State neighborState = allStates.get(neighbor);
                    if (neighborState == null || newGScore < neighborState.gScore) {
                        State next = new State(neighbor, arrivalMin, currentState, "ride",
                                edge, travelMins, newGScore, hScore, newGScore);
                        openList.add(next);
                        allStates.put(neighbor, next);
                    }
                }
            }

            // Explore walking connections
            for (Stop neighbor : stops) {
                if (neighbor == currentState.stop)
                    continue;

                double distMetres = RoutingUtils.distanceMeters(currentState.stop, neighbor);
                if (distMetres > MAX_WALK_DIST_METERS)
                    continue; // prune far walks

                int walkMins = Math.max(1, (int) Math.round(distMetres / WALKING_SPEED_M_PER_MIN));
                int arrivalMin = currentState.arrivalTime + walkMins;
                int newGScore = currentState.gScore + walkMins;
                int hScore = heuristic(neighbor, endStop);

                State neighborState = allStates.get(neighbor);
                if (neighborState == null || newGScore < neighborState.gScore) {
                    State next = new State(neighbor, arrivalMin, currentState, "walk", null, walkMins,
                            newGScore, hScore, newGScore);
                    openList.add(next);
                    allStates.put(neighbor, next);
                }
            }
        }
        return new ArrayList<>();
    }

    /**
     * Reconstructs the path from the goal state back to the start state.
     *
     * @param state final goal state containing backpointers
     * @return ordered list of route steps from start to goal
     */
    private List<Map<String, Object>> reconstructPath(State state) {
        List<Map<String, Object>> path = new ArrayList<>();
        while (state != null) {
            path.add(0, state.toRouteStep());
            state = state.prev;
        }
        return path;
    }

    /**
     * Estimates straight-line (Euclidean) distance between two stops.
     * Serves as the heuristic.
     *
     * @param start current stop
     * @param goal  target stop
     * @return integer approximation of Euclidean distance
     */
    private int heuristic(Stop start, Stop goal) {
        double latDiff = goal.getStopLat() - start.getStopLat();
        double lonDiff = goal.getStopLon() - start.getStopLon();
        return (int) Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
    }
}