import java.io.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

public class Client extends User {
    // Standard format for our system
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public Client(
            String lastName,
            String middleName,
            String firstName,
            String address,
            String contactNumber,
            String emailAddress
    ) {
        super(lastName, middleName, firstName, address, contactNumber, emailAddress, "client");

        boolean registerFileStatus = registerSaveToTextFile();
        if (registerFileStatus) {
            System.out.println("Registration saved");
        } else {
            System.out.println("Registration not saved");
        }


    }

    // NEW CONSTRUCTOR FOR SIGN IN (Uses existing ID, DOES NOT save to file again)
    public Client(
            String userId,
            String lastName,
            String middleName,
            String firstName,
            String address,
            String contactNumber,
            String emailAddress
    ) {
        super(userId, lastName, middleName, firstName, address, contactNumber, emailAddress, "client");
        // We do NOT call registerSaveToTextFile() here because they are already registered!
    }

    public void run() {
        System.out.println("\nAvailable Actions: ");
        System.out.println("See your personal information [0]");
        System.out.println("Make a reservation [1]");
        System.out.println("See my reservations [2]");
        System.out.println("Exit [3]");
        System.out.print("What do you want to do? (type the number): ");
        int choice = Utils.scanner.nextInt();
        Utils.scanner.nextLine();

        if (choice == 0) {
            seePersonalInformation();
        } else if (choice == 1) {
            makeReservation();
        } else if (choice == 2) {
            seeMyReservations();
        } else if (choice == 3) {
            return; // Exit cleanly
        } else {
            System.out.println("Invalid input on run client available actions");
        }

        run();
    }

    public void seePersonalInformation() {
        System.out.println("\n--- My Profile ---");
        System.out.printf("%-15s : %s%n", "User ID", this.userId);
        System.out.printf("%-15s : %s%n", "First Name", this.firstName);
        String mName = (this.middleName != null && !this.middleName.isEmpty()) ? this.middleName : "N/A";
        System.out.printf("%-15s : %s%n", "Middle Name", mName);
        System.out.printf("%-15s : %s%n", "Last Name", this.lastName);
        System.out.printf("%-15s : %s%n", "Address", this.address);
        System.out.printf("%-15s : %s%n", "Contact Number", this.contactNumber);
        System.out.printf("%-15s : %s%n", "Email Address", this.emailAddress);
        System.out.println("------------------\n");
    }

