package model;

public abstract class Person {

    private IdentificationType idType;
    private String idNumber;
    private String firstName;
    private String lastName;
    private String mailingAddress;
    private String phoneNumber;
    private PhoneType phoneType;
    private String email;

    public Person(IdentificationType idType, String idNumber, String firstName, String lastName,
                  String mailingAddress, String phoneNumber, PhoneType phoneType, String email) {
        this.idType = idType;
        this.idNumber = idNumber;
        this.firstName = firstName;
        this.lastName = lastName;
        this.mailingAddress = mailingAddress;
        this.phoneNumber = phoneNumber;
        this.phoneType = phoneType;
        this.email = email;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // it is used to stop the same person being registered twice (same ID type and number)
    public boolean hasSameIdentification(IdentificationType idType, String idNumber) {
        return this.idType == idType && this.idNumber.equals(idNumber);
    }

    // each subclass says what kind of person it is (owner, tenant, ...)
    public abstract PersonRole getRole();
}
