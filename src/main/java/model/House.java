package model;

public class House extends Property {

    private String streetAddress;
    private String city;
    private int totalGarages;
    private CityZone zone;

    public House(CityZone zone, String propertyCode, String streetAddress, String city,
                 float area, int bedrooms, int bathrooms, int totalGarages,
                 float listedMonthlyRent, float salePrice, PropertyOwner owner) {
        super(propertyCode, area, bedrooms, bathrooms, listedMonthlyRent, salePrice, owner);
        if (zone == null) {
            throw new IllegalArgumentException("A house has to be in a zone.");
        }
        checkNotNegative(totalGarages, "Garages");
        this.zone = zone;
        this.streetAddress = checkText(streetAddress, "Street address");
        this.city = checkText(city, "City");
        this.totalGarages = totalGarages;
    }

    @Override
    public PropertyType getType() {
        return PropertyType.HOUSE;
    }

    // unlike an apartment, a house stores its own zone directly
    @Override
    public CityZone getZone() {
        return zone;
    }

    public String getStreetAddress() {
        return streetAddress;
    }

    public String getCity() {
        return city;
    }

    public int getTotalGarages() {
        return totalGarages;
    }

    public void setStreetAddress(String streetAddress) {
        checkCanBeChanged();
        this.streetAddress = checkText(streetAddress, "Street address");
    }

    public void setCity(String city) {
        checkCanBeChanged();
        this.city = checkText(city, "City");
    }

    public void setTotalGarages(int totalGarages) {
        checkCanBeChanged();
        checkNotNegative(totalGarages, "Garages");
        this.totalGarages = totalGarages;
    }

    private static String checkText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cant be empty.");
        }
        return value.trim();
    }
}
