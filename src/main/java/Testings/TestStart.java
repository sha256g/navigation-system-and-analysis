package Testings;

import Algorithms.Controller;
import Algorithms.RoutingEngine;
import Database.Queries;
import GUI.Pages.TestLoad;
import Objects.GTFSObj.Stop;

import Objects.TestingObj.TripData;
import Objects.TestingObj.TripTuple;
import org.jxmapviewer.viewer.GeoPosition;

import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;

/**
 * Orchestrates testing workflow: generates routes, bootstraps stop data, and
 * displays results.
 */
public class TestStart {
    /**
     * The itinerary for one trip
     */
    private List<Map<String, Object>> itinerary;

    /**
     * the access to the routing engine
     */
    private static Controller controller;

    /**
     * list of all stops that exist in the GTFS loaded
     */
    private List<Stop> allStops;

    /**
     * stop matrix - includes a mapping from a stop to the number of times it is
     * used
     */
    private static Map<String, Integer> stopMatrix = new HashMap<>();

    /**
     * the final stop matrix - mapping each stop to the probability it is used
     */
    private Map<String, Integer> finalStopMatrix = new HashMap<>();

    /**
     * holds all the routes - this is the sample space we create to later bootstrap
     */
    private List<List<String>> routeStopHolder = new ArrayList<>();

    /**
     * bootstrap object to allow bootstrapping using existing sample space
     */
    private Bootstrap bootstraper;

    /**
     * reference to gui page to update loading data
     */
    private TestLoad testLoad;

    /**
     * the realistic randomized parameter to simulate real life randomization
     */
    private static RandomizeParam randomizeParam;

    /**
     * a map to track the list of stops and their corresponding efficiency ( denoted
     * by time to a unit of distance)
     */
    private Map<String, TripData> routeDataMap = new LinkedHashMap<>();
    private static List<TripTuple> randTuplePoints;
    private static Map<String, String> stopNameToIdMap = new HashMap<>();

    /**
     * the constructor initializes the gui reference and the randomized param.
     * also populates the 'allstops' param to initialize the controller
     *
     * @param testLoad - the reference to the gui page
     */
    public TestStart(TestLoad testLoad, List<String> stopsToRemove) {
        this.testLoad = testLoad;
        String dbPath = new RoutingEngine().getDbPath();
        allStops = new Queries(dbPath).getAllStops();
        if (stopsToRemove != null) {
            for (String stop_id : stopsToRemove) {
                for (Stop stop : allStops) {
                    if (stop.getStopID().equals(stop_id)) {
                        allStops.remove(stop);
                        break;
                    }
                    stopNameToIdMap.put(stop.getStopName(), stop.getStopID());
                    stopMatrix.put(stop.getStopID(), 0);
                }
            }
        }

        controller = new Controller(allStops);
        randomizeParam = new RandomizeParam();
    }

    /**
     * allows starting of the test, can be initiallized multiple times for multiple
     * tests to start with different
     *
     * @throws SQLException
     */
    public void start() {
        int testNum = testLoad.getRouteNum();
        sampleCreator(testNum);
    }

    /**
     * Creates the sample space for the method.
     *
     * @param testNum - the number of times we want to generate routes
     */
    private void sampleCreator(int testNum) {
        // if point arent generated yet:
        if (randTuplePoints == null) {
            initializeTuplePoints(testNum);
        }

        // generate routes
        genRoute();

        // bootstrap the data - to refine the probability per stop
        bootstraper = new Bootstrap(testLoad);
        finalStopMatrix = bootstraper.getManipulatedData(routeStopHolder, testLoad.getBootstrapNum(), stopMatrix);
    }

    private void initializeTuplePoints(int testNum) {
        randTuplePoints = new ArrayList<>();
        for (int i = 0; i < testNum; i++) {
            GeoPosition start = randomizeParam.start();
            GeoPosition end = randomizeParam.end();
            Time depTime = randomizeParam.time();
            TripTuple trip = new TripTuple(start, end, depTime);
            randTuplePoints.add(trip);
        }
    }

    /**
     * Uses randomized parameters to generate a single route itinerary then
     * interprets stops.
     */
    private void genRoute() {
        for (int i = 0; i < randTuplePoints.size(); i++) {
            testLoad.updateIterationNumRoutes(i + 1);
            TripTuple trip = randTuplePoints.get(i);
            GeoPosition start = trip.getStart();
            GeoPosition end = trip.getEnd();
            Time depTime = trip.getDepTime();
            itinerary = controller.choice(start.getLatitude(), start.getLongitude(), end.getLatitude(),
                    end.getLongitude(), String.valueOf(depTime));
            testLoad.addItinerary(itinerary);
            itineraryInterpreter(start, i);
        }
    }

    private void itineraryInterpreter(GeoPosition start, int i) {
        // step 1: extract stops as a string list
        List<String> stops = decodeJsonItinerary();

        // step 2: extract total duration
        double totalDuration = itinerary.stream().mapToDouble(step -> ((Number) step.get("duration")).doubleValue())
                .sum();

        // step 3: extract total distance
        double totalDistance = calculateTotalDistance(start);

        // step 4: add all params to this list
        TripData tripData = new TripData(stops, totalDuration, totalDistance);

        // step 5: add all
        routeDataMap.put("trip " + (i + 1), tripData);
        routeStopHolder.add(stops);
    }

    /**
     * This method implements the HAVERSIN formula
     * 
     * @param lat1
     * @param lon1
     * @param lat2
     * @param lon2
     * @return a value
     */
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371000; // Earth radius in meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * This method calculates the total distance
     * 
     * @param start
     * @return distance
     */
    private double calculateTotalDistance(GeoPosition start) {
        if (itinerary.isEmpty())
            return 0;

        double distance = 0;
        double prevLat = start.getLatitude();
        double prevLon = start.getLongitude();

        for (Map<String, Object> step : itinerary) {
            Map<String, Object> to = (Map<String, Object>) step.get("to");
            double toLat = ((Number) to.get("lat")).doubleValue();
            double toLon = ((Number) to.get("lon")).doubleValue();

            distance += haversine(prevLat, prevLon, toLat, toLon);

            prevLat = toLat;
            prevLon = toLon;
        }

        return distance / 1000.0;
    }

    /**
     * This method extracts all stops from the route
     * 
     * @return a list of all stops inside an itinerary
     */
    private List<String> decodeJsonItinerary() {
        List<String> stops = new ArrayList<>();

        for (Map<String, Object> step : itinerary) {
            String mode = (String) step.get("mode");
            switch (mode) {
                case "ride":
                    String stop = (String) step.get("stop");
                    stops.add(stop);

                    break;
            }
        }
        for (int i = 0; i < stops.size(); i++) {
            stops.set(i, stopNameToIdMap.get(stops.get(i)));
        }
        return stops;
    }

    /**
     * Getter for thhe routeDataMap
     * 
     * @return map
     */
    public Map<String, TripData> getRouteDataMap() {
        return routeDataMap;
    }

    /**
     * Getter for the least used stops
     * 
     * @return list of least used stops
     */
    public List<String> getLeastUsedStops() {
        return finalStopMatrix.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .limit(40)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Getter for the most used stops
     * 
     * @return list of most used stops
     */
    public List<String> getMostUsedStops() {
        return finalStopMatrix.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(40)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}
