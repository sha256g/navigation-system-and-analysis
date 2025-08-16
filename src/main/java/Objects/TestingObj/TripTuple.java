package Objects.TestingObj;

import org.jxmapviewer.viewer.GeoPosition;

import java.sql.Time;

/**
 * This class represent a Trips' tuple
 */
public class TripTuple {
    private GeoPosition start;
    private GeoPosition end;
    private Time depTime;

    /**
     * Constructor to initialize the trip's tuple coordinates
     * 
     * @param start
     * @param end
     * @param depTime
     */
    public TripTuple(GeoPosition start, GeoPosition end, Time depTime) {
        this.start = start;
        this.end = end;
        this.depTime = depTime;
    }

    /**
     * Getter for the Trip's starting position
     * 
     * @return starting geoposition
     */
    public GeoPosition getStart() {
        return start;
    }

    /**
     * Getter for the Trip's ending position
     * 
     * @return ending geoposition
     */
    public GeoPosition getEnd() {
        return end;
    }

    /**
     * Getter for the Trip's departure time
     * 
     * @return departure time
     */
    public Time getDepTime() {
        return depTime;
    }
}