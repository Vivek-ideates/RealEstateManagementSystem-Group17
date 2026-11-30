package model;

import java.util.ArrayList;
import java.util.List;

public class PropertyOwner extends Person {

    private String bankAccount;
    private List<Property> ownedProperties;

    public PropertyOwner(IdentificationType idType, String idNumber, String firstName, String lastName,
                         String mailingAddress, String phoneNumber, PhoneType phoneType, String email,
                         String bankAccount) {
        super(idType, idNumber, firstName, lastName, mailingAddress, phoneNumber, phoneType, email);
        setBankAccount(bankAccount);
        this.ownedProperties = new ArrayList<>();
    }

    // It's called when this owner buys or registers a property
    public void addProperty(Property property) {
        if (property != null && !ownedProperties.contains(property)) {
            ownedProperties.add(property);
        }
    }

    // It's called when this owner sells or transfers a property away
    public void removeProperty(Property property) {
        ownedProperties.remove(property);
    }

    // It returns a copy so other classes can't change this owner's list directly
    public List<Property> getOwnedProperties() {
        return new ArrayList<>(ownedProperties);
    }

    @Override
    public PersonRole getRole() {
        return PersonRole.OWNER;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public final void setBankAccount(String bankAccount) {
        this.bankAccount = checkNotBlank(bankAccount, "Bank account");
    }
}
