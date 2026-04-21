import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.BufferedWriter;
import java.io.FileWriter;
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
    }

    // NEW CONSTRUCTOR FOR SIGN IN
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
        System.out.println("\n--- Authenticated as Manager ---");
        System.out.println("Available Actions: ");
        System.out.println("View All Pending & Active Reservations [0]");
        System.out.println("View Checked-In Guests Ledger [1]");
        System.out.println("View Cancelled Reservations Ledger [2]");
        System.out.println("Process a Cancellation Request [3]");
        System.out.println("Exit [4]");
        System.out.print("What do you want to do? (type the number): ");



        int choice = Utils.scanner.nextInt();
        Utils.scanner.nextLine(); // Consume the leftover enter key

        if (choice == 0) {
            viewLedgerFile("RESERVE.txt", "Pending & Active Reservations");
        } else if (choice == 1) {
            viewLedgerFile("CHECKED-IN.txt", "Checked-In Guests Ledger");
        } else if (choice == 2) {
            viewLedgerFile("CANCELLED.txt", "Cancelled Reservations Ledger");
        } else if (choice == 3) {
            handleCancellation();
        } else if (choice == 4) {
            return; // Exit back to main
        } else {
            System.out.println("Invalid input. Please try again.");
        }

        run(); // Recursive call to keep the menu active until they choose Exit [4]
    }

    // --- CANCELLATION LOGIC ---
    private void handleCancellation() {
        System.out.println("\n--- Process a Cancellation Request ---");
        System.out.print("Enter the exact Transaction Number (Reservation ID) to cancel: ");
        String targetReservationId = Utils.scanner.nextLine().trim();

        File reserveFile = new File("RESERVE.txt");
        if (!reserveFile.exists()) {
            System.out.println("No reservations exist in the system yet.");
            return;
        }

        List<String> remainingReservations = new ArrayList<>();
        boolean isFound = false;
        String recordToMove = "";

        // 1. Read through RESERVE.txt to find the target
        try (BufferedReader reader = new BufferedReader(new FileReader(reserveFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                // If this is the reservation to cancel
                if (line.contains("reservationId=" + targetReservationId)) {
                    isFound = true;

                    // Optional safety check: Warn if they are trying to cancel someone who is currently checked in
                    if (line.contains("checkedIn=Guest Checked-In")) {
                        System.out.println("[!] Warning: This guest is already checked in. Proceeding will forcibly cancel their active stay.");
                    }

                    // Tag it as cancelled and save it to memory so we can move it
                    line = line.replace("status=With-Balance", "status=CANCELLED")
                            .replace("status=Paid-in-Full", "status=CANCELLED");
                    recordToMove = line;

                    // NOTE: We DO NOT add this line to 'remainingReservations', 
                    // effectively deleting it from the main RESERVE.txt file.
                } else {
                    // Keep all other reservations safe
                    remainingReservations.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading RESERVE.txt: " + e.getMessage());
            return;
        }

        if (!isFound) {
            System.out.println("[!] Error: Could not find a reservation matching that ID.");
            return;
        }

        // 2. Overwrite RESERVE.txt with the remaining, un-cancelled reservations
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(reserveFile, false))) {
            for (String resLine : remainingReservations) {
                writer.write(resLine);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Error updating RESERVE.txt: " + e.getMessage());
            return;
        }

        // 3. Append the cancelled record to CANCELLED.txt
        try (BufferedWriter writer = new BufferedWriter(new FileWriter("CANCELLED.txt", true))) {
            writer.write(recordToMove);
            writer.newLine();
            System.out.println("\n✅ Cancellation successful!");
            System.out.println("The reservation has been removed from the active system and logged in CANCELLED.txt.");
            System.out.println("Rooms attached to this reservation are now available for other clients.");
        } catch (IOException e) {
            System.err.println("Error writing to CANCELLED.txt: " + e.getMessage());
        }
    }

    // --- REUSABLE METHOD TO VIEW ANY LEDGER FILE ---
    private void viewLedgerFile(String fileName, String title) {
        System.out.println("\n=== " + title.toUpperCase() + " ===");
        File file = new File(fileName);
        if (!file.exists()) {
            System.out.println("No records found in " + fileName + ".");
            return;
        }

        int count = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                count++;
                String userId = extractValue(line, "userId");
                String clientName = getClientFullName(userId);

                System.out.println("\n--- Record #" + count + " ---");
                System.out.println("Client Name     : " + clientName);
                printFormattedReservation(line);
            }
            if (count == 0) {
                System.out.println("File is empty.");
            }
        } catch (IOException e) {
            System.err.println("Error reading " + fileName + ": " + e.getMessage());
        }
        System.out.println("=========================================\n");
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
            // Ignore if file errors out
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

                // Skip raw IDs to keep the report clean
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
        System.out.println("-------------------------");
    }
}