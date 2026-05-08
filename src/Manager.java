import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class Manager extends User {
    public Manager(
            String lastName,
            String middleName,
            String firstName,
            String address,
            String contactNumber,
            String emailAddress
    ) {
        super(
                lastName, middleName, firstName, address, contactNumber, emailAddress, "manager"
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
        String managerRecord = String.format(
                "userId=%s,lastName=%s,middleName=%s,firstName=%s,address=%s,contactNumber=%s,emailAddress=%s",
                this.userId,
                this.lastName,
                this.middleName,
                this.firstName,
                this.address,
                this.contactNumber,
                this.emailAddress
        );

        // Fixed a small typo here (was MANAGAER.txt)
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("MANAGER.txt"))) {
            writer.write(managerRecord);
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.out.println("+---------------------------------------------------------+");
            System.out.println("| [!] ERROR: Saving manager data failed                   |");
            System.out.printf("| %-55s |%n", e.getMessage());
            System.out.println("+---------------------------------------------------------+");
            return false;
        }
    }

    public Manager(
            String userId,
            String lastName,
            String middleName,
            String firstName,
            String address,
            String contactNumber,
            String emailAddress
    ) {
        super(userId, lastName, middleName, firstName, address, contactNumber, emailAddress, "manager");
    }

    public void run() {
        System.out.println("\n+---------------------------------------------------------+");
        System.out.printf("| Welcome, %-46s |%n", this.lastName + "!");
        System.out.println("+---------------------------------------------------------+");
        System.out.println("| ID  | ACTION               | DESCRIPTION                |");
        System.out.println("+-----+----------------------+----------------------------+");
        System.out.println("| 0   | Pending/Active Res.  | View all active & pending  |");
        System.out.println("| 1   | Checked-In Ledger    | View checked-in guests     |");
        System.out.println("| 2   | Cancelled Ledger     | View cancelled bookings    |");
        System.out.println("| 3   | Process Cancellation | Process cancel requests    |");
        System.out.println("| 4   | Exit                 | Log out of the system      |");
        System.out.println("+-----+----------------------+----------------------------+");
        System.out.print("What do you want to do? (type the number): ");

        int choice = Utils.scanner.nextInt();
        Utils.scanner.nextLine();

        if (choice == 0) {
            viewLedgerFile("RESERVE.txt", "Pending & Active Reservations");
        } else if (choice == 1) {
            viewLedgerFile("CHECKED-IN.txt", "Checked-In Guests Ledger");
        } else if (choice == 2) {
            viewLedgerFile("CANCELLED.txt", "Cancelled Reservations Ledger");
        } else if (choice == 3) {
            handleCancellation();
        } else if (choice == 4) {
            return;
        } else {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("| [!] ERROR: Invalid input. Please select a valid option. |");
            System.out.println("+---------------------------------------------------------+");
        }

        run();
    }

    private void handleCancellation() {
        do {
            System.out.println("\n+---------------------------------------------------------+");
            System.out.println("|             PROCESS A CANCELLATION REQUEST              |");
            System.out.println("+---------------------------------------------------------+");
            System.out.print("Enter the exact Transaction Number to cancel: ");
            String targetReservationId = Utils.scanner.nextLine().trim();

            File reserveFile = new File("RESERVE.txt");
            if (!reserveFile.exists()) {
                System.out.println("\n+---------------------------------------------------------+");
                System.out.println("| [!] NOTIFICATION: No reservations in system yet.        |");
                System.out.println("+---------------------------------------------------------+");
                return;
            }

            List<String> remainingReservations = new ArrayList<>();
            boolean isFound = false;
            String recordToMove = "";

            try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("reservationId=" + targetReservationId)) {
                        isFound = true;

                        if (line.contains("checkedIn=Guest Checked-In")) {
                            System.out.println("\n+---------------------------------------------------------+");
                            System.out.println("| [!] WARNING: GUEST IS ALREADY CHECKED IN                |");
                            System.out.println("| Proceeding forcibly cancels their active stay.          |");
                            System.out.println("+---------------------------------------------------------+");
                        }

                        line = line.replace("status=With-Balance", "status=CANCELLED")
                                .replace("status=Paid-in-Full", "status=CANCELLED");
                        recordToMove = line;

                    } else {
                        remainingReservations.add(line);
                    }
                }
            } catch (IOException e) {
                System.out.println("\n+---------------------------------------------------------+");
                System.out.println("| [!] CRITICAL ERROR: File read failure on RESERVE.txt    |");
                System.out.println("+---------------------------------------------------------+");
                return;
            }

            if (!isFound) {
                System.out.println("\n+---------------------------------------------------------+");
                System.out.println("| [!] ERROR: RECORD NOT FOUND                             |");
                System.out.println("| Could not find a reservation matching that ID.          |");
                System.out.println("+---------------------------------------------------------+");
            } else {
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(reserveFile, false))) {
                    for (String resLine : remainingReservations) {
                        writer.write(resLine);
                        writer.newLine();
                    }
                } catch (IOException e) { return; }

                try (BufferedWriter writer = new BufferedWriter(new FileWriter("CANCELLED.txt", true))) {
                    writer.write(recordToMove);
                    writer.newLine();
                    System.out.println("\n+---------------------------------------------------------+");
                    System.out.println("|             STATUS: CANCELLATION SUCCESSFUL             |");
                    System.out.println("+---------------------------------------------------------+");
                    System.out.println("| Removed from active system & logged in CANCELLED.txt    |");
                    System.out.println("| Rooms attached to this reservation are now freed up.    |");
                    System.out.println("+---------------------------------------------------------+");
                } catch (IOException e) {}
            }

            System.out.print("\nCancel another reservation? (yes/no): ");

        } while (Utils.scanner.nextLine().trim().equalsIgnoreCase("yes"));
    }

    private void viewLedgerFile(String fileName, String title) {
        System.out.println("\n+---------------------------------------------------------+");
        // Centers the title dynamically based on length
        int padding = (55 - title.length()) / 2;
        String paddedTitle = " ".repeat(Math.max(0, padding)) + title.toUpperCase();
        System.out.printf("| %-55s |%n", paddedTitle);
        System.out.println("+-----------------+---------------------------------------+");

        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("|                 NO RECORDS FOUND YET                    |");
            System.out.println("+-----------------+---------------------------------------+");
            return;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                count++;
                String userId = extractValue(line, "userId");
                String clientName = getClientFullName(userId);

                System.out.printf("| RECORD #%-7d | CLIENT: %-29s |%n", count, clientName);
                System.out.println("+-----------------+---------------------------------------+");
                printFormattedReservation(line);
            }
            if (count == 0) {
                System.out.println("|                     FILE IS EMPTY                       |");
                System.out.println("+-----------------+---------------------------------------+");
            }
        } catch (IOException e) {
            System.out.println("| [!] ERROR READING LEDGER FILE                           |");
            System.out.println("+-----------------+---------------------------------------+");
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
        try (BufferedReader reader = new BufferedReader(new FileReader("CLIENT.txt"))) {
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
                            String normalizedValue = value.replace("-", ",");
                            String[] facilitiesArray = normalizedValue.split(",");
                            java.util.Map<String, Integer> facilityCounts = new java.util.LinkedHashMap<>();
                            for (String facility : facilitiesArray) {
                                String cleanFacility = facility.trim();
                                if (!cleanFacility.isEmpty()) {
                                    facilityCounts.put(cleanFacility, facilityCounts.getOrDefault(cleanFacility, 0) + 1);
                                }
                            }
                            StringBuilder formattedFacilities = new StringBuilder();
                            for (java.util.Map.Entry<String, Integer> entry : facilityCounts.entrySet()) {
                                if (formattedFacilities.length() > 0) formattedFacilities.append(", ");
                                formattedFacilities.append(entry.getValue()).append("x ").append(entry.getKey());
                            }
                            value = formattedFacilities.toString();
                            if (value.length() > 37) value = value.substring(0, 34) + "...";
                        }
                        break;
                    case "foodDetails":
                        displayKey = "Meal Plan";
                        if (value.equals("None") || value.isEmpty()) {
                            value = "None";
                        } else {
                            int lunchCount = 0;
                            int dinnerCount = 0;
                            String[] meals = value.split("-");
                            for (String meal : meals) {
                                if (meal.contains("Lunch")) lunchCount++;
                                if (meal.contains("Dinner")) dinnerCount++;
                            }
                            value = lunchCount + "x Lunch, " + dinnerCount + "x Dinner";
                        }
                        break;
                    case "grandTotal": displayKey = "Grand Total"; break;
                    case "amountPaid": displayKey = "Amount Paid"; break;
                    case "balance": displayKey = "Remaining Bal"; break;
                    case "status": displayKey = "Payment Status"; break;
                    case "checkedIn": displayKey = "Checked In"; break;
                    default: displayKey = key;
                }
                System.out.printf("| %-15s | %-37s |%n", displayKey, value);
            }
        }
        System.out.println("+-----------------+---------------------------------------+");
    }
}