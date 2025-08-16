package Database;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a CSV file and maps each row to a header–value map.
 * Stores the csv locally to access data faster for larger files
 */
public class MappedCSVReader {

    private MappedByteBuffer buffer;
    private long fileSize;

    /**
     * the constructor for memory mapped files processing
     *
     * @param file the CSV file to be read.
     * @throws IOException if an I/O error occurs
     */
    public MappedCSVReader(File file) throws IOException {
        //we want read only - hence the r - for read
        try (RandomAccessFile raf = new RandomAccessFile(file, "r")) {
            fileSize = raf.length();
            buffer = raf.getChannel().map(FileChannel.MapMode.READ_ONLY, 0, fileSize);
        }
    }

    /**
     * Checks if there are more lines to be read
     *
     * @return true if there are more lines to process
     */
    public boolean hasNextLine() {
        return buffer.hasRemaining();
    }

    /**
     * Reads the next line of text making sure to ignore characters thatre not data
     * related
     *
     * @return the next line of text as a string, or an empty string if no more
     *         lines are available.
     */
    public String readLine() {
        StringBuilder line = new StringBuilder();
        while (buffer.hasRemaining()) {
            char c = (char) buffer.get();
            if (c == '\n')
                break;
            if (c != '\r')
                line.append(c);
        }
        return line.toString();
    }

    /**
     * Parses a line into a list of fields, handling quotes appropriately
     *
     * @param line the line to be parsed.
     * @return a list of strings, each representing a field from the line.
     */
    public static List<String> parseCsvLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                // Handle double-quote parsing to make sure data is passed correctly and not
                // wrongly split ie "new,york" != "new" , "york"
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(field.toString());
                field.setLength(0);
            } else {
                field.append(c);
            }
        }
        result.add(field.toString());
        return result;
    }
}
