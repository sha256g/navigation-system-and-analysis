package GUI.Pages;

import GUI.Heat.*;
import GUI.Routing.*;
import GUI.Settings.*;
import GUI.Tiles.TileManager;

import org.jxmapviewer.*;
import org.jxmapviewer.input.*;
import org.jxmapviewer.painter.CompoundPainter;
import org.jxmapviewer.viewer.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel for map visualization, handling waypoints, routes, and heatmap
 * overlays.
 */
public class MapDisplay extends Page {
    /** Variable of JXmap viewer for map integration */
    private JXMapViewer mapViewer;
    /** List of all existing marked points on the map */
    private List<Waypoint> markers = new ArrayList<>();
    /** Geo Position for Bucharest */
    private final GeoPosition GEO_POSITION = new GeoPosition(44.428235039338524, 26.102874449630185);
    /** Nested panel for maneuvering the map */
    private SettingsTemplate settings;
    /**
     * Layered pane for layering the setting panel on a different level than the map
     */
    private JLayeredPane layeredPane;
    /** Overlay layer for extra painting to add to the map - points, routes, etc */
    private CompoundPainter<JXMapViewer> compoundPainter = new CompoundPainter<>();

    /**
     * Configures map viewer, settings panel, and UI layout.
     *
     * @throws SQLException on DB errors
     * @throws IOException  on IO errors
     */
    public MapDisplay() throws SQLException, IOException {
        setLayout(new BorderLayout());
        this.mapViewer = createMapViewer();
        settings = new SettingPanel(this);
        mapViewer.setOverlayPainter(compoundPainter);
        initializeUI();
    }

