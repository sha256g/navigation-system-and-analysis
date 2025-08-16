package GUI.Heat;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.Painter;
import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Draws a heatmap overlay on a JXMapViewer based on node connectivity.
 */
public class HeatMapPainter implements Painter<JXMapViewer> {

    private final List<HeatPoint> heatPoints = new ArrayList<>();

    /**
     * Initializes painter by building heat intensity points from graph nodes.
     */
    public HeatMapPainter(Map<GeoPosition, Double> timeMap) {
        buildHeatPoints(timeMap);
    }

    /**
     * Computes heat intensity for each node, scaled by max degree.
     *
     * @param nodes map of node IDs to Node objects
     */
    private void buildHeatPoints(Map<GeoPosition, Double> nodes) {
        for (Map.Entry<GeoPosition, Double> entry : nodes.entrySet()) {
            GeoPosition center = entry.getKey();
            double intensity = entry.getValue();
            GeoPosition pos = new GeoPosition(center.getLatitude(), center.getLongitude());
            heatPoints.add(new HeatPoint(pos, intensity));
        }
    }

    /**
     * Renders heat circles on the map for each heat point.
     *
     * @param g   Graphics2D context
     * @param map map viewer instance
     * @param w   canvas width
     * @param h   canvas height
     */
    @Override
    public void paint(Graphics2D g, JXMapViewer map, int w, int h) {
        Rectangle viewportBounds = map.getViewportBounds();
        for (HeatPoint hp : heatPoints) {
            Point2D pt = map.getTileFactory().geoToPixel(hp.position, map.getZoom());
            int x = (int) (pt.getX() - viewportBounds.getX());
            int y = (int) (pt.getY() - viewportBounds.getY());
            drawHeatCircle(g, x, y, hp.heat);
        }
    }

    /**
     * Draws a blurred, color-gradient heat circle at the given pixel location.
     *
     * @param g         Graphics2D context
     * @param x         x-coordinate on viewport
     * @param y         y-coordinate on viewport
     * @param intensity normalized heat value [0.0,1.0]
     */
    private void drawHeatCircle(Graphics2D g, int x, int y, double intensity) {
        // radius scaled by intensity
        int maxRadius = 20 + (int) (30 * intensity); //to change sizes depending on the intensity - high, very far, very big. low - very close and small

        // glow effect
        Color glowColor = new Color(1.0f, 1.0f, 0.5f, 0.3f);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
        g.setPaint(glowColor);
        g.fillOval(x - maxRadius, y - maxRadius, 2 * maxRadius, 2 * maxRadius);

        // blurred heat effect
        int steps = 10;
        for (int i = steps; i > 0; i--) {
            float stepIntensity = (float) (intensity * (i / (float) steps) * 0.4f);
            Color stepColor = getHeatColor(intensity);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, stepIntensity));
            int radius = maxRadius * i / steps;
            g.setPaint(stepColor);
            g.fillOval(x - radius, y - radius, 2 * radius, 2 * radius);
        }

        // core
        Color coreColor = getHeatColor(intensity);
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
        int coreRadius = maxRadius / 3;
        g.setPaint(coreColor);
        g.fillOval(x - coreRadius, y - coreRadius, 2 * coreRadius, 2 * coreRadius);
    }

    /**
     * Maps heat intensity [0,1] to a color gradient (blue, green, yellow ,red).
     */
    private Color getHeatColor(double intensity) {
        float hue = (float) (0.66 - intensity * 0.66); // 0.66 = blue, 0.0 = red
        return Color.getHSBColor(hue, 1.0f, 1.0f);
    }

}
