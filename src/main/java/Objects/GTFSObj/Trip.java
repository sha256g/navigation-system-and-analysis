package Objects.GTFSObj;

/**
 * This class handles the Trip Object
 */
public class Trip {
    private String routeID;
    private String serviceID;
    private String tripID;
    private String shapeID;
    private String tripHeadsign;
    private int directionID;

    /**
     * Constructor to initialize the Trip's info
     * case 1: Given the following info
     * 
     * @param routeID
     * @param serviceID
     * @param tripID
     * @param shapeID
     * @param tripHeadsign
     * @param directionID
     */
    public Trip(String routeID, String serviceID, String tripID, String shapeID, String tripHeadsign, int directionID) {
        this.routeID = routeID;
        this.serviceID = serviceID;
        this.tripID = tripID;
        this.shapeID = shapeID;
        this.tripHeadsign = tripHeadsign;
        this.directionID = directionID;
    }

    /**
     * Constructor to intialize the Trip's info
     * case 2
     * 
     * @param routeID
     * @param serviceID
     * @param tripID
     * @param shapeID
     */
    public Trip(String routeID, String serviceID, String tripID, String shapeID) {
        this.routeID = routeID;
        this.serviceID = serviceID;
        this.tripID = tripID;
        this.shapeID = shapeID;
    }

    /** @return direction code for this trip */
    public int getDirectionID() {
        return directionID;
    }

    /** @return associated route identifier */
    public String getRouteID() {
        return routeID;
    }

    /** @return service schedule identifier */
    public String getServiceID() {
        return serviceID;
    }

    /** @return headsign text displayed for this trip */
    public String getTripHeadsign() {
        return tripHeadsign;
    }

    /** @return unique trip identifier */
    public String getTripID() {
        return tripID;
    }

    /** @return shape identifier used for mapping the trip path */
    public String getShapeID() {
        return shapeID;
    }
}
