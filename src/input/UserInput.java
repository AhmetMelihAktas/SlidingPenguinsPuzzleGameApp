package input;
import java.util.Scanner;

/**
 * Handles user input validation and prompts for the game.
 * Provides methods to get direction and special action input from players.
 */
public class UserInput {
    public static Scanner scanner = new Scanner(System.in);

    public static char getSpecialActionInput(String controlledPenguinsName) {
        while (true) {
            System.out.print("will " +  controlledPenguinsName + " use its special action? Answer with Y or N -->  ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.length() != 1) {
                System.out.println("Error: Please enter exactly one character.");
                continue;
            }
            char inputLower = Character.toLowerCase(input.charAt(0));

            if (inputLower == 'y' || inputLower == 'n') {
                return inputLower;
            } else {
                System.out.println("Error: Invalid input. Please try again. ");
                continue;
            }
        }
    }

    public static char getDirectionInput(String controlledPenguinsName) {
        while (true) {
            System.out.print("Which direction will " +  controlledPenguinsName + " move? Answer with U (Up), D (Down), L (Left), R (Right) --> ");
            String input = scanner.nextLine().trim().toLowerCase();

            if (input.length() != 1) {
                System.out.println("Error: Please enter exactly one character.");
                continue;
            }
            char inputLower = Character.toLowerCase(input.charAt(0));

            if (inputLower == 'u' || inputLower == 'd' || inputLower == 'l' || inputLower == 'r') {
                return inputLower;
            } else {
                System.out.println("Error: Invalid input. Please try again. ");
                continue;
            }
        }
    }
}