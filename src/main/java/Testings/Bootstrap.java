package Testings;

import GUI.Pages.TestLoad;

import java.util.*;

/**
 * Performs bootstrapping on route-stop data to estimate stop frequencies.
 */
public class Bootstrap {
    private final Random random = new Random();
    private TestLoad testLoad;
    private List<List<String>> routeStopHolder = new ArrayList<>();

    /**
     * @param testLoad UI handler for progress updates.
     */
    public Bootstrap(TestLoad testLoad) {
        this.testLoad = testLoad;
    }

    /**
     * This method gives a more accurate representation of the randomized
     * information implying on the true population parameters.
     * 
     * @param routeStopHolder
     * @param bootstrappingIterations
     * @param stopMatrix
     * @return stop's Matrix
     */
    public Map<String, Integer> getManipulatedData(List<List<String>> routeStopHolder, int bootstrappingIterations,
            Map<String, Integer> stopMatrix) {
        this.routeStopHolder = routeStopHolder;

        // step 1: Bootstrap the data
        for (int i = 0; i < bootstrappingIterations; i++) {
            testLoad.updateIterationNumBootstraps(i + 1);
            // Create bootstrapped sample
            List<List<String>> bootstrappedRoutes = createBootstrapSample();

            // update stop usage counts
            updateStopCounts(bootstrappedRoutes, stopMatrix);
        }

        return stopMatrix;
    }

    /**
     * This methods creates a boostrap sample
     * 
     * @return bootstrap sample
     */
    private List<List<String>> createBootstrapSample() {
        List<List<String>> bootstrapSample = new ArrayList<>();

        // sample
        for (int i = 0; i < routeStopHolder.size(); i++) {
            int randomIndex = random.nextInt(routeStopHolder.size());

            // new list because of reference issues
            List<String> routeCopy = routeStopHolder.get(randomIndex);
            bootstrapSample.add(routeCopy);
        }

        return bootstrapSample;
    }

    /**
     * This method update a stop's count inside the stop Matrix
     * 
     * @param routeMap
     * @param stopMatrix
     */
    private void updateStopCounts(List<List<String>> routeMap, Map<String, Integer> stopMatrix) {
        for (List<String> route : routeMap) {
            for (String stop : route) {
                stopMatrix.merge(stop, 1, Integer::sum);
            }
        }
    }
}