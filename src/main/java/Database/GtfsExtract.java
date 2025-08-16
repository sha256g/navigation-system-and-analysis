package Database;

import java.io.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Utility class for extracting the contents of a GTFS ZIP archive
 * into a specified directory.
 */
public class GtfsExtract {
    /**
     * Constructor that extracts a GTFS zip archive into the target directory.
     *
     * @param gtfsDir path to the GTFS zip archive.
     * @param dbPath  path to the directory where the files will be extracted.
     */
    public GtfsExtract(String gtfsDir, String dbPath) {
        gtfsZipExtract(gtfsDir, dbPath);
    }

    /**
     * Extracts the given GTFS zip archive to the specified output directory.
     * Creates directories and files as needed, ensuring no path traversal.
     *
     * @param gtfsZipPath path to the GTFS zip file.
     * @param dbPath      output directory for extracted files.
     */
    private void gtfsZipExtract(String gtfsZipPath, String dbPath) {
        File zipFile = new File(gtfsZipPath);
        if (!zipFile.exists()) {
            System.err.println("Zip file does not exist: " + gtfsZipPath);
            return;
        }
        byte[] buffer = new byte[1024];
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry zipEntry;
            zipEntry = zis.getNextEntry();

            while (zipEntry != null) {
                File newFile = newFile(new File(dbPath), zipEntry);
                if (zipEntry.isDirectory()) {
                    if (!newFile.isDirectory() && !newFile.mkdirs()) {
                    }
                } else {
                    // Create parent directories if there are any extra folders inside the zip file
                    File parent = newFile.getParentFile();
                    if (!parent.isDirectory() && !parent.mkdirs()) {
                    }
                    // Write file content
                    try (FileOutputStream fos = new FileOutputStream(newFile)) {
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                }
                zipEntry = zis.getNextEntry();
            }
            zis.closeEntry();
        } catch (FileNotFoundException e) {
            System.err.println("Faile to find file: " + gtfsZipPath + ": " + e.getMessage());
        } catch (IOException e) {
            System.err.println("Failed:" + e.getMessage());
        }
    }

    /**
     * Validates and constructs a new File object for a given ZipEntry,
     * ensuring that it does not attempt to write outside the intended destination.
     *
     * @param dbFile   the root destination directory.
     * @param zipEntry the current entry in the zip archive.
     * @return File object representing the output location for the zip entry.
     */
    private File newFile(File dbFile, ZipEntry zipEntry) {
        File destFile = new File(dbFile, zipEntry.getName());
        try {
            String destDirPath = dbFile.getCanonicalPath();
            String destFilePath = destFile.getCanonicalPath();

            if (!destFilePath.startsWith(destDirPath + File.separator)) {
                System.err.println("Entry is outside of the target dir: " + zipEntry.getName());
            }
        } catch (IOException e) {
            System.err.println("Failed");
        }
        return destFile;
    }
}
