package GUI.Settings;

import java.util.List;
import java.util.ArrayList;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import Algorithms.RoutingEngine;
import Database.*;
import GUI.Pages.MapDisplay;
import Objects.GTFSObj.*;
import Testings.StopRemoval;
import org.jxmapviewer.viewer.GeoPosition;

/**
 * This class handles the panel containing all the stops (nodes) in graph.
 */
public class StopsDisplayPanel extends SettingsTemplate {
    /**
     * Variable holding reference to the queries object
     */
    private Queries queries;
    /**
     * Variable holding reference to the map
     */
    private MapDisplay mapDisplay;
    /**
     * Variable holding to the list of stops to be removed
     */
    private List<String> stopsToRemove;
    /**
     * Variable holding to the path to the in memory database
     */
    private String dbPath;
    /**
     * Variable holding reference to the table
     */
    private JTable table;
    /**
     * Variable holding reference to the stop Removal object
     */
    private StopRemoval stopRemoval = null;

    /**
     * Constructor to initialize the map, database path, and queries
     * 
     * @param mapDisplay
     */
    public StopsDisplayPanel(MapDisplay mapDisplay) {
        super();
        this.mapDisplay = mapDisplay;
        dbPath = new RoutingEngine().getDbPath();
        this.queries = new Queries(dbPath);
        this.stopsToRemove = new ArrayList<>();

        initializeComponents();
    }

    /**
     * Initializes the panel components
     */
    @Override
    public void initializeComponents() {
        setLayout(new BorderLayout());
        add(stopsTable(), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.add(backButton());
        buttonPanel.add(calculateButton());

        add(buttonPanel, BorderLayout.SOUTH);
    }

    /**
     * This method crates a table populated with all the stops found in the GTFS
     */
    private JScrollPane stopsTable() {
        String[] columnNames = { "Stop Name", "Selected" };
        var defaultTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 1;
            }
        };

        List<Stop> stops = queries.getAllStops();
        for (Stop stop : stops) {
            defaultTableModel.addRow(new Object[] { stop.getStopName(), false });
        }

        table = new JTable(defaultTableModel);
        table.setOpaque(false);
        table.setFont(new Font("Serif", Font.PLAIN, 14));
        table.setForeground(new Color(10, 10, 10));
        table.setRowHeight(25);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setForeground(new Color(90, 90, 90));

        table.getColumnModel().getColumn(1).setCellRenderer((tbl, value, isSelected, hasFocus, row, column) -> {
            JLabel label = new JLabel(Boolean.TRUE.equals(value) ? "✓" : "✗");
            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("SansSerif", Font.BOLD, 18));
            if (Boolean.TRUE.equals(value)) {
                label.setForeground(new Color(90, 150, 100)); //selected
            } else {
                label.setForeground(new Color(200, 60, 65)); //unselected
            }
            if (isSelected) {
                label.setOpaque(true);
                label.setBackground(tbl.getSelectionBackground());
            } else {
                label.setOpaque(false);
            }
            return label;
        });

        table.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(new JCheckBox()) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value,
                    boolean isSelected, int row, int column) {
                boolean current = Boolean.TRUE.equals(value);
                table.setValueAt(!current, row, column);
                return null;
            }
        });

        defaultTableModel.addTableModelListener(e -> {
            if (e.getColumn() == 1) {
                int row = e.getFirstRow();
                if (defaultTableModel.getValueAt(row, 1).equals("✓")) {
                    String stopName = defaultTableModel.getValueAt(row, 0).toString();
                    if (!stopsToRemove.contains(stopName)) {
                        stopsToRemove.add(stopName);
                    }
                }
            }
        });

        JScrollPane previewScrollPane = new JScrollPane(table);
        previewScrollPane.setOpaque(false);
        previewScrollPane.getViewport().setOpaque(false);
        previewScrollPane.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(66, 133, 244), 2, true),
                "Select Stops to be Removed",
                2, 2,
                new Font("SansSerif", Font.BOLD, 14),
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

        return previewScrollPane;
    }

    /**
     * This method is used to create a button that calculates and displays the new
     * heatMap after stop closure selection
     * 
     * @return a calculate button
     */
    private JButton calculateButton() {
        JButton calculate = regButtonCreator("Calculate");
        calculate.addActionListener(e -> {
            try {
                stopRemoval = new StopRemoval(stopsToRemove, true);
                GeoPosition source = mapDisplay.getWaypoints().get(0).getPosition();
                mapDisplay.showHeatMap(source);
                stopsToRemove.clear();
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                for (int i = 0; i < model.getRowCount(); i++) {
                    model.setValueAt("✗", i, 1);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        mapDisplay,
                        "Failed to reload graph: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        return calculate;
    }

    /**
     * This method create a button that redirects to the setting panel
     * 
     * @return a back button
     */
    private JButton backButton() {
        JButton back = regButtonCreator("Back");
        back.addActionListener(e -> {
            if (stopRemoval != null) {
                stopRemoval.reloadOGgraph();
            }
            mapDisplay.toSettings();
        });
        return back;
    }
}
