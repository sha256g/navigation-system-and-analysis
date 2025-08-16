package Testings;

import Algorithms.RoutingEngine;
import Graph.Edge;
import Graph.Graph;
import Graph.Node;

import java.sql.SQLException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * This class allows a full deletion of stops from the GTFS graph objects and 2
 * modes: bridging stops or without bridging
 */
public class StopRemoval {
    /**
     * the list of stops to be removed
     */
    private List<String> stopsToRemove;
    /**
     * an instance of the graph objects - to manipulate it
     */
    private Graph graph;
    /**
     * boolean parameter to determine whether to bridge or not
     */
    private boolean bridge;

    /**
     * @param stopsToRemove the list of stops to be removed
     * @param bridge        decision factor for bridging
     */
    public StopRemoval(List<String> stopsToRemove, boolean bridge) {
        this.stopsToRemove = stopsToRemove;
        this.bridge = bridge;
        graph = Graph.getGraph();
        removeStops();
    }

    /**
     * the method to remove all stops and find their neighboring stops(direct
     * connection)
     */
    private void removeStops() {
        for (String stopId : stopsToRemove) {
            removeStop(stopId.trim());
        }

    }

    /**
     * removal of a single stop
     *
     * @param stopId the id of a stop to be removed
     */
    private void removeStop(String stopId) {
        Node stopNode = graph.getNodes().get(stopId);

        if (stopNode == null) {
            System.out.println("stop " + stopId + " not found");
            return;
        }

        // Collect all incoming edges
        List<Node> incomingNodes = new ArrayList<>();
        for (Node potentialSource : graph.getNodes().values()) {
            if (potentialSource.getEdges().containsKey(stopId)) {
                incomingNodes.add(potentialSource);
            }
        }

        // Patch incoming edges to outgoing edges - basically find which incoming edge
        // is connected to what outgoing edge
        // lets say we have A->B->C and we remove B, we need to patch A->C
        for (Node incoming : incomingNodes) {
            Edge inEdge = incoming.getEdges().get(stopId);
            if (inEdge == null)
                continue;
            if (bridge) {
                for (Edge outEdge : stopNode.getEdges().values()) {
                    String outgoingStopId = outEdge.getTargetId();

                    // Build a new edge time-to-weight map
                    Map<LocalTime, Double> combinedTimeToWeightMap = new HashMap<>();

                    // Merge all time-dependent weights by finding common times
                    for (LocalTime inTime : inEdge.timeToWeightMap.keySet()) {
                        double inWeight = inEdge.timeToWeightMap.get(inTime);
                        // Find the next departure time from stopNode to outgoingStopId after this time
                        LocalTime nextOutTime = outEdge.getNextDepartureTime(inTime);

                        if (nextOutTime != null) {
                            double outWeight = outEdge.getWeightForTime(nextOutTime);
                            double combinedWeight = inWeight + outWeight;
                            combinedTimeToWeightMap.put(inTime, combinedWeight);
                        }
                    }

                    // Add the patched edge from incoming to outgoing node
                    Edge newEdge = new Edge(incoming.getId(), outgoingStopId,
                            Double.POSITIVE_INFINITY, // thats the default weight
                            inEdge.getTripId() // get back route info from inEdge
                    );

                    // Add combined time-dependent weights - this will give us the final weight
                    for (Map.Entry<LocalTime, Double> entry : combinedTimeToWeightMap.entrySet()) {
                        newEdge.addTimeToWeight(entry.getKey(), entry.getValue());
                    }

                    // Add this new edge to the graph
                    incoming.addEdge(newEdge);
                }
            }
            // Remove the edge to the node we're deleting
            incoming.getEdges().remove(stopId);
        }

        // Remove all outgoing edges from this node
        stopNode.getEdges().clear();

        // Remove the node itself
        graph.getNodes().remove(stopId);
    }

    /**
     * reloading the graph to recover deleted stops
     *
     * @throws SQLException
     */
    public void reloadOGgraph() {
        graph.clearGraph();
        String dbPath = new RoutingEngine().getDbPath();
        new Graph(dbPath);
        graph = Graph.getGraph();
    }
}
