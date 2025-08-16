package GUI.Tiles;

import org.jxmapviewer.viewer.TileFactory;

/**
 * An interface for tile providers.
 */
public interface TileSource {
    /**
     * Creates the modified tile factory.
     *
     * @return the tile factory
     */
    TileFactory createTileFactory();
}
