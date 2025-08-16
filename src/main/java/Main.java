import GUI.Pages.BaseUI;
import java.io.IOException;
import java.sql.SQLException;

/**
 * The launch of the application.
 * creates a new frame in BaseUI
 */
public class Main {
  /**
   * Starts the GUI by instantiating BaseUI.
   *
   * @param args command-line arguments (unused)
   * @throws SQLException if database access fails
   * @throws IOException  if IO operations fail
   */
  public static void main(String[] args) throws SQLException, IOException {
    new BaseUI().setVisible(true);
  }
}
