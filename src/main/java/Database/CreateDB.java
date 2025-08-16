package Database;

import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for creating and populating an SQLite database from GTFS data.
 * Parses GTFS .txt, infers schema, creates tables, and inserts data.
 */
public class CreateDB {
    /**
     * Constructor that triggers database creation.
     *
     * @param gtfsPath path to directory containing GTFS files.
     * @param dbPath   path to SQLite database file.
     */
    public CreateDB(String gtfsPath, String dbPath) {
        createDataBase(gtfsPath, dbPath);
        new File(dbPath).deleteOnExit();
    }

    /**
     * Main database creation logic.
     * Deletes any existing DB file, connects to a new one,
     * creates tables, and inserts data from GTFS text/CSV files.
     *
     * @param gtfsDir    directory containing GTFS .txt/.csv files.
     * @param dbFilePath path to the SQLite database.
     */
    private void createDataBase(String gtfsDir, String dbFilePath) {
        File dbFile = new File(dbFilePath);
        if (dbFile.exists()) {
            System.err.println("Deleting previous db");
            dbFile.delete();
        }
        System.err.println("Connecting to SQLite database");
        // Connect to SQLite database
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbFilePath)) {
            try (Statement stmt = conn.createStatement()) {
                // sync off for higher speed
                stmt.execute("PRAGMA synchronous = OFF");
                // saving up space ahead of time
                stmt.execute("PRAGMA cache_size = -100000");
                // manipulates the data we process on ram instead of writing to the disk
                stmt.execute("PRAGMA temp_store = MEMORY");
            }
            conn.setAutoCommit(false);

            // Process each CSV file in the GTFS directory
            File[] files = new File(gtfsDir).listFiles(
                    (dir, name) -> name.toLowerCase().endsWith(".txt") || name.toLowerCase().endsWith(".csv"));
            if (files != null) {
                String[] wantedTables = { "stops", "stop_times", "trips", "routes", "shapes", "agency" };

                // Filter files to only process wanted tables
                List<File> filesToProcess = new ArrayList<>();
                for (File file : files) {
                    String fileName = file.getName().replaceAll("\\.(txt|csv)$", "").toLowerCase();
                    // Check if filename contains any of our wanted table names
                    for (String wantedTable : wantedTables) {
                        if (fileName.contains(wantedTable)) {
                            filesToProcess.add(file);
                            break;
                        }
                    }
                }
                System.err.println("Found " + files.length + " GTFS files to process.");
                for (File file : filesToProcess) {
                    fileToSQL(conn, file);
                    conn.commit();
                }
            } else {
                System.err.println("No GTFS files found in the extracted directory.");
            }
        } catch (SQLException e) {
            System.err.println("Failed: to create database: " + e.getMessage());
        }
    }

    /**
     * Reads a GTFS file, creates a corresponding SQL table, and inserts data.
     *
     * @param conn database connection.
     * @param file GTFS text/CSV file.
     */
    private void fileToSQL(Connection conn, File file) {
        // Get table name from filename without extension
        String tableName = file.getName().replaceAll("\\.(txt|csv)$", "").toLowerCase();

        // Read header and first line to determine schema
        List<String> header = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(file), 65536)) {
            String line = reader.readLine();
            if (line != null) {
                header = parseCsvLine(line);
            }
        } catch (IOException e) {
            System.err.println("Failed to read file: " + file + ": " + e.getMessage());
        }
        if (header.isEmpty()) {
            System.err.println("Empty file: " + file.getName() + ", skipping.");
            return;
        }

        // Ensure trips always has a shape_id column
        if ("trips".equalsIgnoreCase(tableName)
                && !header.contains("shape_id")) {
            header.add("shape_id");
        }
        if ("trips".equalsIgnoreCase(tableName)) {
            if (!header.contains("shape_id")) {
                header.add("shape_id");
            }
            if (!header.contains("direction_id")) {
                header.add("direction_id");
            }
        }
        createTable(conn, tableName, header);
        insertData(conn, file, tableName, header);
    }

    /**
     * Parses a CSV line, handling quoted fields.
     *
     * @param line input line.
     * @return list of parsed values.
     */
    private List<String> parseCsvLine(String line) {
        line = line.replaceAll("\uFEFF", "");
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(field.toString());
                field = new StringBuilder();
            } else {
                field.append(c);
            }
        }
        result.add(field.toString());
        return result;
    }

    /**
     * Constructs and executes SQL CREATE TABLE based on GTFS file headers.
     *
     * @param conn      database connection.
     * @param tableName name of the SQL table.
     * @param columns   list of column names.
     */
    private void createTable(Connection conn, String tableName, List<String> columns) {
        StringBuilder createTableSql = new StringBuilder();
        createTableSql.append("CREATE TABLE IF NOT EXISTS ").append(tableName).append(" (");

        for (int i = 0; i < columns.size(); i++) {
            String colName = columns.get(i).replaceAll("[^a-zA-Z0-9_]", "_");
            createTableSql.append(colName).append(" TEXT");

            if (i < columns.size() - 1) {
                createTableSql.append(", ");
            }
        }
        createTableSql.append(")");

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createTableSql.toString());
        } catch (SQLException e) {
            System.err.println("Failed to create table: " + tableName + ": " + e.getMessage());
        }
    }

    /**
     * Reads and inserts CSV data into a table using batch inserts.
     *
     * @throws IOException  If file reading fails.
     * @throws SQLException If a database error occurs.
     * @param conn      Active database connection.
     * @param file      GTFS file to read from.
     * @param tableName Table to insert into.
     * @param columns   List of columns.
     */
    private void insertData(Connection conn, File file, String tableName, List<String> columns) {
        StringBuilder insertSql = new StringBuilder();
        insertSql.append("INSERT INTO ").append(tableName).append(" (");

        for (int i = 0; i < columns.size(); i++) {
            insertSql.append(columns.get(i).replaceAll("[^a-zA-Z0-9_]", "_"));
            if (i < columns.size() - 1)
                insertSql.append(", ");
        }

        insertSql.append(") VALUES (");
        for (int i = 0; i < columns.size(); i++) {
            insertSql.append("?");
            if (i < columns.size() - 1)
                insertSql.append(", ");
        }
        insertSql.append(")");

        long FILE_SIZE_THRESHOLD = 100 * 1024 * 1024;

        try (PreparedStatement pstmt = conn.prepareStatement(insertSql.toString())) {
            int batchSize = 0;
            int totalRows = 0;

            if (file.length() > FILE_SIZE_THRESHOLD) {
                // Use memory-mapped reader for bigger files for faster access
                MappedCSVReader reader = new MappedCSVReader(file);
                String headerLine = reader.readLine(); //just to skip the header line and start consuming
                while (reader.hasNextLine()) {
                    String line = reader.readLine();
                    List<String> values = MappedCSVReader.parseCsvLine(line);
                    bindInsertParams(pstmt, columns, values);
                    pstmt.addBatch();

                    if (++batchSize >= 5000) {
                        pstmt.executeBatch();
                        batchSize = 0;
                        totalRows += 5000;
                    }
                }
            } else {
                // Smaller files to process - we just read them with the buffer
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    reader.readLine();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        List<String> values = parseCsvLine(line);
                        bindInsertParams(pstmt, columns, values);
                        pstmt.addBatch();

                        if (++batchSize >= 1000) {
                            pstmt.executeBatch();
                            batchSize = 0;
                            totalRows += 1000;
                        }
                    }
                }
            }
            if (batchSize > 0) {
                pstmt.executeBatch();
                totalRows += batchSize;
            }
        } catch (SQLException | IOException e) {
            System.err.println("Error inserting into " + tableName + ": " + e.getMessage());
        }
    }

    /**
     * Connects parameter values to a prepared SQL statement for inserting data into
     * a database table.
     *
     * @param pstmt   the prepared statement .
     * @param columns a list of column names for the target table.
     * @param values  a list of values corresponding to the columns.
     * @throws SQLException if a database access error occurs while setting the
     *                      parameter values.
     */
    private void bindInsertParams(PreparedStatement pstmt, List<String> columns, List<String> values)
            throws SQLException {
        for (int i = 0; i < columns.size(); i++) {
            String colName = columns.get(i);
            String raw = (i < values.size()) ? values.get(i) : null;

            // Normalize stop_id - just handling the spaces
            if ("stop_id".equalsIgnoreCase(colName) && raw != null && raw.contains(" ")) {
                raw = normalizeId(raw);
            }

            if ("shape_id".equalsIgnoreCase(colName) && (raw == null || raw.trim().isEmpty())) {
                pstmt.setNull(i + 1, Types.VARCHAR);
            } else if (raw != null) {
                pstmt.setString(i + 1, raw);
            } else {
                pstmt.setNull(i + 1, Types.VARCHAR);
            }
        }
    }

    /**
     * Normalize stop_id (or any identifier) by replacing spaces with underscores.
     */
    private String normalizeId(String raw) {
        if (raw == null)
            return null;
        return raw.trim().replace(" ", "_");
    }
}