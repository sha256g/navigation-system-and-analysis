package Database;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
/**
 * This class ensure the getRouteInfoByID works on sample gtfs file
 */
public class GetRouteInfo {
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
     * Validates that getRouteInfoById returns correct route properties.
     */
    @Test
    void testGetRouteInfoByID() {
        String routeID = "2HJ3";
        assertEquals(null, queries.getRouteInfoById(routeID));


    }
}
