package Objects.GTFSObj;

/**
 * This class handles the stop's object
 */
public class Stop {

    private String stopID;
    private String stopName;
    private Double stopLat;
    private Double stopLon;

    /**
     * Constructor to initialize the Stop's information
     * 
     * @param stopID
     * @param stopName
     * @param stopLat
     * @param stopLon
     */
    public Stop(String stopID, String stopName, Double stopLat, Double stopLon) {
        this.stopID = stopID;
        this.stopName = stopName;
        this.stopLat = stopLat;
        this.stopLon = stopLon;
    }

    /**
     * @return unique stop identifier
     */
    public String getStopID() {
        return stopID;
    }

    /**
     * @return display name of the stop
     */
    public String getStopName() {
        return stopName;
    }

    /**
     * @return latitude coordinate of the stop
     */
    public Double getStopLat() {
        return stopLat;
    }

    /**
     * @return longitude coordinate of the stop
     */
    public Double getStopLon() {
        return stopLon;
    }
}
