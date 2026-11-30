package model;

import java.time.LocalDate;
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

    // for displaying everything in the cli (copies so the cli cant change our lists)
    public List<Property> getProperties() {
        return new ArrayList<>(properties);
    }

    public List<Person> getPeople() {
        return new ArrayList<>(people);
    }

    public List<Agreement> getAgreements() {
        return new ArrayList<>(agreements);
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
        // 0 means no filter, so only compare min and max when both are set
        if (minBedrooms < 0 || minArea < 0 || maxArea < 0 || minRent < 0 || maxRent < 0) {
            throw new IllegalArgumentException("Filters cant be negative.");
        }
        if (maxArea > 0 && minArea > maxArea) {
            throw new IllegalArgumentException("Minimum area cant be greater than maximum area.");}
        if (maxRent > 0 && minRent > maxRent) {
            throw new IllegalArgumentException("Minimum rent cant be greater than maximum rent.");
        }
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
    // owner or tenant, null if nobody has this ID
    public Person findClient(IdentificationType idType, String idNumber) {
        for (Person person : people) {
            if (person.hasSameIdentification(idType, idNumber)) {
                return person;
            }
        }
        return null;
    }

    // cant delete an owner who still owns something, or a tenant with a rental thats not over yet
    public void removeClient(Person person) {
        if (!people.contains(person)) {
            throw new IllegalArgumentException("That client isnt registered.");
        }
        if (person instanceof PropertyOwner && !((PropertyOwner) person).getOwnedProperties().isEmpty()) {
            throw new IllegalArgumentException("This owner still owns properties, so they cant be deleted.");
        }
        if (person instanceof Tenant) {
            for (RentalAgreement agreement : ((Tenant) person).getAgreements()) {
                if (!agreement.isFinishedBy(LocalDate.now())) {
                    throw new IllegalArgumentException("This tenant has a rental agreement that isnt over yet, so they cant be deleted.");}
            }
        }
        people.remove(person);
    }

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
        if (zone.getReferenceRentPerSqm() <= 0) {
            throw new IllegalArgumentException("Zone " + zone.getZoneCode() + " has no reference rent, cant estimate the rent.");
        }
        return zone.getReferenceRentPerSqm() * property.getArea();
    }

  
    // the company's monthly cut for managing a rental based on the property's zone
    public float calculateManagementAmount(Property property, float agreedMonthlyRent) {
        CityZone zone = property.getZone();
        if (zone.getCommissionPercentage() <= 0) {
            throw new IllegalArgumentException("Zone " + zone.getZoneCode() + " has no commission rate, cant estimate the management amount.");}
        if (agreedMonthlyRent <= 0) {
            throw new IllegalArgumentException("Monthly rent has to be more than 0.");
        }
        return agreedMonthlyRent * zone.getCommissionPercentage() / 100;
    }

    // what the owner actually gets each month after the company takes its cut
    public float calculateOwnerNetAmount(Property property, float agreedMonthlyRent) {
        return agreedMonthlyRent - calculateManagementAmount(property, agreedMonthlyRent);
    }

    // rental stuff

    public List<RentalAgreement> getAgreementsOf(Property property) {
      return property.getAgreements();
    }

    public boolean isPropertyFree(Property property, LocalDate startDate, LocalDate endDate) {
        return property.isFreeBetween(startDate, endDate);}

    // check isPropertyFree first. the code is just AG + a number
    public RentalAgreement addRentalAgreement(Property property, Tenant tenant, LocalDate startDate, LocalDate endDate, float agreedMonthlyRent) {
        String agreementCode = "AG" + (agreements.size() + 1);
      RentalAgreement agreement = new RentalAgreement(agreementCode, property, tenant, startDate, endDate, agreedMonthlyRent);
        agreements.add(agreement);
        property.addAgreement(agreement);
         tenant.addAgreement(agreement);
        property.setStatus(PropertyStatus.RENTED);
        return agreement;
    }

    // if nobody is renting it anymore after this, its available again
    public void terminateAgreement(RentalAgreement agreement, LocalDate terminationDate) {
        agreement.terminate(terminationDate);
        Property property = agreement.getProperty();
      if (property.getActiveAgreement(LocalDate.now()) == null) {
          property.setStatus(PropertyStatus.AVAILABLE);
        }}

    // today if its free right now, otherwise the day after the current rental ends
    public LocalDate getAvailableFrom(Property property) {
        RentalAgreement active = property.getActiveAgreement(LocalDate.now());
        if (active == null) {
         return LocalDate.now();
        }
        return active.getEndDate().plusDays(1);
    }

    // positive = listed rent is higher than suggested, negative = lower
    public float getRentDifference(Property property) {
        return property.getListedMonthlyRent() - getSuggestedRent(property);
    }

    // sale stuff

    // cant sell it while someone is renting it
    public boolean isAvailableForSale(Property property) {
      return property.getActiveAgreement(LocalDate.now()) == null;}

    // [0] = commission for the company, [1] = what the seller gets
    private float[] calculateSaleAmounts(float agreedSalePrice, float commissionPercentage) {
        float commission = agreedSalePrice * commissionPercentage / 100;
       return new float[] {commission, agreedSalePrice - commission};
    }

    // so the user can see the numbers before confirming the sale
    public float[] previewSale(float agreedSalePrice, float commissionPercentage) {
        return calculateSaleAmounts(agreedSalePrice, commissionPercentage);
    }

    // check isAvailableForSale first. seller is whoever owns it right now
    public SaleAgreement addSaleAgreement(Property property, PropertyOwner buyer, LocalDate saleDate, float agreedSalePrice, float commissionPercentage, String deedTransferNumber) {
        PropertyOwner seller = property.getCurrentOwner();
        String agreementCode = "AG" + (agreements.size() + 1);
        SaleAgreement sale = new SaleAgreement(agreementCode, property, seller, buyer, saleDate, agreedSalePrice, commissionPercentage, deedTransferNumber);
      agreements.add(sale);
        changeOwner(property, buyer, saleDate);
        return sale;}

    public void changeOwner(Property property, PropertyOwner newOwner, LocalDate transferDate) {
         property.transferOwnership(newOwner, transferDate);
    }

    // statistics stuff

    // one for each building and then one for everything together at the end
    public List<PropertyStatistics> computeStatistics() {
        List<PropertyStatistics> statistics = new ArrayList<>();
        for (Building building : buildings) {
          float[] rents = building.getRentStatistics();
            statistics.add(new PropertyStatistics(building.getBuildingCode(), building.countByStatus(PropertyStatus.AVAILABLE), building.countByStatus(PropertyStatus.RENTED), rents[0], rents[1], rents[2]));
        }

        int available = 0;
        int rented = 0;
        float min = 0;
         float max = 0;
        float total = 0;
        for (Property property : properties) {
            if (property.getStatus() == PropertyStatus.AVAILABLE) available++;
            if (property.getStatus() == PropertyStatus.RENTED) rented++;
          float rent = property.getListedMonthlyRent();
            if (total == 0 || rent < min) min = rent;
            if (rent > max) max = rent;
            total += rent;
        }
        float average = 0;
        if (!properties.isEmpty()) {
            average = total / properties.size();}
        statistics.add(new PropertyStatistics("All properties", available, rented, min, max, average));
        return statistics;
    }

    // [0] = total rent coming in from the rented apartments right now, [1] = how much of that the company gets
    public float[] calculateBuildingAmounts(Building building) {
        float totalRent = 0;
        float managementTotal = 0;
        for (Apartment apartment : building.getApartments()) {
          RentalAgreement active = apartment.getActiveAgreement(LocalDate.now());
            if (active != null) {
                totalRent += active.getAgreedMonthlyRent();
                managementTotal += calculateManagementAmount(apartment, active.getAgreedMonthlyRent());
            }}
        return new float[] {totalRent, managementTotal};
    }

}
