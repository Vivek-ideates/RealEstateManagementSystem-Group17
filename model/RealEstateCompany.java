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
    public Building addBuilding(String buildingCode, String name, String streetAddress, String city, CityZone zone, int numberOfFloors, int numberOfApartments, int yearOfConstruction) {
        Building building = new Building(buildingCode, name, streetAddress, city, zone, numberOfFloors, numberOfApartments, yearOfConstruction);
        buildings.add(building);
        return building;
    }

    // search by code or name, doesnt care about upper/lower case
    public List<Building> searchBuildings(String text) {
        String search = text.toLowerCase();
        List<Building> results = new ArrayList<>();
        for (Building building : buildings) {
        if (building.getBuildingCode().toLowerCase().contains(search) || building.getName().toLowerCase().contains(search)) {
         results.add(building); }
        }
        return results;
    }

    // apartment and house stuff
    public boolean canAddApartment(Building building) {
        return building.hasRoomForApartment();
    }
    public boolean isUnitNumberFree(Building building, String unitNumber) {
        return building.isUnitNumberUnique(unitNumber);
    }
    public Apartment findApartment(Building building, String propertyCode) {
        return building.findApartment(propertyCode);
    }

    public boolean isPropertyCodeUnique(String propertyCode) {
      for (Property property : properties) {
      if (property.getPropertyCode().equals(propertyCode)) {
    return false;
            }}
        return true;}

    // adds it to the building, company and owner lists (check the 3 methods above first)
    public Apartment addApartment(Building building, String propertyCode, String unitNumber, int floor, float area, int bedrooms, int bathrooms, float listedMonthlyRent, float salePrice, PropertyOwner owner) {
        Apartment apartment = new Apartment(building, propertyCode, unitNumber, floor, area, bedrooms, bathrooms, listedMonthlyRent, salePrice, owner);
        building.addApartment(apartment);
        properties.add(apartment);
        owner.addProperty(apartment);
        return apartment;
    }

    public House addHouse(CityZone zone, String propertyCode, String streetAddress, String city, float area, int bedrooms, int bathrooms, int totalGarages, float listedMonthlyRent, float salePrice, PropertyOwner owner) {
        House house = new House(zone, propertyCode, streetAddress, city, area, bedrooms, bathrooms, totalGarages, listedMonthlyRent, salePrice, owner);
        properties.add(house);
        owner.addProperty(house);
        return house;
    }

    // property stuff

    public Property findProperty(String propertyCode) {
     for (Property property : properties) {
     if (property.getPropertyCode().equals(propertyCode)) {
    return property;
            }
        }
        return null;
    }

    public PropertyOwner getCurrentOwner(Property property) {
        return property.getCurrentOwner();
    }

    // only looks at available ones, the filters are handled by matches() in Property
    public List<Property> searchAvailableProperties(PropertyType type, String buildingCode, String zoneCode, int minBedrooms, float minArea, float maxArea, float minRent, float maxRent) {
        List<Property> results = new ArrayList<>();
        for (Property property : properties) {
            if (property.getStatus() == PropertyStatus.AVAILABLE && property.matches(type, buildingCode, zoneCode, minBedrooms, minArea, maxArea, minRent, maxRent)) {
    results.add(property);
            }
        }
        return results;
    }

    public List<Property> getPropertiesOf(PropertyOwner owner) {
        return owner.getOwnedProperties();
    }

    // people stuff

    // checks owners and tenants together so the same ID cant be used twice
    public boolean isPersonIDUnique(IdentificationType idType, String idNumber) {
     for (Person person : people) {
     if (person.hasSameIdentification(idType, idNumber)) {
       return false;
         }}
        return true;
    }

    public PropertyOwner addOwner(IdentificationType idType, String idNumber, String firstName, String lastName, String mailingAddress, String phoneNumber, PhoneType phoneType, String email, String bankAccount) {
        PropertyOwner owner = new PropertyOwner(idType, idNumber, firstName, lastName, mailingAddress,
                phoneNumber, phoneType, email, bankAccount);
        people.add(owner);
        return owner;
    }

    public Tenant addTenant(IdentificationType idType, String idNumber, String firstName, String lastName, String mailingAddress, String phoneNumber, PhoneType phoneType, String email) {
        Tenant tenant = new Tenant(idType, idNumber, firstName, lastName, mailingAddress, phoneNumber, phoneType, email);
        people.add(tenant);
        return tenant;
    }

    public PropertyOwner findOwner(IdentificationType idType, String idNumber) {
        for (Person person : people) {
         if (person instanceof PropertyOwner && person.hasSameIdentification(idType, idNumber)) {
        return (PropertyOwner) person;
            }
        }
        return null;}

    // part of the last name is enough, not case sensitive
    public List<PropertyOwner> searchOwners(String lastName) {
        List<PropertyOwner> results = new ArrayList<>();
 for (Person person : people) {
   if (person instanceof PropertyOwner && person.getLastName().toLowerCase().contains(lastName.toLowerCase())) {
     results.add((PropertyOwner) person);
            }
        }
        return results;
    }

    public List<Tenant> searchTenants(String lastName) {
     List<Tenant> results = new ArrayList<>();
     for (Person person : people) {
     if (person instanceof Tenant && person.getLastName().toLowerCase().contains(lastName.toLowerCase())) {
        results.add((Tenant) person);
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
