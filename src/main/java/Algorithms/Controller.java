package Algorithms;

import Objects.GTFSObj.Stop;

import java.util.List;
import java.util.Map;

/**
 * Controller class decides whether to use A* or Time-Dependent Dijkstra for
 * path finding based on the characteristics of the trip.
 * <p>
 * Use A* when:
 * - It's the default option
 * - The trip is long
 * - The graph has many edges
 * - The heuristic can be estimated quickly and accurately
 * <p>
 * Use Dijkstra when:
 * - The heuristic is bad or misleading
 * - Data is incomplete
 * - Weights are uniform across the graph
 * - The trip is short
 * - The graph has few edges
 * - In a non-Euclidean space where physical closeness does not match routing
 * closeness
 */
public class Controller {
    /**
     * A* algorithm implementation
     */
    public AStar astar;
    /**
     * Time-dependent Dijkstra implementation
     */
    public TimeDependentDijkstra dijkstra;
    /**
     * List of all stops in the network
     */
    private List<Stop> stops;

    /**
     * Constructor that initializes A* and Dijkstra algorithms with the list of
     * stops.
     *
     * @param stops List of all available stops
     */
    public Controller(List<Stop> stops) {
        this.stops = stops;
        this.astar = new AStar(stops);
        this.dijkstra = new TimeDependentDijkstra(stops);
    }

    /**
     * Selects the appropriate pathfinding algorithm (A* or Dijkstra) and computes
     * the route.
     *
     * @param startLat Latitude of the starting point
     * @param startLon Longitude of the starting point
     * @param endLat   Latitude of the destination
     * @param endLon   Longitude of the destination
     * @param depTime  Departure time in HH:mm format
     * @return A list of steps (as maps) representing the path
     */
    public List<Map<String, Object>> choice(double startLat, double startLon, double endLat, double endLon,
            String depTime) {
        if (shouldUseD(startLat, startLon, endLat, endLon)) {
            return dijkstra.findRoute(startLat, startLon, endLat, endLon, depTime);
        } else {
            return astar.findPath(startLat, startLon, endLat, endLon, depTime);
        }
    }

    public double durationChoice(double startLat, double startLon, double endLat, double endLon,
            String depTime) {
        DijkstraDuration dijkstraDuration = new DijkstraDuration(stops);
        AStarDuration aStarDuration = new AStarDuration(stops);

        if (shouldUseD(startLat, startLon, endLat, endLon)) {
            return dijkstraDuration.findRouteDuration(startLat, startLon, endLat, endLon, depTime);
            // return aStarDuration.findRouteDuration(startLat, startLon, endLat, endLon,
            // depTime);

        } else {
            return aStarDuration.findRouteDuration(startLat, startLon, endLat, endLon, depTime);
        }
    }

    /**
     * Determines whether Dijkstra's algorithm should be used instead of A*.
     * Currently, this is based on whether the trip is very short (Euclidean
     * distance).
     *
     * @param startLat Latitude of the starting point
     * @param startLon Longitude of the starting point
     * @param endLat   Latitude of the destination
     * @param endLon   Longitude of the destination
     * @return true if Dijkstra should be used; false if A* should be used
     */
    private boolean shouldUseD(double startLat, double startLon, double endLat, double endLon) {
        double dLat = endLat - startLat;
        double dLon = endLon - startLon;
        double distanceSq = dLat * dLat + dLon * dLon;
        return distanceSq < 0.0009;
    }
}
