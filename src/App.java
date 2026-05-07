import java.io.*;
import java.util.Objects;
import java.util.Scanner;

public class App {
    public static boolean isRunning = false;

    // Store the hotel's max capacities in memory
    public static int maxSingle = 10;
    public static int maxDouble = 10;
    public static int maxKing = 10;
    public static int maxSuite = 10;

    public static void init() {
        Utils.scanner = new Scanner(System.in);
        System.out.println("+---------------------------------------------------------+");
        System.out.println("| Welcome to Uno Hotel! We are glad to have you on board! |");
        System.out.println("+---------------------------------------------------------+");

        // Load or create UTILS.txt capacities
        loadRoomCapacities();

        isRunning = true;
    }

    private static void loadRoomCapacities() {
        File utilsFile = new File("UTILS.txt");

        // If it doesn't exist, create it with default values
        if (!utilsFile.exists()) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(utilsFile))) {
                writer.write("singleRoomFacilityCount=10,doubleFacilityCount=10,kingFacilityCount=10,suiteFacilityCount=10\n");
            } catch (IOException e) {
                System.out.println("Error generating UTILS.txt: " + e.getMessage());
            }
        }

        // Read the file and update our variables
        try (BufferedReader reader = new BufferedReader(new FileReader(utilsFile))) {
            String line = reader.readLine();
            if (line != null) {
                String[] pairs = line.split(",");
                for (String pair : pairs) {
                    String[] keyValue = pair.split("=");
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim();
                        int value = Integer.parseInt(keyValue[1].trim());

                        switch (key) {
                            case "singleRoomFacilityCount": maxSingle = value; break;
                            case "doubleFacilityCount": maxDouble = value; break;
                            case "kingFacilityCount": maxKing = value; break;
                            case "suiteFacilityCount": maxSuite = value; break;
                        }
                    }
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Error reading UTILS.txt. Defaulting to 10 rooms each.");
        }
    }

    public static void run() {
        User user = Authenticator.handleAuthentication();
        user.run();
    }

    public static void doRunAgain() {
        System.out.println("+---------------------------------------------------------+");
        System.out.println("|                        LOGGING OUT...                   |");
        System.out.println("+---------------------------------------------------------+");
        System.out.println("|                  STATUS: LOGOUT SUCCESSFUL              |");
        System.out.println("+---------------------------------------------------------+");

        System.out.println("\nDo you want to run the program again?");
        System.out.println("+---------------------------------------------------------+");
        System.out.println("| ID  | CHOICE               | ACTION                     |");
        System.out.println("| 0   | Yes                  | Sign in or Register again  |");
        System.out.println("| 1   | No                   | Stop the application       |");
        System.out.println("+---------------------------------------------------------+");
        System.out.print("What do you want to do? (type the ID): ");
        int choice = Utils.scanner.nextInt();
        Utils.scanner.nextLine();

        if (choice == 0 ) {
            run();
        }
    }

    public static void close() {
        Utils.scanner.close();
    }
}