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

    public IdentificationType getIdType() {
        return idType;
    }

    public String getIdNumber() {
        return idNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMailingAddress() {
        return mailingAddress;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public PhoneType getPhoneType() {
        return phoneType;
    }

    public String getEmail() {
        return email;
    }

    // setters for modifying a client (FR-08). they check the value first so bad input changes nothing

    public void setFirstName(String firstName) {
        this.firstName = checkNotBlank(firstName, "First name");
    }

    public void setLastName(String lastName) {
        this.lastName = checkNotBlank(lastName, "Last name");
    }

    public void setMailingAddress(String mailingAddress) {
        this.mailingAddress = checkNotBlank(mailingAddress, "Mailing address");
    }

    public void setPhoneNumber(String phoneNumber) {
        String phone = checkNotBlank(phoneNumber, "Phone number");
        if (!phone.matches("[0-9 +()-]{7,}")) {
            throw new IllegalArgumentException("Phone number can only have digits, spaces, +, - and brackets (at least 7 characters).");
        }
        this.phoneNumber = phone;
    }

    public void setPhoneType(PhoneType phoneType) {
        if (phoneType == null) {
            throw new IllegalArgumentException("Phone type cant be empty.");
        }
        this.phoneType = phoneType;
    }

    public void setEmail(String email) {
        String value = checkNotBlank(email, "Email");
        if (!value.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email has to look like name@example.com.");
        }
        this.email = value;
    }

    protected String checkNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cant be empty.");
        }
        return value.trim();
    }
}
