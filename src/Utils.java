import java.util.Scanner;

public class Utils {
    public static Scanner scanner;

    public static String getValidInput(String prompt, String regex, String errorMessage, boolean allowEmpty) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim(); // .trim() removes accidental leading/trailing spaces

            // If it's allowed to be empty (like middle name) and the user just pressed Enter, accept it
            if (allowEmpty && input.isEmpty()) {
                return input;
            }

            // If the input is NOT empty and matches our regex rules, accept it
            if (!input.isEmpty() && input.matches(regex)) {
                return input;
            }

            // If we get here, the input was invalid. Print the error and loop again.
            System.out.println("Error: " + errorMessage);
        }
    }
}
