package GUI.Heat;

import org.jxmapviewer.viewer.GeoPosition;

import java.util.ArrayList;
import java.util.List;

/**
 * creates a grid points within the bounds of bucharest depending on the size of the grid
 */
public class HeatGridGenerator {
    private final double minLat = 44.30;
    private final double maxLat = 44.60;
    private final double minLon = 25.90;
    private final double maxLon = 26.30;
    private int gridSize;

    /**
     * @param gridSize the size of the desired grid (i.e NxN - N is the size)
     */
    public HeatGridGenerator(int gridSize) {
        this.gridSize = gridSize;
    }

    /**
     * creates the points of the cells in the grid
     * @return the list of points
     */
    public List<GeoPosition> generateGridCenters() {
        List<GeoPosition> centers = new ArrayList<>();

        double latStep = (maxLat - minLat) / gridSize;
        double lonStep = (maxLon - minLon) / gridSize;

        for (int row = 0; row < gridSize; row++) {
            double cellMinLat = minLat + row * latStep;
            double cellMaxLat = cellMinLat + latStep;
            double centerLat = (cellMinLat + cellMaxLat) / 2.0;

            for (int col = 0; col < gridSize; col++) {
                double cellMinLon = minLon + col * lonStep;
                double cellMaxLon = cellMinLon + lonStep;
                double centerLon = (cellMinLon + cellMaxLon) / 2.0;

                centers.add(new GeoPosition(centerLat, centerLon));
            }
        }

        return centers;
    }
}
