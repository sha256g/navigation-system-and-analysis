package Algorithms;

import Objects.GTFSObj.Stop;
import java.time.LocalTime;
import java.util.*;
import Graph.*;

/**
 * Time‑dependent Dijkstra variant that returns **only** the minimal travel time
 * between two coordinates (in minutes). It incorporates a walking radius to
 * avoid the memory blow‑up caused by naïvely connecting every stop to every
 * other stop.
 */
public class DijkstraDuration {

    private static final double WALKING_SPEED_KMPH = 5.0;
    private static final double WALKING_SPEED_M_PER_MIN = (WALKING_SPEED_KMPH * 1000) / 60.0;

    /**
     * Maximum distance (metres) that we allow a passenger to walk between two
     * GTFS stops when creating implicit "walk" edges. 2500 m ≈ 30 min at 5 km/h
     */
    private static final double MAX_WALK_DIST_METERS = 2500.0;

    // Parsed stops from the GTFS feed
    private final List<Stop> stops;

    public DijkstraDuration(List<Stop> stops) {
        this.stops = stops;
    }

    /**
     * @return minimal travel time in **minutes** between (lat,lon) pairs.
     */
    public int findRouteDuration(double startLat, double startLon,
            double endLat, double endLon,
            String departureTime) {

        /* ---------- Walk‑only fallback (always feasible) ---------- */
        double walkDistMeters = RoutingUtils.distanceMeters(startLat, startLon, endLat, endLon);
        int walkOnlyMinutes = Math.max(1, (int) Math.round(walkDistMeters / WALKING_SPEED_M_PER_MIN));

        Stop sourceStop = RoutingUtils.findNearestStop(stops, startLat, startLon);
        Stop targetStop = RoutingUtils.findNearestStop(stops, endLat, endLon);

        if (sourceStop == null || targetStop == null) {
            return walkOnlyMinutes; // no GTFS coverage
        }
        if (sourceStop.getStopID().equals(targetStop.getStopID())) {
            return 1; // trivial origin = destination
        }

        /* ---------- TD‑Dijkstra initialisation ---------- */
        int depMin = RoutingUtils.timeStringToMinutes(departureTime);
        PriorityQueue<State> pq = new PriorityQueue<>(Comparator.comparingInt(s -> s.arrivalTime));
        Map<String, Integer> bestArr = new HashMap<>(); // stopId → best arrival so far

        pq.add(new State(sourceStop, depMin, null, "walk", null, 0, 0, 0, 0));

        /* ---------- Main loop ---------- */
        while (!pq.isEmpty()) {
            State cur = pq.poll();

            // Dominated state check
            Integer bestSoFar = bestArr.get(cur.stop.getStopID());
            if (bestSoFar != null && bestSoFar <= cur.arrivalTime) {
                continue;
            }
            bestArr.put(cur.stop.getStopID(), cur.arrivalTime);

            /* Destination reached → compute total duration and early exit */
            if (cur.stop.getStopID().equals(targetStop.getStopID())) {
                int transitMinutes = cur.arrivalTime - depMin;
                return Math.min(walkOnlyMinutes, transitMinutes);
            }

            Graph graph = Graph.getGraph();
            Node node = graph.getNodes().get(cur.stop.getStopID());
            if (node != null) {
                for (Edge edge : node.getEdges().values()) {
                    LocalTime now = RoutingUtils.minutesToLocalTime(cur.arrivalTime);
                    LocalTime nextDep = Optional.ofNullable(edge.getNextDepartureTime(now)).orElse(now);

                    int departMin = RoutingUtils.alignToAbsoluteMinutes(cur.arrivalTime, nextDep);
                    int rideMinutes = Math.max(1, (int) Math.ceil(edge.getWeightForTime(nextDep)));
                    int arrivalMin = departMin + rideMinutes;

                    Stop tgt = RoutingUtils.findStopById(stops, edge.getTargetId());
                    if (tgt != null) {
                        // Skip if the new arrival isn't an improvement
                        Integer known = bestArr.get(tgt.getStopID());
                        if (known == null || arrivalMin < known) {
                            pq.add(new State(tgt, arrivalMin, cur, "ride", edge,
                                    rideMinutes, 0, 0, 0));
                        }
                    }
                }
            }

            /* ---------- Implicit walking edges (radius‑bounded) ---------- */
            for (Stop neigh : stops) {
                if (neigh == cur.stop)
                    continue;

                double dist = RoutingUtils.distanceMeters(cur.stop, neigh);
                if (dist > MAX_WALK_DIST_METERS)
                    continue; // prune far walks

                int walkMins = Math.max(1, (int) Math.round(dist / WALKING_SPEED_M_PER_MIN));
                int arrMin = cur.arrivalTime + walkMins;

                // Only enqueue if this is better than any arrival we already know
                Integer known = bestArr.get(neigh.getStopID());
                if (known == null || arrMin < known) {
                    pq.add(new State(neigh, arrMin, cur, "walk", null, walkMins, 0, 0, 0));
                }
            }
        }

        /* No transit path found → fall back to walking */
        return walkOnlyMinutes;
    }
}
