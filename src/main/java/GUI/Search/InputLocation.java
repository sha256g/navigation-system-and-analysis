package GUI.Search;

import GUI.Pages.MapDisplay;
import org.jxmapviewer.viewer.GeoPosition;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * The InputLocation is a text box object, consuming string and displays it as
 * waypoint
 */
public class InputLocation {
    private String title;
    private JTextField textField;
    private MapDisplay mapDisplay;

    /**
     * @param Title      the title to be displayed in the initial text box
     * @param mapDisplay a reference to the map panel for waypoint drawing and
     *                   repositioning
     */
    public InputLocation(String Title, MapDisplay mapDisplay) {
        this.title = Title;
        this.mapDisplay = mapDisplay;
        textField = SearchBox(title);
    }

    /**
     * Creates the text field for address input
     *
     * @param name - the name to be displayed in the text filed
     * @return - the text filed component to be displayed in the main frame
     */
    private JTextField SearchBox(String name) {
        JTextField field = new JTextField(name);
        field.setFont(new Font("Arial", Font.PLAIN, 16));
        field.setForeground(Color.GRAY); // Placeholder text color
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.addFocusListener(new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(title)) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(title);
                    field.setForeground(Color.GRAY);
                }
            }
        });
        field.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    String search = field.getText();
                    SearchLocationConverter locationConverter = new SearchLocationConverter(search);
                    GeoPosition GEO_POSITION = locationConverter.getPosition();
                    mapDisplay.setLocation(GEO_POSITION);
                    mapDisplay.addWaypoint(GEO_POSITION);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error: " + ex.getMessage(), "Search Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        return field;
    }

    /**
     * @return the final text field to be displayed.
     */
    public JTextField getTextField() {
        return textField;
    }
}
