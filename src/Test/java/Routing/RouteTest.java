package Routing;

import Algorithms.Controller;
import Database.GtfsToSQLite;
import Database.Queries;
import Graph.Graph;
import Objects.GTFSObj.Stop;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

/**
 * This class runs a routing request on the sample gtfs file
 */
public class RouteTest {
        private Controller controller;
        private Queries queries;
        private GtfsToSQLite converter;
        private final String GTFS_PATH = "src/test/resources/sampledata.zip";

        /**
         * Initializes database, graph, and controller before each test.
         */
        @BeforeEach
        void setUp() {
                converter = new GtfsToSQLite(GTFS_PATH);
                queries = new Queries(converter.getDBPath());
                // new Graph(converter.getDBPath());
                List<Stop> allStops = queries.getAllStops();
                new Graph(allStops, queries);
                controller = new Controller(allStops);
        }
        /**
         * Verifies that a simple walk route is generated correctly for sample
         * coordinates.
         */
        @Test
        void findRouteForSampleDATA() {
                double startLon = 40.7128;
                double startLat = 74.0060;
                double endLon = 40.6892;
                double endLat = 74.0166;
                String deptTime = "08:30";
                List<Map<String, Object>> itinerary = controller.choice(startLat, startLon, endLat, endLon, deptTime);
                List<Map<String, Object>> expectedOutput = new ArrayList<>();

                Map<String, Object> from1 = new HashMap<>();
                from1.put("mode", "walk");
                from1.put("duration", 1);
                from1.put("startTime", "08:30");
                Map<String, Double> to1 = new HashMap<>();
                to1.put("lat", 74.006);
                to1.put("lon", 40.7128);
                from1.put("to", to1);
                expectedOutput.add(from1);

                // controller returns the wrong itinerary
                assertEquals(expectedOutput, itinerary);
        }
}
