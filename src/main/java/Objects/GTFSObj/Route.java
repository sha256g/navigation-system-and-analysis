package Objects.GTFSObj;

/**
 * This class handles the Route Object
 */
public class Route {
    private String routeID;
    private String agencyID;
    private String routeShortName;
    private String routeLongName;
    private String routeType;

    /**
     * Constructor to initialize the route's Info.
     * 
     * @param routeID
     * @param agencyID
     * @param routeShortName
     * @param routeLongName
     * @param routeType
     */
    public Route(String routeID, String agencyID, String routeShortName, String routeLongName, String routeType) {
        this.routeID = routeID;
        this.agencyID = agencyID;
        this.routeShortName = routeShortName;
        this.routeLongName = routeLongName;
        this.routeType = routeType;
    }

    /** @return unique route identifier */
    public String getRouteID() {
        return routeID;
    }

    /** @return associated agency or operator ID */
    public String getAgencyID() {
        return agencyID;
    }

    /** @return abbreviated display name of the route */
    public String getRouteShortName() {
        return routeShortName;
    }

    /** @return full descriptive name of the route */
    public String getRouteLongName() {
        return routeLongName;
    }

    /** @return GTFS route type code */
    public String getRouteType() {
        return routeType;
    }
}