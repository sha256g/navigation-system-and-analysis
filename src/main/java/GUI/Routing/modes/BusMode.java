package GUI.Routing.modes;

import Algorithms.RoutingEngine;
import GUI.Pages.MapDisplay;
import GUI.Search.Addresses.Address;
import GUI.Search.GeoDecoder;
import GUI.Settings.DirectionsPanel;
import org.jxmapviewer.viewer.DefaultWaypoint;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import java.io.IOException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * This class handles routing for the Bus Mode.
 */
public class BusMode implements RouteMode {
    /** Variable holding reference to the mapDisplay. */
    private MapDisplay mapDisplay;
    /** Variable holding reference to the list of waypoints. */
    private List<Waypoint> waypoints;
    /**
     * Variables holding the geopostions entered inside the "from" and "to"
     * textfields respectively.
     */
    private GeoPosition from;
    private GeoPosition to;
    /** Variables holding reference to outputted route set of waypoints. */
    private List<Waypoint> routeWaypoints = new ArrayList<>();
    /** Variables containing the routing directions */
    private StringBuilder directions = new StringBuilder();
    private final GeoDecoder geoDecoder = new GeoDecoder();

    /**
     * Constructor to initializes the mapDisplay and waypoints.
     * 
     * @param mapDisplay
     */
    public BusMode(MapDisplay mapDisplay) {
        this.mapDisplay = mapDisplay;
        this.waypoints = mapDisplay.getWaypoints();
    }

    /**
     * Calculates the route and displays it between the waypoints.
     * 
     * @param startTime
     * @throws IOException
     */
    public void calculateRoute(Time startTime) throws IOException {
        RoutingEngine routingEngine = new RoutingEngine();
        List<Map<String, Object>> fullRoute = new ArrayList<>();

        Time currentTime = startTime;

        for (int i = 0; i < waypoints.size() - 1; i++) {
            from = waypoints.get(i).getPosition();
            to = waypoints.get(i + 1).getPosition();

            // Call routing with updated time
            List<Map<String, Object>> partialRoute = routingEngine.dataFromGui(from, to, String.valueOf(currentTime));
            fullRoute.addAll(partialRoute);

            // Calculate the total duration of this leg and update time
            for (Map<String, Object> step : partialRoute) {
                int duration = ((Number) step.get("duration")).intValue(); // in minutes
                currentTime = new Time(currentTime.getTime() + duration * 60 * 1000L); // convert to ms
            }
        }
        routeWaypoints.add(waypoints.get(0));
        Map<String, Object> wrappedResponse = Map.of("ok", fullRoute);
        translateRoute(wrappedResponse);

        mapDisplay.showRoute(routeWaypoints);
        DirectionsPanel.setDescription(directions.toString());
    }

    /**
     * This method writes the routing descriptions.
     *
     * @param response
     */
    private void translateRoute(Map<String, Object> response) {
        List<Map<String, Object>> route = (List<Map<String, Object>>) response.get("ok");

        for (Map<String, Object> step : route) {
            String mode = (String) step.get("mode");
            String startTime = (String) step.get("startTime");
            int duration = ((Number) step.get("duration")).intValue();

            Map<String, Object> toMap = (Map<String, Object>) step.get("to");
            double lat = ((Number) toMap.get("lat")).doubleValue();
            double lon = ((Number) toMap.get("lon")).doubleValue();

            GeoPosition position = new GeoPosition(lat, lon);
            Address address = geoDecoder.coordToAddress(position);
            String addressString;

            if (address != null && address.street != null) {
                addressString = address.street + " " + address.houseNumber;
            } else {
                addressString = String.format("(%.6f, %.6f)", position.getLatitude(), position.getLongitude());
            }
            routeWaypoints.add(new DefaultWaypoint(position));

            switch (mode) {
                case "walk":
                    directions.append("🚶 Walk for ").append(duration).append(" minutes\n")
                            .append("   Start Time: ").append(startTime).append("\n")
                            .append("   Destination: ").append(addressString).append("\n\n");
                    break;
                case "ride":
                    Map<String, Object> routeInfo = (Map<String, Object>) step.get("route");
                    String shortName = (String) routeInfo.getOrDefault("shortName", "");
                    String headSign = (String) routeInfo.getOrDefault("headSign", "");
                    String operator = (String) routeInfo.getOrDefault("operator", "");
                    String stop = (String) step.getOrDefault("stop", "");

                    directions.append("🚌 Ride Route ").append(shortName.isEmpty() ? "(unknown)" : shortName)
                            .append(" toward ").append(headSign.isEmpty() ? "(unknown destination)" : headSign)
                            .append("\n")
                            .append("   Operator: ").append(operator.isEmpty() ? "N/A" : operator).append("\n")
                            .append("   Start Time: ").append(startTime).append("\n")
                            .append("   Stop: ").append(stop).append("\n")
                            .append("   Duration: ").append(duration).append(" minutes\n")
                            .append("   Location: ").append(addressString).append("\n\n");
                    break;
                default:
                    directions.append("⚠️ Unknown mode: ").append(mode).append("\n\n");
            }
        }
    }
}
