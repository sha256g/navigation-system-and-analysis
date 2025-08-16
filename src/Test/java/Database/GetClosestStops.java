package Database;

import Objects.GTFSObj.Stop;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

/**
 * This class runs a test to find the closest stop given a set of stops from the sample gtfs file
 */
public class GetClosestStops {
        private Queries queries;

        /**
         * Sets up an in-memory database from sample GTFS data.
         */
        @BeforeEach
        void setUp() {
                String gtfsPath = "src/test/resources/sampledata.zip";
                var converter = new GtfsToSQLite(gtfsPath);
                queries = new Queries(converter.getDBPath());
        }
        /**
         * Verifies that finding closest stops returns exactly three stops.
         */
        @Test
        void testFindClosestStops() {
                double lat = 40.7128;
                double lon = 74.0060;

                List<Stop> stops = queries.findClosestStops(lat, lon);

                assertEquals(3, stops.size());
        }
}