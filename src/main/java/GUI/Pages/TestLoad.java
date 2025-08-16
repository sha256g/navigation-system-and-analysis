package GUI.Pages;

import Testings.CSVWriter;
import Testings.StopRemoval;
import Testings.TestStart;
import Objects.TestingObj.TripData;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.*;
import java.util.List;

/**
 * Page for running GTFS testing routines with progress bars and result graphs.
 */
public class TestLoad extends Page {
    /**
     * the object holding multiple itineraries
     */
    List<List<Map<String, Object>>> itineraries = new ArrayList<>();

    /**
     * Progress bar for displaying the progress of route processing tasks.
     */
    private JProgressBar routeProgressBar;
    /**
     * A progress bar used to display the progress of bootstrap iterations.
     */
    private JProgressBar bootstrapProgressBar;
    /**
     * A text field for inputting the number of routes to process.
     */
    private JTextField routeField;
    /**
     * A text field intended for user input to specify the number of bootstrap iterations.
     */
    private JTextField bootstrapField;
    /**
     * an instance of the class that processes the test itself
     */
    private TestStart testStart;
    /**
     * a list of data from all the tests
     */
    private List<Map<String, TripData>> allTests;
    /**
     * csv writer to write the data from the tsts to csv file
     */
    private CSVWriter csvWriter = new CSVWriter();

    /**
     * Constructs the testing page and initializes UI components.
     *
     * @throws SQLException on DB errors
     * @throws IOException  on IO errors
     */
    public TestLoad() throws SQLException, IOException {
        initializeUI();
    }

    /**
     * Builds and arranges all UI controls for testing input and progress display.
     */
    @Override
    public void initializeUI() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = title();
        add(titleLabel, BorderLayout.NORTH);

        // Center panel
        JPanel cardPanel = panel();
        routeField = new JTextField(10);
        cardPanel.add(formRow("Enter Number of Routes:", routeField));
        bootstrapField = new JTextField(10);
        cardPanel.add(formRow("Enter Number of Bootstraps:", bootstrapField));

        // Start button
        JButton startButton = startButton();
        cardPanel.add(Box.createVerticalStrut(20));
        cardPanel.add(startButton);

        // Progress bars
        routeProgressBar = new JProgressBar();
        bootstrapProgressBar = new JProgressBar();

        styleProgressBar(routeProgressBar, "Routes Progress");
        styleProgressBar(bootstrapProgressBar, "Bootstraps Progress");

        Box routeBox = Box.createHorizontalBox();
        routeBox.add(routeProgressBar);
        routeBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        Box bootstrapBox = Box.createHorizontalBox();
        bootstrapBox.add(bootstrapProgressBar);
        bootstrapBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardPanel.add(Box.createVerticalStrut(30));
        cardPanel.add(routeBox);
        cardPanel.add(Box.createVerticalStrut(15));
        cardPanel.add(bootstrapBox);

        // Center everything
        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(Color.WHITE);
        centerWrapper.add(cardPanel);

