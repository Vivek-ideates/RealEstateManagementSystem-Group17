package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Property {
    private final String propertyCode;
    private final float area;
    private final int bedrooms;
    private final int bathrooms;
    private float listedMonthlyRent;
    private float salePrice;
    private PropertyStatus status;
    private LocalDate ownerSince;
    private PropertyOwner currentOwner; 
    private final List<Ownership> previousOwners = new ArrayList<>(); 
    private final List<RentalAgreement> agreements = new ArrayList<>();

    public Property(String propertyCode, float area, int bedrooms, int bathrooms, float listedMonthlyRent, float salePrice, PropertyOwner owner) {
        this.propertyCode = propertyCode;
        this.area = area;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.listedMonthlyRent = listedMonthlyRent;
        this.salePrice = salePrice;
        this.currentOwner = owner;
        this.ownerSince = LocalDate.now();
        this.status = PropertyStatus.AVAILABLE; 
    }
    public String getPropertyCode() {
    return propertyCode;
    }
    public float getArea() {
    return area; }

    public float getListedMonthlyRent() {
      return listedMonthlyRent;
    }

    public PropertyStatus getStatus() {
     return status;
    }

    public void setStatus(PropertyStatus status) {
     this.status = status;
    }

    public abstract PropertyType getType();
    public abstract CityZone getZone();

    public PropertyOwner getCurrentOwner() {
     return currentOwner;
    }
    // saves the old owner in the history, then makes newOwner the owner from transferDate
    public void transferOwnership(PropertyOwner newOwner, LocalDate transferDate) {
        previousOwners.add(new Ownership(currentOwner, ownerSince, transferDate));
        currentOwner.removeProperty(this);
        newOwner.addProperty(this);
        currentOwner = newOwner;
        ownerSince = transferDate;
    }

    public void addAgreement(RentalAgreement agreement) {
        agreements.add(agreement);
    }
    
    public List<RentalAgreement> getAgreements() {
        return new ArrayList<>(agreements);
    }
    // the agreement that is running on that date, or null if nobody is renting then
    public RentalAgreement getActiveAgreement(LocalDate date) {
     for (RentalAgreement agreement : agreements) {
        if (agreement.isActiveOn(date)) {
    return agreement;
        }
        }
        return null;
    }

    // true if no rental agreement overlaps the period, so it can be rented for those dates
    public boolean isFreeBetween(LocalDate startDate, LocalDate endDate) {
  for (RentalAgreement agreement : agreements) {
     if (agreement.overlaps(startDate, endDate)) {
     return false;
        }    }
        return true;}

    //a filter left empty (null, "" or 0) is ignored
    public boolean matches(PropertyType type, String buildingCode, String zoneCode, int minBedrooms,
    float minArea, float maxArea, float minRent, float maxRent) {
        if (type != null && getType() != type) {
        return false;
        }
        if (buildingCode != null && !buildingCode.isEmpty()) {
            if (!(this instanceof Apartment)
         || !((Apartment) this).getBuilding().getBuildingCode().equals(buildingCode)) {
                return false;
            }}
        if (zoneCode != null && !zoneCode.isEmpty() && !getZone().getZoneCode().equals(zoneCode)) {
            return false;}
        if (minBedrooms > 0 && bedrooms < minBedrooms) {
            return false;}
        if (minArea > 0 && area < minArea) {
            return false;
    }
        if (maxArea > 0 && area > maxArea) {
            return false;
    }
        if (minRent > 0 && listedMonthlyRent < minRent) {
            return false;
    }
        if (maxRent > 0 && listedMonthlyRent > maxRent) {
            return false;
     }
        return true;
    }

    public int getBedrooms() {
        return bedrooms;
    }

    public int getBathrooms() {
        return bathrooms;
    }

    public float getSalePrice() {
        return salePrice;
    }

    public LocalDate getOwnerSince() {
        return ownerSince;
    }
}
