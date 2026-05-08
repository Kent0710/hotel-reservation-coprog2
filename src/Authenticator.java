import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Objects;


public class Authenticator {
    // GIVEN ROLE ACTS AS ENUM
    public final static String CLIENT_AUTH_ROLE_NAME = "client";
    public final static String RECEPTIONIST_AUTH_ROLE_NAME = "receptionist";
    public final static String MANAGER_AUTH_ROLE_NAME = "manager";

    // GIVEN AUTH FLOWS AS ENUM
    public static int REGISTER_FLOW = 0;
    public static int SIGN_IN_FLOW = 1;

    // Auth Role Choice for a given session
    public static String authRoleName;

    public static User handleAuthentication() {
        System.out.println("\nAUTHENTICATION");
        System.out.println("Register or Sign in as (client, receptionist, or manager)");
        System.out.print("Please type your role: ");

        authRoleName = Utils.scanner.nextLine().trim().toLowerCase();

        if (
                !Objects.equals(authRoleName, "client") &&
                        !Objects.equals(authRoleName, "receptionist") &&
                        !Objects.equals(authRoleName, "manager")
        ) {
            System.out.println("Invalid role. Try again.\n");
            return handleAuthentication();
        }

        int choice;

        while (true) {
            System.out.println("\nRegister or Sign In?");
            System.out.println("Register [Type 0]");
            System.out.println("Sign In [Type 1]");
            System.out.print("Enter 0 for registration and 1 for signing in: ");

            try {
                choice = Integer.parseInt(Utils.scanner.nextLine().trim());

                if (choice == 0 || choice == 1) {
                    break;
                } else {
                    System.out.println("[!] Invalid input. Please enter only 0 or 1.");
                }

            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid number.");
            }
        }

        User user = null;
        if (choice == REGISTER_FLOW) {
            user = handleRegister();
        } else if (choice == SIGN_IN_FLOW) {
            user = handleSignIn(); // Now activated!
        } else {
            System.out.println("Choice not recognized. Try again.\n");
            return handleAuthentication();
        }

        return user;
    }

    private static User handleRegister() {
        System.out.println("\n");
        System.out.println("+---------------------------------------------------------+");
        System.out.println("|                        REGISTRATION                     |");
        System.out.println("+---------------------------------------------------------+");
        String lastName = Utils.getValidInput(
                "Enter last name: ",
                "^[A-Za-zñÑ\\s\\-']+$",
                "Invalid input. Please use only letters.",
                false
        );

        // 2. Middle Name (Same as above, but allowEmpty is set to TRUE)
        String middleName = Utils.getValidInput(
                "Enter middle name (leave blank if not applicable): ",
                "^[A-Za-zñÑ\\s\\-']+$",
                "Invalid input. Please use only letters.",
                true
        );

        // 3. First Name
        String firstName = Utils.getValidInput(
                "Enter first name: ",
                "^[A-Za-zñÑ\\s\\-']+$",
                "Invalid input. Please use only letters.",
                false
        );

        // 4. Address (Any character allowed, just can't be empty)
        String address = Utils.getValidInput(
                "Enter address: ",
                "^.+$",
                "Address cannot be empty.",
                false
        );

        // 5. Contact Number (Allows optional + at the start, followed by 7 to 15 digits)
        String contactNumber = Utils.getValidInput(
                "Enter contact number: ",
                "^\\+?[0-9]{7,15}$",
                "Invalid format. Please enter a valid phone number (e.g., 09123456789 or +639123456789).",
                false
        );

        // 6. Email Address (Standard email format: name@domain.com)
        String emailAddress = Utils.getValidInput(
                "Enter email address: ",
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$",
                "Invalid email format. Please enter a valid email (e.g., user@example.com).",
                false
        );

        System.out.println("+---------------------------------------------------------+");
        System.out.println("|                 PROCESSING REGISTRATION                 |");

        switch (authRoleName) {
            case CLIENT_AUTH_ROLE_NAME -> {
                return new Client(lastName, middleName, firstName, address, contactNumber, emailAddress);
            }
            case RECEPTIONIST_AUTH_ROLE_NAME -> {
                return new Receptionist(lastName, middleName, firstName, address, contactNumber, emailAddress);
            }
            case MANAGER_AUTH_ROLE_NAME -> {
                return new Manager(lastName, middleName, firstName, address, contactNumber, emailAddress);
            }
            default -> {
                return null;
            }
        }
    }

    private static User handleSignIn() {
        System.out.println("\n--- Sign In ---");
        System.out.print("Enter your First Name: ");
        String searchFirstName = Utils.scanner.nextLine().trim();
        System.out.print("Enter your Last Name: ");
        String searchLastName = Utils.scanner.nextLine().trim();

        File file;
        switch (authRoleName) {
            case CLIENT_AUTH_ROLE_NAME -> file = new File("CLIENT.txt");
            case RECEPTIONIST_AUTH_ROLE_NAME -> file = new File("RECEPTIONIST.txt");
            case MANAGER_AUTH_ROLE_NAME -> file = new File("MANAGER.txt");
            case null, default -> {
                System.out.print("Invalid file signing in check");

                handleAuthentication();
                return null;
            }
        }

        if (!file.exists()) {
            System.out.println("[!] No users registered yet. Please register first.\n");
            return handleAuthentication(); // Loop back
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String fName = extractValue(line, "firstName");
                String lName = extractValue(line, "lastName");

                // Check if names match (ignoring case)
                if (fName.equalsIgnoreCase(searchFirstName) && lName.equalsIgnoreCase(searchLastName)) {

                    // Extract the rest of their data
                    String userId = extractValue(line, "userId");
                    String mName = extractValue(line, "middleName");
                    String address = extractValue(line, "address");
                    String contact = extractValue(line, "contactNumber");
                    String email = extractValue(line, "emailAddress");

                    System.out.println("\nWelcome back, " + fName + "!");

                    // Return the object using the NEW Sign-In constructors we are about to add
                    switch (authRoleName) {
                        case CLIENT_AUTH_ROLE_NAME -> {
                            return new Client(userId, lName, mName, fName, address, contact, email);
                        }
                        case RECEPTIONIST_AUTH_ROLE_NAME -> {
                            return new Receptionist(userId, lName, mName, fName, address, contact, email);
                        }
                        case MANAGER_AUTH_ROLE_NAME -> {
                            return new Manager(userId, lName, mName, fName, address, contact, email);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading CLIENT.txt: " + e.getMessage());
        }

        System.out.println("\n[!] User not found. Please check your spelling or register.");
        return handleAuthentication(); // Loop back if failed
    }

    // --- UTILITY: Extract a specific value from a key=value line ---
    private static String extractValue(String line, String targetKey) {
        String[] pairs = line.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2 && keyValue[0].equals(targetKey)) {
                return keyValue[1];
            }
        }
        return "";
    }
}