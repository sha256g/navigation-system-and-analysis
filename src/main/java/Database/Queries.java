package Database;

import Objects.GTFSObj.*;

import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Queries provides methods for querying GTFS data from a SQLite database.
 * It maps query results to custom objects for easier use.
 */
public class Queries {

    private static String dbPath;

    /**
     * Constructor for Queries.
     *
     * @param dbPath Path to the SQLite database.
     */
    public Queries(String dbPath) {
        this.dbPath = dbPath;
    }

    /**
     * Returns the path to the generated SQLite database.
     *
     * @return absolute path to the SQLite database file.
     */
    public String getDbPath() {
        return dbPath;
    }

    /**
     * Establishes a connection to the SQLite database.
     *
     * @return an active SQL connection.
     */
    public Connection connect() {
        try {
            var connection = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            return connection;
        } catch (SQLException e) {
            System.err.println("Failed to connect: " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves all routes from the database.
     *
     * @return List of Route objects.
     */
    public List<Route> getAllRoutes() {
        List<Route> routes = new ArrayList<>();
        String sql = "SELECT route_id, agency_id, route_short_name, route_long_name, route_type FROM routes";
        try (Connection conn = connect();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Route route = new Route(
                        rs.getString("route_id"),
                        rs.getString("agency_id"),
                        rs.getString("route_short_name"),
                        rs.getString("route_long_name"),
                        rs.getString("route_type"));
                routes.add(route);
            }
        } catch (SQLException e) {
            System.err.println("Failed to get All routes: " + e.getMessage());
        }
        return routes;
    }

    /**
     * Loads every stop from the database into a lookup map.
     *
     * @return Map of stop_id to Stop.
     */
    public Map<String, Stop> getAllStopsFillTimes() {
        Map<String, Stop> stopMap = new HashMap<>();
        String sql = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
        try (Connection conn = connect();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                stopMap.put(
                        rs.getString("stop_id"),
                        new Stop(
                                rs.getString("stop_id"),
                                rs.getString("stop_name"),
                                rs.getDouble("stop_lat"),
                                rs.getDouble("stop_lon")));
            }
        } catch (SQLException e) {
            System.out.println("Failed to empty" + e.getMessage());
        }
        return stopMap;
    }

    /**
     * Retrieves all stops served by a specific route.
     *
     * @param routeId ID of the route.
     * @return List of Stop objects.
     */
    public List<Stop> getStopsForRoute(String routeId) {
        List<Stop> stops = new ArrayList<>();

        String sql = """
                    SELECT DISTINCT s.stop_id, s.stop_name, s.stop_lat, s.stop_lon
                    FROM stops s
                    JOIN stop_times st ON s.stop_id = st.stop_id
                    JOIN trips t ON st.trip_id = t.trip_id
                    WHERE t.route_id = ?
                """;
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, routeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                stops.add(new Stop(
                        rs.getString("stop_id"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to get Stops for: " + routeId + ": " + e.getMessage());
        }
        return stops;
    }

    /**
     * Retrieves all stops.
     *
     * @return List of Stop objects.
     */
    public List<Stop> getAllStops() {
        List<Stop> stops = new ArrayList<>();
        String sql = "SELECT stop_id, stop_name, stop_lat, stop_lon FROM stops";
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                stops.add(new Stop(
                        rs.getString("stop_id"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to get all stops: " + e.getMessage());
        }
        return stops;
    }

    /**
     * Retrieves all stop times for all trips, ordered by trip_id and stop_sequence.
     *
     * @return List of StopTimes objects.
     */
    public List<StopTimes> getAllStopTimes() {
        List<StopTimes> stopTimes = new ArrayList<>();
        String sql = """
                    SELECT trip_id, arrival_time, departure_time, stop_id, stop_sequence
                    FROM stop_times
                    ORDER BY trip_id, stop_sequence
                """;
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String arrivalStr = rs.getString("arrival_time");
                String departureStr = rs.getString("departure_time");

                StopTimes st = new StopTimes(
                        rs.getString("trip_id"),
                        parseGTFSLocalTime(arrivalStr),
                        parseGTFSLocalTime(departureStr),
                        rs.getString("stop_id"),
                        rs.getInt("stop_sequence"));
                stopTimes.add(st);
            }
        } catch (SQLException e) {
            System.err.println("Failed to get the stops times: " + e.getMessage());
        }
        return stopTimes;
    }

    /**
     * Helper function to convert GTFS time strings to LocalTime.
     *
     * @param timeStr time string in HH:mm:ss format.
     * @return LocalTime object or null.
     */
    private LocalTime parseGTFSLocalTime(String timeStr) {
        if (timeStr == null || timeStr.isBlank())
            return null;
        String[] parts = timeStr.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        int second = Integer.parseInt(parts[2]);
        // GTFS allows hours >= 24 to represent times past midnight
        if (hour >= 24) {
            hour = hour % 24;
        }
        return LocalTime.of(hour, minute, second);
    }

    /**
     * Retrieves all trips.
     *
     * @return List of Trip objects.
     */
    public List<Trip> getAllTrips() {
        List<Trip> trips = new ArrayList<>();
        String sql = """
                SELECT trip_id, route_id, service_id, shape_id, trip_headsign, direction_id
                FROM trips""";
        try (Connection conn = connect();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                trips.add(new Trip(
                        rs.getString("route_id"),
                        rs.getString("service_id"),
                        rs.getString("trip_id"),
                        rs.getString("shape_id"),
                        rs.getString("trip_headsign"),
                        rs.getInt("direction_id")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to get all trips: " + e.getMessage());
        }
        return trips;
    }

    /**
     * Retrieves the shape of a route using its shape ID.
     *
     * @param shapeId The ID of the shape.
     * @return A list of Shape objects.
     */
    public List<Shape> getRouteShape(String shapeId) {
        List<Shape> shapes = new ArrayList<>();
        String sql = """
                    SELECT shape_id, shape_pt_lat, shape_pt_lon, shape_pt_sequence
                    FROM shapes
                    WHERE shape_id = ?
                    ORDER BY CAST(shape_pt_sequence AS INTEGER)
                """;
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, shapeId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                shapes.add(new Shape(
                        rs.getString("shape_id"),
                        rs.getDouble("shape_pt_lat"),
                        rs.getDouble("shape_pt_lon"),
                        rs.getInt("shape_pt_sequence")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to get the Route Shape for: " + shapeId + ": " + e.getMessage());
        }
        return shapes;
    }

    /**
     * Finds the closest stops to a given latitude and longitude.
     *
     * @param lat Latitude of the location.
     * @param lon Longitude of the location.
     * @return List of closest Stop objects.
     */
    public List<Stop> findClosestStops(double lat, double lon) {
        List<Stop> stops = new ArrayList<>();
        String sql = """
                    SELECT stop_id, stop_name, stop_lat, stop_lon,
                           ((stop_lat - ?) * (stop_lat - ?) + (stop_lon - ?) * (stop_lon - ?)) AS distance
                    FROM stops
                    ORDER BY distance ASC
                    LIMIT 3
                """;
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setDouble(1, lat);
            stmt.setDouble(2, lat);
            stmt.setDouble(3, lon);
            stmt.setDouble(4, lon);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                stops.add(new Stop(
                        rs.getString("stop_id"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon")));
            }
        } catch (SQLException e) {
            System.err.println("Failed to find the closest stop to: {" + lat + "," + lon + "}: " + e.getMessage());
        }
        return stops;
    }

    /**
     * Retrieves the full Stop object for a given stop ID.
     *
     * @param stopId the ID of the stop to locate.
     * @return Stop object or null.
     */
    public Stop getStopLocation(String stopId) {
        String sql = """
                    SELECT stop_id, stop_name, stop_lat, stop_lon
                    FROM stops
                    WHERE stop_id = ?
                """;
        try (Connection conn = connect(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, stopId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Stop(
                        rs.getString("stop_id"),
                        rs.getString("stop_name"),
                        rs.getDouble("stop_lat"),
                        rs.getDouble("stop_lon"));
            } else {
                return null;
            }
        } catch (SQLException e) {
            System.err.println("Failed to get the stop location for: " + stopId + ": " + e.getMessage());
        }
        return null;
    }

    /**
     * Retrieves Route information from the database.
     *
     * @return List of RouteInfo objects.
     */
    public List<RouteInfo> getAllRouteInfo() {
        List<RouteInfo> routeInfos = new ArrayList<>();
        String sql = "SELECT a.agency_name AS operator, " +
                "r.route_short_name AS shortName, " +
                "r.route_long_name AS longName, " +
                "t.trip_headsign AS headSign " +
                "FROM routes r " +
                "JOIN agency a ON r.agency_id = a.agency_id " +
                "JOIN trips t ON r.route_id = t.route_id";
        try (Connection conn = connect();
                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                RouteInfo routeInfo = new RouteInfo(
                        rs.getString("operator"),
                        rs.getString("shortName"),
                        rs.getString("longName"),
                        rs.getString("headSign"));
                routeInfos.add(routeInfo);
            }
        } catch (SQLException e) {
            System.err.println("Failed to get all routeInfo: " + e.getMessage());
        }
        return routeInfos;
    }

    /**
     * Retrieves a single RouteInfo object for a given route ID.
     *
     * @param routeId The ID of the route.
     * @return A RouteInfo object, or null if not found.
     */
    public RouteInfo getRouteInfoById(String routeId) {
        RouteInfo routeInfo = null;

        String sql = "SELECT a.agency_name AS operator, " +
                "r.route_short_name AS shortName, " +
                "r.route_long_name AS longName, " +
                "t.trip_headsign AS headSign " +
                "FROM routes r " +
                "JOIN agency a ON r.agency_id = a.agency_id " +
                "JOIN trips t ON r.route_id = t.route_id " +
                "WHERE r.route_id = ? " +
                "LIMIT 1"; // Just in case there are multiple trips
        try (Connection conn = connect();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, routeId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    routeInfo = new RouteInfo(
                            rs.getString("operator"),
                            rs.getString("shortName"),
                            rs.getString("longName"),
                            rs.getString("headSign"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to get routeInfo by ID: " + e.getMessage());
        }
        return routeInfo;
    }

    /**
     * Fetches agency and route information for the specified trip.
     *
     * @param tripId Unique ID of the trip.
     * @return RouteInfo with agency name, short and long names, and headsign, or
     *         null if not found.
     */
    public RouteInfo getRouteInfoByTripId(String tripId) {
        String sql = "SELECT a.agency_name, r.route_short_name, r.route_long_name, t.trip_headsign " +
                "FROM trips t " +
                "JOIN routes r ON t.route_id = r.route_id " +
                "JOIN agency a ON r.agency_id = a.agency_id " +
                "WHERE t.trip_id = ?";
        try (Connection conn = connect();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, tripId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new RouteInfo(
                            rs.getString("agency_name"),
                            rs.getString("route_short_name"),
                            rs.getString("route_long_name"),
                            rs.getString("trip_headsign"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Failed to get routeInfo: " + e.getMessage());
        }
        return null;
    }
}
