package cli;

import java.util.List;
import java.time.LocalDate;
import model.RealEstateCompany;
import model.Agreement;
import model.Apartment;
import model.Building;
import model.CityZone;
import model.House;
import model.IdentificationType;
import model.Person;
import model.PersonRole;
import model.PhoneType;
import model.Property;
import model.PropertyOwner;
import model.PropertyType;
import model.RentalAgreement;
import model.SaleAgreement;
import model.Tenant;

public class MainMenu {


    public static void main(String[] args) {
        InputHelper inputHelper = new InputHelper();
        RealEstateCompany company = new RealEstateCompany("Example Company", "123 Main Street", "Victoria", "1234567890");
        initializeCompany(company);

        int option;

        do {
            displayMenu();

            option = inputHelper.readInt("Select an option: ", 0, 12);

            switch (option) {
                case 1:
                    registerPersonInputForm(inputHelper, company);
                    break;

                case 2:
                    registerPropertyInputForm(inputHelper, company);
                    break;

                case 3:
                    registerRentalAgreementInputForm(inputHelper, company);
                    break;

                case 4:
                    sellPropertyInputForm(inputHelper, company);
                    break;
                
                case 5:
                    searchPropertiesInputForm(inputHelper, company);
                    break;
                
                case 6:
                    reportRentalsInputForm(inputHelper, company);
                    break;
                
                case 7:
                    estimateRentOrManagementInputForm(inputHelper, company);
                    break;

                case 8:
                    modifyOrDeleteClientInputForm(inputHelper, company);
                    break;

                case 9:
                    modifyOrDeletePropertyInputForm(inputHelper, company);
                    break;
                
                case 10:
                    displayProperties(company);
                    break;

                case 11:
                    displayClients(company);
                    break;

                case 12:
                    displayAgreements(company);
                    break;

                case 0:
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("====== Invalid option - Please try again ======");
                    break;
            }
            if (option != 0) {
                inputHelper.readLine("Press Enter to continue...");
            }

        } while (option != 0);
        inputHelper.close();
    }




    private static void displayMenu() {
        clearScreen();
        System.out.println("\n=== REAL ESTATE COMPANY ===");
        System.out.println("1. Register property owner or tenant");
        System.out.println("2. Register house or apartment");
        System.out.println("3. Rent property to tenant");
        System.out.println("4. Sell property");
        System.out.println("5. Search properties using filters");
        System.out.println("6. Report rentals during a range of dates");
        System.out.println("7. Estimate rent and management amounts for a property");
        System.out.println("8. Modify or delete a client");
        System.out.println("9. Modify or delete a property");
        System.out.println("10. Display properties");
        System.out.println("11. Display clients");
        System.out.println("12. Display agreements");
        System.out.println("0. Exit");
    }




    private static void registerPersonInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Register person ---");

        IdentificationType idType = input.readEnum("ID Type: ", IdentificationType.class);
        String firstName = input.readNonBlank("First Name: ");
        String lastName = input.readNonBlank("Last Name: ");
        String idNumber = input.readNonBlank("ID Number: ");
        String mailingAddress = input.readNonBlank("Mailing Address: ");
        PhoneType phoneType = input.readEnum("Phone Type: ", PhoneType.class);
        String phoneNumber = input.readNonBlank("Phone Number: ");
        String email = input.readNonBlank("Email: ");

        if (!company.isPersonIDUnique(idType, idNumber)) {
            System.out.println("Could not register person: ID number already exists");
            return;
        }

        PersonRole personRole = input.readEnum("Owner or Tenant: ", PersonRole.class);

