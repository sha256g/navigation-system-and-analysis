package Database;

import Objects.GTFSObj.Route;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

/**
 * This class runs a test to find the total number of routes in the saple
 * gtfs file
 */
public class GetNumberOfRoutes {
        private Queries queries;

        /**
         * Initializes the database with sample GTFS data before each test.
         */
        @BeforeEach
        void setUp() {
                String gtfsPath = "src/test/resources/sampledata.zip";
                var converter = new GtfsToSQLite(gtfsPath);
                queries = new Queries(converter.getDBPath());
        }
        /**
         * Verifies that the total number of routes equals expected count.
         */
        @Test
        void testFindNumberOfRoutes() {
                List<Route> routes = new ArrayList<>();
                routes = queries.getAllRoutes();
                assertEquals(3, routes.size());
        }
}
