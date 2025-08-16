package Graph;

import Database.Queries;
import GUI.Search.GeoDecoder;
import Objects.GTFSObj.*;

import java.time.Duration;
import java.util.*;
import java.time.LocalTime;

/**
 * Represents a directed graph of transit stops and routes.
 * Nodes are stops and edges represent time-dependent travel connections between
 * them.
 * Built from GTFS stop, trip, and route data.
 */
public class Graph {
    private static Graph graph;
    private static Queries queries;

    /**
     * Map of stop IDs to Node objects - allows quick lookup of nodes by their ID
     */
    private Map<String, Node> nodes;

    /**
     * Private constructor that initializes the graph with stops.
     *
     * @param stops   List of stops to initialize the graph with.
     * @param queries Query object to access database.
     */
    public Graph(List<Stop> stops, Queries queries) {
        this.queries = queries;
        this.nodes = new HashMap<>();
        // Initialize nodes from stops
        for (Stop stop : stops) {
            addNode(stop);
        }
    }

    /**
     * Public constructor that loads the full graph from a SQLite GTFS database.
     * Initializes nodes and builds time-dependent edges between them.
     *
     * @param dbPath path to the GTFS SQLite database.
     *
     */
    public Graph(String dbPath) {
        if (graph == null) {
            queries = new Queries(dbPath);
            List<Stop> stops = queries.getAllStops();
            graph = new Graph(stops, queries);

            // Load all required data
            List<StopTimes> stopTimesList = queries.getAllStopTimes();
            List<Trip> trips = queries.getAllTrips();
            List<Route> routes = queries.getAllRoutes();

            // Create maps for faster lookups
            Map<String, Trip> tripsMap = new HashMap<>();
            for (Trip trip : trips) {
                tripsMap.put(trip.getTripID(), trip);
            }
            Map<String, Route> routesMap = new HashMap<>();
            for (Route route : routes) {
                routesMap.put(route.getRouteID(), route);
            }
            graph.createEdgesFromStopTimes(stopTimesList, tripsMap, routesMap);
        }
    }

    public void clearGraph() {
        graph = null;
    }

    /**
     * Returns the singleton instance of the graph.
     *
     * @return Graph instance.
     */
    public static Graph getGraph() {
        return graph;
    }

    /**
     * Adds a stop as a node in the graph.
     *
     * @param stop the stop to add.
     */
    private void addNode(Stop stop) {
        nodes.put(stop.getStopID().trim(), new Node(stop));
    }

    /**
     * Adds an edge between two stops in the graph.
     *
     * @param sourceStopId  ID of source stop.
     * @param targetStopId  ID of target stop.
     * @param departureTime departure time or null.
     * @param weight        travel time in minutes.
     * @param tripId        name of the transit route.
     */
    public void addEdge(String sourceStopId, String targetStopId, LocalTime departureTime, double weight,
            String tripId) {
        // Only create the edge if both source and target nodes exist
        if (!nodes.containsKey(sourceStopId) || !nodes.containsKey(targetStopId)) {
            return;
        }
        Node sourceNode = nodes.get(sourceStopId);
        Map<String, Edge> edges = sourceNode.getEdges();

        // Get existing edge or create a new one
        Edge edge;
        if (edges.containsKey(targetStopId)) {
            edge = edges.get(targetStopId);
        } else {
            edge = new Edge(sourceStopId, targetStopId, weight, tripId);
            sourceNode.addEdge(edge);
        }

        // Add time-specific weight if departure time is provided
        if (departureTime != null) {
            edge.addTimeToWeight(departureTime, weight);
        }
    }

    /**
     * Constructs edges based on trip stop sequences and adds them to the graph.
     *
     * @param stopTimesList List of all stop times from GTFS data
     * @param tripsMap      Map of trip IDs to Trip objects
     * @param routesMap     Map of route IDs to Route objects
     */
    private void createEdgesFromStopTimes(List<StopTimes> stopTimesList, Map<String, Trip> tripsMap,
            Map<String, Route> routesMap) {
        // first group the times by the trip id
        Map<String, List<StopTimes>> tripStopTimes = groupStopTimesByTrip(stopTimesList);
        // then build the edges based on the trips
        buildEdgesFromTrips(tripStopTimes, tripsMap, routesMap);
    }

