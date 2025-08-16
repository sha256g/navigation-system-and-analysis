package GUI.Routing;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.Waypoint;
import org.jxmapviewer.viewer.WaypointPainter;

import java.util.HashSet;
import java.util.List;

/**
 * Manages waypoint painter.
 */
public class WayPointManager {
    private JXMapViewer mapViewer;
    private List<Waypoint> markers;

    /**
     * Constructor to initialize the mapviwer and markers.
     * 
     * @param mapViewer instance of the map currently being displayed
     * @param markers   list of all existing waypoints
     */
    public WayPointManager(JXMapViewer mapViewer, List<Waypoint> markers) {
        this.mapViewer = mapViewer;
        this.markers = markers;
    }

    /**
     * @return A compound painter of the waypoints
     */
    public CompoundPainter<JXMapViewer> getWaypointPainter() {
        WaypointPainter<Waypoint> waypointPainter = new WaypointPainter<>();
        waypointPainter.setWaypoints(new HashSet<>(markers));
        // translates the waypoint list into a compound painter and returns it
        return new CompoundPainter<>(waypointPainter);
    }

}
