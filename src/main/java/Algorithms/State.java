package Algorithms;

import Objects.GTFSObj.Stop;

import java.util.HashMap;
import java.util.Map;

import Graph.Edge;
import Graph.Graph;

/**
 * State class for A Star and Dijkstra
 * Represents a node in the search graph for routing algorithms.
 * Encapsulates the current Stop, accumulated costs, heuristic scores,
 * travel mode, and backpointer to reconstruct the path.
 */
public class State {
    Edge edge;
    /** Absolute arrival time at this stop, in minutes since midnight. */
    int arrivalTime;
    /** The stop associated with this state. */
    Stop stop;
    /** Previous state on the optimal path, or null if this is the start. */
    State prev;
    /** Mode of travel taken to reach this state (e.g., "walk" or "ride"). */
    String mode;
    /** Travel time in minutes for the step from prev to this state. */
    int duration;
    /** Cost from the start node to this state. */
    int gScore;
    int hScore;
    /** Estimated total cost (gScore + heuristic) used by A*. */
    int fScore;

    /**
     * Constructs a State representing a step in a path.
     *
     * @param stop        the stop associated with this state
     * @param arrivalTime the time of arrival at this stop (in minutes)
     * @param prev        the previous state in the path
     * @param mode        "walk" or "ride"
     * @param routeInfo   RouteInfo object for this leg (null for walk)
     * @param duration    duration in minutes of this leg
     * @param gScore      cost from start to this state
     * @param hScore      heuristic cost estimate to goal
     * @param fScore      total score (g + h)
     */
    State(Stop stop, int arrivalTime, State prev, String mode,
            Edge edge, int duration, int gScoreCalculation, int hScore, int gScore) {
        this.stop = stop;
        this.arrivalTime = arrivalTime;
        this.gScore = gScoreCalculation;
        this.hScore = hScore;
        this.prev = prev;
        this.mode = mode;
        this.fScore = gScoreCalculation + hScore;
        this.edge = edge;
        this.duration = duration;
    }

    int getFScore() {
        return fScore;
    }

    /**
     * Converts this state into a route step map for JSON output.
     *
     * @return map with keys "mode", "to" (lat/lon), "duration", and
     *         optionally "stop" and "route" for transit.
     */
    Map<String, Object> toRouteStep() {
        Map<String, Object> step = new HashMap<>();
        // step.put("mode", ride)
        step.put("mode", mode);
        step.put("to", Map.of("lat", stop.getStopLat(), "lon", stop.getStopLon()));
        int startTime = arrivalTime - duration;
        step.put("startTime", String.format("%02d:%02d", startTime / 60, startTime % 60));
        step.put("duration", Math.max(0, duration));
        if ("ride".equals(mode)) {
            step.put("route", RoutingUtils.getRouteInfo(Graph.getGraph(), edge).toJson());
            step.put("stop", stop.getStopName());
        }
        return step;
    }
}
