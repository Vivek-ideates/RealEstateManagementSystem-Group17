package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Property {
    private final String propertyCode;
    private float area;
    private int bedrooms;
    private int bathrooms;
    private float listedMonthlyRent;
    private float salePrice;
    private PropertyStatus status;
    private LocalDate ownerSince;
    private PropertyOwner currentOwner; 
    private final List<Ownership> previousOwners = new ArrayList<>(); 
    private final List<RentalAgreement> agreements = new ArrayList<>();

    public Property(String propertyCode, float area, int bedrooms, int bathrooms, float listedMonthlyRent, float salePrice, PropertyOwner owner) {
        if (propertyCode == null || propertyCode.isBlank()) {
            throw new IllegalArgumentException("Property code cant be empty.");
        }
        if (owner == null) {
            throw new IllegalArgumentException("A property needs a registered owner.");
        }
        checkArea(area);
        checkNotNegative(bedrooms, "Bedrooms");
        checkNotNegative(bathrooms, "Bathrooms");
        checkNotNegative(listedMonthlyRent, "Listed monthly rent");
        checkNotNegative(salePrice, "Sale price");
        this.propertyCode = propertyCode.trim();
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

    public boolean isSold() {
        return status == PropertyStatus.SOLD;
    }

    // true if someone is renting it now, or has a rental that starts later
    public boolean hasCurrentOrFutureRental(LocalDate today) {
        for (RentalAgreement agreement : agreements) {
            if (!agreement.isFinishedBy(today)) {
                return true;
            }
        }
        return false;
    }

    // FR-09: a sold or rented property cant be changed
    protected void checkCanBeChanged() {
        if (isSold()) {
            throw new IllegalArgumentException("This property has been sold, so it cant be changed.");
        }
        if (hasCurrentOrFutureRental(LocalDate.now())) {
            throw new IllegalArgumentException("This property is rented, so it cant be changed.");
        }
    }

    public void setArea(float area) {
        checkCanBeChanged();
        checkArea(area);
        this.area = area;
    }

    public void setBedrooms(int bedrooms) {
        checkCanBeChanged();
        checkNotNegative(bedrooms, "Bedrooms");
        this.bedrooms = bedrooms;
    }

    public void setBathrooms(int bathrooms) {
        checkCanBeChanged();
        checkNotNegative(bathrooms, "Bathrooms");
        this.bathrooms = bathrooms;
    }

    public void setListedMonthlyRent(float listedMonthlyRent) {
        checkCanBeChanged();
        checkNotNegative(listedMonthlyRent, "Listed monthly rent");
        this.listedMonthlyRent = listedMonthlyRent;
    }

    public void setSalePrice(float salePrice) {
        checkCanBeChanged();
        checkNotNegative(salePrice, "Sale price");
        this.salePrice = salePrice;
    }

    private static void checkArea(float area) {
        if (area <= 0) {
            throw new IllegalArgumentException("Area has to be more than 0.");
        }
    }

    protected static void checkNotNegative(double value, String fieldName) {
        if (value < 0) {
            throw new IllegalArgumentException(fieldName + " cant be negative.");
        }
    }
}
