package GUI.Search.Addresses;

import java.io.Serializable;
/**
 * Represents a physical address with location details, serializable for storage.
 */
public class Address implements Serializable {
    public final String street;
    public final String houseNumber;
    public final String city;
    public final double latitude;
    public final double longitude;
    /**
     * Constructs an Address with full location details.
     *
     * @param street      street name
     * @param houseNumber house/building number
     * @param city        city name (nullable)
     * @param latitude    geographic latitude
     * @param longitude   geographic longitude
     */
    public Address (String street, String houseNumber, String city, double latitude, double longitude) {
        this.street = street;
        this.houseNumber = houseNumber;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
    }
    /**
     * Formats the full address as "City, Street Number" or "Street Number" if city is null.
     *
     * @return formatted full address string
     */
    public String getFullAddress() {
        return (city == null ? "" : city + ", ") + street + " " + houseNumber;
    }
}