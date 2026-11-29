package model;

public class CityZone {
    private final String zoneCode;
    private final String name;
    private float referenceRentPerSqm;
    private float commissionPercentage;

    public CityZone(String zoneCode, String name, float referenceRentPerSqm, float commissionPercentage) {
        this.zoneCode = zoneCode;
        this.name = name;
        this.referenceRentPerSqm = referenceRentPerSqm;
        this.commissionPercentage = commissionPercentage;
    }
    public String getZoneCode() {
        return zoneCode;}
    public float getReferenceRentPerSqm() {
        return referenceRentPerSqm;
    }
    public float getCommissionPercentage() {
        return commissionPercentage;
    }}
