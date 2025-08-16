package Graph;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents a directed edge in a transit graph, connecting two stops.
 * Supports time-dependent weights for modeling variable travel times.
 */
public class Edge {

    public String from, to;

    /**
     * Initializes an unweighted edge by node IDs.
     *
     * @param from source node identifier
     * @param to   target node identifier
     */
    public Edge(String from, String to) {
        this.from = from;
        this.to = to;
    }

    private String sourceId;
    private String targetId;
    private double defaultWeight; // Default weight (travel time in minutes)
    private String tripId;
    public Map<LocalTime, Double> timeToWeightMap;

    /**
     * Constructs an edge between two stops.
     *
     * @param sourceId      ID of the source stop.
     * @param targetId      ID of the target stop.
     * @param defaultWeight fallback travel time (in minutes).
     * @param tripId        name or identifier of the transit route.
     */
    public Edge(String sourceId, String targetId, double defaultWeight, String tripId) {
        this.sourceId = sourceId;
        this.targetId = targetId;
        this.defaultWeight = defaultWeight;
        this.tripId = tripId;
        this.timeToWeightMap = new HashMap<>();
    }

    /**
     * @return the ID of the starting node of this edge.
     */
    public String getSourceId() {
        return sourceId;
    }

    /**
     * @return the ID of the end node of this edge.
     */
    public String getTargetId() {
        return targetId;
    }

    /**
     * @return the tripId for this edge.
     */
    public String getTripId() {
        return tripId;
    }

    /**
     * Add the respective weights to the edges.
     */
    public void addTimeToWeight(LocalTime departureTime, double weight) {
        timeToWeightMap.put(departureTime, weight);
    }

    /**
     * Retrieves the weight (travel time) for a given departure time.
     * Falls back to the default weight if no scheduled departure is available.
     *
     * @param departureTime desired departure time.
     * @return travel time in minutes.
     */
    public double getWeightForTime(LocalTime departureTime) {
        LocalTime bestTime = findNextDepartureTime(departureTime);

        if (bestTime == null) {
            return defaultWeight;
        }

        return timeToWeightMap.get(bestTime);
    }

    /**
     * Finds the next available departure time after or at the requested time.
     *
     * @param departureTime requested departure time.
     * @return the earliest matching departure time, or null if none found.
     */
    private LocalTime findNextDepartureTime(LocalTime departureTime) {
        LocalTime bestTime = null;
        for (LocalTime time : timeToWeightMap.keySet()) {
            if (isEligibleDepartureTime(time, departureTime, bestTime)) {
                bestTime = time;
            }
        }
        return bestTime;
    }

    /**
     * Checks if a candidate time is a valid next departure time.
     *
     * @param candidate   candidate time.
     * @param requested   requested time.
     * @param currentBest current best match.
     * @return true if candidate is a valid next time.
     */
    private boolean isEligibleDepartureTime(LocalTime candidate, LocalTime requested, LocalTime currentBest) {
        if (candidate.isBefore(requested)) {
            return false;
        }

        if (currentBest == null) {
            return true;
        }
        return candidate.isBefore(currentBest);
    }

    /**
     * Gets the next scheduled departure time after or at a given time.
     *
     * @param requested desired departure time.
     * @return next available departure time or null.
     */
    public LocalTime getNextDepartureTime(LocalTime requested) {
        return findNextDepartureTime(requested);
    }
}