package model;

public class Apartment extends Property {

    private String unitNumber;
    private int floor;
    private Building building;

    public Apartment(Building building, String propertyCode, String unitNumber, int floor,
                     float area, int bedrooms, int bathrooms,
                     float listedMonthlyRent, float salePrice, PropertyOwner owner) {
        super(propertyCode, area, bedrooms, bathrooms, listedMonthlyRent, salePrice, owner);
        if (building == null) {
            throw new IllegalArgumentException("An apartment has to be in a building.");
        }
        if (unitNumber == null || unitNumber.isBlank()) {
            throw new IllegalArgumentException("Unit number cant be empty.");
        }
        checkNotNegative(floor, "Floor");
        this.building = building;
        this.unitNumber = unitNumber.trim();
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

    public void setUnitNumber(String unitNumber) {
        checkCanBeChanged();
        if (unitNumber == null || unitNumber.isBlank()) {
            throw new IllegalArgumentException("Unit number cant be empty.");
        }
        if (!unitNumber.trim().equals(this.unitNumber) && !building.isUnitNumberUnique(unitNumber.trim())) {
            throw new IllegalArgumentException("Unit " + unitNumber.trim() + " is already used in this building.");
        }
        this.unitNumber = unitNumber.trim();
    }

    public void setFloor(int floor) {
        checkCanBeChanged();
        checkNotNegative(floor, "Floor");
        this.floor = floor;
    }
}