        add(centerWrapper, BorderLayout.CENTER);

    }

    /**
     * Configures the start button and its action handler.
     */
    private JButton startButton() {
        JButton startButton = new JButton("Start");
        startButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        startButton.setMaximumSize(new Dimension(200, 40));
        startButton.setBackground(new Color(76, 175, 80));
        startButton.setForeground(Color.WHITE);
        startButton.setFont(new Font("SansSerif", Font.PLAIN, 14));

        startButton.addActionListener(e -> {
            try {
                int maxRoutes = Integer.parseInt(routeField.getText());
                int maxBootstraps = Integer.parseInt(bootstrapField.getText());
                setProgressBarMaxValues(maxRoutes, maxBootstraps);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid numbers for routes and bootstraps.", "Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            startButton.setText("Running...");
            startButton.setEnabled(false);

            //swing worker to allow "live" updates for the progress bar
            new SwingWorker<Void, Void>() {
                //the additional processes we want to preform while updating the bars - the actul run of the experiment
                @Override
                protected Void doInBackground() {
                    try {
                        allTests = new ArrayList<>();

                        // part 1: initialize regular test
                        testStart = new TestStart(TestLoad.this, null);
                        testStart.start();
                        allTests.add(testStart.getRouteDataMap()); // add stats to the test list

                        // get the most and least used stops
                        List<String> leastUsedStops = testStart.getLeastUsedStops();
                        List<String> mostUsedStops = testStart.getMostUsedStops();

                        // part 2: remove least used
                        preformTestWithRemoval(leastUsedStops, true);

                        // part 2.1: remove least used - bridging false
                        preformTestWithRemoval(leastUsedStops, false);

                        // part 3: remove most used
                        preformTestWithRemoval(mostUsedStops, true);

                        // part 3.1: remove most used - bridging false
                        preformTestWithRemoval(mostUsedStops, false);

                        // write data to csv
                        csvWriter.CsvleastUsedStopsPerTest(leastUsedStops);
                        csvWriter.writeTimeDurationPerTest(allTests);

                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                    return null;
                }

                @Override
                protected void done() {
                    startButton.setText("Done");
                    startButton.setEnabled(true);
                }
            }.execute();
        });

        return startButton;
    }

    /**
     * redoes the test with the new graph without the removed stops
     * @param stopsToRemove the list of stops to be removed
     * @param bridging bool value to determine whether the stops will bridge over the deleted stops or not.
     * @throws Exception
     */
    private void preformTestWithRemoval(List<String> stopsToRemove, boolean bridging) throws Exception {
        StopRemoval stopRemoval = new StopRemoval(stopsToRemove, bridging);
        testStart = new TestStart(TestLoad.this, stopsToRemove);
        testStart.start();
        allTests.add(testStart.getRouteDataMap());
        stopRemoval.reloadOGgraph();
    }

    /**
     * Sets maximum values for the progress bars.
     *
     * @param maxRoutes     total number of routes to process
     * @param maxBootstraps total number of bootstrap iterations
     */
    public void setProgressBarMaxValues(int maxRoutes, int maxBootstraps) {
        routeProgressBar.setMaximum(maxRoutes);
        bootstrapProgressBar.setMaximum(maxBootstraps);
    }

    /**
     * Creates and styles the main form container.
     */
    private JPanel panel() {
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(Color.WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(30, 40, 30, 40)));
        return cardPanel;
    }

    /**
     * Builds a labeled row with an input component.
     */
    private JPanel formRow(String labelText, JComponent inputField) {
        JPanel row = new JPanel(new BorderLayout(10, 10));
        row.setBackground(Color.WHITE);

        JLabel label = new JLabel(labelText);
        label.setPreferredSize(new Dimension(200, 30));
        label.setFont(new Font("SansSerif", Font.PLAIN, 14));
        row.add(label, BorderLayout.WEST);

        inputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        row.add(inputField, BorderLayout.CENTER);

        return row;
    }

    /**
     *progress bar with a titled border and custom colors.
     */
    private void styleProgressBar(JProgressBar progressBar, String labelText) {
        progressBar.setPreferredSize(new Dimension(400, 25)); // Wider than before
        progressBar.setStringPainted(true);
        progressBar.setFont(new Font("SansSerif", Font.PLAIN, 12));
        progressBar.setForeground(new Color(66, 133, 244)); // Google Blue
        progressBar.setBackground(new Color(240, 240, 240));
        progressBar.setBorder(BorderFactory.createTitledBorder(labelText));
    }

    /**
     * Creates a centered title label for the page.
     */
    private JLabel title() {
        JLabel titleLabel = new JLabel("Testing GTFS", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Roboto", Font.BOLD, 28));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        return titleLabel;
    }

    /**
     * Updates the current route iteration count in the progress bar.
     */
    public void updateIterationNumRoutes(int numRoutes) {
        routeProgressBar.setValue(numRoutes);
    }

    /**
     * Updates the current bootstrap iteration count in the progress bar.
     */
    public void updateIterationNumBootstraps(int numBootstraps) {
        bootstrapProgressBar.setValue(numBootstraps);
    }

    /**
     * @return entered number of routes.
     */
    public int getRouteNum() {
        return Integer.parseInt(routeField.getText());
    }

    /**
     * @return entered number of bootstraps.
     */
    public int getBootstrapNum() {
        return Integer.parseInt(bootstrapField.getText());
    }

    public void addItinerary(List<Map<String, Object>> itinerary) {
        itineraries.add(itinerary);
    }

}
