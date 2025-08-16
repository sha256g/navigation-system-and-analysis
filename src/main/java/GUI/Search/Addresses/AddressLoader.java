package GUI.Search.Addresses;

import java.io.FileInputStream;
import java.io.ObjectInputStream;
import java.util.List;

/**
 * Utility to deserialize a list of Address objects from a file.
 */
public class AddressLoader {
    /**
     * Loads the serialized address list from disk.
     * 
     * @return List of Address objects from the .ser file
     */
    public static List<Address> loadAddresses(String serializedPath) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(serializedPath))) {
            List<Address> addressList = (List<Address>) ois.readObject();
            return addressList;
        } catch (Exception e) {
            System.err.println("Failed to load : " + e.getMessage());
            return List.of(); // Return empty list if failure
        }
    }
}
