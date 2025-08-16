package GUI.Search;

import GUI.Search.Addresses.*;

import java.util.Arrays;

import org.jxmapviewer.viewer.GeoPosition;

/**
 * The search location converter takes the user input and converts it to an
 * actual Geo Position variable, that can be displayed and used in the
 * JXmapviewer environment.
 */
public class SearchLocationConverter {
    String location;
    GeoPosition position;
    GeoDecoder geoDecoder;
    private Address entry;
    /**
     * Initializes converter and resolves the input location to GeoPosition.
     *
     * @param location the string input of the user - to be converted
     */
    public SearchLocationConverter(String location) {
        geoDecoder = new GeoDecoder();
        this.location = location;
        this.position = locationConverter(location);
        System.err.println("geodecoder created");
    }
    /**
     * Determines input type and returns corresponding GeoPosition.
     *
     * @param location - the user input
     * @return variable GeoPosition of the inputted string
     */
    private GeoPosition locationConverter(String location) {
        if (isCoord(location)) {
            String[] parts = location.split(",");
            double lat = Double.parseDouble(parts[0].trim());
            double lon = Double.parseDouble(parts[1].trim());
            position = new GeoPosition(lat, lon);
            System.err.println("the corr address is:" + geoDecoder.coordToAddress(position));
        } else {
            return getAddressPosition(location);
        }
        return position;
    }
    /**
     * Checks if the input string represents latitude and longitude.
     *
     * @param location string to validate
     * @return true if in "lat,lon" format, false otherwise
     */
    private boolean isCoord(String location) {
        String[] parts = location.split(",");
        if (parts.length != 2)
            return false;
        try {
            Double.parseDouble(parts[0].trim());
            Double.parseDouble(parts[1].trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
    /**
     * Converts an address string to GeoPosition using GeoDecoder.
     *
     * @param location address in "Street,Number" or "Street" format
     * @return GeoPosition of address or null if not found
     */
    private GeoPosition getAddressPosition(String location) {
        // parse address to geo position
        String[] parts = location.split(",", 2);
        if (parts.length < 1)
            return null;
        
        String remaining = parts[1].trim();

        String[] addressParts = remaining.split(" ");

        String houseNumber = addressParts[addressParts.length - 1].trim();
        
        String street = String.join(" ", Arrays.copyOfRange(addressParts, 0, addressParts.length - 1)).trim();

        entry = geoDecoder.addressToCoord(street, houseNumber);
        if (entry != null) {
            position = new GeoPosition(entry.latitude, entry.longitude);
            return position;
        } else {
            System.err.println("Address not found: " + location);
            return null;
        }
    }
    /**
     * @return the Geo position corresponding to the location.
     */
    public GeoPosition getPosition() {
        return position;
    }
}
