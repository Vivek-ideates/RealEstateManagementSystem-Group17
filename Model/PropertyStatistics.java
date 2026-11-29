package Model;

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

    public float getOccupancyRate() {
        return occupancyRate;
    }
}
