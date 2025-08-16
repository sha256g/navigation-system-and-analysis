package Objects.TestingObj;

/**
 * This class represent a POI object
 */
public class POI {
    private double latitude;
    private double longitude;
    private int weight;

    /**
     * Constructor to initialize the POI's data
     * 
     * @param latitude
     * @param longitude
     * @param name
     * @param weight
     */
    public POI(double latitude, double longitude, String name, int weight) {
        this.latitude = latitude;
        this.longitude = longitude;
        this.weight = weight;
    }

    /**
     * Getter for the POI's latitude
     * 
     * @return latitude
     */
    public double getLatitude() {
        return latitude;
    }

    /**
     * Getter for the POI's longitude
     * 
     * @return longitude
     */
    public double getLongitude() {
        return longitude;
    }

    /**
     * Getter for the POI's weight
     * 
     * @return weight
     */
    public int getWeight() {
        return weight;
    }

    /**
     * 
     * @param minLat
     * @param minLon
     * @param maxLat
     * @param maxLon
     * @return true if the POI is within a cell, false otherwise
     */
    public boolean isInside(double minLat, double minLon, double maxLat, double maxLon) {
        return (latitude >= minLat && latitude < maxLat) && (longitude >= minLon && longitude < maxLon);
    }
}