    /**
     * Group stop times by their trip ID
     *
     * @param stopTimesList List of all stop times
     * @return Map from trip ID to a list of stop times for that trip
     */
    private Map<String, List<StopTimes>> groupStopTimesByTrip(List<StopTimes> stopTimesList) {
        Map<String, List<StopTimes>> tripStopTimes = new HashMap<>();

        // Organize all stop times by which trip they belong to
        for (StopTimes stopTime : stopTimesList) {
            String tripId = stopTime.getTripID();
            // If this trip ID isn't in the map yet, create a new list for it
            tripStopTimes.computeIfAbsent(tripId, k -> new ArrayList<>()).add(stopTime);
        }
        FillUpEmptyTimes(tripStopTimes);
        return tripStopTimes;
    }

    /**
     * Fills missing arrival and departure times using distance-based estimation.
     *
     * @param tripStopTimes map of trip ID to stop times list.
     */
    private void FillUpEmptyTimes(Map<String, List<StopTimes>> tripStopTimes) {
        // load addresses
        System.out.println("loading addresses...");
        new GeoDecoder();

        // an efficient way to hold to stops instead of
        Map<String, Stop> stopCache = queries.getAllStopsFillTimes();

        double counter = 0.0;
        // going over all trips to see what trip needs to be filled
        for (String tripId : tripStopTimes.keySet()) {
            counter++;
            if (((counter / tripStopTimes.size()) * 100) % 10 == 0) {
                System.err.println("loading... " + ((counter / tripStopTimes.size()) * 100) + "%");
            }
            List<StopTimes> stopTimes = tripStopTimes.get(tripId);
            if (emptyTimesCheck(stopTimes)) {
                LocalTime start = stopTimes.getFirst().getDepartureTime();
                LocalTime end = stopTimes.getLast().getArrivalTime();
                if (start == null || end == null)
                    continue;
                Duration totalTime = Duration.between(start, end);
                long totalNanos = totalTime.toNanos();

                List<Double> distances = new ArrayList<>(stopTimes.size() - 1);
                double totalDist = 0.0;
                for (int i = 0; i < stopTimes.size() - 1; i++) {
                    // fetch ids
                    String stopA_id = stopTimes.get(i).getStopId();
                    String stopB_id = stopTimes.get(i + 1).getStopId();

                    // fetch locations
                    Stop stopA = stopCache.get(stopA_id);
                    Stop stopB = stopCache.get(stopB_id);
                    double distAB = (stopA != null && stopB != null)
                            ? haversine(stopA.getStopLat(), stopA.getStopLon(), stopB.getStopLat(), stopB.getStopLon())
                            : 0.0;
                    distances.add(distAB);
                    totalDist += distAB;
                }
                Duration timeBuildUp = Duration.ZERO;
                for (int i = 1; i < stopTimes.size() - 1; i++) {
                    double currentDistance = distances.get(i - 1);
                    double disRatio = currentDistance / totalDist;

                    long segNanos = Math.round(totalNanos * disRatio);
                    Duration currentDuration = Duration.ofNanos(segNanos);

                    timeBuildUp = timeBuildUp.plus(currentDuration);
                    LocalTime currentTime = start.plus(timeBuildUp);

                    StopTimes currentStop = stopTimes.get(i);
                    StopTimes prevStop = stopTimes.get(i - 1);

                    if (currentStop.getArrivalTime() == null
                            || currentStop.getDepartureTime() == null
                            || currentStop.getArrivalTime().isBefore(prevStop.getArrivalTime())) {
                        // update time in an empty/ inaccurate time
                        currentStop.setTime(currentTime);
                    } else {
                        // update time to existing stop time
                        timeBuildUp = Duration.between(start, currentStop.getDepartureTime());
                    }
                }
            }
        }
    }

    /**
     * Checks whether a trip contains any null arrival or departure times.
     *
     * @param stops list of StopTimes for a trip.
     * @return true if any time is missing.
     */
    private boolean emptyTimesCheck(List<StopTimes> stops) {
        for (StopTimes stop : stops) {
            if (stop.getDepartureTime() == null
                    || stop.getArrivalTime() == null) {
                return true;
            }
        }
        return false;
    }

