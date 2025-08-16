package Objects.GTFSObj;

/**
 * This class handles the shape Object
 */
public class Shape {
    private String shapeId;
    private double shapePtLat;
    private double shapePtLon;
    private int shapePtSequence;

    /**
     * Constructor to initialize to the shape's info
     * 
     * @param shapeId
     * @param shapePtLat
     * @param shapePtLon
     * @param shapePtSequence
     */
    public Shape(String shapeId, double shapePtLat, double shapePtLon, int shapePtSequence) {
        this.shapeId = shapeId;
        this.shapePtLat = shapePtLat;
        this.shapePtLon = shapePtLon;
        this.shapePtSequence = shapePtSequence;
    }

    /** @return shape grouping identifier */
    public String getShapeId() {
        return shapeId;
    }

    /** @return latitude of this shape point */
    public double getShapePtLat() {
        return shapePtLat;
    }

    /** @return longitude of this shape point */
    public double getShapePtLon() {
        return shapePtLon;
    }

    /** @return sequence index within the shape */
    public int getShapePtSequence() {
        return shapePtSequence;
    }
}
