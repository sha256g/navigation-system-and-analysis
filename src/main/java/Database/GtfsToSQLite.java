package Database;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Converts a GTFS ZIP archive into an SQLite database.
 * Handles extraction, database creation, and cleanup.
 */
public class GtfsToSQLite {
    private String gtfsZipPath;
    String userHome = System.getProperty("user.home");
    String dbPath = userHome + File.separator + "gtfs_database.db";

    /**
     * Constructs a GtfsToSQLite instance and initiates the conversion process.
     *
     * @param gtfsPath path to the GTFS zip archive.
     */
    public GtfsToSQLite(String gtfsPath) {
        System.setOut(System.err); // Redirect any ouput to stderr
        this.gtfsZipPath = gtfsPath;
        gtfsToSQL();
    }

    /**
     * Returns the path to the generated SQLite database.
     *
     * @return absolute path to the SQLite database file.
     */
    public String getDBPath() {
        return dbPath;
    }

    /**
     * Coordinates the extraction of the GTFS zip file, creation of the SQLite
     * database, and deletion of temporary files.
     */
    private void gtfsToSQL() {
        if (gtfsZipPath.isEmpty()) {
            System.err.println("Error: gtfs file path is empty");
            return;
        }
        try {
            // Create a temporary directory for extraction
            Path tempDir = Files.createTempDirectory("gtfs_extract");
            System.err.println("Created temporary directory: " + tempDir);

            // Extract GTFS zip file
            new GtfsExtract(gtfsZipPath, tempDir.toString());

            // Create SQLite database
            new CreateDB(tempDir.toString(), dbPath);

            // Clear temp dir
            deleteDirectory(tempDir.toFile());

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
        }
    }

    /**
     * deletes a directory and its contents.
     *
     * @param directory root directory to delete.
     */
    private void deleteDirectory(File directory) {
        if (directory.exists()) {
            File[] files = directory.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        deleteDirectory(file);
                    } else {
                        file.delete();
                    }
                }
            }
            directory.delete();
        }
    }
}
