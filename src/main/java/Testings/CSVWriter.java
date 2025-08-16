package Testings;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

import Objects.TestingObj.TripData;

/**
 * writes to CSV file the data collected from the testings on gtfs
 */
public class CSVWriter {
    private static final String TDfilePath = "data\\BucharestData\\OutputCSV\\Time_Duration_Per_Test.csv";
    private static final String LUFILE_PATH = "data\\BucharestData\\OutputCSV\\leastUsedStops_PerTest.csv";

    public static void writeTimeDurationPerTest(List<Map<String, TripData>> allTests) {
        File csvFile = new File(TDfilePath);
        int nextTripNumber = 1;
        if (csvFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
                String line;
                int maxTripNumber = 0;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split(",");
                    String tripName = parts[0].trim().toLowerCase();
                    if (tripName.startsWith("trip")) {
                        String numStr = tripName.replaceAll("[^0-9]", "");
                        if (!numStr.isEmpty()) {
                            int tripNumber = Integer.parseInt(numStr);
                            if (tripNumber > maxTripNumber) {
                                maxTripNumber = tripNumber;
                            }
                        }
                    }
                }
                nextTripNumber = maxTripNumber + 1;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Define header if the file is new
        boolean fileExists = csvFile.exists();
        StringBuilder header = new StringBuilder("trip");
        for (int i = 0; i <= 4; i++) {
            String testType;
            String bridgeStatus;

            if (i == 0) {
                testType = "original";
                bridgeStatus = "bridge true";
            } else if (i == 1 || i == 2) {
                testType = "without least used";
                bridgeStatus = (i == 1) ? "bridge true" : "bridge false";
            } else {
                testType = "without most used";
                bridgeStatus = (i == 3) ? "bridge true" : "bridge false";
            }

            header.append(", time ").append(i + 1).append(" ").append(testType).append(" ").append(bridgeStatus)
                    .append(", % diff time ").append(i + 1).append(" ").append(testType).append(" ")
                    .append(bridgeStatus)
                    .append(", dist ").append(i + 1).append(" ").append(testType).append(" ").append(bridgeStatus)
                    .append(", % diff dist ").append(i + 1).append(" ").append(testType).append(" ")
                    .append(bridgeStatus);
        }

        try (FileWriter writer = new FileWriter(csvFile, true)) {
            // Write header only if the file is new
            if (!fileExists) {
                writer.append(header).append("\n");
            }

            Set<String> tripNames = allTests.get(0).keySet();
            System.out.println(allTests.get(0).size() + " trips");

            for (String ignoredTripName : tripNames) {
                String tripName = "trip " + nextTripNumber;
                nextTripNumber++;

                StringBuilder row = new StringBuilder(tripName);

                double initialDuration = allTests.get(0).get(ignoredTripName).getTotalDuration();
                double initialDistance = allTests.get(0).get(ignoredTripName).getTotalDistance();

                for (int phase = 0; phase <= 4; phase++) {
                    TripData data = allTests.get(phase).get(ignoredTripName);
                    double duration = data.getTotalDuration();
                    double distance = data.getTotalDistance();

                    double diffTimePercent = ((duration - initialDuration) / initialDuration) * 100;
                    double diffDistPercent = ((distance - initialDistance) / initialDistance) * 100;

                    row.append(", ").append(duration)
                            .append(", ").append(String.format("%.2f", diffTimePercent)).append("%")
                            .append(", ").append(distance)
                            .append(", ").append(String.format("%.2f", diffDistPercent)).append("%");
                }

                writer.append(row).append("\n");
            }

            System.out.println("CSV updated successfully to " + TDfilePath);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Write to the least used stops per test csv file
     * 
     * @param newColumnData
     */
    public static void CsvleastUsedStopsPerTest(List<String> newColumnData) {
        try {
            List<List<String>> rows = new ArrayList<>();

            // checks if file exists
            File csvFile = new File(LUFILE_PATH);
            if (csvFile.exists()) {
                // Read existing file into rows
                List<String> lines = Files.readAllLines(Paths.get(LUFILE_PATH));
                for (String line : lines) {
                    List<String> row = new ArrayList<>(Arrays.asList(line.split(",", -1)));
                    rows.add(row);
                }
            }

            // creates the next column header
            int nextTestNumber = rows.isEmpty() ? 1 : rows.get(0).size() + 1;

            // Add header row
            if (rows.isEmpty()) {
                List<String> headerRow = new ArrayList<>();
                headerRow.add("test 1");
                rows.add(headerRow);
            } else {
                rows.get(0).add("test " + nextTestNumber);
            }

            // Add data rows
            for (int i = 0; i < newColumnData.size(); i++) {
                String stop = newColumnData.get(i);
                if (rows.size() < i + 2) {
                    // Create new row with blanks for previous columns
                    List<String> newRow = new ArrayList<>(Collections.nCopies(rows.get(0).size() - 1, ""));
                    newRow.add(stop);
                    rows.add(newRow);
                } else {
                    rows.get(i + 1).add(stop);
                }
            }

            // Write back to CSV
            try (FileWriter writer = new FileWriter(LUFILE_PATH)) {
                for (List<String> row : rows) {
                    writer.append(String.join(",", row)).append("\n");
                }
            }

            System.out.println("Successfully updated the CSV at " + LUFILE_PATH);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}