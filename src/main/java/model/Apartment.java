package model;

public class Apartment extends Property {

    private String unitNumber;
    private int floor;
    private Building building;

    public Apartment(Building building, String propertyCode, String unitNumber, int floor,
                     float area, int bedrooms, int bathrooms,
                     float listedMonthlyRent, float salePrice, PropertyOwner owner) {
        super(propertyCode, area, bedrooms, bathrooms, listedMonthlyRent, salePrice, owner);
        this.building = building;
        this.unitNumber = unitNumber;
        this.floor = floor;
    }

    @Override
    public PropertyType getType() {
        return PropertyType.APARTMENT;
    }

    // an apartment doesn't store its own zone; it is in whatever zone its building is in
    @Override
    public CityZone getZone() {
        return building.getZone();
    }

    // not in the UML yet; Building.isUnitNumberUnique needs it
    public String getUnitNumber() {
        return unitNumber;
    }

    public Building getBuilding() {
        return building;
    }

    public int getFloor() {
        return floor;
    }
}
