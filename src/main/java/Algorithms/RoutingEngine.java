package Algorithms;

import Database.GtfsToSQLite;
import Graph.Graph;
import Objects.GTFSObj.Stop;

import com.leastfixedpoint.json.JSONReader;
import com.leastfixedpoint.json.JSONSyntaxError;
import com.leastfixedpoint.json.JSONWriter;
import org.jxmapviewer.viewer.GeoPosition;

import java.io.*;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Minimal skeleton of a routing engine that can load GTFS data on request,
 * accept routing queries and output an itinerary.
 * It reads JSON Lines requests from standard input, processes commands to
 * load GTFS data or compute routes, and writes JSON Lines responses to
 * standard output.
 */
public class RoutingEngine {
    /** The JSON reader used to read one object per line from standard input. */
    private JSONReader requestReader = new JSONReader(new InputStreamReader(System.in));
    /** The JSON writer used to send one object per line to standard output. */
    private JSONWriter<OutputStreamWriter> responseWriter = new JSONWriter<>(new OutputStreamWriter(System.out));
    /** cHolds the most recent itinerary */
    List<Map<String, Object>> routeValue;
    /** Path to the SQLite database loaded from GTFS. */
    private static String dbPath = null;

    /**
     * Application entry point.
     */
    public static void main(String[] args) throws IOException, SQLException {
        new RoutingEngine().run();
    }

    /**
     * Main event loop. Reads requests and handles them according to the protocol
     * and writes corresponding responses. The loop
     * terminates when an end‑of‑file condition is detected or a fatal error is
     * reported.
     *
     * @throws IOException  if an I/O error occurs while reading or writing JSON.
     * @throws SQLException if an error occurs while constructing the routing graph.
     */
    public void run() throws IOException, SQLException {
        System.err.println("Starting");
        while (true) {
            Object json;
            try {
                json = requestReader.read();
            } catch (JSONSyntaxError e) {
                sendError("Bad JSON input");
                break;
            } catch (EOFException e) {
                System.err.println("End of input detected");
                break;
            }
            if (json instanceof Map<?, ?>) {
                Map<?, ?> request = (Map<?, ?>) json;
                if (request.containsKey("ping")) {
                    sendOk(Map.of("pong", request.get("ping")));
                    continue;
                } else if (request.containsKey("load")) {
                    String zipFileName = request.get("load").toString();
                    handleLoad(zipFileName);
                } else if (request.containsKey("routeFrom") && request.containsKey("to")
                        && request.containsKey("startingAt")) {
                    handleRoutingRequest(request);
                    continue;
                }
            } else {
                sendError("Bad request");
            }
        }
    }

    /**
     * Convenience wrapper used by the GUI layer. Constructs a routing request
     * from the given coordinates and departure time, and returns the resulting
     * itinerary.
     *
     * @param start        geographic coordinates of the origin stop.
     * @param end          geographic coordinates of the destination stop.
     * @param startingTime departure time in "HH:mm" format (local time).
     * @return the computed itinerary or null if no route was found.
     * @throws IOException if an I/O error occurs while communicating with the
     *                     routing core.
     */
    public List<Map<String, Object>> dataFromGui(GeoPosition start, GeoPosition end, String startingTime)
            throws IOException {
        double startLat = start.getLatitude();
        double startLon = start.getLongitude();
        double endLat = end.getLatitude();
        double endLon = end.getLongitude();

        // Create the "routeFrom" map with latitude and longitude for the starting
        // point.
        Map<String, Object> routeFrom = new HashMap<>();
        routeFrom.put("lat", startLat);
        routeFrom.put("lon", startLon);

        // Create the "to" map with latitude and longitude for the destination.
        Map<String, Object> to = new HashMap<>();
        to.put("lat", endLat);
        to.put("lon", endLon);

        // Combine the parts into one request map that matches the expected JSON
        // structure.
        Map<String, Object> request = new HashMap<>();
        request.put("routeFrom", routeFrom);
        request.put("to", to);
        request.put("startingAt", startingTime);

        // Call the routing request handler with the constructed map.
        handleRoutingRequest(request);
        if (routeValue != null) {
            return routeValue;
        } else
            return null;
    }

