package cli;

import java.util.Scanner;

/**
 * Small reusable wrapper around Scanner for line-based console input.
 * Numeric values are parsed from complete lines to avoid Scanner newline issues.
 */
public class InputHelper implements AutoCloseable {
    private final Scanner scanner;

    public InputHelper() {
        this.scanner = new Scanner(System.in);
    }

    public String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    public String readNonBlank(String prompt) {
        while (true) {
            String value = readLine(prompt).trim();
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public int readInt(String prompt, int min, int max) {
        while (true) {
            String value = readLine(prompt).trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) {
                    return number;
                }
                System.out.printf("Enter a whole number between %d and %d.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    public double readDouble(String prompt, double min, double max) {
        while (true) {
            String value = readLine(prompt).trim();
            try {
                double number = Double.parseDouble(value);
                if (Double.isFinite(number) && number >= min && number <= max) {
                    return number;
                }
                System.out.printf("Enter a number between %.2f and %.2f.%n", min, max);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a valid number (use a decimal point if needed).");
            }
        }
    }

    public <E extends Enum<E>> E readEnum(String message, Class<E> enumClass) {
        while (true) {
            String value = readNonBlank(message);

            try {
                return Enum.valueOf(enumClass, value.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input. Available options:");

                for (E constant : enumClass.getEnumConstants()) {
                    System.out.println(constant);
                }
            }
        }
    }

    public Date readDate(String message) {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        formatter.setLenient(false);

        while (true) {
            String value = readNonBlank(message);

            try {
                return formatter.parse(value);
            } catch (ParseException ex) {
                System.out.println("Invalid date. Please use YYYY-MM-DD.");
            }
        }
    }

    @Override
    public void close() {
        scanner.close();
    }

    // blank returns 0, used for optional search filters
    public double readOptionalDouble(String prompt) {
        while (true) {
            String value = readLine(prompt).trim();
            if (value.isEmpty()) {
                return 0;
            }
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a number, or leave it blank.");
            }
        }
    }

    public int readOptionalInt(String prompt) {
        while (true) {
            String value = readLine(prompt).trim();
            if (value.isEmpty()) {
                return 0;
            }
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Please enter a whole number, or leave it blank.");
            }
        }
    }
}
