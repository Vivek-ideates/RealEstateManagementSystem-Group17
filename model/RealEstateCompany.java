package model;

import java.util.ArrayList;
import java.util.List;

public class RealEstateCompany {

    private String name;
    private String address;
    private String city;
    private String phoneNumber;
   // relationships: compositions, so the company creates the lists itself
    private List<CityZone> zones;
    private List<Building> buildings;
    private List<Property> properties;
    private List<Person> people;
    private List<Agreement> agreements;

    public RealEstateCompany(String name, String address, String city, String phoneNumber) {
        this.name = name;
        this.address = address;
        this.city = city;
        this.phoneNumber = phoneNumber;
        this.zones = new ArrayList<>();
        this.buildings = new ArrayList<>();
        this.properties = new ArrayList<>();
        this.people = new ArrayList<>();
        this.agreements = new ArrayList<>();
    }


    // giving back a copy so nobody messes with the real list
    public List<CityZone> getZones() {
        return new ArrayList<>(zones);
    }

    // looks for the zone with this code, null if its not there
    public CityZone findZone(String zoneCode) {
        for (CityZone zone : zones) {
            if (zone.getZoneCode().equals(zoneCode)) {
                return zone;
            }
        }
        return null;
    }

    public CityZone addZone(String zoneCode, String name, float referenceRentPerSqm, float commissionPercentage) {
        CityZone zone = new CityZone(zoneCode, name, referenceRentPerSqm, commissionPercentage);
        zones.add(zone);
        return zone;
    }

    // building

    // same idea as getZones, just a copy
    public List<Building> getBuildings() {
        return new ArrayList<>(buildings);
    }

    // false if some building already has this code
    public boolean isBuildingCodeUnique(String buildingCode) {
        for (Building building : buildings) {
            if (building.getBuildingCode().equals(buildingCode)) {
                return false;
            }
        }
        return true;
    }

    // make the building and add it to the list (check the code is unique first)
    public Building addBuilding(String buildingCode, String name, String streetAddress, String city, CityZone zone,
                                int numberOfFloors, int numberOfApartments, int yearOfConstruction) {
        Building building = new Building(buildingCode, name, streetAddress, city, zone,
                numberOfFloors, numberOfApartments, yearOfConstruction);
        buildings.add(building);
        return building;
    }

    // search by code or name, doesnt care about upper/lower case
    public List<Building> searchBuildings(String text) {
        String search = text.toLowerCase();
        List<Building> results = new ArrayList<>();
        for (Building building : buildings) {
            if (building.getBuildingCode().toLowerCase().contains(search)
                    || building.getName().toLowerCase().contains(search)) {
                results.add(building);
            }
        }
        return results;
    }
    // suggested monthly rent: the zone's reference rent per square metre x the property's area
    public float getSuggestedRent(Property property) {
        CityZone zone = property.getZone();
        return zone.getReferenceRentPerSqm() * property.getArea();
    }

  
    // the company's monthly cut for managing a rental based on the property's zone
    public float calculateManagementAmount(Property property, float agreedMonthlyRent) {
        CityZone zone = property.getZone();
        return agreedMonthlyRent * zone.getCommissionPercentage() / 100;
    }
}
