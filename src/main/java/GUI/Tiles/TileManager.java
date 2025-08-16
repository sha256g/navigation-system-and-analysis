package GUI.Tiles;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.GeoPosition;
import org.jxmapviewer.viewer.TileFactory;

import java.io.File;

/**
 * Manages shifts between an online tile provider and local offline tile
 * provider
 */
public class TileManager {
    /** Instance of the map that the tiles will be presented on */
    private JXMapViewer mapViewer;
    /** The position to locate the map at first launch */
    private GeoPosition geoPosition;
    /** The zoom level for map view */
    private int defaultZoom;
    /** The tile source that will be used for displaying the tiles */
    private TileSource tileSource;
    /** The tile factory that manages and displays tiles on the map panel */
    private TileFactory tileFactory;

    /**
     * Tile constructor without any different local source.
     *
     * @param mapViewer   instance of the map that the tiles will be presented on
     * @param geoPosition the position to locate the map at first launch
     * @param defaultZoom the zoom level for map view
     */
    public TileManager(JXMapViewer mapViewer, GeoPosition geoPosition, int defaultZoom) {
        this.mapViewer = mapViewer;
        this.geoPosition = geoPosition;
        this.defaultZoom = defaultZoom;
        createTileProvider();
    }

    /**
     * Choosing tile provider based on online/offline connection
     */
    private void createTileProvider() {
        tileSource = new OfflineTile();
        tileFactory = tileSource.createTileFactory();
        mapViewer.setTileFactory(tileFactory);
        mapViewer.setZoom(defaultZoom);
        mapViewer.setAddressLocation(geoPosition);
    }
}
