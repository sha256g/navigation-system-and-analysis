package GUI.Settings;

import GUI.Pages.MapDisplay;
import GUI.Routing.modes.*;
import GUI.Search.InputLocation;

import javax.swing.*;

import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.Date;

/** The panel containing all functionalities for the user */
public class SettingPanel extends SettingsTemplate {
    /** Variable holding the mapDisplay */
    private MapDisplay mapDisplay;
    /** Variable holding the timer */
    private JSpinner timerSpinner;
    /** Variable holding reference to the various routing modes */
    private RouteMode routeMode;
    /** Variables holding reference to icon images */
    private final String WALK_ICON_PATH = "src/main/resources/img/walk.png";
    private final String BUS_ICON_PATH = "src/main/resources/img/bus.png";
    private final String HEAT_ICON_PATH = "src/main/resources/img/fire.png";
    /** Variables for coordinates textFields */
    private JTextField from;
    private JTextField to;

    /**
     * Constructs settings panel linked to map display and input fields.
     *
     * @param mapDisplay main map UI reference
     */
    public SettingPanel(MapDisplay mapDisplay) {
        super();
        this.mapDisplay = mapDisplay;
        from = new InputLocation("From", mapDisplay).getTextField();
        to = new InputLocation("To", mapDisplay).getTextField();
        initializeComponents();
    }

    /**
     * Initializes and organizes the components inside the panel
     */
    @Override
    public void initializeComponents() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.weightx = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.gridy = 0;
        add(from, gbc);
        gbc.gridy++;
        add(to, gbc);
        gbc.gridy++;
        add(transportButtonsPanel(), gbc);
        gbc.gridy++;
        add(timerSpinner(), gbc);
        gbc.gridy++;
        add(undoButton(), gbc);
        gbc.gridy++;
        add(clearButton(), gbc);
        gbc.gridy++;
        add(nextButton(), gbc);
    }

    /**
     * Methods to set the default title inside the coordinates textfields
     */
    public void setFromTitle(String title) {
        from.setText(title);
    }

    public void setToTitle(String title) {
        to.setText(title);
    }

    /**
     * This method creates the transport buttons panel.
     * 
     * @return panel containing transport buttons
     */
    private JPanel transportButtonsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 10, 0));
        JButton busButton = createBusButton();
        JButton walkingButton = createWalkingButton();
        JButton fireButton = createFireButton();
        ButtonGroup transportButtons = new ButtonGroup();
        transportButtons.add(busButton);
        transportButtons.add(walkingButton);
        transportButtons.add(fireButton);
        panel.setOpaque(false);
        panel.add(busButton);
        panel.add(walkingButton);
        panel.add(fireButton);
        return panel;
    }

    /**
     * Creates a JButton for Bus with an icon.
     *
     * @return JButton configured for Bus selection.
     */
    private JButton createBusButton() {
        JButton busButton = new JButton();
        busButton.setIcon(resizeIcon(new ImageIcon(BUS_ICON_PATH), 20, 20));
        busButton.setBorderPainted(false);
        busButton.setBackground(new Color(66, 133, 244));
        busButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Time time = dateToTime();
                routeMode = new BusMode(mapDisplay);
                try {
                    routeMode.calculateRoute(time);
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }

            }
        });
        return busButton;
    }

    /**
     * Creates a JButton for walking with an icon.
     *
     * @return JButton configured for walking selection.
     */
    private JButton createWalkingButton() {
        JButton walkingButton = new JButton();
        walkingButton.setIcon(resizeIcon(new ImageIcon(WALK_ICON_PATH), 20, 20));
        walkingButton.setBorderPainted(false);
        walkingButton.setBackground(new Color(66, 133, 244));
        walkingButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Time time = dateToTime();
                    routeMode = new WalkingMode(mapDisplay);
                    routeMode.calculateRoute(time);
                } catch (Exception e1) {
                    e1.printStackTrace();
                }

            }
        });
        return walkingButton;
    }

    /**
     * Creates heatmap toggle button with action to display heatmap.
     */
    private JButton createFireButton() {
        JButton fireButton = new JButton();
        fireButton.setIcon(resizeIcon(new ImageIcon(HEAT_ICON_PATH), 20, 20));
        fireButton.setBorderPainted(false);
        fireButton.setBackground(new Color(66, 133, 244));
        fireButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    GeoPosition source = mapDisplay.getWaypoints().get(0).getPosition();
                    mapDisplay.showHeatMap(source);
                    mapDisplay.tostopsDisplay();
                } catch (Exception ex) {
                    System.err.println("no waypoint found, cannot display heatmap." + ex.getMessage());
                }

            }
        });
        return fireButton;
    }

    /**
     * This method is used to resize an image.
     *
     * @return an Icon
     */
    private Icon resizeIcon(ImageIcon icon, int width, int height) {
        Image image = icon.getImage();
        Image resizedImage = image.getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(resizedImage);
    }

    /**
     * This method converts the date from the timer.
     * 
     * @return time object
     */
    private Time dateToTime() {
        Date date = (Date) timerSpinner.getValue();
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm");
        String timeString = timeFormat.format(date) + ":00";
        return Time.valueOf(timeString);
    }

    /**
     * @return Undo button to remove last added waypoints.
     */
    private JButton undoButton() {
        JButton undoButton = regButtonCreator("Undo");
        undoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mapDisplay.undoFunction();
            }
        });
        return undoButton;
    }

    /**
     * @return Clear button to empty the map from any waypoints and routes.
     */
    private JButton clearButton() {
        JButton undoButton = regButtonCreator("Clear");
        undoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mapDisplay.clearMap();
            }
        });
        return undoButton;
    }

    /**
     * @return Next button to move to the next page - direction page.
     */
    private JButton nextButton() {
        JButton nextButton = regButtonCreator("Next");
        nextButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mapDisplay.toDescription();
            }
        });
        return nextButton;
    }

    /**
     * @return Timer spinner to select a specific time to start the trip.
     */
    private JSpinner timerSpinner() {
        SpinnerDateModel model = new SpinnerDateModel();
        timerSpinner = new JSpinner(model);
        timerSpinner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        timerSpinner.setAlignmentX(Component.LEFT_ALIGNMENT);
        JSpinner.DateEditor editor = new JSpinner.DateEditor(timerSpinner, "HH:mm");
        timerSpinner.setEditor(editor);
        model.setValue(new Date());
        return timerSpinner;
    }

    /**
     * Regular button factory
     *
     * @param title the name of the button to be displayed
     * @return a base for any button
     */
    public JButton regButtonCreator(String title) {
        JButton button = new JButton(title);
        button.setFont(new Font("SansSerif", Font.PLAIN, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBackground(new Color(66, 133, 244));
        button.setForeground(Color.WHITE);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        return button;
    }
}
