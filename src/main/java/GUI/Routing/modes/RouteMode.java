package GUI.Routing.modes;

import java.io.IOException;
import java.sql.Time;

/**
 * Creates an interface for all existing modes.
 */
public interface RouteMode {
    /**
     * Calculate route based on mode selected.
     */
    void calculateRoute(Time time) throws IOException;
}
