import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Receptionist extends User {
    public Receptionist(
            String lastName,
            String middleName,
            String firstName,
            String address,
            String contactNumber,
            String emailAddress
    ) {
        super(
                lastName, middleName, firstName, address, contactNumber, emailAddress, "receptionist"
        );
    }

    // NEW CONSTRUCTOR FOR SIGN IN
    public Receptionist(
            String userId,
            String lastName,
            String middleName,
            String firstName,
            String address,
            String contactNumber,
            String emailAddress
    ) {
        super(userId, lastName, middleName, firstName, address, contactNumber, emailAddress, "receptionist");
    }

    public void run() {
        System.out.println("Authenticated as Receptionist\n");
        System.out.println("Available Actions: ");
        System.out.println("View client(s) information [0]");
        System.out.println("Check-In a client [1]");
        System.out.println("Exit [2]");
        System.out.print("What do you want to do? (type the number): ");
        int choice = Utils.scanner.nextInt();
        Utils.scanner.nextLine();

        if (choice == 0) {
            handleViewClientInformation();
        } else if (choice == 1) {
            handleCheckInAClient();
        } else if (choice == 2) {
            return;
        } else {
            System.out.println("Invalid input on run receptionist available actions");
        }

        run();
    }

    public void handleViewClientInformation() {
        System.out.println("\n--- View Client(s) Information ---");
        System.out.println("See one client information with transactions [0]");
        System.out.println("See all client information with transactions [1]");
        System.out.println("See clients with remaining balance [2]");
        System.out.println("See clients who paid in full [3]");
        System.out.println("Exit [4]");
        System.out.print("What do you want to do? (type the number): ");
        int choice = Utils.scanner.nextInt();
        Utils.scanner.nextLine(); // Consume the leftover enter key!

        List<String> reservations = new ArrayList<>();

        if (choice == 0) {
            System.out.print("Enter the Client ID: ");
            String searchId = Utils.scanner.nextLine().trim();
            seeClientInformation(searchId); // Print profile info first
            reservations = fetchReservations("userId", searchId);
        } else if (choice == 1) {
            reservations = fetchReservations("ALL", "");
        } else if (choice == 2) {
            reservations = fetchReservations("status", "With-Balance");
        } else if (choice == 3) {
            reservations = fetchReservations("status", "Paid-in-Full");
        } else if (choice == 4) {
            return; // Goes back to the main receptionist menu
        } else {
            System.out.println("Invalid choice. Please try again.");
            return;
        }

        // Pass the fetched reservations into our new Display & Sort menu!
        handleSortAndDisplayMenu(reservations);
    }

    // --- NEW: Interactive Sort Menu ---
    private void handleSortAndDisplayMenu(List<String> reservations) {
        if (reservations.isEmpty()) {
            System.out.println("No reservations found matching this criteria.");
            return;
        }

        // Print the unsorted initial list first
        printReservationList(reservations);

        // Keep asking until they choose to go back
        while (true) {
            System.out.println("\nWhat do you want to do?");
            System.out.println("[1] Sort by reservation date (oldest to latest)");
            System.out.println("[2] Sort by reservation date (latest to oldest)");
            System.out.println("[3] Go back to viewing options");
            System.out.print("Enter choice: ");

            int sortChoice = Utils.scanner.nextInt();
            Utils.scanner.nextLine();

            if (sortChoice == 1) {
                sortReservations(reservations, true); // true for ascending
                printReservationList(reservations);
            } else if (sortChoice == 2) {
                sortReservations(reservations, false); // false for descending
                printReservationList(reservations);
            } else if (sortChoice == 3) {
                break; // Exit the loop and go back
            } else {
                System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // --- NEW: Sorting Logic using LocalDateTime ---
    private void sortReservations(List<String> reservations, boolean ascending) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        reservations.sort((res1, res2) -> {
            try {
                LocalDateTime date1 = LocalDateTime.parse(extractValue(res1, "startDateTime"), formatter);
                LocalDateTime date2 = LocalDateTime.parse(extractValue(res2, "startDateTime"), formatter);

                if (ascending) {
                    return date1.compareTo(date2); // Oldest to Latest
                } else {
                    return date2.compareTo(date1); // Latest to Oldest
                }
            } catch (Exception e) {
                return 0; // If there's a parse error, leave them as is
            }
        });
    }

    // --- NEW: Universal Data Fetcher ---
    private List<String> fetchReservations(String keyToMatch, String valueToMatch) {
        List<String> matched = new ArrayList<>();
        File file = new File("RESERVE.txt");
        if (!file.exists()) return matched;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (keyToMatch.equals("ALL") || line.contains(keyToMatch + "=" + valueToMatch)) {
                    matched.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading reservations: " + e.getMessage());
        }
        return matched;
    }

    // --- NEW: Universal List Printer ---
    private void printReservationList(List<String> reservations) {
        System.out.println("\n=== TRANSACTION RECORDS ===");
        int count = 0;
        for (String line : reservations) {
            count++;
            String userId = extractValue(line, "userId");
            String clientName = getClientFullName(userId);

            System.out.println("\n--- Record #" + count + " ---");
            System.out.println("Client Name     : " + clientName);
            printFormattedReservation(line);
        }
        System.out.println("===========================\n");
    }

    // --- UTILITY: Extract a specific value from a key=value line ---
    private String extractValue(String line, String targetKey) {
        String[] pairs = line.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2 && keyValue[0].equals(targetKey)) {
                return keyValue[1];
            }
        }
        return "Unknown";
    }

    // --- UTILITY: Look up a client's full name using their ID ---
    private String getClientFullName(String targetUserId) {
        try (BufferedReader reader = new BufferedReader(new FileReader("CLIENT.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("userId=" + targetUserId)) {
                    String first = extractValue(line, "firstName");
                    String last = extractValue(line, "lastName");
                    return first + " " + last;
                }
            }
        } catch (IOException e) {
            // Ignore and return unknown if file errors out
        }
        return "Unknown Client";
    }

    // --- UTILITY: Format and print a reservation line cleanly ---
    private void printFormattedReservation(String line) {
        String[] dataPairs = line.split(",");
        for (String pair : dataPairs) {
            String[] keyValue = pair.split("=");

            if (keyValue.length == 2) {
                String key = keyValue[0];
                String value = keyValue[1];

                // ONLY skip the userId now. We NEED the reservationId for check-ins!
                if (key.equals("userId")) continue;

                String displayKey = "";
                switch (key) {
                    case "reservationId": displayKey = "Transaction ID"; break;
                    case "startDateTime": displayKey = "Check-In Date"; break;
                    case "endDateTime": displayKey = "Check-Out Date"; break;
                    case "guests": displayKey = "Total Guests"; break;
                    case "facilities":
                        displayKey = "Facilities";
                        value = value.replace("-", ", ");
                        if (value.endsWith(", ")) value = value.substring(0, value.length() - 2);
                        break;
                    case "grandTotal": displayKey = "Grand Total"; break;
                    case "amountPaid": displayKey = "Amount Paid"; break;
                    case "balance": displayKey = "Remaining Bal"; break;
                    case "status": displayKey = "Payment Status"; break;
                    case "checkedIn": displayKey = "Checked In"; break;
                    default: displayKey = key;
                }
                System.out.printf("%-15s : %s%n", displayKey, value);
            }
        }
        System.out.println("----------------------");
    }

    // --- EXACT REQUIREMENT MATCH FOR CHECK-IN ---
    public void handleCheckInAClient() {
        System.out.println("\n--- Check-In a Client ---");

        // We can use our new fetcher to display pending reservations
        List<String> allRes = fetchReservations("ALL", "");
        printReservationList(allRes);

        System.out.print("Enter the Transaction Number or the Name of the client for verification: ");
        String searchTerm = Utils.scanner.nextLine().trim().toLowerCase();

        File reserveFile = new File("RESERVE.txt");
        if (!reserveFile.exists()) {
            System.out.println("No reservations exist in the system yet.");
            return;
        }

        // STEP 1: Search CLIENT.txt to find user IDs matching the entered name
        List<String> matchingUserIds = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("CLIENT.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String firstName = extractValue(line, "firstName").toLowerCase();
                String lastName = extractValue(line, "lastName").toLowerCase();

                // If the search term matches their first or last name
                if (firstName.contains(searchTerm) || lastName.contains(searchTerm)) {
                    matchingUserIds.add(extractValue(line, "userId"));
                }
            }
        } catch (IOException e) {
            // It's okay if CLIENT.txt doesn't exist yet or errors out
        }

        // STEP 2: Find all matching pending reservations in RESERVE.txt
        List<String> matchedReservations = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String resId = extractValue(line, "reservationId").toLowerCase();
                String userId = extractValue(line, "userId");

                // Check if it matches the transaction ID exactly OR if the userId matches the name search
                if (resId.equals(searchTerm) || matchingUserIds.contains(userId)) {
                    // Only fetch reservations that haven't been checked in yet
                    if (line.contains("checkedIn=false")) {
                        matchedReservations.add(line);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading RESERVE.txt: " + e.getMessage());
            return;
        }

        if (matchedReservations.isEmpty()) {
            System.out.println("[!] Verification Failed: No pending reservations found matching that Name or Transaction Number.");
            return;
        }

        String targetReservationId = "";

        // If there's only 1 match, proceed directly. If multiple (e.g. John booked 3 times), ask them to clarify.
        if (matchedReservations.size() == 1) {
            targetReservationId = extractValue(matchedReservations.get(0), "reservationId");
            System.out.println("\nVerification Match Found:");
            System.out.println("Client Name   : " + getClientFullName(extractValue(matchedReservations.get(0), "userId")));
            printFormattedReservation(matchedReservations.get(0));
        } else {
            System.out.println("\nFound multiple pending reservations for this verification:");
            for (int i = 0; i < matchedReservations.size(); i++) {
                System.out.println("\nOption " + (i + 1) + ":");
                String userId = extractValue(matchedReservations.get(i), "userId");
                System.out.println("Client Name   : " + getClientFullName(userId));
                printFormattedReservation(matchedReservations.get(i));
            }
            System.out.print("Enter the exact Transaction ID you want to check-in from the list above: ");
            targetReservationId = Utils.scanner.nextLine().trim();
        }

        // STEP 3: Update the file and apply the specific tag requested in the PDF
        List<String> allReservations = new ArrayList<>();
        boolean isCheckedIn = false;
        String recordToMove = "";

        try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("reservationId=" + targetReservationId)) {
                    if (line.contains("checkedIn=false")) {
                        // PDF EXACT REQUIREMENT: "must tag the reservation as Guest Checked-In"
                        line = line.replace("checkedIn=false", "checkedIn=Guest Checked-In");
                        recordToMove = line;
                        isCheckedIn = true;
                    }
                }
                allReservations.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading RESERVE.txt: " + e.getMessage());
            return;
        }

        if (!isCheckedIn) {
            System.out.println("[!] Check-in failed. Invalid ID or guest is already checked in.");
            return;
        }

        // STEP 4: Overwrite RESERVE.txt
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reserveFile, false))) {
            for (String resLine : allReservations) {
                writer.write(resLine);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error updating RESERVE.txt: " + e.getMessage());
            return;
        }

        // STEP 5: Append to CHECKED-IN.txt
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("CHECKED-IN.txt", true))) {
            writer.write(recordToMove);
            writer.newLine();
            System.out.println("\n✅ Verification successful!");
            System.out.println("Reservation has been explicitly tagged as 'Guest Checked-In' and added to the CHECKED-IN.txt file.");
        } catch (IOException e) {
            System.err.println("Error writing to CHECKED-IN.txt: " + e.getMessage());
        }
    }

    public void seeClientInformation(String clientId) {
        System.out.println("\nGetting your information...");
        boolean isFound = false;

        // Use try-with-resources to automatically close the reader when done
        try (BufferedReader reader = new BufferedReader(new FileReader("CLIENT.txt"))) {
            String line;

            // Read the file line by line until the end
            while ((line = reader.readLine()) != null) {

                // Simulate a Primary Key search: Check if this line belongs to our user
                if (line.contains("userId=" + clientId)) {
                    isFound = true;
                    System.out.println("\n--- Client Profile ---");

                    // 1. Split the entire line by commas to get an array of "key=value" strings
                    String[] dataPairs = line.split(",");

                    // 2. Loop through each pair to format the output
                    for (String pair : dataPairs) {
                        // Split the pair by the equals sign
                        String[] keyValue = pair.split("=");

                        // Ensure it split correctly into a key (index 0) and value (index 1)
                        if (keyValue.length == 2) {
                            String key = keyValue[0];
                            String value = keyValue[1];

                            // Print the extracted data
                            System.out.printf("%-15s : %s%n", key, value);
                        }
                    }
                    System.out.println("----------------------\n");

                    // We found the user, so we can break out of the while loop early to save time
                    break;
                }
            }

            if (!isFound) {
                System.out.println("Error: Could not find user records in the database.");
            }

        } catch (IOException e) {
            System.err.println("Error reading the client file: " + e.getMessage());
        }
    }
}