    /**
     * Initializes the Layered pane, setting panel and map viewer.
     */
    @Override
    public void initializeUI() throws SQLException, IOException {
        layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(800, 600));
        mapViewer.setBounds(0, 0, 800, 600);
        settings.setBounds(20, 20, 250, 300);
        addPanelComponents();
    }

    /**
     * Switches to the directions view in the settings panel.
     */
    public void toDescription() {
        layeredPane.remove(settings);
        settings = new DirectionsPanel(this);
        settings.setBounds(20, 20, 250, 300);
        layeredPane.add(settings, JLayeredPane.PALETTE_LAYER);

    }

    /**
     * adds the setting panel.
     */
    public void toSettings() {
        layeredPane.remove(settings);
        settings = new SettingPanel(this);
        if (!markers.isEmpty()) {
            if (markers.size() == 1) {
                GeoPosition from = markers.get(0).getPosition();
                settings.setFromTitle(from.toString());
            } else if (markers.size() == 2) {
                GeoPosition to = markers.get(1).getPosition();
                GeoPosition from = markers.get(0).getPosition();
                settings.setToTitle(to.toString());
                settings.setFromTitle(from.toString());
            }
        }
        settings.setBounds(20, 20, 250, 300);
        layeredPane.add(settings, JLayeredPane.PALETTE_LAYER);
    }

    /**
     * Centers the map on the specified geographic position.
     *
     * @param position - Geo Position of the new location to be displayed
     */
    public void setLocation(GeoPosition position) {
        mapViewer.setAddressLocation(position);
    }

    /**
     * @return current waypoints on the map.
     */
    public List<Waypoint> getWaypoints() {
        return markers;
    }

    /**
     * Adds a new waypoint at the specified geographic position.
     *
     * @param position of the new waypoint to be added
     */
    public void addWaypoint(GeoPosition position) {
        Waypoint marker = new DefaultWaypoint(position);
        markers.add(marker);
        showWayPoints();
    }

    /**
     * Removes the last added waypoint and updates titles.
     */
    public void undoFunction() {
        if (!markers.isEmpty()) {
            markers.remove(markers.size() - 1);
            if (markers.size() == 0) {
                settings.setFromTitle("From");
            } else if (markers.size() == 1) {
                settings.setToTitle("To");
            }
            showWayPoints();
            mapViewer.repaint();
        }
    }

    /**
     * Renders current waypoints using the WayPointManager.
     */
    public void showWayPoints() {
        WayPointManager painterManager = new WayPointManager(mapViewer, markers);
        CompoundPainter<JXMapViewer> painter = painterManager.getWaypointPainter();
        mapViewer.setOverlayPainter(painter);
        mapViewer.repaint();
    }

    /**
     * Renders a route overlay for the given waypoints.
     *
     * @param waypoints ordered list of waypoints defining the route
     */
    public void showRoute(List<Waypoint> waypoints) {
        RoutePaintManager routeManager = new RoutePaintManager(mapViewer, waypoints);
        mapViewer.setOverlayPainter(routeManager.getRoutePainter());
        mapViewer.repaint();
    }

    /**
     * Renders heatmap overlay based on node connectivity.
     */
    public void showHeatMap(GeoPosition position) {
        HeatMapCalc heatMapCalc = new HeatMapCalc(position);
        HeatMapPainter heatmap = new HeatMapPainter(heatMapCalc.getTimeMap());
        mapViewer.setOverlayPainter(heatmap);

        List<Waypoint>firstWayPoint = markers.subList(0, 1);
        WayPointManager waypointManager = new WayPointManager(mapViewer, firstWayPoint);
        CompoundPainter<JXMapViewer> waypointPainter = waypointManager.getWaypointPainter();

        CompoundPainter<JXMapViewer> compoundPainter = new CompoundPainter<>();
        compoundPainter.setPainters(heatmap, waypointPainter);

        mapViewer.setOverlayPainter(compoundPainter);
        mapViewer.repaint();
    }

    /**
     * Clears all waypoints, resets titles, and redraws empty waypoint layer.
     */
    public void clearMap() {
        markers.clear();
        settings.setFromTitle("from");
        settings.setToTitle("to");
        DirectionsPanel.setDescription("");
        showWayPoints();
    }

    /**
     * @return The map viewer element with settings initialized.
     */
    private JXMapViewer createMapViewer() {
        mapViewer = new JXMapViewer();
        new TileManager(mapViewer, GEO_POSITION, 6); // can be also provided with a different tile folder and geo pos

        MouseWheelListener zoomListener = new ZoomMouseWheelListenerCenter(mapViewer);
        mapViewer.addMouseWheelListener(zoomListener);

        PanMouseInputListener panListener = new PanMouseInputListener(mapViewer);
        mapViewer.addMouseListener(panListener);
        mapViewer.addMouseMotionListener(panListener);

        mapViewer.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mapClickedAction();
            }
        });
        return mapViewer;
    }

    /**
     * Adjusts map and layer bounds when the component is resized.
     */
    private void mapResizer() {
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                mapViewer.setBounds(0, 0, getWidth(), getHeight()); // Resize dynamically
                layeredPane.setPreferredSize(new Dimension(getWidth(), getHeight()));
                layeredPane.revalidate();
                layeredPane.repaint();
            }
        });
    }

    /**
     * Handles map clicks by converting screen coordinates to geographic positions.
     */
    private void mapClickedAction() {
        // Convert screen coordinates to geographic coordinates
        Point mousePosition = mapViewer.getMousePosition();
        if (mousePosition != null) {
            GeoPosition clickedPosition = mapViewer.convertPointToGeoPosition(mousePosition);
            addWaypoint(clickedPosition);
            if (markers.size() == 1) {
                settings.setFromTitle(clickedPosition.toString());
            } else if (markers.size() == 2) {
                settings.setToTitle(clickedPosition.toString());
            }
        }
    }

    /**
     * Adds all map components.
     */
    private void addPanelComponents() {
        // Higher layer than mapViewer
        layeredPane.add(settings, JLayeredPane.PALETTE_LAYER);
        layeredPane.add(mapViewer, JLayeredPane.DEFAULT_LAYER);
        add(layeredPane, BorderLayout.CENTER);
        mapResizer();
    }

    /**
     * Switches to the stops display panel
     */
    public void tostopsDisplay() {
        layeredPane.remove(settings);
        settings = new StopsDisplayPanel(this);
        settings.setBounds(20, 20, 250, 300);
        layeredPane.add(settings, JLayeredPane.PALETTE_LAYER);
    }
}