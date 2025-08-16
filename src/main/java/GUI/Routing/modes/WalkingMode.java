package GUI.Routing.modes;

import GUI.Pages.MapDisplay;
import GUI.Settings.DirectionsPanel;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.Waypoint;
import java.sql.Time;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * This class handles the routing for the walking mode.
 */
public class WalkingMode implements RouteMode {
    /** Variables holding reference to the mapDisplay and waypoints */
    MapDisplay mapDisplay;
    List<Waypoint> waypoints;

    /**
     * Constructor initializes the mapDsiplay and waypoints
     *
     * @param mapDisplay
     */
    public WalkingMode(MapDisplay mapDisplay) {
        this.mapDisplay = mapDisplay;
        this.waypoints = mapDisplay.getWaypoints();
    }

    /**
     * This method calculates the route and displays it between the waypoints.
     * 
     * @param time
     */
    public void calculateRoute(Time time) {
        double distance = calculateDistance(waypoints.get(0).getPosition(), waypoints.get(1).getPosition());
        double timeToWalk = distance / 5.0;
        // Convert java.sql.Time to LocalTime
        LocalTime startTime = time.toLocalTime();
        long minutesToWalk = (long) (timeToWalk * 60);
        LocalTime arrivalTime = startTime.plusMinutes(minutesToWalk);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String output = String.format(
                "Distance: %.2f km%nStart time: %s%nEstimated arrival: %s",
                distance,
                formatter.format(startTime),
                formatter.format(arrivalTime));
        DirectionsPanel.setDescription(output);

        mapDisplay.showRoute(waypoints);
    }

    /**
     * This method calculates the distance between two different geo positions.
     * 
     * @param pos1
     * @param pos2
     * @return distance
     */
    private double calculateDistance(GeoPosition pos1, GeoPosition pos2) {
        // Earth radius in km
        final int R = 6371;
        double lat1 = Math.toRadians(pos1.getLatitude());
        double lon1 = Math.toRadians(pos1.getLongitude());
        double lat2 = Math.toRadians(pos2.getLatitude());
        double lon2 = Math.toRadians(pos2.getLongitude());
        double dlat = lat2 - lat1;
        double dlon = lon2 - lon1;
        double a = Math.sin(dlat / 2) * Math.sin(dlat / 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                        Math.sin(dlon / 2) * Math.sin(dlon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
