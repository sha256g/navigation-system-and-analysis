package Graph;

import Objects.GTFSObj.Stop;

import java.util.*;

/**
 * Represents a node in the transit graph, corresponding to a transit stop.
 * Each node contains metadata about the stop and its outgoing edges.
 */
public class Node implements Comparable<Node> {
    public String id;
    private double lat;
    private double lon;
    private String name;
    private Map<String, Edge> edges;

    /**
     * Constructs a Node based on a Stop object.
     *
     * @param stop the Stop object containing stop metadata.
     */
    public Node(Stop stop) {
        this.id = stop.getStopID();
        this.lat = stop.getStopLat();
        this.lon = stop.getStopLon();
        this.name = stop.getStopName();
        this.edges = new HashMap<>();
        this.g = Double.POSITIVE_INFINITY;
        this.f = Double.POSITIVE_INFINITY;
        this.status = 0;
        this.parent = null;
    }

    /** Cost from start node to this node. */
    public double g;
    /** Estimated total cost (g + heuristic h). */
    public double f;
    /** Search status: 0 = unlabeled, 1 = labeled, 2 = finished. */
    public int status;
    public Node parent;

    /**
     * Initializes node by ID, with search defaults and no spatial data.
     *
     * @param id unique identifier for this node
     */
    public Node(String id) {
        this.id = id;
        this.g = Double.POSITIVE_INFINITY;
        this.f = Double.POSITIVE_INFINITY;
        this.status = 0;
        this.parent = null;
    }

    /**
     * Compares nodes by estimated total cost (f) for priority queues.
     *
     * @param other node to compare against
     * @return negative if this.f < other.f, zero if equal, positive otherwise
     */
    @Override
    public int compareTo(Node other) {
        return Double.compare(this.f, other.f);
    }

    /**
     * Adds an outgoing edge to this node.
     *
     * @param edge directed edge from this node
     */
    public void addEdge(Edge edge) {
        edges.put(edge.getTargetId(), edge);
    }

    /**
     * @return unique identifier of this node.
     */
    public String getId() {
        return id;
    }

    /**
     * @return latitude of the stop.
     */
    public double getLat() {
        return lat;
    }

    /**
     * @return longitude of the stop.
     */
    public double getLon() {
        return lon;
    }

    /**
     * @return name of the stop.
     */
    public String getName() {
        return name;
    }

    /**
     * @return map of outgoing edges keyed by target node ID.
     */
    public Map<String, Edge> getEdges() {
        return edges;
    }

    /**
     * @return number of outgoing edges (degree) of this node.
     */
    public int getDegree() {
        return edges.size();
    }
}