    public void makeReservation() {
        System.out.println("\n--- Make a Reservation ---");

        try {
            LocalDateTime startDateTime = askForDateTime("Starting");
            LocalDateTime endDateTime = askForDateTime("Ending");

            if (endDateTime.isBefore(startDateTime) || endDateTime.isEqual(startDateTime)) {
                System.out.println("[!] Error: Ending time must be after starting time.");
                return;
            }

            // Get actual remaining rooms for this exact timeframe
            int[] availableRooms = getAvailableRoomsForTimeframe(startDateTime, endDateTime);

            // Check if the hotel is completely booked
            if (availableRooms[0] == 0 && availableRooms[1] == 0 && availableRooms[2] == 0 && availableRooms[3] == 0) {
                System.out.println("[!] We are completely fully booked during those dates. Please try another timeframe.");
                return;
            }

            String startInput = startDateTime.format(formatter);
            String endInput = endDateTime.format(formatter);

            // calc difference here
            long durationDays = java.time.temporal.ChronoUnit.DAYS.between(startDateTime.toLocalDate(), endDateTime.toLocalDate());

            System.out.print("sti: " + startInput);

            System.out.print("\nEnter number of guests: ");
            int numberOfGuests = Utils.scanner.nextInt();
            Utils.scanner.nextLine();

            String[] reservesFacilities = {"none", "none", "none", "none", "none"};
            double totalRoomPrice = 0;
            int totalMaxCapacity = 0;

            while (true) {
                boolean hasSpace = false;
                for (String room : reservesFacilities) {
                    if (room.equals("none")) {
                        hasSpace = true;
                        break;
                    }
                }

                if (!hasSpace) {
                    System.out.println("\n[!] Your reservation list is full (Max 5). Moving to checkout...");
                    break;
                }

                System.out.println("\n+------+-----------------+-----------------+------------------+-------------+");
                System.out.println("|  ID  |    Facility     |  Price per Unit |  Maximum # PAX   |   AVAIL     |");
                System.out.println("+------+-----------------+-----------------+------------------+-------------+");
                System.out.printf("|  [1] |  Single Room    |    PHP 1,500    |    2 PAX MAX     | %2d left     |%n", availableRooms[0]);
                System.out.printf("|  [2] |  Double         |    PHP 2,000    |    3 PAX MAX     | %2d left     |%n", availableRooms[1]);
                System.out.printf("|  [3] |  King           |    PHP 3,000    |    4 PAX MAX     | %2d left     |%n", availableRooms[2]);
                System.out.printf("|  [4] |  Suite          |    PHP 4,000    |    6 PAX MAX     | %2d left     |%n", availableRooms[3]);
                System.out.println("|  [0] |  Exit/Done      |       ---       |       ---        |    ---      |");
                System.out.println("+------+-----------------+-----------------+------------------+-------------+");
                System.out.print("What do you want to reserve? (Enter ID): ");

                int chosenFacilityId = Utils.scanner.nextInt();
                Utils.scanner.nextLine();

                if (chosenFacilityId == 0) break;

                String selectedRoom = "";
                if (chosenFacilityId == 1) {
                    if (availableRooms[0] <= 0) { System.out.println("[!] Out of stock!"); continue; }
                    selectedRoom = "Single Room"; totalRoomPrice += 1500; totalMaxCapacity += 2; availableRooms[0]--;
                }
                else if (chosenFacilityId == 2) {
                    if (availableRooms[1] <= 0) { System.out.println("[!] Out of stock!"); continue; }
                    selectedRoom = "Double"; totalRoomPrice += 2000; totalMaxCapacity += 3; availableRooms[1]--;
                }
                else if (chosenFacilityId == 3) {
                    if (availableRooms[2] <= 0) { System.out.println("[!] Out of stock!"); continue; }
                    selectedRoom = "King"; totalRoomPrice += 3000; totalMaxCapacity += 4; availableRooms[2]--;
                }
                else if (chosenFacilityId == 4) {
                    if (availableRooms[3] <= 0) { System.out.println("[!] Out of stock!"); continue; }
                    selectedRoom = "Suite"; totalRoomPrice += 4000; totalMaxCapacity += 6; availableRooms[3]--;
                }
                else {
                    System.out.println("Invalid ID! Please choose 1-4 or 0 to exit.");
                    continue;
                }

                for (int i = 0; i < reservesFacilities.length; i++) {
                    if (reservesFacilities[i].equals("none")) {
                        reservesFacilities[i] = selectedRoom;
                        System.out.println("Successfully added: " + selectedRoom);
                        break;
                    }
                }
            }

            StringBuilder facilitiesList = new StringBuilder();
            for (String room : reservesFacilities) {
                if (!room.equals("none")) {
                    facilitiesList.append(room).append("-");
                }
            }
            if (facilitiesList.length() == 0) {
                System.out.println("No facilities reserved. Cancelling transaction.");
                return;
            }

            double extraCharges = 0;
            if (numberOfGuests > totalMaxCapacity) {
                int extraPax = numberOfGuests - totalMaxCapacity;
                extraCharges = extraPax * 500;
                System.out.println("\nNotice: You exceeded room capacity by " + extraPax + " person(s). Added PHP " + extraCharges + " to total.");
            }

            double foodCharges = 0;
            StringBuilder foodDetails = new StringBuilder(); // Added to track food for the save function

            System.out.println("\n=== Food Accommodations ===");

            LocalDate currentDate = startDateTime.toLocalDate();
            LocalDate endDate = endDateTime.toLocalDate();
            DateTimeFormatter headerFormatter = DateTimeFormatter.ofPattern("MMMM d yyyy");

            // Iterate through each day of the stay
            while (!currentDate.isAfter(endDate)) {
                // lunchtime 11:00 AM
                LocalDateTime lunchTime = currentDate.atTime(11, 0);
                // dinner time 7:00 PM
                LocalDateTime dinnerTime = currentDate.atTime(19, 0);

                // Determine if the guest is checked in during lunch or dinner on this specific date
                boolean canHaveLunch = (lunchTime.isEqual(startDateTime) || lunchTime.isAfter(startDateTime)) && lunchTime.isBefore(endDateTime);
                boolean canHaveDinner = (dinnerTime.isEqual(startDateTime) || dinnerTime.isAfter(startDateTime)) && dinnerTime.isBefore(endDateTime);

                // Only print the date header if they are eligible for at least one meal that day
                if (canHaveLunch || canHaveDinner) {
                    System.out.println("\n--- " + currentDate.format(headerFormatter) + " ---");

                    // Ask for Lunch
                    if (canHaveLunch) {
                        int lunchPax = 0;
                        while (true) {
                            System.out.print("How many would take lunch? (PHP 250.00/pax) (Max " + numberOfGuests + "): ");
                            lunchPax = Utils.scanner.nextInt();
                            Utils.scanner.nextLine();

                            if (lunchPax < 0) {
                                System.out.println("[!] Invalid input: Number cannot be negative.");
                            } else if (lunchPax > numberOfGuests) {
                                System.out.println("[!] Invalid input: Cannot exceed total registered guests (" + numberOfGuests + ").");
                            } else {
                                break;
                            }
                        }
                        if (lunchPax > 0) {
                            foodCharges += (lunchPax * 250.0);
                            foodDetails.append("Lunch_").append(currentDate).append("(").append(lunchPax).append("pax)-");
                        }
                    }

                    // Ask for Dinner
                    if (canHaveDinner) {
                        int dinnerPax = 0;
                        while (true) {
                            System.out.print("How many would take dinner? (PHP 350.00/pax) (Max " + numberOfGuests + "): ");
                            dinnerPax = Utils.scanner.nextInt();
                            Utils.scanner.nextLine();

                            if (dinnerPax < 0) {
                                System.out.println("[!] Invalid input: Number cannot be negative.");
                            } else if (dinnerPax > numberOfGuests) {
                                System.out.println("[!] Invalid input: Cannot exceed total registered guests (" + numberOfGuests + ").");
                            } else {
                                break;
                            }
                        }
                        if (dinnerPax > 0) {
                            foodCharges += (dinnerPax * 350.0);
                            foodDetails.append("Dinner_").append(currentDate).append("(").append(dinnerPax).append("pax)-");
                        }
                    }
                }

                // Move to the next day
                currentDate = currentDate.plusDays(1);
            }

            double grandTotal = totalRoomPrice + extraCharges + foodCharges;
            System.out.println("\nGrand Total: PHP " + grandTotal);

            System.out.println("Payment Options:");
            System.out.println("[1] Pay 30% (PHP " + (grandTotal * 0.30) + ")");
            System.out.println("[2] Pay 50% (PHP " + (grandTotal * 0.50) + ")");
            System.out.println("[3] Pay Full (PHP " + grandTotal + ")");
            System.out.print("Select payment option: ");

            int payChoice = Utils.scanner.nextInt();
            Utils.scanner.nextLine();
            double amountPaid = 0;

            if (payChoice == 1) amountPaid = grandTotal * 0.30;
            else if (payChoice == 2) amountPaid = grandTotal * 0.50;
            else if (payChoice == 3) amountPaid = grandTotal;
            else {
                System.out.println("Invalid choice. Defaulting to Full Payment.");
                amountPaid = grandTotal;
            }

            String reservationId = UUID.randomUUID().toString();

            // Convert the StringBuilder to a String, or default to "None" if empty
            String finalFoodDetails = foodDetails.length() > 0 ? foodDetails.toString() : "None";

            // Call your newly updated save function with all the detailed parameters!
            boolean isSaved = reservationSaveToTextFile(
                    reservationId,
                    startInput,
                    endInput,
                    numberOfGuests,
                    facilitiesList.toString(),
                    finalFoodDetails,
                    totalRoomPrice,
                    extraCharges,
                    foodCharges,
                    grandTotal,
                    amountPaid
            );

            if (isSaved) {
                System.out.println("Reservation successfully created! Your ID is: " + reservationId);
            }

        } catch (DateTimeParseException e) {
            System.out.println("[!] Invalid date format.");
        }
    }

