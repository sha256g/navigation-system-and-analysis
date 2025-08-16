package Testings;

import Objects.TestingObj.DensityCell;
import Objects.TestingObj.POI;
import org.jxmapviewer.viewer.GeoPosition;

import java.util.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

/**
 * creates a weighted grid based on a 1x1 km population density grid
 */
public class WeightedGrid {
    private List<POI> POIs;
    private List<DensityCell> DensityGrid;
    private Map<GeoPosition, Double> grid;// every cell has a weight and a geoposition
    private List<GeoPosition> sack;
    private Random random = new Random();
    private double alpha = 0.3;
    private double beta = 0.7;
    private static final String POI_CSV_PATH = "src/main/resources/bucharestData/bucharest_pois.csv";
    private static final String DENSITY_CSV_PATH = "src/main/resources/bucharestData/filtered_bucharest_area3.csv";

    public WeightedGrid() {
        POIs = new ArrayList<>();
        DensityGrid = new ArrayList<>();
        initializePOIs();
        initializeDensityGrid();
        createGrid();
        buildSack();
    }

    /**
     * This method initializes the grid with POIs
     */
    private void initializePOIs() {
        try (BufferedReader br = new BufferedReader(new FileReader(POI_CSV_PATH))) {
            String line = br.readLine(); // skip header
            if (line == null) {
                System.err.println("[WeightedGrid] POI CSV is empty or missing header: " + POI_CSV_PATH);
                return;
            }
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 4)
                    continue;
                double latitude = Double.parseDouble(parts[0]);
                double longitude = Double.parseDouble(parts[1]);
                String type = parts[2];
                double weightDouble = Double.parseDouble(parts[3]);
                int weight = (int) Math.round(weightDouble);
                POI poi = new POI(latitude, longitude, type, weight);
                POIs.add(poi);
            }
        } catch (IOException e) {
            System.err.println("[WeightedGrid] Error reading POI CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * This method initializes the grid with the population densities
     */
    private void initializeDensityGrid() {
        try (BufferedReader br = new BufferedReader(new FileReader(DENSITY_CSV_PATH))) {
            String line = br.readLine(); // skip header
            if (line == null) {
                System.err.println("[WeightedGrid] Density CSV is empty or missing header: " + DENSITY_CSV_PATH);
                return;
            }
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3)
                    continue;
                double latCenter = Double.parseDouble(parts[0]);
                double lonCenter = Double.parseDouble(parts[1]);
                int totalPop = Integer.parseInt(parts[2]);
                DensityCell cell = new DensityCell(latCenter, lonCenter, totalPop);
                DensityGrid.add(cell);
            }
        } catch (IOException e) {
            System.err.println("[WeightedGrid] Error reading Density CSV: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * This methods creates the grid
     */
    private void createGrid() {
        // divide bucharest region into a grid of 250x250 meter cells and calculate the
        // center point as the geoposition for this cell
        // calculate the corresponding weight for each cell

        grid = new HashMap<>();
        int subdivisions = 4;
        double subCellSize = 250.0;

        double maxPopDensity = 1.0;
        double maxPoiSumWeight = 1.0;

        for (DensityCell cell : DensityGrid) {
            double parentLat = cell.getlatCenter();
            double parentLon = cell.getlonCenter();
            double totalPopulation = cell.getTotalpop();
            double popDensityPerSubCell = totalPopulation / (subdivisions * subdivisions);

            // Convert subCellSize meters to degrees for latitude and longitude
            double subCellSizeLatDegrees = subCellSize / 111000.0;
            double subCellSizeLonDegrees = subCellSize / (111000.0 * Math.cos(Math.toRadians(parentLat)));

            double parentCellSizeLatDegrees = subCellSizeLatDegrees * subdivisions;
            double parentCellSizeLonDegrees = subCellSizeLonDegrees * subdivisions;

            // Start at top-left corner of the parent cell (north-west)
            double startLat = parentLat - (parentCellSizeLatDegrees / 2);
            double startLon = parentLon - (parentCellSizeLonDegrees / 2);

            for (int i = 0; i < subdivisions; i++) {
                for (int j = 0; j < subdivisions; j++) {
                    double centerLat = startLat + (i + 0.5) * subCellSizeLatDegrees;
                    double centerLon = startLon + (j + 0.5) * subCellSizeLonDegrees;
                    GeoPosition geoPos = new GeoPosition(centerLat, centerLon);

                    // Sum POI weights in this sub-cell
                    double poiSumWeight = 0.0;
                    for (POI poi : POIs) {
                        if (poi.isInside(
                                centerLat - subCellSizeLatDegrees / 2,
                                centerLon - subCellSizeLonDegrees / 2,
                                centerLat + subCellSizeLatDegrees / 2,
                                centerLon + subCellSizeLonDegrees / 2)) {
                            poiSumWeight += poi.getWeight();
                        }
                    }
                    if (popDensityPerSubCell > maxPopDensity) {
                        maxPopDensity = popDensityPerSubCell;
                    }
                    if (poiSumWeight > maxPoiSumWeight) {
                        maxPoiSumWeight = poiSumWeight;
                    }

                    // combine weights as proportion - give more credit to the pois, since a place
                    // with a lot of pois is a hotter attraction then a place with higher density
                    double propPopDensity = popDensityPerSubCell / maxPopDensity;
                    double propPoiSumWeight = poiSumWeight / maxPoiSumWeight;
                    double finalWeight = (propPopDensity * alpha) + (propPoiSumWeight * beta);

                    grid.put(geoPos, finalWeight);
                }
            }
        }

        // Normalize - basically get a weight between 0-1
        double totalWeight = grid.values().stream().mapToDouble(Double::doubleValue).sum();
        if (totalWeight > 0) {
            for (Map.Entry<GeoPosition, Double> entry : grid.entrySet()) {
                entry.setValue(entry.getValue() / totalWeight);
            }
        }
    }

    private void buildSack() {
        sack = new ArrayList<>();
        int scaleFactor = 100000; // CAN INCREASE FOR HIGHER ACCURACY

        for (Map.Entry<GeoPosition, Double> entry : grid.entrySet()) {
            int count = (int) Math.round(entry.getValue() * scaleFactor);
            for (int i = 0; i < count; i++) {
                sack.add(entry.getKey());
            }
        }

        if (sack.isEmpty()) {
            throw new RuntimeException("Sack is empty");
        }
    }

    /**
     * Getter for a random weighted POI
     * 
     * @return geo position of a POI
     */
    public GeoPosition getRandomWeightedPoint() {
        GeoPosition selectedCell = getRandomCell();
        return getRandomPointInCell(selectedCell);
    }

    /**
     * Getter for a random cell
     * 
     * @return geo position
     */
    private GeoPosition getRandomCell() {
        int index = random.nextInt(sack.size());
        return sack.get(index);
    }

    /**
     * Getter for a random point inside a cell
     * 
     * @param cellCenter
     * @return geo position
     */
    private GeoPosition getRandomPointInCell(GeoPosition cellCenter) {
        double centerLat = cellCenter.getLatitude();
        double centerLon = cellCenter.getLongitude();

        // Cell half size in meters (assuming cell size is 250m)
        double halfCellSizeMeters = 125.0;

        // Convert meter offset to degrees latitude
        double latOffsetDegrees = halfCellSizeMeters / 111000.0;

        // Convert meter offset to degrees longitude (adjusted by latitude)
        double lonOffsetDegrees = halfCellSizeMeters / (111000.0 * Math.cos(Math.toRadians(centerLat)));

        // Random offset between -halfCellSize and +halfCellSize converted to degrees
        double randomLatOffset = (Math.random() * 2 - 1) * latOffsetDegrees;
        double randomLonOffset = (Math.random() * 2 - 1) * lonOffsetDegrees;

        double newLat = centerLat + randomLatOffset;
        double newLon = centerLon + randomLonOffset;

        return new GeoPosition(newLat, newLon);
    }

}