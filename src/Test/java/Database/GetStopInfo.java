package Database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import Objects.GTFSObj.Stop;
/**
 * This class test the getstop location query based on the sample gtfs file
 */
public class GetStopInfo {
    private Queries queries;
    /**
     * Prepares a test database from sample GTFS data.
     */
    @BeforeEach
    void setUp() {
        String gtfsPath = "src/test/resources/sampledata.zip";
        var converter = new GtfsToSQLite(gtfsPath);
        queries = new Queries(converter.getDBPath());
    }
    /**
     * Validates that getStopLocation returns correct Stop properties.
     */
    @Test
    void testGetStopInfo() {
        String StopID = "S3";
        var stop = new Stop(StopID,"Liberty St",40.7049,74.0132);
        assertEquals(stop.getStopID(), queries.getStopLocation(StopID).getStopID());
        assertEquals(stop.getStopLat(), queries.getStopLocation(StopID).getStopLat());
        assertEquals(stop.getStopLon(), queries.getStopLocation(StopID).getStopLon());
        assertEquals(stop.getStopName(), queries.getStopLocation(StopID).getStopName());
    }
}
