package Algorithms;

import Graph.*;
import Objects.GTFSObj.Stop;

import java.time.LocalTime;
import java.util.*;

/**
 * Time‑dependent A* variant that returns **only** the minimal travel time
 * between two coordinates (in minutes). It uses a walking radius to prevent
 * memory blow‑ups from fully connecting every stop to every other stop.
 */
public class AStarDuration {

    private static final double WALKING_SPEED_KMPH = 5.0;
    private static final double WALKING_SPEED_M_PER_MIN = (WALKING_SPEED_KMPH * 1000) / 60.0;
    /** Maximum distance (metres) to create an implicit walk edge (≈ 30 min). */
    private static final double MAX_WALK_DIST_METERS = 2_500.0;

    private final List<Stop> stops;
    private final Graph graph;

    public AStarDuration(List<Stop> stops) {
        this.stops = stops;
        this.graph = Graph.getGraph();
    }

    /**
     * Computes the minimal travel time (in minutes) between two coordinates,
     * considering scheduled transit and walking.
     */
    public int findRouteDuration(double startLat, double startLon,
            double endLat, double endLon,
            String departureTime) {

        /* ---------- Walk‑only fallback ---------- */
        double walkDistMeters = RoutingUtils.distanceMeters(startLat, startLon, endLat, endLon);
        int walkOnlyMinutes = Math.max(1, (int) Math.round(walkDistMeters / WALKING_SPEED_M_PER_MIN));

        Stop startStop = RoutingUtils.findNearestStop(stops, startLat, startLon);
        Stop endStop = RoutingUtils.findNearestStop(stops, endLat, endLon);

        if (startStop == null || endStop == null) {
            return walkOnlyMinutes; // outside GTFS coverage
        }
        if (startStop.getStopID().equals(endStop.getStopID())) {
            return 1; // trivial origin = destination
        }

        int depMin = RoutingUtils.timeStringToMinutes(departureTime);

        /* ---------- A* initialisation ---------- */
        PriorityQueue<State> open = new PriorityQueue<>(Comparator.comparingDouble(State::getFScore));
        Map<String, Integer> bestArr = new HashMap<>(); // stopId → best arrival time

        State startState = new State(startStop, depMin, null, "walk", null,
                0, 0, heuristic(startStop, endStop), 0);
        open.add(startState);
        bestArr.put(startStop.getStopID(), depMin);

        /* ---------- Main loop ---------- */
        while (!open.isEmpty()) {
            State cur = open.poll();

            // Destination reached → compute total duration and exit
            if (cur.stop.getStopID().equals(endStop.getStopID())) {
                int transitMinutes = cur.arrivalTime - depMin;
                return Math.min(walkOnlyMinutes, transitMinutes);
            }

            // Skip dominated states
            Integer bestSoFar = bestArr.get(cur.stop.getStopID());
            if (bestSoFar != null && cur.arrivalTime > bestSoFar) {
                continue;
            }

            /* ---------- Explore transit edges ---------- */
            Node node = graph.getNodes().get(cur.stop.getStopID());
            if (node != null) {
                for (Edge edge : node.getEdges().values()) {
                    Stop neigh = RoutingUtils.findStopById(stops, edge.getTargetId());
                    if (neigh == null)
                        continue;

                    LocalTime now = RoutingUtils.minutesToLocalTime(cur.arrivalTime);
                    LocalTime nextDp = edge.getNextDepartureTime(now);
                    if (nextDp == null)
                        continue; // no more trips today

                    int departMin = RoutingUtils.alignToAbsoluteMinutes(cur.arrivalTime, nextDp);
                    int rideMinutes = Math.max(1, (int) Math.ceil(edge.getWeightForTime(nextDp)));
                    int arrivalMin = departMin + rideMinutes;

                    // Only enqueue if this arrival improves on any known best
                    Integer known = bestArr.get(neigh.getStopID());
                    if (known == null || arrivalMin < known) {
                        int gScore = arrivalMin - depMin; // elapsed minutes so far
                        int hScore = heuristic(neigh, endStop);
                        State s = new State(neigh, arrivalMin, cur, "ride", edge,
                                rideMinutes, gScore, hScore, gScore + hScore);
                        open.add(s);
                        bestArr.put(neigh.getStopID(), arrivalMin);
                    }
                }
            }

            /* ---------- Explore walking edges (radius‑bounded) ---------- */
            for (Stop neigh : stops) {
                if (neigh == cur.stop)
                    continue;
                double dist = RoutingUtils.distanceMeters(cur.stop, neigh);
                if (dist > MAX_WALK_DIST_METERS)
                    continue;

                int walkMins = Math.max(1, (int) Math.round(dist / WALKING_SPEED_M_PER_MIN));
                int arrivalMin = cur.arrivalTime + walkMins;

                Integer known = bestArr.get(neigh.getStopID());
                if (known == null || arrivalMin < known) {
                    int gScore = arrivalMin - depMin;
                    int hScore = heuristic(neigh, endStop);
                    State s = new State(neigh, arrivalMin, cur, "walk", null,
                            walkMins, gScore, hScore, gScore + hScore);
                    open.add(s);
                    bestArr.put(neigh.getStopID(), arrivalMin);
                }
            }
        }

        /* ---------- No transit path found ---------- */
        return walkOnlyMinutes;
    }

    /* ----------------------------- Heuristic ----------------------------- */
    private int heuristic(Stop a, Stop b) {
        double latDiff = b.getStopLat() - a.getStopLat();
        double lonDiff = b.getStopLon() - a.getStopLon();
        return (int) Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
    }
}
