package Objects.GTFSObj;

import java.time.LocalTime;

/**
 * This class handles the Stop Times info
 */
public class StopTimes {
    private String tripID;
    private LocalTime arrivalTime;
    private LocalTime departureTime;
    private String stopId;
    private int stopSequence;

    /**
     * Constructor to initialize the stops times info
     * 
     * @param tripID
     * @param arrivalTime
     * @param departureTime
     * @param stopId
     * @param stopSequence
     */
    public StopTimes(String tripID, LocalTime arrivalTime, LocalTime departureTime, String stopId, int stopSequence) {
        this.tripID = tripID;
        this.arrivalTime = arrivalTime;
        this.departureTime = departureTime;
        this.stopId = stopId;
        this.stopSequence = stopSequence;
    }

    /**
     * @return scheduled arrival time at this stop
     */
    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    /**
     * @return scheduled departure time from this stop
     */
    public LocalTime getDepartureTime() {
        return departureTime;
    }

    /**
     * @return sequence order of this stop in the trip
     */
    public int getStopSequence() {
        return stopSequence;
    }

    /**
     * @return identifier of the stop
     */
    public String getStopId() {
        return stopId;
    }

    /**
     * @return identifier of the trip
     */
    public String getTripID() {
        return tripID;
    }

    /**
     * This method sets the new arrival and departure time
     * 
     * @param arrivalTime
     */
    public void setTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
        this.departureTime = arrivalTime;
    }
}
