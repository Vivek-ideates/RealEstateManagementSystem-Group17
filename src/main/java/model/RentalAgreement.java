package model;

import java.time.LocalDate;

public class RentalAgreement extends Agreement {
    private final Tenant tenant;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final float agreedMonthlyRent;
    private LocalDate terminationDate;  

    public RentalAgreement(String agreementCode, Property property, Tenant tenant, LocalDate startDate, LocalDate endDate, float agreedMonthlyRent) {super(agreementCode, property);
        this.tenant = tenant;
        this.startDate = startDate;
        this.endDate = endDate;
        this.agreedMonthlyRent = agreedMonthlyRent;
        this.terminationDate = null;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public float getAgreedMonthlyRent() {
        return agreedMonthlyRent;
    }

    public Tenant getTenant() {
        return tenant;
    }

    public void terminate(LocalDate terminationDate) {
        this.terminationDate = terminationDate;
    }

    // the day the agreement really ends which the termination date if it was ended early, otherwise the end date
    private LocalDate getActualEndDate() {
        if (terminationDate != null && terminationDate.isBefore(endDate)) {
            return terminationDate;
        }
        return endDate;
    }

    // true if the tenant is renting on that date (start and end days included)
    public boolean isActiveOn(LocalDate date) {
        return !date.isBefore(startDate) && !date.isAfter(getActualEndDate());
    }
    // true if this agreement shares at least one day with the given period
    public boolean overlaps(LocalDate startDate, LocalDate endDate) {
    return !this.startDate.isAfter(endDate) && !startDate.isAfter(getActualEndDate());
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    // true if the agreement is over by that date (uses the termination date if it was ended early)
    public boolean isFinishedBy(LocalDate date) {
        return date.isAfter(getActualEndDate());
    }
}