        try {

            switch (personRole) {

                case OWNER:
                    String bankAccount = input.readNonBlank("Bank Account: ");
                    company.addOwner(idType, idNumber, firstName, lastName, mailingAddress, phoneNumber, phoneType, email, bankAccount);
                    System.out.println("=====> Owner registered successfully.");
                    break;

                case TENANT:
                    company.addTenant(idType, idNumber, firstName, lastName, mailingAddress, phoneNumber, phoneType, email);
                    System.out.println("=====> Tenant registered successfully.");
                    break;
            } 
        } catch (IllegalArgumentException e) {
            System.out.println("Could not register person: " + e.getMessage());
        }

    }




    private static void registerPropertyInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Register property ---");

        PropertyType propertyType = input.readEnum("Apartment or House: ", PropertyType.class);

        switch (propertyType) {

            case APARTMENT:
                registerApartmentInputForm(input, company);
                break;
            
            case HOUSE:
                registerHouseInputForm(input, company);
                break;
        }
    }




    private static void registerApartmentInputForm(InputHelper input, RealEstateCompany company) {
        String buildingName = input.readNonBlank("Building name or code: ");

        List<Building> buildings = company.searchBuildings(buildingName);

        if (buildings.isEmpty()) {
            System.out.println("Registration Failed: No building with that name or code was found.");
            return;
        }

        Building building = selectBuilding(input, buildings);

        PropertyOwner owner = selectOwner(input, company);

        if (owner == null) {
            System.out.println("Registration Failed: No property owner selected.");
            return;
        }

        String propertyCode = input.readNonBlank("Property code: ");
        String unitNumber = input.readNonBlank("Unit number: ");
        int floor = input.readInt("Floor: ", -1000, 1000);
        double area = input.readDouble("Area (m2): ", -1000000, 1000000);
        int bedrooms = input.readInt("Bedrooms: ", -1000, 1000);
        int bathrooms = input.readInt("Bathrooms: ", -1000, 1000);
        double rent = input.readDouble("Listed monthly rent: ", -1000000000, 1000000000);
        double salePrice = input.readDouble("Sale price: ", -1000000000, 1000000000);

        try {
            Apartment apartment = company.addApartment(building, propertyCode, unitNumber, floor, (float) area,
                    bedrooms, bathrooms, (float) rent, (float) salePrice, owner);
            System.out.println("=====> Apartment " + apartment.getPropertyCode() + " registered successfully.");
            printSuggestedRent(company, apartment);
        } catch (IllegalArgumentException e) {
            System.out.println("Registration Failed: " + e.getMessage());
        }
    }




    private static void registerHouseInputForm(InputHelper input, RealEstateCompany company) {
        String zoneCode = input.readNonBlank("Zone code: ");

        PropertyOwner owner = selectOwner(input, company);

        if (owner == null) {
            System.out.println("Registration Failed: No property owner selected.");
            return;
        }

        String propertyCode = input.readNonBlank("Property code: ");
        String streetAddress = input.readNonBlank("Street address: ");
        String city = input.readNonBlank("City: ");
        double area = input.readDouble("Area (m2): ", -1000000, 1000000);
        int bedrooms = input.readInt("Bedrooms: ", -1000, 1000);
        int bathrooms = input.readInt("Bathrooms: ", -1000, 1000);
        int garages = input.readInt("Garages: ", -1000, 1000);
        double rent = input.readDouble("Listed monthly rent: ", -1000000000, 1000000000);
        double salePrice = input.readDouble("Sale price: ", -1000000000, 1000000000);

        try {
            // findZone gives null for a zone that doesnt exist, and addHouse rejects it
            House house = company.addHouse(company.findZone(zoneCode), propertyCode, streetAddress, city, (float) area,
                    bedrooms, bathrooms, garages, (float) rent, (float) salePrice, owner);
            System.out.println("=====> House " + house.getPropertyCode() + " registered successfully.");
            printSuggestedRent(company, house);
        } catch (IllegalArgumentException e) {
            System.out.println("Registration Failed: " + e.getMessage());
        }
    }




    private static void printSuggestedRent(RealEstateCompany company, Property property) {
        try {
            System.out.printf("Suggested rent: $%.2f%n", company.getSuggestedRent(property));
        } catch (IllegalArgumentException e) {
            System.out.println("Suggested rent: not available (" + e.getMessage() + ")");
        }
    }




    private static PropertyOwner selectOwner(InputHelper input, RealEstateCompany company) {
        String lastName = input.readNonBlank("Owner's last name: ");

        List<PropertyOwner> owners = company.searchOwners(lastName);

        if (owners.isEmpty()) {
            System.out.println("No owner was found with that last name.");
            return null;
        }

        PropertyOwner owner;

        System.out.println("\n--- Owners ---");

        for (int i = 0; i < owners.size(); i++) {
            owner = owners.get(i);
            System.out.println((i + 1) + ". " + owner.getFirstName() + " " + owner.getLastName());
        }

        int selection = input.readInt("Select owner: ", 1, owners.size());

        return owners.get(selection - 1);
    }




    private static Building selectBuilding(InputHelper input, List<Building> buildings) {
        System.out.println("\n--- Buildings ---");

        for (int i = 0; i < buildings.size(); i++) {
            System.out.println((i + 1) + ". " + buildings.get(i).getName());
        }

        int selection = input.readInt("Select building: ", 1, buildings.size());

        return buildings.get(selection - 1);
    }




    private static void registerRentalAgreementInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Rent Property ---");

        String propertyCode = input.readNonBlank("Enter property code: ");

        Property property = company.findProperty(propertyCode);

        if (property == null) {
            System.out.println("Property not found");
            return;
        }

        PropertyOwner owner = company.getCurrentOwner(property);
        List<RentalAgreement> agreements = company.getAgreementsOf(property);

        System.out.println("\n--- Property Information ---");
        System.out.println("Property Code: " + property.getPropertyCode());
        System.out.println("Status: " + property.getStatus());
        System.out.println("Current Owner: " + owner.getFullName());
        System.out.printf("Listed Monthly Rent: $%.2f%n", property.getListedMonthlyRent());
        try {
            System.out.printf("Suggested Monthly Rent: $%.2f%n", company.getSuggestedRent(property));
        } catch (IllegalArgumentException e) {
            System.out.println("Suggested Monthly Rent: not available (" + e.getMessage() + ")");
        }

        System.out.println("\nExisting Rental Agreements:");

        if (agreements.isEmpty()) {
            System.out.println("No existing rental agreements.");
        } else {
            for (RentalAgreement agreement : agreements) {
                System.out.println(agreement.getAgreementCode() + ": " + agreement.getStartDate() + " to " + agreement.getEndDate()
                        + " (" + agreement.getTenant().getFullName() + ")");
            }
        }

        System.out.println("\n--- Find Tenant ---");

        String lastName = input.readNonBlank("Enter tenant's last name: ");

        List<Tenant> tenants = company.searchTenants(lastName);

        if (tenants.isEmpty()) {
            System.out.println("Rental Failed: No registered tenant has that last name.");
            return;
        }

        System.out.println("\nMatching Tenants:");

        for (int i = 0; i < tenants.size(); i++) {
            Tenant tenant = tenants.get(i);
            System.out.println((i + 1) + ". " + tenant.getFullName() + " | ID: " + tenant.getIdNumber());
        }

        Tenant tenant = tenants.get(input.readInt("Select a tenant: ", 1, tenants.size()) - 1);

        System.out.println("\n--- Rental Agreement Details ---");

        LocalDate startDate = input.readDate("Enter start date (YYYY-MM-DD): ");
        LocalDate endDate = input.readDate("Enter end date (YYYY-MM-DD): ");
        double agreedMonthlyRent = input.readDouble("Enter agreed monthly rent: ", -1000000000, 1000000000);

        System.out.println("\n1. Confirm");
        System.out.println("0. Cancel");

        if (input.readInt("Confirm rental agreement registration: ", 0, 1) != 1) {
            System.out.println("Rental agreement registration cancelled.");
            return;
        }

        try {
            RentalAgreement agreement = company.addRentalAgreement(property, tenant, startDate, endDate, (float) agreedMonthlyRent);

            System.out.println("\n=====> Rental agreement " + agreement.getAgreementCode() + " registered successfully!");
            System.out.println("Tenant: " + tenant.getFullName());
            System.out.println("Owner: " + owner.getFullName());
            System.out.println("Period: " + startDate + " to " + endDate);
            System.out.printf("Agreed Monthly Rent: $%.2f%n", agreedMonthlyRent);
            try {
                System.out.printf("Commission (management amount): $%.2f%n", company.calculateManagementAmount(property, (float) agreedMonthlyRent));
                System.out.printf("Owner's Net Amount: $%.2f%n", company.calculateOwnerNetAmount(property, (float) agreedMonthlyRent));
            } catch (IllegalArgumentException e) {
                System.out.println("Commission not available: " + e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Rental Failed: " + e.getMessage());
        }
    }




    private static void sellPropertyInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Sell property ---");

        String propertyCode = input.readNonBlank("Enter property code: ");

        Property property = company.findProperty(propertyCode);

        if (property == null) {
            System.out.println("Property code not found.");
            return;
        }

        System.out.println("\n--- Property Information ---");
        System.out.println("Property Code: " + property.getPropertyCode());
        System.out.println("Status: " + property.getStatus());
        System.out.println("Current Owner: " + property.getCurrentOwner().getFullName());
        System.out.printf("Listed Sale Price: $%.2f%n", property.getSalePrice());

        System.out.println("\n--- Seller ---");
        IdentificationType sellerIdType = input.readEnum("Enter seller's ID type: ", IdentificationType.class);
        String sellerIdNumber = input.readNonBlank("Enter seller's ID number: ");
        PropertyOwner seller = company.findOwner(sellerIdType, sellerIdNumber);

        System.out.println("\n--- Buyer ---");
        IdentificationType buyerIdType = input.readEnum("Enter buyer's ID type: ", IdentificationType.class);
        String buyerIdNumber = input.readNonBlank("Enter buyer's ID number: ");
        PropertyOwner buyer = company.findOwner(buyerIdType, buyerIdNumber);

        System.out.println("\n--- Sale Information ---");
        LocalDate saleDate = input.readDate("Enter sale date (YYYY-MM-DD): ");
        double agreedSalePrice = input.readDouble("Enter agreed sale price: ", -1000000000, 1000000000);
        double commissionPercentage = input.readDouble("Enter commission percentage: ", -1000, 1000);
        String deedTransferNumber = input.readNonBlank("Enter deed transfer number: ");

        try {
            float[] amounts = company.previewSale((float) agreedSalePrice, (float) commissionPercentage);

            System.out.println("\n--- Property Sale Summary ---");
            System.out.println("Property Code: " + property.getPropertyCode());
            System.out.println("Buyer: " + (buyer == null ? "(not a registered owner)" : buyer.getFullName()));
            System.out.println("Sale Date: " + saleDate);
            System.out.printf("Agreed Sale Price: $%.2f%n", agreedSalePrice);
            System.out.printf("Commission (%.1f%%): $%.2f%n", commissionPercentage, amounts[0]);
            System.out.printf("Seller Net Amount: $%.2f%n", amounts[1]);

            System.out.println("\n1. Confirm");
            System.out.println("0. Cancel");

            if (input.readInt("Select an option: ", 0, 1) != 1) {
                System.out.println("Property sale cancelled.");
                return;
            }

            SaleAgreement sale = company.addSaleAgreement(property, seller, buyer, saleDate, (float) agreedSalePrice,
                    (float) commissionPercentage, deedTransferNumber);

            System.out.println("\n=====> Sale " + sale.getAgreementCode() + " completed.");
            System.out.printf("Commission: $%.2f%n", sale.calculateCommission());
            System.out.printf("Seller's Net Amount: $%.2f%n", sale.calculateSellerNet());
            System.out.println("New Owner: " + property.getCurrentOwner().getFullName());
            System.out.println("Status: " + property.getStatus());
        } catch (IllegalArgumentException e) {
            System.out.println("Sale Failed: " + e.getMessage());
        }
    }




    private static void searchPropertiesInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Search properties ---");
        System.out.println("Leave a filter blank to skip it.");

        PropertyType type = null;
        while (true) {
            String typeText = input.readLine("Type (APARTMENT/HOUSE): ").trim();
            if (typeText.isEmpty()) {
                break;
            }
            try {
                type = PropertyType.valueOf(typeText.toUpperCase());
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("Type must be APARTMENT or HOUSE.");
            }
        }

        String buildingCode = input.readLine("Building code: ").trim();
        String zoneCode = input.readLine("Zone code: ").trim();
        int minBedrooms = input.readOptionalInt("Minimum bedrooms: ");
        double minArea = input.readOptionalDouble("Minimum area (m2): ");
        double maxArea = input.readOptionalDouble("Maximum area (m2): ");
        double minRent = input.readOptionalDouble("Minimum monthly rent: ");
        double maxRent = input.readOptionalDouble("Maximum monthly rent: ");

        try {
            List<Property> results = company.searchAvailableProperties(type, buildingCode, zoneCode, minBedrooms,
                    (float) minArea, (float) maxArea, (float) minRent, (float) maxRent);

            if (results.isEmpty()) {
                System.out.println("No available properties match those filters.");
                return;
            }

            System.out.printf("%-10s %-10s %-6s %-9s %10s %12s %14s%n",
                    "CODE", "TYPE", "ZONE", "BEDROOMS", "AREA (m2)", "RENT", "AVAILABLE FROM");
            System.out.println("-------------------------------------------------------------------------------");
            for (Property property : results) {
                System.out.printf("%-10s %-10s %-6s %-9d %10.1f %12.2f %14s%n",
                        property.getPropertyCode(),
                        property.getType(),
                        property.getZone().getZoneCode(),
                        property.getBedrooms(),
                        property.getArea(),
                        property.getListedMonthlyRent(),
                        company.getAvailableFrom(property));
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Could not search: " + e.getMessage());
        }
    }




    private static void reportRentalsInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Report rentals and sales ---");

        LocalDate startDate = input.readDate("Enter start date (YYYY-MM-DD): ");
        LocalDate endDate = input.readDate("Enter end date (YYYY-MM-DD): ");

        List<Agreement> agreements;
        try {
            agreements = company.getAgreementsBetween(startDate, endDate);
        } catch (IllegalArgumentException e) {
            System.out.println("Report Failed: " + e.getMessage());
            return;
        }

        System.out.println("\n--- Transactions from " + startDate + " to " + endDate + " ---");

        if (agreements.isEmpty()) {
            System.out.println("No rentals or sales in this period.");
            return;
        }

        for (Agreement agreement : agreements) {
            System.out.println("------------------------------");
            System.out.println("Agreement Code: " + agreement.getAgreementCode());
            System.out.println("Property Code: " + agreement.getProperty().getPropertyCode());

            if (agreement instanceof RentalAgreement) {
                RentalAgreement rentalAgreement = (RentalAgreement) agreement;
                System.out.println("Type: Rental");
                System.out.println("Tenant: " + rentalAgreement.getTenant().getFullName());
                System.out.println("Period: " + rentalAgreement.getStartDate() + " to " + rentalAgreement.getEndDate());
                System.out.printf("Agreed Monthly Rent: $%.2f%n", rentalAgreement.getAgreedMonthlyRent());
            } else if (agreement instanceof SaleAgreement) {
                SaleAgreement saleAgreement = (SaleAgreement) agreement;
                System.out.println("Type: Sale");
                System.out.println("Seller: " + saleAgreement.getSeller().getFullName());
                System.out.println("Buyer: " + saleAgreement.getBuyer().getFullName());
                System.out.println("Sale Date: " + saleAgreement.getSaleDate());
                System.out.printf("Agreed Sale Price: $%.2f%n", saleAgreement.getAgreedSalePrice());
            }
        }

        System.out.println("------------------------------");
        System.out.println(agreements.size() + " transaction(s) found.");
    }




    private static void estimateRentOrManagementInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Estimation ---");

        String propertyCode = input.readNonBlank("Property code: ");
        Property property = company.findProperty(propertyCode);

        if (property == null) {
            System.out.println("Property not found.");
            return;
        }

        System.out.println("\nProperty: " + property.getPropertyCode() + " (" + property.getType() + ")");
        System.out.println("Zone: " + property.getZone().getZoneCode());
        System.out.printf("Area: %.1f m2%n", property.getArea());
        System.out.printf("Listed monthly rent: $%.2f%n", property.getListedMonthlyRent());

        try {
            float suggestedRent = company.getSuggestedRent(property);
            System.out.printf("Suggested monthly rent: $%.2f%n", suggestedRent);
            System.out.printf("Difference (listed - suggested): $%.2f%n", company.getRentDifference(property));

            double rent = input.readOptionalDouble("\nMonthly rent to estimate for (blank = listed rent): ");
            if (rent == 0) {
                rent = property.getListedMonthlyRent();
            }

            float managementAmount = company.calculateManagementAmount(property, (float) rent);
            float ownerNet = company.calculateOwnerNetAmount(property, (float) rent);

            System.out.printf("For a rent of $%.2f:%n", rent);
            System.out.printf("  Management amount (company): $%.2f%n", managementAmount);
            System.out.printf("  Owner's net amount: $%.2f%n", ownerNet);
        } catch (IllegalArgumentException e) {
            System.out.println("Could not estimate: " + e.getMessage());
        }
    }




    private static void modifyOrDeleteClientInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Modify or delete client ---");

        IdentificationType idType = input.readEnum("ID Type: ", IdentificationType.class);
        String idNumber = input.readNonBlank("ID Number: ");
        Person person = company.findClient(idType, idNumber);

        if (person == null) {
            System.out.println("Client not found.");
            return;
        }

        System.out.println("\n--- Current details ---");
        displayPerson(person);

        System.out.println("\n1. Modify client");
        System.out.println("2. Delete client");
        System.out.println("0. Cancel");
        int option = input.readInt("Select an option: ", 0, 2);

        if (option == 1) {
            modifyClientDetails(input, person);
        } else if (option == 2) {
            String confirm = input.readNonBlank("Are you sure you want to delete " + person.getFullName() + "? (y/n): ");
            if (!confirm.equalsIgnoreCase("y")) {
                System.out.println("Delete cancelled.");
                return;
            }
            try {
                company.removeClient(person);
                System.out.println("=====> Client deleted successfully.");
            } catch (IllegalArgumentException e) {
                System.out.println("Could not delete client: " + e.getMessage());
            }
        } else {
            System.out.println("Operation cancelled.");
        }
    }

    private static void modifyClientDetails(InputHelper input, Person person) {
        boolean isOwner = person instanceof PropertyOwner;
        int option;

        do {
            System.out.println("\nSelect a detail to modify:");
            System.out.println("1. First name");
            System.out.println("2. Last name");
            System.out.println("3. Mailing address");
            System.out.println("4. Phone number");
            System.out.println("5. Phone type");
            System.out.println("6. Email");
            if (isOwner) {
                System.out.println("7. Bank account");
            }
            System.out.println("0. Done");

            option = input.readInt("Select an option: ", 0, isOwner ? 7 : 6);

            try {
                switch (option) {
                    case 1:
                        person.setFirstName(input.readLine("New first name: "));
                        break;
                    case 2:
                        person.setLastName(input.readLine("New last name: "));
                        break;
                    case 3:
                        person.setMailingAddress(input.readLine("New mailing address: "));
                        break;
                    case 4:
                        person.setPhoneNumber(input.readLine("New phone number: "));
                        break;
                    case 5:
                        person.setPhoneType(input.readEnum("New phone type: ", PhoneType.class));
                        break;
                    case 6:
                        person.setEmail(input.readLine("New email: "));
                        break;
                    case 7:
                        ((PropertyOwner) person).setBankAccount(input.readLine("New bank account: "));
                        break;
                    default:
                        break;
                }
                if (option != 0) {
                    System.out.println("=====> Client updated.");
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Could not update client: " + e.getMessage());
            }
        } while (option != 0);

        System.out.println("\n--- Updated details ---");
        displayPerson(person);
    }




    private static void modifyOrDeletePropertyInputForm(InputHelper input, RealEstateCompany company) {
        System.out.println("\n--- Modify or delete property ---");

        String propertyCode = input.readNonBlank("Property Code: ");
        Property property = company.findProperty(propertyCode);

        if (property == null) {
            System.out.println("Modification Failed: Property not found");
            return;
        }

        System.out.println("\n--- Current Property Information ---");

        System.out.println("Property Code: " + property.getPropertyCode());
        System.out.println("Area: " + property.getArea() + " m2");
        System.out.println("Bedrooms: " + property.getBedrooms());
        System.out.println("Bathrooms: " + property.getBathrooms());
        System.out.println("Listed Monthly Rent: " + property.getListedMonthlyRent());
        System.out.println("Sale Price: " + property.getSalePrice());
        System.out.println("Status: " + String.valueOf(property.getStatus()));
        System.out.println("Owner Since: " + property.getOwnerSince());

        if (property instanceof Apartment) {
            Apartment apartment = (Apartment) property;

            System.out.println("Type: Apartment");
            System.out.println("Unit Number: " + apartment.getUnitNumber());
            System.out.println("Floor: " + apartment.getFloor());
        } else if (property instanceof House) {
            House house = (House) property;

            System.out.println("Type: House");
            System.out.println("Street Address: " + house.getStreetAddress());
            System.out.println("City: " + house.getCity());
            System.out.println("Total Garages: " + house.getTotalGarages());
        }

        System.out.println("\n--- Options ---");
        System.out.println("1. Modify property");
        System.out.println("2. Delete property");
        System.out.println("0. Cancel");

        int option = input.readInt("Select an option: ", 0, 2);

        switch (option) {

            case 1:
                modifyPropertyAttributes(input, property);
                break;

            case 2:
                deletePropertyInputForm(input, company, property);
                break;

            case 0:
                System.out.println("Operation cancelled.");
                break;
        }

    }




    private static void modifyPropertyAttributes(InputHelper input, Property property) {
        System.out.println("\n--- Modify Property ---");
        System.out.println("Property Code: " + property.getPropertyCode());

        System.out.println("\nSelect an attribute to modify:");
        System.out.println("1. Area");
        System.out.println("2. Number of bathrooms");
        System.out.println("3. Number of bedrooms");
        System.out.println("4. Listed monthly rent");
        System.out.println("5. Sale price");

        if (property instanceof Apartment) {
            System.out.println("6. Unit Number");
            System.out.println("7. Floor");
        } else if (property instanceof House) {
            System.out.println("6. Street Address");
            System.out.println("7. City");
            System.out.println("8. Total Garages");
        }

        System.out.println("0. Cancel");

        int maxOption = property instanceof House ? 8 : 7;
        int option = input.readInt("Select an option: ", 0, maxOption);

        // the setters check the new value (and that it isnt rented or sold), so bad input changes nothing
        try {
            switch (option) {
                case 1:
                    property.setArea((float) input.readDouble("Enter new area: ", -1000000, 1000000));
                    break;

                case 2:
                    property.setBathrooms(input.readInt("Enter number of bathrooms: ", -1000, 1000));
                    break;

                case 3:
                    property.setBedrooms(input.readInt("Enter number of bedrooms: ", -1000, 1000));
                    break;

                case 4:
                    property.setListedMonthlyRent((float) input.readDouble("Enter new listed monthly rent: ", -1000000000, 1000000000));
                    break;

                case 5:
                    property.setSalePrice((float) input.readDouble("Enter new sale price: ", -1000000000, 1000000000));
                    break;

                case 6:
                    if (property instanceof Apartment) {
                        ((Apartment) property).setUnitNumber(input.readNonBlank("Enter new unit number: "));
                    } else if (property instanceof House) {
                        ((House) property).setStreetAddress(input.readNonBlank("Enter new street address: "));
                    }
                    break;

                case 7:
                    if (property instanceof Apartment) {
                        ((Apartment) property).setFloor(input.readInt("Enter new floor: ", -1000, 1000));
                    } else if (property instanceof House) {
                        ((House) property).setCity(input.readNonBlank("Enter new city: "));
                    }
                    break;

                case 8:
                    ((House) property).setTotalGarages(input.readInt("Enter new total garages: ", -1000, 1000));
                    break;

                case 0:
                    System.out.println("Modification cancelled.");
                    return;
            }
            System.out.println("\n=====> Property updated successfully!");
        } catch (IllegalArgumentException e) {
            System.out.println("Modification Failed: " + e.getMessage());
        }
    }




    private static void deletePropertyInputForm(InputHelper input, RealEstateCompany company, Property property) {
        System.out.println("\n--- Delete Property ---");

        System.out.println("Are you sure you want to delete this property?");
        System.out.println("1: Yes");
        System.out.println("2: No");

        if (input.readInt("Select an option: ", 1, 2) != 1) {
            System.out.println("Operation cancelled. Property was not deleted.");
            return;
        }

        try {
            company.removeProperty(property);
            System.out.println("=====> Property deleted successfully.");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not delete property: " + e.getMessage());
        }
    }




    private static void displayProperties(RealEstateCompany company) {
        System.out.println("\n--- Properties ---");

        List<Property> properties = company.getProperties();

        if (properties.isEmpty()) {
            System.out.println("There are no registered properties.");
            return;
        }

        System.out.printf("%-6s %-10s %-6s %-22s %8s %5s %5s %10s %12s %-10s %s%n",
                "CODE", "TYPE", "ZONE", "LOCATION", "AREA", "BEDS", "BATHS", "RENT", "SALE PRICE", "STATUS", "OWNER");
        System.out.println("------------------------------------------------------------------------------------------------------------------");

        for (Property property : properties) {
            String location;
            if (property instanceof Apartment) {
                Apartment apartment = (Apartment) property;
                location = apartment.getBuilding().getBuildingCode() + " unit " + apartment.getUnitNumber();
            } else {
                location = ((House) property).getStreetAddress();
            }

            System.out.printf("%-6s %-10s %-6s %-22s %8.1f %5d %5d %10.2f %12.2f %-10s %s%n",
                    property.getPropertyCode(),
                    property.getType(),
                    property.getZone().getZoneCode(),
                    location,
                    property.getArea(),
                    property.getBedrooms(),
                    property.getBathrooms(),
                    property.getListedMonthlyRent(),
                    property.getSalePrice(),
                    property.getStatus(),
                    property.getCurrentOwner().getFullName());
        }
    }




    private static void displayClients(RealEstateCompany company) {
        System.out.println("\n--- Clients ---");

        List<Person> clients = company.getPeople();
        
        if (clients.isEmpty()) {
            System.out.println("No clients are registered.");
            return;
        }

        int index = 1;

        for (Person person : clients) {
            System.out.println("\nClient #" + index++);
            System.out.println("------------------------------");
            if (person instanceof Tenant) {
                System.out.println("Person Type: Tenant");
            } else if (person instanceof PropertyOwner) {
                System.out.println("Person Type: Owner");
            }

            displayPerson(person);

            if (person instanceof PropertyOwner) {
                PropertyOwner owner = (PropertyOwner) person;
                System.out.println("Bank Account: " + owner.getBankAccount());
            }

            System.out.println("------------------------------");
        }
    }




    private static void displayPerson(Person person) {
        System.out.println("ID Type: " + person.getIdType());
        System.out.println("ID Number: " + person.getIdNumber());
        System.out.println("First Name: " + person.getFirstName());
        System.out.println("Last Name: " + person.getLastName());
        System.out.println("Address: " + person.getMailingAddress());
        System.out.println("Phone: " + person.getPhoneNumber());
        System.out.println("Email: " + person.getEmail());
    }




    private static void displayAgreements(RealEstateCompany company) {
        System.out.println("\n--- Agreements ---");

        List<Agreement> agreements = company.getAgreements();

        if (agreements.isEmpty()) {
            System.out.println("No agreements are registered.");
            return;
        }

        for (Agreement agreement : agreements) {
            System.out.println("------------------------------");
            System.out.println("Agreement Code: " + agreement.getAgreementCode());
            System.out.println("Property Code: " + agreement.getProperty().getPropertyCode());

            if (agreement instanceof RentalAgreement) {
                RentalAgreement rentalAgreement = (RentalAgreement) agreement;
                System.out.println("Agreement Type: Rental Agreement");
                System.out.println("Tenant: " + rentalAgreement.getTenant().getFullName());
                System.out.println("Start Date: " + rentalAgreement.getStartDate());
                System.out.println("End Date: " + rentalAgreement.getEndDate());
                System.out.printf("Agreed Monthly Rent: $%.2f%n", rentalAgreement.getAgreedMonthlyRent());
            } else if (agreement instanceof SaleAgreement) {
                SaleAgreement saleAgreement = (SaleAgreement) agreement;
                System.out.println("Agreement Type: Sale Agreement");
                System.out.println("Seller: " + saleAgreement.getSeller().getFullName());
                System.out.println("Buyer: " + saleAgreement.getBuyer().getFullName());
                System.out.println("Sale Date: " + saleAgreement.getSaleDate());
                System.out.printf("Agreed Sale Price: $%.2f%n", saleAgreement.getAgreedSalePrice());
                System.out.println("Commission Percentage: " + saleAgreement.getCommissionPercentage() + "%");
                System.out.println("Deed Transfer Number: " + saleAgreement.getDeedTransferNumber());
            }
        }
        System.out.println("------------------------------");
    }

    private static void initializeCompany(RealEstateCompany company) {
        CityZone oakBay = company.addZone("Z01", "Oak Bay", 25.0f, 8.0f);
        CityZone gordonHead = company.addZone("Z02", "Gordon Head", 18.0f, 8.0f);
        CityZone langford = company.addZone("Z03", "Langford", 0.0f, 0.0f);   // no rate data yet, for testing FR-07

        Building oakBayBuilding = company.addBuilding("B01", "Oak Bay Building", "152 Fort Street", "Victoria", oakBay, 10, 20, 2020);

        PropertyOwner johnSmith = company.addOwner(IdentificationType.PASSPORT, "OWN01", "John", "Smith", "152 Fort Street", "2501234567", PhoneType.HOME, "johnsmith@gmail.com", "12345");
        PropertyOwner sarahJohnson = company.addOwner(IdentificationType.DRIVERS_LICENSE, "OWN02", "Sarah", "Johnson", "712 Gordon Head Road", "2509876543", PhoneType.MOBILE, "sarahjohnson@hotmail.com", "56789");

        Tenant michaelBrown = company.addTenant(IdentificationType.PROVINCIAL_ID_CARD, "TEN01", "Michael", "Brown", "567 Yates Street", "7781234567", PhoneType.OFFICE, "michaelbrown@yahoo.com");
        Tenant emilyWilson = company.addTenant(IdentificationType.DRIVERS_LICENSE, "TEN02", "Emily", "Wilson", "789 Johnson Street", "7789876543", PhoneType.FAMILY, "emilywilson@outlook.com");
        Tenant davidTaylor = company.addTenant(IdentificationType.PASSPORT, "TEN03", "David", "Taylor", "456 Pandora Street", "6041112222", PhoneType.OTHER, "davidtaylor@icloud.com");

        Apartment oakBayApartment1 = company.addApartment(oakBayBuilding, "A01", "101", 1, 75.0f, 2, 1, 2200.0f, 450000.0f, johnSmith);
        Apartment oakBayApartment2 = company.addApartment(oakBayBuilding, "A02", "201", 2, 95.0f, 3, 2, 2800.0f, 550000.0f, johnSmith);

        House gordonHeadHouse = company.addHouse(gordonHead, "H01", "712 Gordon Head Road", "Victoria", 180.0f, 4, 3, 2, 3500.0f, 950000.0f, sarahJohnson);
        House langfordHouse = company.addHouse(langford, "H02", "88 Goldstream Avenue", "Langford", 160.0f, 3, 2, 1, 2600.0f, 700000.0f, sarahJohnson);

        // dates are based on today so these two are always being rented on demo day
        LocalDate today = LocalDate.now();
        RentalAgreement agreement1 = company.addRentalAgreement(oakBayApartment1, michaelBrown, today.minusMonths(3), today.plusMonths(9), 2200.0f);
        RentalAgreement agreement2 = company.addRentalAgreement(oakBayApartment2, emilyWilson, today.minusMonths(1), today.plusMonths(11), 3500.0f);
    }




    public static void clearScreen() {
    try {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
        } else {
            new ProcessBuilder("clear").inheritIO().start().waitFor();
        }
    } catch (Exception e) {
        // Fallback if commands are restricted
        for (int i = 0; i < 50; i++) {
            System.out.println();
        }
    }
}
}
