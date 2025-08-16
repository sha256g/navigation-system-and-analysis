package GUI.Pages;

import javax.swing.*;
import java.io.IOException;
import java.sql.SQLException;

/**
 * Interface for all pages in the app.
 */
public abstract class Page extends JPanel {
    /**
     * Initializes and organizes the components inside the panel.
     */
    public abstract void initializeUI() throws SQLException, IOException;
}
