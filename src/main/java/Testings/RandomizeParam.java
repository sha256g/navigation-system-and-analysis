package Testings;

import org.jxmapviewer.viewer.GeoPosition;

import java.sql.Time;
import java.util.*;

/**
 * The RandomizeParam class is randomizing points for testing with a real life
 * weight
 */
public class RandomizeParam {
    /**
     * represents the random parameter
     */
    private final Random random = new Random();

    /**
     * the weighted grid allows a more realistic skewed choice
     */
    private WeightedGrid weightedGrid;

    /**
     * constructor - initialized the weighted grid
     */
    public RandomizeParam() {
        weightedGrid = new WeightedGrid();
    }

    /**
     * a method to get a start point for the trip
     * 
     * @return trip start point
     */
    public GeoPosition start() {
        return weightedGrid.getRandomWeightedPoint();
    }

    /**
     * a method to get the end point of a trip
     * 
     * @return end point
     */
    public GeoPosition end() {
        return weightedGrid.getRandomWeightedPoint();
    }

    /**
     * @return random Time between 05 and 23 for departure
     *         unevenly distributed, depending on rush
     */
    public Time time() {
        int hour = 0;
        int minute = random.nextInt(60);
        int second = random.nextInt(60);

        double rand = random.nextDouble();
        if (rand < 0.5) {
            // 50% of the time we pick rush hours
            if (random.nextBoolean()) {
                hour = random.nextInt(3) + 7; // 7,8,9 - morning rush
            } else {
                hour = random.nextInt(3) + 17;// 5,6,7 - afternoon rush
            }
        } else if (rand < 0.8) {
            // 30% of the time it's during the day
            hour = random.nextInt(7) + 10;// 10 morning till 4 afternoon
        } else
            hour = random.nextInt(4) + 20;// 8,9,10 night - 20 % of the time it's during the night

        return new Time(hour, minute, second);
    }
}