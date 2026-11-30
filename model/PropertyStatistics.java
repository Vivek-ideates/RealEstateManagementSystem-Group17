package model;

public class PropertyStatistics {

    private String scope;
    private int availableCount;
    private int rentedCount;
    private float occupancyRate;
    private float minRent;
    private float maxRent;
    private float averageRent;

    public PropertyStatistics(String scope, int availableCount, int rentedCount,
                              float minRent, float maxRent, float averageRent) {
        this.scope = scope;
        this.availableCount = availableCount;
        this.rentedCount = rentedCount;
        this.minRent = minRent;
        this.maxRent = maxRent;
        this.averageRent = averageRent;

        // occupancy rate : rented / total x 100, as a percent
        int total = availableCount + rentedCount;
        if (total == 0) {
            this.occupancyRate = 0;   // avoids dividing by zero when there are no properties
        } else {
            this.occupancyRate = (float) rentedCount / total * 100;
        }
    }

    public String getScope() {
        return scope;
    }

    public int getAvailableCount() {
        return availableCount;
    }

    public int getRentedCount() {
        return rentedCount;
    }

    public float getOccupancyRate() {
        return occupancyRate;
    }

    public float getMinRent() {
        return minRent;
    }

    public float getMaxRent() {
        return maxRent;
    }

    public float getAverageRent() {
        return averageRent;
    }
}
