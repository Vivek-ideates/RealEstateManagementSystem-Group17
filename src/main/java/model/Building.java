package model;

import java.util.ArrayList;
import java.util.List;

public class Building {
    private final String buildingCode;
    private String name;
    private String streetAddress;
    private String city;
    private CityZone zone;
    private int numberOfFloors;
    private int numberOfApartments; 
    private int yearOfConstruction;
    private List<Apartment> apartments = new ArrayList<>();

    public Building(String buildingCode, String name, String streetAddress, String city, CityZone zone, int numberOfFloors, int numberOfApartments, int yearOfConstruction) {
        this.buildingCode = buildingCode;
        this.name = name;
        this.streetAddress = streetAddress;
        this.city = city;
        this.zone = zone;
        this.numberOfFloors = numberOfFloors;
        this.numberOfApartments = numberOfApartments;
        this.yearOfConstruction = yearOfConstruction;
    }

    public String getBuildingCode() {
        return buildingCode;
    }
        public CityZone getZone() {
        return zone;
    }
    // not in the UML yet; RealEstateCompany.searchBuildings needs it
    public String getName() {
        return name;}

    public boolean hasRoomForApartment() {
        return apartments.size() < numberOfApartments;
    }

    // no two apartments in the same building can share the same unit number
    public boolean isUnitNumberUnique(String unitNumber) {
        for (Apartment apartment : apartments) {
            if (apartment.getUnitNumber().equals(unitNumber)) {
                return false;
            }
        }
        return true;
    }

    // check hasRoomForApartment() and isUnitNumberUnique() before calling this method
    public void addApartment(Apartment apartment) {
        apartments.add(apartment);
    }
    // returns a copy so other classes can't change this building's list directly
    public List<Apartment> getApartments() {
        return new ArrayList<>(apartments); }

    // returns null if none of the apartments in this building has that code
    public Apartment findApartment(String propertyCode) {
        for (Apartment apartment : apartments) {
            if (apartment.getPropertyCode().equals(propertyCode)) {
                return apartment;
            }
        }
        return null;
    }

    public int countByStatus(PropertyStatus status) {
        int count = 0;
        for (Apartment apartment : apartments) {
            if (apartment.getStatus() == status) {
                count++;
            }
        }
        return count;
    }

    // [0] = lowest rent, [1] = highest rent, [2] = average rent (listed monthly rent)
    public float[] getRentStatistics() {
        if (apartments.isEmpty()) {
            return new float[] {0, 0, 0};   // avoids dividing by zero
        }
        float minRent = Float.MAX_VALUE;
        float maxRent = 0;
        float allRents = 0;
        for (Apartment apartment : apartments) {
            float rent = apartment.getListedMonthlyRent();
            allRents += rent;
            if (rent < minRent) minRent = rent;
            if (rent > maxRent) maxRent = rent;
        } return new float[] {minRent, maxRent, allRents / apartments.size()};
    }

    public int getNumberOfFloors() {
        return numberOfFloors;
    }

    public void removeApartment(Apartment apartment) {
        apartments.remove(apartment);
    }
}