    // Returns an array of remaining rooms: [Single, Double, King, Suite]
    private int[] getAvailableRoomsForTimeframe(LocalDateTime newStart, LocalDateTime newEnd) {
        int[] available = {App.maxSingle, App.maxDouble, App.maxKing, App.maxSuite};

        File file = new File("RESERVE.txt");
        if (!file.exists()) return available;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] pairs = line.split(",");
                LocalDateTime existingStart = null;
                LocalDateTime existingEnd = null;
                String bookedFacilities = "";

                for (String pair : pairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        if (keyValue[0].equals("startDateTime")) {
                            existingStart = LocalDateTime.parse(keyValue[1], formatter);
                        } else if (keyValue[0].equals("endDateTime")) {
                            existingEnd = LocalDateTime.parse(keyValue[1], formatter);
                        } else if (keyValue[0].equals("facilities")) {
                            bookedFacilities = keyValue[1];
                        }
                    }
                }

                if (existingStart != null && existingEnd != null) {
                    if (newStart.isBefore(existingEnd) && existingStart.isBefore(newEnd)) {
                        String[] roomsInUse = bookedFacilities.split("-");
                        for (String room : roomsInUse) {
                            if (room.equals("Single Room")) available[0]--;
                            else if (room.equals("Double")) available[1]--;
                            else if (room.equals("King")) available[2]--;
                            else if (room.equals("Suite")) available[3]--;
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error reading capacities: " + e.getMessage());
        }
        return available;
    }

    public void seeMyReservations() {
        System.out.println("\n--- Fetching Your Reservations ---");
        File file = new File("RESERVE.txt");

        if (!file.exists()) {
            System.out.println("You have no reservations yet.");
            System.out.println("----------------------------------\n");
            return;
        }

        int count = 0;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {

                if (line.contains("userId=" + this.userId)) {
                    count++;
                    System.out.println("\n--- Reservation #" + count + " ---");

                    String[] dataPairs = line.split(",");
                    for (String pair : dataPairs) {
                        String[] keyValue = pair.split("=");

                        if (keyValue.length == 2) {
                            String key = keyValue[0];
                            String value = keyValue[1];

                            String displayKey = "";
                            switch (key) {
                                case "reservationId": displayKey = "Reservation ID"; break;
                                case "userId": continue;
                                case "startDateTime": displayKey = "Start Time"; break;
                                case "endDateTime": displayKey = "End Time"; break;
                                case "guests": displayKey = "Number of Guests"; break;
                                case "facilities":
                                    displayKey = "Facilities";
                                    value = value.replace("-", ", ");
                                    if (value.endsWith(", ")) value = value.substring(0, value.length() - 2);
                                    break;
                                case "grandTotal": displayKey = "Grand Total"; break;
                                case "amountPaid": displayKey = "Amount Paid"; break;
                                case "balance": displayKey = "Balance"; break;
                                case "status": displayKey = "Payment Status"; break;
                                case "checkedIn": displayKey = "Checked In"; break;
                                default: displayKey = key;
                            }

                            System.out.printf("%-18s : %s%n", displayKey, value);
                        }
                    }
                    System.out.println("----------------------");
                }
            }

            if (count == 0) {
                System.out.println("No reservations found under your account.");
                System.out.println("----------------------------------\n");
            }

        } catch (IOException e) {
            System.err.println("Error reading the reservations file: " + e.getMessage());
        }
    }

    private LocalDateTime askForDateTime(String phase) {
        System.out.println("\n--- Entering " + phase + " Date and Time ---");

        int year = 0;
        while (true) {
            System.out.print("Enter Year (e.g., 2026): ");
            try {
                year = Integer.parseInt(Utils.scanner.nextLine().trim());
                if (year >= LocalDateTime.now().getYear()) break;
                System.out.println("[!] Please enter a valid current or future year.");
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid number.");
            }
        }

        Month month = null;
        while (true) {
            System.out.print("Enter Month (e.g., December): ");
            String monthInput = Utils.scanner.nextLine().trim().toUpperCase();
            try {
                month = Month.valueOf(monthInput);
                break;
            } catch (IllegalArgumentException e) {
                System.out.println("[!] Invalid month name. Please spell it out completely (e.g., January).");
            }
        }

        int maxDays = YearMonth.of(year, month).lengthOfMonth();
        int day = 0;
        while (true) {
            System.out.print("Enter Day (1-" + maxDays + "): ");
            try {
                day = Integer.parseInt(Utils.scanner.nextLine().trim());
                if (day >= 1 && day <= maxDays) break;
                System.out.println("[!] Invalid day. " + month + " " + year + " only has " + maxDays + " days.");
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid number.");
            }
        }

        int hour24 = 0;
        while (true) {
            System.out.print("Enter Hour (e.g., 2 PM, 2pm, 10 AM): ");
            String hourInput = Utils.scanner.nextLine().trim().toUpperCase().replaceAll("\\s+", "");

            if (hourInput.endsWith("AM") || hourInput.endsWith("PM")) {
                boolean isPM = hourInput.endsWith("PM");
                try {
                    int hour12 = Integer.parseInt(hourInput.replace("AM", "").replace("PM", ""));

                    if (hour12 >= 1 && hour12 <= 12) {
                        if (isPM && hour12 != 12) hour24 = hour12 + 12;
                        else if (!isPM && hour12 == 12) hour24 = 0;
                        else hour24 = hour12;
                        break;
                    }
                } catch (NumberFormatException e) {
                    // Falls through
                }
            }
            System.out.println("[!] Invalid format. Please enter a valid 12-hour time like '2 PM' or '10 AM'.");
        }

        int minute = 0;
        while (true) {
            System.out.print("Enter Minute (0-59): ");
            try {
                minute = Integer.parseInt(Utils.scanner.nextLine().trim());
                if (minute >= 0 && minute <= 59) break;
                System.out.println("[!] Minutes must be between 0 and 59.");
            } catch (NumberFormatException e) {
                System.out.println("[!] Please enter a valid number.");
            }
        }

        return LocalDateTime.of(year, month, day, hour24, minute);
    }

    public boolean reservationSaveToTextFile(
            String reservationId,
            String startDateTime,
            String endDateTime,
            int guests,
            String facilities,
            String foodDetails,
            double totalRoomPrice,
            double extraPaxCharges,
            double foodCharges,
            double grandTotal,
            double amountPaid

    ) {
        double balance = grandTotal - amountPaid;
        String status = (balance <= 0) ? "Paid-in-Full" : "With-Balance";

        String reserveRecord = String.format(
                "reservationId=%s,userId=%s,startDateTime=%s,endDateTime=%s,guests=%d,facilities=%s,foodDetails=%s,roomTotal=%.2f,extraPaxTotal=%.2f,foodTotal=%.2f,grandTotal=%.2f,amountPaid=%.2f,balance=%.2f,status=%s,checkedIn=false",
                reservationId,
                this.userId,
                startDateTime,
                endDateTime,
                guests,
                facilities,
                foodDetails,
                totalRoomPrice,
                extraPaxCharges,
                foodCharges,
                grandTotal,
                amountPaid,
                balance,
                status
        );

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("RESERVE.txt", true))) {
            writer.write(reserveRecord);
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error saving reservation data: " + e.getMessage());
            return false;
        }
    }

    public boolean registerSaveToTextFile() {
        String clientRecord = String.format(
                "userId=%s,lastName=%s,middleName=%s,firstName=%s,address=%s,contactNumber=%s,emailAddress=%s",
                this.userId,
                this.lastName,
                this.middleName,
                this.firstName,
                this.address,
                this.contactNumber,
                this.emailAddress
        );

        try (BufferedWriter writer = new BufferedWriter(new FileWriter("CLIENT.txt", true))) {
            writer.write(clientRecord);
            writer.newLine();
            return true;
        } catch (IOException e) {
            System.err.println("Error saving client data: " + e.getMessage());
            return false;
        }
    }
}