package Algorithms;

import Objects.GTFSObj.RouteInfo;
import Objects.GTFSObj.Stop;
import java.time.LocalTime;
import java.util.*;

import Graph.Edge;
import Graph.Graph;

/**
 * RoutingUtils provides common utility methods for routing algorithms,
 * including time conversions, distance calculations, nearest-stop lookup,
 * and post-processing of route steps.
 */
public class RoutingUtils {

    private static final double WALKING_SPEED_KMPH = 5.0;
    private static final double WALKING_SPEED_M_PER_MIN = (WALKING_SPEED_KMPH * 1000) / 60.0;
    private static final int MINUTES_PER_DAY = 24 * 60;
    private static Map<String, Stop> stopMap = new HashMap<>();

    /**
     * Finds the nearest stop to the given coordinate using a simple linear search.
     *
     * @param stops list of all stops to search
     * @param lat   target latitude
     * @param lon   target longitude
     * @return the Stop closest to (lat, lon)
     */
    public static Stop findNearestStop(List<Stop> stops, double lat, double lon) {
        Stop nearest = null;
        double bestDistance = Double.MAX_VALUE;
        for (Stop stop : stops) {
            double dLat = lat - stop.getStopLat();
            double dLon = lon - stop.getStopLon();
            double distanceSq = dLat * dLat + dLon * dLon;
            if (distanceSq < bestDistance) {
                bestDistance = distanceSq;
                nearest = stop;
            }
        }
        return nearest;
    }

    /**
     * Aligns a LocalTime to absolute minutes based on a reference current time.
     * Rolls to the next day if needed.
     *
     * @param currentAbsMinutes the current absolute time in minutes.
     * @param candidate         the candidate LocalTime.
     * @return absolute minute value aligned with the candidate time.
     */
    public static int alignToAbsoluteMinutes(int currentAbsMinutes, LocalTime candidate) {
        int aligned = currentAbsMinutes - (currentAbsMinutes % MINUTES_PER_DAY) + toMinutes(candidate);
        if (aligned < currentAbsMinutes)
            aligned += MINUTES_PER_DAY;
        return aligned;
    }

    /**
     * Converts LocalTime to minutes since midnight.
     *
     * @param t the LocalTime object.
     * @return the total minutes since midnight (00:00).
     */
    public static int toMinutes(LocalTime t) {
        return t.toSecondOfDay() / 60;
    }

    /**
     * Converts a time string in "HH:mm" format to minutes since midnight.
     *
     * @param timeStr time in "HH:mm" format.
     * @return minutes since midnight.
     */
    public static int timeStringToMinutes(String timeStr) {
        String[] parts = timeStr.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
    }

    /**
     * Converts absolute minutes back to a LocalTime object.
     *
     * @param totalMinutes absolute minutes.
     * @return LocalTime representing the same time.
     */
    public static LocalTime minutesToLocalTime(int totalMinutes) {
        int dayMinutes = Math.floorMod(totalMinutes, MINUTES_PER_DAY);
        return LocalTime.of(dayMinutes / 60, dayMinutes % 60);
    }

