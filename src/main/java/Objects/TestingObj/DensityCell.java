package Objects.TestingObj;

/**
 * This class represent a cell's data
 */
public class DensityCell {
    private double latCenter;
    private double lonCenter;
    private int totalpop;

    /**
     * Constructor to initialize the cell coordinates
     * 
     * @param latCenter
     * @param lonCenter
     * @param totalpop
     */
    public DensityCell(double latCenter, double lonCenter, int totalpop) {
        this.latCenter = latCenter;
        this.lonCenter = lonCenter;
        this.totalpop = totalpop;
    }

    /**
     * Getter for the cell's latitude
     * 
     * @return latitude
     */
    public double getlatCenter() {
        return latCenter;
    }

    /**
     * Getter for the cell's longitude
     * 
     * @return longitude
     */
    public double getlonCenter() {
        return lonCenter;
    }

    /**
     * Getter for the cell's total population
     * 
     * @return total population
     */
    public int getTotalpop() {
        return totalpop;
    }
}