package model;

import java.util.ArrayList;
import java.util.List;

public class Tenant extends Person {
    private List<RentalAgreement> agreements;
    public Tenant(IdentificationType idType, String idNumber, String firstName, String lastName, String mailingAddress, String phoneNumber, PhoneType phoneType, String email) {
    super(idType, idNumber, firstName, lastName, mailingAddress, phoneNumber, phoneType, email);
    this.agreements = new ArrayList<>();
    }

    public List<RentalAgreement> getAgreements() {
        return new ArrayList<>(agreements);
    }

    public void addAgreement(RentalAgreement agreement) {
    if (agreement != null && !agreements.contains(agreement)) {
     agreements.add(agreement);
        }
    }
    @Override
    public PersonRole getRole() {
    return PersonRole.TENANT;
    }}