    /**
     * Calculates haversine distance in meters between two geographic points.
     */
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        // Earth radius in meters
        final int R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * Build edges from trip data
     *
     * @param tripStopTimes Map from trip ID to a list of stop times for that trip
     * @param tripsMap      Map of trip IDs to Trip objects
     * @param routesMap     Map of route IDs to Route objects
     */
    private void buildEdgesFromTrips(Map<String, List<StopTimes>> tripStopTimes, Map<String, Trip> tripsMap,
            Map<String, Route> routesMap) {
        // Process each trip to create edges between consecutive stops
        for (Map.Entry<String, List<StopTimes>> entry : tripStopTimes.entrySet()) {
            // Get the trip ID and its associated stop times
            String tripId = entry.getKey();
            List<StopTimes> stopTimes = entry.getValue();

            // Sort stop times by sequence number to ensure correct order of stops (So we
            // don't skip stops)
            stopTimes.sort(Comparator.comparingInt(StopTimes::getStopSequence));

            // Get route information for this trip
            Trip trip = tripsMap.get(tripId);
            if (trip == null) {
                continue;
            }
            createEdgesForTrip(stopTimes, tripId);
        }
    }

    /**
     * Create edges between consecutive stops in a trip
     *
     * @param stopTimes List of stop times for a trip, sorted by sequence
     * @param tripId    Name of the route
     */
    private void createEdgesForTrip(List<StopTimes> stopTimes, String tripId) {
        // Create edges between consecutive stops along this trip

        for (int i = 0; i < stopTimes.size() - 1; i++) {
            StopTimes current = stopTimes.get(i);
            StopTimes next = stopTimes.get(i + 1);

            double timeDiffMinutes = 0;
            // Calculate travel time in minutes between these stops
            if (current.getArrivalTime() == null || current.getDepartureTime() == null
                    || next.getArrivalTime() == null) {
                continue;
            } else {
                timeDiffMinutes = calculateTravelTime(current.getDepartureTime(), next.getArrivalTime());
            }
            // Add an edge connecting these stops with the specific departure time and
            // travel time as weight
            addEdge(current.getStopId(), next.getStopId(), current.getDepartureTime(), timeDiffMinutes, tripId);
        }
    }

    /**
     * Calculate travel time between two time points
     *
     * @param departureTime The departure time
     * @param arrivalTime   The arrival time
     * @return Travel time in minutes
     */
    private double calculateTravelTime(LocalTime departureTime, LocalTime arrivalTime) {
        if (departureTime == null || arrivalTime == null) {
            return 0.0;
        }
        long departureTimeMillis = timeToMillis(departureTime);
        long arrivalTimeMillis = timeToMillis(arrivalTime);
        long timeDiffMillis = arrivalTimeMillis - departureTimeMillis;
        // Convert from milliseconds to minutes
        return timeDiffMillis / (1000.0 * 60.0);
    }

    /**
     * Convert LocalTime to milliseconds since midnight
     *
     * @param time LocalTime object
     * @return milliseconds since midnight
     */
    private long timeToMillis(LocalTime time) {
        return time.toSecondOfDay() * 1000L;
    }

    /**
     * Get the map of all nodes in the graph
     *
     * @return Map of stop IDs to nodes
     */
    public Map<String, Node> getNodes() {
        return this.nodes;
    }

    /**
     * Returns a time-weighted version of a given edge based on the current time.
     *
     * @param edge        original edge.
     * @param currentTime current time for computing dynamic weight.
     * @return new Edge object with time-adjusted weight.
     */
    public Edge getTimeWeightedEdge(Edge edge, LocalTime currentTime) {
        if (edge == null) {
            return null;
        }
        double weight = edge.getWeightForTime(currentTime);
        return new Edge(edge.getSourceId(), edge.getTargetId(), weight, edge.getTripId());
    }

    /**
     * Retrieves RouteInfo for the given edge's trip ID.
     *
     * @param edge graph edge containing a trip identifier
     * @return RouteInfo with agency and route details, or null if not found
     */
    public RouteInfo getRouteInfo(Edge edge) {
        return queries.getRouteInfoByTripId(edge.getTripId());
    }
}