    /**
     * Used by the GUI to load a GTFS .
     *
     * @param fileFromGUI path to the GTFS ZIP .
     * @throws IOException  if an I/O error occurs while handling the file or
     *                      database.
     * @throws SQLException if an error occurs while initializing the routing graph.
     */
    public void guiRun(String fileFromGUI) throws IOException, SQLException {
        handleLoad(fileFromGUI);
        return;
    }

    /**
     * Loads a GTFS archive into a temporary SQLite database and builds the
     * in‑memory graph required for routing. This method is subject to a two-minute
     * limit.
     * If loading is out of the time frame, the code breakcs
     *
     * @param zipFileName path to the GTFS ZIP archive.
     * @throws IOException if an I/O error occurs while sending the response.
     */
    private void handleLoad(String zipFileName) throws IOException {
        File f = new File(zipFileName);
        if (!f.exists() || !f.isFile()) {
            // error -> terminate
            sendError("File not found: " + zipFileName);
            System.exit(0);
        }
        try {
            // load database
            GtfsToSQLite database = new GtfsToSQLite(zipFileName);
            this.dbPath = database.getDBPath();

            Graph graph = new Graph(dbPath);
            Graph realGraph = Graph.getGraph();

            // if successful
            sendOk("loaded");
        } catch (Exception e) {
            // any error in loading -> respond with error and terminate
            sendError("Loading error: " + e.getMessage());
            System.exit(0);
        }
    }

    /**
     * Handles an individual routing request. The method is subject to a
     * two‑minute time limit: if a path cannot be found within that window an
     * error is returned instead of an itinerary.
     *
     * @param input JSON object
     * @throws IOException if an I/O error occurs while sending the response.
     */
    private void handleRoutingRequest(Map<?, ?> input) throws IOException {
        try {
            Map<?, ?> from = (Map<?, ?>) input.get("routeFrom");
            Map<?, ?> to = (Map<?, ?>) input.get("to");
            String startingTime = input.get("startingAt").toString();
            if (!from.containsKey("lat") || !from.containsKey("lon") || !to.containsKey("lat") || !to.containsKey("lon")
                    || !input.containsKey("startingAt")) {
                sendError("Invalid format");
                return;
            }
            if (dbPath == null) {
                sendError("No GTFS data loaded");
                return;
            }
            double startLat = ((Number) from.get("lat")).doubleValue();
            double startLon = ((Number) from.get("lon")).doubleValue();
            double endLat = ((Number) to.get("lat")).doubleValue();
            double endLon = ((Number) to.get("lon")).doubleValue();
            String depTime = startingTime;
            try {
                List<Stop> allStops = new Database.Queries(dbPath).getAllStops();
                new Graph(dbPath);
                Controller controller = new Controller(allStops);
                List<Map<String, Object>> itinerary = controller.choice(startLat, startLon, endLat, endLon, depTime);
                sendOk(itinerary);
                routeValue = itinerary;
            } catch (Exception e) {
                sendError("Error processing request: " + e.getMessage());
            }
        } catch (Exception e) {
            System.err.println("Routing Request Failed");
            sendError("Error processing request" + e.getMessage());
        }
    }

    /**
     * Sends a JSON {"ok": value} response.
     *
     * @param value response payload
     * @throws IOException on I/O error
     */
    private void sendOk(Object value) throws IOException {
        responseWriter.write(Map.of("ok", value));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    /**
     * Sends a JSON {"error": message} response.
     *
     * @param message human-readable error description
     * @throws IOException on I/O error
     */
    private void sendError(String message) throws IOException {
        responseWriter.write(Map.of("error", message));
        responseWriter.getWriter().write('\n');
        responseWriter.getWriter().flush();
    }

    /**
     * Returns the path to the loaded GTFS database.
     *
     * @return GTFS SQLite database path or null if not loaded
     */
    public String getDbPath() {
        return dbPath;
    }
}
