package GUI.Routing;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.*;
import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

public class RoutePaintManager {
    /** Variable holding a reference to the map */
    private final JXMapViewer mapViewer;
    /** Variable holding reference to the waypoints */
    private final List<Waypoint> waypoints;

    /**
     * Constructor initializes the map and waypoints objects.
     *
     * @param mapViewer
     * @param waypoints
     */
    public RoutePaintManager(JXMapViewer mapViewer, List<Waypoint> waypoints) {
        this.mapViewer = mapViewer;
        this.waypoints = waypoints;
    }

    /**
     * This method creates painters based on the waypoints.
     *
     * @return the geopositions and waypoints to be painted in order in the form of
     *         a compound painter.
     */
    public CompoundPainter<JXMapViewer> getRoutePainter() {
        // Create a WaypointPainter for the waypoints
        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(new HashSet<>(waypoints));

        // Extract GeoPositions from waypoints to create a route
        List<GeoPosition> routePositions = waypoints.stream()
                .map(Waypoint::getPosition)
                .collect(Collectors.toList());

        // Create a RoutePainter for the path
        RoutePainter routePainter = new RoutePainter(routePositions);

        // Combine both painters into a CompoundPainter
        return new CompoundPainter<>(waypointPainter, routePainter);
    }
}
