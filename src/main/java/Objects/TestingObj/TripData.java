package Objects.TestingObj;

import java.util.List;

/**
 * holds data about a specific decoded trip - only the list of stops, total
 * duration and distance
 */
public class TripData {
    List<String> stops;
    double totalDuration;
    double totalDistance;

    /**
     * @param stops         the list of stops in this trip
     * @param totalDuration the total duration of this trip
     * @param totalDistance the total distance of this trip
     */
    public TripData(List<String> stops, double totalDuration, double totalDistance) {
        this.stops = stops;
        this.totalDuration = totalDuration;
        this.totalDistance = totalDistance;
    }

    /**
     * a getter for the stops
     * 
     * @return a list of the stops in this trip
     */
    public List<String> getStops() {
        return stops;
    }

    /**
     * the getter of the total duration
     * 
     * @return the total duration for this trip
     */
    public double getTotalDuration() {
        return totalDuration;
    }

    /**
     * the getter of the total distance of this trip
     * 
     * @return the total distance of this trip
     */
    public double getTotalDistance() {
        return totalDistance;
    }

}
