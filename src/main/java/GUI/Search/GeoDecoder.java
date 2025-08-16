package GUI.Search;

import GUI.Search.Addresses.Address;
import GUI.Search.Addresses.AddressLoader;
import org.jxmapviewer.viewer.GeoPosition;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts between geographic coordinates and nearest address entries.
 */
public class GeoDecoder {
    private static List<Address> addressList = new ArrayList<>();

    /**
     * Loads address data on first instantiation if not already loaded.
     */
    public GeoDecoder() {
        if (addressList == null || addressList.isEmpty()) {
            addressList = AddressLoader.loadAddresses("src/main/resources/bucharestData/addresses.ser");
        }
    }

    /**
     * Finds the nearest Address to the given geographic position.
     *
     * @param position geographic coordinates to decode
     * @return Address closest by haversine distance, or null if list is empty
     */
    public Address coordToAddress(GeoPosition position) {
        Address nearest = null;
        double minDistance = Double.MAX_VALUE;
        for (Address entry : addressList) {
            double dist = haversine(position.getLatitude(), position.getLongitude(), entry.latitude, entry.longitude);
            if (dist < minDistance) {
                minDistance = dist;
                nearest = entry;
            }
        }
        return nearest;
    }

    /**
     * Looks up an Address by street and house number.
     *
     * @param street street name to match
     * @param houseNumber house number to match
     * @return matching Address or null if not found
     */
    public Address addressToCoord(String street, String houseNumber) {
        for (Address entry : addressList) {
            if (entry.street.equalsIgnoreCase(street)
                    && entry.houseNumber.equalsIgnoreCase(houseNumber)) {
                return entry;
            }
        }
        return null;
    }

    /**
     * Computes haversine distance between two geographic points.
     *
     * @param lat1 latitude of first point
     * @param lon1 longitude of first point
     * @param lat2 latitude of second point
     * @param lon2 longitude of second point
     * @return distance in meters
     */
    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double R = 6371_000; // Earth radius in meters
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }
}
