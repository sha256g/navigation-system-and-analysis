package GUI.Tiles;

import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.TileFactory;
import org.jxmapviewer.viewer.TileFactoryInfo;

import java.io.File;

/**
 * Offline tile provider.
 */
public class OfflineTile implements TileSource {
    /** The directory that holds the tiles. */
    private final File tileFileDirectory= new File("src/main/resources/bucharest_tiles");

    /**
     * Constructor without any external path. Uses local info.
     */
    public OfflineTile() {
    }

    /**
     * Overrides and creates a modified tile factory with local tiles.
     * 
     * @return the tile factory
     */
    @Override
    public TileFactory createTileFactory() {
        TileFactoryInfo info = new TileFactoryInfo(
                2, // min zoom in JXMapViewer scale
                6, // max zoom in JXMapViewer scale
                17, // total zoom levels
                256, // tile size
                true,
                true,
                "png", // base URL
                "x", // x placeholder
                "y", // y placeholder
                "z" // z placeholder
        ) {
            @Override
            public String getTileUrl(int x, int y, int zoom) {
                int osmZoom = 17 - zoom;

                try {
                    File tileFile = new File(tileFileDirectory, osmZoom + "/" + x + "/" + y + ".png");
                    File fallbackTile = new File("src/main/resources/bucharest_tiles/blank/blank_tile.png");

                    if (tileFile.exists()) {
                        String url = tileFile.toURI().toURL().toString();
                        return url;
                    } else {
                        return fallbackTile.toURI().toURL().toString();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    return null;
                }
            }
        };
        DefaultTileFactory tileFactory = new DefaultTileFactory(info);
        tileFactory.setThreadPoolSize(4);
        return tileFactory;
    }
}