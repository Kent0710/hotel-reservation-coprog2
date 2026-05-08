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

        boolean registerFileStatus = registerSaveToTextFile();
        if (registerFileStatus) {
            System.out.println("+---------------------------------------------------------+");
            System.out.println("|          STATUS: ACCOUNT SUCCESSFULLY CREATED           |");
            System.out.println("+---------------------------------------------------------+");
        } else {
            System.out.println("+---------------------------------------------------------+");
            System.out.println("| [!] ERROR: Registration not saved.                      |");
            System.out.println("+---------------------------------------------------------+");
        }

    }

    public boolean registerSaveToTextFile() {
        String receptionistRecord = String.format(
                "userId=%s,lastName=%s,middleName=%s,firstName=%s,address=%s,contactNumber=%s,emailAddress=%s",
                this.userId,
                this.lastName,
                this.middleName,
                this.firstName,
                this.address,
                this.contactNumber,
                this.emailAddress
        );

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("RECEPTIONIST.txt"))) {
            writer.write(receptionistRecord);
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.out.println("+---------------------------------------------------------+");
            System.out.println("| [!] ERROR: Saving receptionist data failed              |");
            System.out.printf("| %-55s |%n", e.getMessage());
            System.out.println("+---------------------------------------------------------+");
            return false;
        }
    }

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
        System.out.println("\n+---------------------------------------------------------+");
        System.out.printf("| Welcome, %-46s |%n", this.lastName + "!");
        System.out.println("+---------------------------------------------------------+");
        System.out.println("| ID  | ACTION               | DESCRIPTION                |");
        System.out.println("+-----+----------------------+----------------------------+");
        System.out.println("| 0   | View Clients         | View client(s) information |");
        System.out.println("| 1   | Check-In Client      | Check-In a client          |");
        System.out.println("| 2   | Exit                 | Log out of the system      |");
        System.out.println("+-----+----------------------+----------------------------+");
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
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] ERROR: Invalid input. Please select a valid option. |");
            System.out.println("+---------------------------------------------------------+");
        }

        run();
    }

    public void handleViewClientInformation() {
        System.out.println("\n+------------------------------------------------------------------+");
        System.out.println("|                    VIEW CLIENT(S) INFORMATION                    |");
        System.out.println("+------------------------------------------------------------------+");
        System.out.println("| ID  | ACTION                        | DESCRIPTION                |");
        System.out.println("+-----+-------------------------------+----------------------------+");
        System.out.println("| 0   | View Single Client            | View info & transactions   |");
        System.out.println("| 1   | View All Clients Reservations | List all & transactions    |");
        System.out.println("| 2   | Clients w/ Balance            | View accounts with debt    |");
        System.out.println("| 3   | Fully Paid Clients            | View settled accounts      |");
        System.out.println("| 4   | Exit                          | Return to previous menu    |");
        System.out.println("| 5   | See All Client Information    | List all registered clients|");
        System.out.println("+-----+-------------------------------+----------------------------+");
        System.out.print("What do you want to do? (type the number): ");
        int choice = Utils.scanner.nextInt();
        Utils.scanner.nextLine();

        List<String> reservations = new ArrayList<>();

        if (choice == 0) {
            System.out.print("Enter the Client ID: ");
            String searchId = Utils.scanner.nextLine().trim();
            seeClientInformation(searchId);
            reservations = fetchReservations("userId", searchId);
            handleSortAndDisplayMenu(reservations);
        } else if (choice == 1) {
            reservations = fetchReservations("ALL", "");
            handleSortAndDisplayMenu(reservations);
        } else if (choice == 2) {
            reservations = fetchReservations("status", "With-Balance");
            handleSortAndDisplayMenu(reservations);
        } else if (choice == 3) {
            reservations = fetchReservations("status", "Paid-in-Full");
            handleSortAndDisplayMenu(reservations);
        } else if (choice == 4) {
            return;
        } else if (choice == 5) {
            viewAllClients();
        } else {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] ERROR: Invalid choice. Returning to menu...         |");
            System.out.println("+---------------------------------------------------------+");
            return;
        }
    }

    public void viewAllClients() {
        System.out.println("\n+---------------------------------------------------------+");
        System.out.println("|                   ALL REGISTERED CLIENTS                |");
        System.out.println("+---------------------------------------------------------+");

        File clientFile = new File("CLIENT.txt");
        if (!clientFile.exists()) {
            System.out.println("| [!] NOTIFICATION: No client records found.              |");
            System.out.println("+---------------------------------------------------------+");
            return;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(clientFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                count++;

                String firstName = extractValue(line, "firstName");
                String lastName  = extractValue(line, "lastName");
                String fullName  = firstName + " " + lastName;

                System.out.println("+---------------------------------------------------------+");
                System.out.printf("| CLIENT #%-7d | %-37s |%n", count, fullName);
                System.out.println("+-----------------+---------------------------------------+");

                String[] dataPairs = line.split(",");
                for (String pair : dataPairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        String key   = keyValue[0].trim();
                        String value = keyValue[1].trim();

                        String displayKey = "";
                        switch (key) {
                            case "userId":         displayKey = "User ID";        break;
                            case "lastName":       displayKey = "Last Name";      break;
                            case "middleName":     displayKey = "Middle Name";    break;
                            case "firstName":      displayKey = "First Name";     break;
                            case "address":        displayKey = "Address";        break;
                            case "contactNumber":  displayKey = "Contact No.";    break;
                            case "emailAddress":   displayKey = "Email";          break;
                            default:               displayKey = key;
                        }

                        // Truncate long values (e.g. UUID) so table doesn't break
                        if (value.length() > 37) {
                            value = value.substring(0, 34) + "...";
                        }

                        System.out.printf("| %-15s | %-37s |%n", displayKey, value);
                    }
                }
                System.out.println("+-----------------+---------------------------------------+");
            }

            if (count == 0) {
                System.out.println("| [!] NOTIFICATION: No client records found.              |");
                System.out.println("+---------------------------------------------------------+");
            } else {
                System.out.println("\n Total clients found: " + count);
            }

        } catch (IOException e) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] CRITICAL ERROR: FILE READING FAILED                 |");
            System.out.printf("| %-55s |%n", "Reason: " + e.getMessage());
            System.out.println("+---------------------------------------------------------+");
        }
    }

    private void handleSortAndDisplayMenu(List<String> reservations) {
        if (reservations.isEmpty()) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("|             NO RESERVATIONS FOUND FOR CLIENT            |");
            System.out.println("+---------------------------------------------------------+");
            return;
        }

        printReservationList(reservations);

        while (true) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| ID  | SORTING OPTION                                    |");
            System.out.println("+-----+---------------------------------------------------+");
            System.out.println("| 1   | Sort by date (Oldest to Latest)                   |");
            System.out.println("| 2   | Sort by date (Latest to Oldest)                   |");
            System.out.println("| 3   | Go back to viewing options                        |");
            System.out.println("+-----+---------------------------------------------------+");
            System.out.print("Enter choice (1-3): ");

            int sortChoice = Utils.scanner.nextInt();
            Utils.scanner.nextLine();

            if (sortChoice == 1) {
                sortReservations(reservations, true);
                printReservationList(reservations);
            } else if (sortChoice == 2) {
                sortReservations(reservations, false);
                printReservationList(reservations);
            } else if (sortChoice == 3) {
                break;
            } else {
                System.out.println("\n+---------------------------------------------------------+");
                System.out.println("| [!] ERROR: Invalid choice. Try again.                   |");
                System.out.println("+---------------------------------------------------------+");
            }
        }
    }

    private void sortReservations(List<String> reservations, boolean ascending) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        reservations.sort((res1, res2) -> {
            try {
                LocalDateTime date1 = LocalDateTime.parse(extractValue(res1, "startDateTime"), formatter);
                LocalDateTime date2 = LocalDateTime.parse(extractValue(res2, "startDateTime"), formatter);
                if (ascending) return date1.compareTo(date2);
                else return date2.compareTo(date1);
            } catch (Exception e) {
                return 0;
            }
        });
    }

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
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] CRITICAL ERROR: FILE READING FAILED                 |");
            System.out.printf("| %-55s |%n", "Reason: " + e.getMessage());
            System.out.println("+---------------------------------------------------------+");
        }
        return matched;
    }

    private void printReservationList(List<String> reservations) {
        System.out.println("\n+---------------------------------------------------------+");
        System.out.println("|                   TRANSACTION RECORDS                   |");
        System.out.println("+-----------------+---------------------------------------+");

        int count = 0;
        for (String line : reservations) {
            count++;
            String userId = extractValue(line, "userId");
            String clientName = getClientFullName(userId);

            System.out.printf("| RECORD #%-7d | CLIENT: %-29s |%n", count, clientName);
            System.out.println("+-----------------+---------------------------------------+");
            printFormattedReservation(line);
        }
    }

    private String extractValue(String line, String targetKey) {
        String[] pairs = line.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2 && keyValue[0].equals(targetKey)) {
                return keyValue[1].trim();
            }
        }
        return "Unknown";
    }

    private String getClientFullName(String targetUserId) {
        try (BufferedReader reader = new BufferedReader(new FileReader("RECEPTIONIST.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("userId=" + targetUserId)) {
                    String first = extractValue(line, "firstName");
                    String last = extractValue(line, "lastName");
                    return first + " " + last;
                }
            }
        } catch (IOException e) {}
        return "Unknown Client";
    }

    private void printFormattedReservation(String line) {
        String[] dataPairs = line.split(",");
        for (String pair : dataPairs) {
            String[] keyValue = pair.split("=");

            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String value = keyValue[1].trim();

                if (key.equals("userId")) continue;

                String displayKey = "";
                switch (key) {
                    case "reservationId": displayKey = "Transaction ID"; break;
                    case "startDateTime": displayKey = "Check-In Date"; break;
                    case "endDateTime": displayKey = "Check-Out Date"; break;
                    case "guests": displayKey = "Total Guests"; break;
                    case "facilities":
                        displayKey = "Facilities";
                        if (value.equals("None") || value.isEmpty()) {
                            value = "None";
                        } else {
                            // Normalize the string (handles both dashes and commas)
                            String normalizedValue = value.replace("-", ",");
                            String[] facilitiesArray = normalizedValue.split(",");

                            // Use a Map to count how many times each facility appears
                            java.util.Map<String, Integer> facilityCounts = new java.util.LinkedHashMap<>();
                            for (String facility : facilitiesArray) {
                                String cleanFacility = facility.trim();
                                if (!cleanFacility.isEmpty()) {
                                    facilityCounts.put(cleanFacility, facilityCounts.getOrDefault(cleanFacility, 0) + 1);
                                }
                            }

                            // Build the new clean string (e.g., "5x Single Room, 2x Pool")
                            StringBuilder formattedFacilities = new StringBuilder();
                            for (java.util.Map.Entry<String, Integer> entry : facilityCounts.entrySet()) {
                                if (formattedFacilities.length() > 0) {
                                    formattedFacilities.append(", ");
                                }
                                formattedFacilities.append(entry.getValue()).append("x ").append(entry.getKey());
                            }

                            value = formattedFacilities.toString();

                            if (value.length() > 37) {
                                value = value.substring(0, 34) + "...";
                            }
                        }
                        break;
                    case "foodDetails":
                        displayKey = "Meal Plan";
                        if (value.equals("None") || value.isEmpty()) {
                            value = "None";
                        } else {
                            int lunchCount = 0;
                            int dinnerCount = 0;
                            // Split the long string by the dash separator
                            String[] meals = value.split("-");
                            for (String meal : meals) {
                                if (meal.contains("Lunch")) lunchCount++;
                                if (meal.contains("Dinner")) dinnerCount++;
                            }
                            // Reformat the value to a clean summary
                            value = lunchCount + "x Lunch, " + dinnerCount + "x Dinner";
                        }
                        break;
                    // ----------------------------------------------------

                    case "grandTotal": displayKey = "Grand Total"; break;
                    case "amountPaid": displayKey = "Amount Paid"; break;
                    case "balance": displayKey = "Remaining Bal"; break;
                    case "status": displayKey = "Payment Status"; break;
                    case "checkedIn": displayKey = "Checked In"; break;
                    default: displayKey = key;
                }

                // Still strictly prints exactly within the 59-character boundary!
                System.out.printf("| %-15s | %-37s |%n", displayKey, value);
            }
        }
        System.out.println("+-----------------+---------------------------------------+");
    }

    public void handleCheckInAClient() {
        System.out.println("\n+---------------------------------------------------------+");
        System.out.println("|                    CHECK-IN A CLIENT                    |");
        System.out.println("+---------------------------------------------------------+");

        List<String> allRes = fetchReservations("ALL", "");
        if (!allRes.isEmpty()) {
            printReservationList(allRes);
        }

        System.out.print("Enter Transaction Number or Client Name for verification: ");
        String searchTerm = Utils.scanner.nextLine().trim().toLowerCase();

        File reserveFile = new File("RESERVE.txt");
        if (!reserveFile.exists()) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] NOTIFICATION: No reservations in system yet.        |");
            System.out.println("+---------------------------------------------------------+");
            return;
        }

        List<String> matchingUserIds = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader("CLIENT.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String firstName = extractValue(line, "firstName").toLowerCase();
                String lastName = extractValue(line, "lastName").toLowerCase();

                if (firstName.contains(searchTerm) || lastName.contains(searchTerm)) {
                    matchingUserIds.add(extractValue(line, "userId"));
                }
            }
        } catch (IOException e) {}

        List<String> matchedReservations = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String resId = extractValue(line, "reservationId").toLowerCase();
                String userId = extractValue(line, "userId");

                if (resId.equals(searchTerm) || matchingUserIds.contains(userId)) {
                    if (line.contains("checkedIn=false")) {
                        matchedReservations.add(line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] CRITICAL ERROR: File read failure on RESERVE.txt    |");
            System.out.println("+---------------------------------------------------------+");
            return;
        }

        if (matchedReservations.isEmpty()) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] VERIFICATION FAILED                                 |");
            System.out.println("| No pending reservations found matching Name or ID.      |");
            System.out.println("+---------------------------------------------------------+");
            return;
        }

        String targetReservationId = "";

        if (matchedReservations.size() == 1) {
            targetReservationId = extractValue(matchedReservations.get(0), "reservationId");
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("|                 VERIFICATION MATCH FOUND                |");
            System.out.println("+-----------------+---------------------------------------+");
            String clientName = getClientFullName(extractValue(matchedReservations.get(0), "userId"));
            System.out.printf("| CLIENT NAME     | %-37s |%n", clientName);
            System.out.println("+-----------------+---------------------------------------+");
            printFormattedReservation(matchedReservations.get(0));
        } else {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("|             MULTIPLE PENDING RECORDS FOUND              |");
            System.out.println("+-----------------+---------------------------------------+");
            for (int i = 0; i < matchedReservations.size(); i++) {
                String userId = extractValue(matchedReservations.get(i), "userId");
                System.out.printf("| OPTION #%-7d | CLIENT: %-29s |%n", (i + 1), getClientFullName(userId));
                System.out.println("+-----------------+---------------------------------------+");
                printFormattedReservation(matchedReservations.get(i));
            }
            System.out.print("Enter the exact Transaction ID you want to check-in: ");
            targetReservationId = Utils.scanner.nextLine().trim();
        }

        List<String> allReservations = new ArrayList<>();
        boolean isCheckedIn = false;
        String recordToMove = "";

        try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("reservationId=" + targetReservationId)) {
                    if (line.contains("checkedIn=false")) {
                        line = line.replace("checkedIn=false", "checkedIn=Guest Checked-In");
                        recordToMove = line;
                        isCheckedIn = true;
                    }
                }
                allReservations.add(line);
            }
        } catch (IOException e) { return; }

        if (!isCheckedIn) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] CHECK-IN FAILED: Invalid ID or already checked in.  |");
            System.out.println("+---------------------------------------------------------+");
            return;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reserveFile, false))) {
            for (String resLine : allReservations) {
                writer.write(resLine);
                writer.newLine();
            }
        } catch (IOException e) { return; }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("CHECKED-IN.txt", true))) {
            writer.write(recordToMove);
            writer.newLine();
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("|             STATUS: VERIFICATION SUCCESSFUL             |");
            System.out.println("+---------------------------------------------------------+");
            System.out.println("| Reservation officially tagged as 'Guest Checked-In'.    |");
            System.out.println("| Added securely to the CHECKED-IN.txt ledger.            |");
            System.out.println("+---------------------------------------------------------+");
        } catch (IOException e) {}
    }

    public void seeClientInformation(String clientId) {
        System.out.println("\nGetting information...");
        boolean isFound = false;

        try (BufferedReader reader = new BufferedReader(new FileReader("CLIENT.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.contains("userId=" + clientId)) {
                    isFound = true;
                    System.out.println("\n+---------------------------------------------------------+");
                    System.out.println("|                     CLIENT PROFILE                      |");
                    System.out.println("+-----------------+---------------------------------------+");

                    String[] dataPairs = line.split(",");
                    for (String pair : dataPairs) {
                        String[] keyValue = pair.split("=");
                        if (keyValue.length == 2) {
                            String key = keyValue[0].trim();
                            String value = keyValue[1].trim();
                            System.out.printf("| %-15s | %-37s |%n", key, value);
                        }
                    }
                    System.out.println("+-----------------+---------------------------------------+");
                    break;
                }
            }

            if (!isFound) {
                System.out.println("\n+---------------------------------------------------------+");
                System.out.println("| [!] ERROR: RECORD NOT FOUND                             |");
                System.out.println("| Could not find user records in the database.            |");
                System.out.println("+---------------------------------------------------------+");
            }

        } catch (IOException e) {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] CRITICAL ERROR: FILE READING FAILED                 |");
            System.out.printf("| %-55s |%n", "Reason: " + e.getMessage());
            System.out.println("+---------------------------------------------------------+");
        }
    }
}