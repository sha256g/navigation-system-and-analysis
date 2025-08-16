package GUI.Heat;

import org.jxmapviewer.viewer.GeoPosition;

/**
 * Represents a point on the map with associated heat intensity.
 */
public class HeatPoint {
    GeoPosition position;
    double heat;

    /**
     * Constructs a heat point with given position and intensity.
     *
     * @param position geographic location
     * @param heat heat intensity value
     */
    public HeatPoint(GeoPosition position, double heat) {
        this.position = position;
        this.heat = heat;
    }
}