    /**
     * Great-circle distance between two latitude/longitude pairs, in metres.
     *
     * @param lat1 Latitude of the first point.
     * @param lon1 Longitude of the first point.
     * @param lat2 Latitude of the second point.
     * @param lon2 Longitude of the second point.
     * @return Distance in meters.
     */
    public static double distanceMeters(double lat1, double lon1,
            double lat2, double lon2) {
        // Earth radius in metres
        final double R = 6_371_000;
        double φ1 = Math.toRadians(lat1);
        double φ2 = Math.toRadians(lat2);
        double Δφ = Math.toRadians(lat2 - lat1);
        double Δλ = Math.toRadians(lon2 - lon1);

        double a = Math.sin(Δφ / 2) * Math.sin(Δφ / 2) +
                Math.cos(φ1) * Math.cos(φ2) *
                        Math.sin(Δλ / 2) * Math.sin(Δλ / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * Calculates the approximate great-circle distance between two stops using the
     * haversine formula.
     *
     * @param a the first Stop.
     * @param b the second Stop.
     * @return the distance in meters.
     */
    public static double distanceMeters(Stop a, Stop b) {
        return distanceMeters(a.getStopLat(), a.getStopLon(), b.getStopLat(), b.getStopLon());
    }

    /**
     * Adjusts the route by ensuring it starts at the requested departure time and
     * ends exactly at the given destination.
     * Adds a zero-duration walk step at the beginning if needed, and a final walk
     * to the destination if necessary.
     *
     * @param routeSteps    the original list of steps
     * @param departureTime the requested departure time in "HH:mm"
     * @param startLat      starting latitude
     * @param startLon      starting longitude
     * @param endLat        ending latitude
     * @param endLon        ending longitude
     * @return a new adjusted list of route steps
     */
    public static List<Map<String, Object>> adjustRouteEndpoints(
            List<Map<String, Object>> routeSteps,
            String departureTime,
            double startLat, double startLon,
            double endLat, double endLon) {

        List<Map<String, Object>> adjusted = new ArrayList<>(routeSteps);

        // Prepend a 0-minute walk if the algorithm didn’t start exactly at
        // departureTime

        if (!adjusted.isEmpty()) {
            Map<String, Object> first = adjusted.get(0);
            String firstTime = (String) first.get("startTime");
            if (!firstTime.equals(departureTime)) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("mode", "walk");
                entry.put("startTime", departureTime);
                entry.put("duration", 0);
                entry.put("to", Map.of("lat", startLat, "lon", startLon));
                adjusted.add(0, entry);
            }

            // Append a final walk if the last stop ≠ dest
            Map<String, Object> last = adjusted.get(adjusted.size() - 1);
            double latLast = (double) ((Map<?, ?>) last.get("to")).get("lat");
            double lonLast = (double) ((Map<?, ?>) last.get("to")).get("lon");

            double endDist = distanceMeters(latLast, lonLast, endLat, endLon);
            if (endDist > 0) {
                int departMin = timeStringToMinutes((String) last.get("startTime"))
                        + (int) last.get("duration");
                String departure = String.format("%02d:%02d",
                        (departMin / 60) % 24, departMin % 60);

                int walkMins = (int) Math.round(endDist / WALKING_SPEED_M_PER_MIN);

                Map<String, Object> finalWalk = new HashMap<>();
                finalWalk.put("mode", "walk");
                finalWalk.put("to", Map.of("lat", endLat, "lon", endLon));
                finalWalk.put("startTime", departure);
                finalWalk.put("duration", walkMins);

                adjusted.add(finalWalk);
            }
        }
        return adjusted;
    }

    public static List<Map<String, Object>> normaliseWalkDurations(
            List<Map<String, Object>> steps,
            String departureTime,
            double startLat, double startLon) {

        double prevLat = startLat;
        double prevLon = startLon;
        int clock = timeStringToMinutes(departureTime);

        for (Map<String, Object> step : steps) {
            // startTime
            step.put("startTime", String.format("%02d:%02d",
                    (clock / 60) % 24, clock % 60));

            @SuppressWarnings("unchecked")
            Map<String, Object> to = (Map<String, Object>) step.get("to");
            double lat = (double) to.get("lat");
            double lon = (double) to.get("lon");

            if ("walk".equals(step.get("mode"))) {
                double dist = distanceMeters(prevLat, prevLon, lat, lon);
                int mins = Math.max(1,
                        (int) Math.round(dist / WALKING_SPEED_M_PER_MIN));
                step.put("duration", mins);
            }

            clock += (int) step.get("duration");
            prevLat = lat;
            prevLon = lon;
        }

        return steps;
    }

    /**
     * Merges consecutive steps in the route that are of the same type (walk or
     * ride).
     * Preserves start time and updates duration and destination.
     *
     * @param raw the raw list of steps.
     * @return a compacted list of steps.
     */
    public static List<Map<String, Object>> compact(List<Map<String, Object>> steps) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (Map<String, Object> step : steps) {
            if (out.isEmpty()) {
                out.add(step);
                continue;
            }

            Map<String, Object> last = out.get(out.size() - 1);
            String mode = (String) step.get("mode");
            String lastMode = (String) last.get("mode");

            boolean mergeWalk = "walk".equals(mode) && mode.equals(lastMode);
            boolean mergeRide = "ride".equals(mode) && mode.equals(lastMode)
                    && Objects.equals(step.get("route"), last.get("route"));

            if (mergeWalk || mergeRide) {
                int newDur = (int) last.get("duration") + (int) step.get("duration");
                last.put("duration", newDur);
                last.put("to", step.get("to"));
                if ("ride".equals(mode)) {
                    last.put("stop", step.get("stop"));
                }
            } else {
                out.add(step);
            }
        }

        return out;
    }

    /**
     * Reconstructs a list of route steps from the end State back to the start.
     *
     * @param finalState goal State containing backpointers
     * @return ordered list of route steps
     */
    public static List<Map<String, Object>> reconstructPath(State finalState) {
        List<Map<String, Object>> path = new ArrayList<>();
        State current = finalState;
        while (current != null && current.prev != null) {
            path.add(0, current.toRouteStep());
            current = current.prev;
        }
        return path;
    }

    /**
     * Retrieves route data for a given graph edge.
     *
     * @param graph routing graph instance
     * @param edge  graph edge representing a transit segment
     * @return RouteInfo for the edge
     */
    public static RouteInfo getRouteInfo(Graph graph, Edge edge) {
        return graph.getRouteInfo(edge);
    }

    /**
     * Finds a stop object by its stop ID.
     *
     * @param stops  list of stops
     * @param stopID the ID of the stop to search for.
     * @return the Stop object or null if not found.
     */
    public static Stop findStopById(List<Stop> stops, String stopID) {
        // TODO - I HAVE CHANGED THE METHOD HERE TO BE READING FOR A MAP FOR FASTER
        // SEARCH
        if (stopMap.isEmpty()) {
            for (Stop stop : stops) {
                stopMap.put(stop.getStopID(), stop);
            }
        }
        Stop neighbor = stopMap.get(stopID);
        if (neighbor != null) {
            return neighbor;
        }

        // for (Stop s : stops) {
        // if (s.getStopID().equals(stopID)) {
        // return s;
        // }
        // }
        return null;
    }
}
