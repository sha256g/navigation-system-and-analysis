package GUI.Routing;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.List;

/**
 * Route painter object - creates a painter that displays the waypoints on the
 * route and the route itself.
 */
public class RoutePainter implements Painter<JXMapViewer> {
    /** The list of final points of the route */
    private final List<GeoPosition> track;

    /**
     * @param track list of GeoPositions representing the route to draw
     */
    public RoutePainter(List<GeoPosition> track) {
        this.track = track;
    }

    /**
     * Paints the route on the map viewer using a red polyline.
     *
     * @param g      Graphics2D context to draw on
     * @param map    map viewer instance for coordinate conversion
     * @param width  width of the drawing area (unused)
     * @param height height of the drawing area (unused)
     */
    @Override
    public void paint(Graphics2D g, JXMapViewer map, int width, int height) {
        if (track.isEmpty())
            return;
        g = (Graphics2D) g.create();
        g.setColor(Color.RED); // Route color
        g.setStroke(new BasicStroke(3)); // Route thickness

        Path2D path = new Path2D.Double();
        boolean first = true;

        for (GeoPosition geoPos : track) {
            Point2D pt = map.convertGeoPositionToPoint(geoPos);
            if (first) {
                path.moveTo(pt.getX(), pt.getY());
                first = false;
            } else {
                path.lineTo(pt.getX(), pt.getY());
            }
        }

        g.draw(path);
        g.dispose();
    }
}
