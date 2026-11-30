package model;

import java.time.LocalDate;

public class SaleAgreement extends Agreement {

    private LocalDate saleDate;
    private float agreedSalePrice;
    private float commissionPercentage;
    private String deedTransferNumber;
    private PropertyOwner seller;
    private PropertyOwner buyer;

    // agreementCode is added as the first parameter because the Agreement constructor needs it
    public SaleAgreement(String agreementCode, Property property, PropertyOwner seller, PropertyOwner buyer,
                         LocalDate saleDate, float agreedSalePrice, float commissionPercentage,
                         String deedTransferNumber) {
        super(agreementCode, property);
        this.seller = seller;
        this.buyer = buyer;
        this.saleDate = saleDate;
        this.agreedSalePrice = agreedSalePrice;
        this.commissionPercentage = commissionPercentage;
        this.deedTransferNumber = deedTransferNumber;
    }

    // the company's cut of the sale; commissionPercentage is stored as a percent (5 means 5%)
    public float calculateCommission() {
        return agreedSalePrice * commissionPercentage / 100;
    }

    // what the seller actually receives after the company takes its commission
    public float calculateSellerNet() {
        return agreedSalePrice - calculateCommission();
    }

    public LocalDate getSaleDate() {
        return saleDate;
    }

    public float getAgreedSalePrice() {
        return agreedSalePrice;
    }

    public float getCommissionPercentage() {
        return commissionPercentage;
    }

    public String getDeedTransferNumber() {
        return deedTransferNumber;
    }

    public PropertyOwner getSeller() {
        return seller;
    }

    public PropertyOwner getBuyer() {
        return buyer;
    }
}
