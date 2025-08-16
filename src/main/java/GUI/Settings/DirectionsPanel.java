package GUI.Settings;

import GUI.Pages.MapDisplay;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * Panel that displays route directions and provides navigation controls.
 */
public class DirectionsPanel extends SettingsTemplate {
    /** Variable referencing the map display class */
    MapDisplay mapDisplay;
    /** Variable holding the directions outputted from the engine */
    static String description;
    private JTextArea previewArea;

    /**
     * Constructs the directions panel linked to a MapDisplay.
     *
     * @param mapDisplay map UI reference for navigation callbacks
     */
    public DirectionsPanel(MapDisplay mapDisplay) {
        super();
        this.mapDisplay = mapDisplay;
        initializeComponents();
    }

    /**
     * Factory for the back button that returns to the settings panel.
     *
     * @return configured back navigation button
     */
    private JButton backButton() {
        JButton backButton = regButtonCreator("back");
        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mapDisplay.toSettings();
            }
        });
        return backButton;
    }

    /**
     * Updates the directions text shown in this panel.
     *
     * @param des new directions content
     */
    public static void setDescription(String des) {
        description = des;
    }

    /**
     * Builds a scrollable text area showing the current directions.
     *
     * @return JScrollPane containing the directions view
     */
    private JScrollPane description() {
        previewArea = new JTextArea();
        previewArea.setEditable(false);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewArea.setOpaque(false);
        previewArea.setForeground(new Color(10, 10, 10));
        previewArea.setFont(new Font("Serif", Font.PLAIN, 14));
        previewArea.setBorder(new EmptyBorder(10, 10, 10, 10));

        JScrollPane previewScrollPane = new JScrollPane(previewArea);
        previewScrollPane.setOpaque(false);
        previewScrollPane.getViewport().setOpaque(false);
        previewScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(66, 133, 244), 2, true),
                "Directions",
                2, 2, new Font("SansSerif", Font.BOLD, 14),
                new Color(90, 90, 90)));

        previewScrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(66, 133, 244);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });
        previewArea.setText(description);
        previewArea.setCaretPosition(0);
        previewScrollPane.getVerticalScrollBar().setValue(0);
        return previewScrollPane;
    }

    /**
     * Initializes and organizes the components inside the panel.
     */
    @Override
    public void initializeComponents() {
        add(description());
        add(Box.createVerticalStrut(10));
        add(backButton());
    }
}
