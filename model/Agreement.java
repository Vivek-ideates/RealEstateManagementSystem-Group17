package model;

public abstract class Agreement {

    private String agreementCode;
    private Property property;   

    public Agreement(String agreementCode, Property property) {
        this.agreementCode = agreementCode;
        this.property = property;
    }

    public String getAgreementCode() {
        return agreementCode;
    }

    public Property getProperty() {
        return property;
    }
}
