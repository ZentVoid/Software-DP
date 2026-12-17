package shared;

public class Address {
    private final String id;
    private final String label;
    private final String street;
    private final String city;
    private final String postalCode;
    private final String country;

    public Address(String id, String label, String street, String city, String postalCode, String country) {
        this.id = id;
        this.label = label;
        this.street = street;
        this.city = city;
        this.postalCode = postalCode;
        this.country = country;
    }

    public String getId() { return id; }
    public String getLabel() { return label; }
    public String getStreet() { return street; }
    public String getCity() { return city; }
    public String getPostalCode() { return postalCode; }
    public String getCountry() { return country; }

    @Override
    public String toString() {
        return label + " - " + street + ", " + city + " " + postalCode + ", " + country;
    }
}