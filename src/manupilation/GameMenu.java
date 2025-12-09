package manupilation;

import java.util.Scanner;
import manupilation.Penguin.Direction;

/**
 * Handles the game loop, user interactions, and turn management.
 * It acts as the controller between the user and the IcyTerrain model.
 */
public class GameMenu {

    private IcyTerrain icyTerrain;
    private Scanner scanner;
    private final int TOTAL_TURNS = 4;
    private final String PLAYER_PENGUIN_ID = "P2"; // The penguin controlled by the user

    public GameMenu() {
        this.icyTerrain = new IcyTerrain();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Starts the main game loop.
     */
    public void start() {
        System.out.println("Welcome to Sliding Penguins Puzzle Game App.");
        System.out.println("Generating 10x10 icy terrain...");
        
        // Initial display of the grid
        icyTerrain.printStatus();

        // Game Loop: 4 Turns for each penguin
        for (int turn = 1; turn <= TOTAL_TURNS; turn++) {
            System.out.println("\n==========================================");
            System.out.println("                 TURN " + turn);
            System.out.println("==========================================");

            // Execute turns for P1, P2, and P3 sequentially
            playTurn("P1");
            playTurn("P2");
            playTurn("P3");
        }

        System.out.println("\n*** GAME OVER ***");
        displayScoreboard();
    }

    /**
     * Manages a single turn for a specific penguin.
     * @param penguinName The ID of the penguin (e.g., "P1")
     */
    private void playTurn(String penguinName) {
        Penguin currentPenguin = findPenguinOnMap(penguinName);

        // If the penguin is not found (e.g., fell into water or a hole), skip turn
        if (currentPenguin == null) {
            System.out.println(penguinName + " is no longer in the game (eliminated).");
            return;
        }

        // Check for Stun status (from LightIceBlock collision)
        if (currentPenguin.isStunned()) {
            System.out.println("!!! " + penguinName + " is STUNNED and skips this turn!");
            currentPenguin.setStunned(false); // Reset stun for next turn
            return;
        }

        System.out.println("\n--> Turn for: " + penguinName + " (" + currentPenguin.getClass().getSimpleName() + ")");

        // Determine if it is the Human Player or AI
        if (penguinName.equals(PLAYER_PENGUIN_ID)) {
            handlePlayerInput(currentPenguin);
        } else {
            handleAiLogic(currentPenguin);
        }

        // Show the grid state after the move
        icyTerrain.printStatus();
    }

    /**
     * Handles input for the human player.
     */
    private void handlePlayerInput(Penguin p) {
        System.out.println("*** YOUR PENGUIN ***");

        // 1. Ask for Special Ability
        boolean useAbility = askYesNo("Do you want to use your special action? (Y/N)");

        // Royal Penguin Logic (Safe Step instead of Slide)
        if (useAbility && p instanceof RoyalPenguin) {
            Direction dir = askDirection("Choose a direction for Safe Step (U/D/L/R)");
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, dir);
            return; // Turn ends after special move
        }

        // Rockhopper Logic (Prepare to Jump)
        if (useAbility && p instanceof RockhopperPenguin) {
            ((RockhopperPenguin) p).setPreparedToJump(true);
            System.out.println(">> Special Action Active: Prepared to jump over a hazard!");
        }

        // 2. Ask for Movement Direction
        Direction dir = askDirection("Choose a direction to SLIDE (U/D/L/R)");
        icyTerrain.slideObject(p, dir);
    }

    /**
     * Handles logic for AI (Non-Player Characters).
     */
    private void handleAiLogic(Penguin p) {
        // AI decides whether to use ability (e.g., 30% chance)
        boolean useAbility = Math.random() < 0.3;

        if (p instanceof RockhopperPenguin) {
            ((RockhopperPenguin) p).setPreparedToJump(useAbility);
        }

        // AI chooses a random valid direction (simplified AI)
        Direction dir = Direction.values()[(int)(Math.random() * 4)];
        
        System.out.println(p.getPseudoSymbol() + " chooses to move " + dir);

        if (useAbility && p instanceof RoyalPenguin) {
            System.out.println(p.getPseudoSymbol() + " uses Safe Step.");
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, dir);
        } else {
            icyTerrain.slideObject(p, dir);
        }
    }

    // --- Helper Methods ---

    private Penguin findPenguinOnMap(String name) {
        TerrainGrid grid = icyTerrain.getTerrainGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                ITerrain obj = grid.getObjectAt(i, j);
                if (obj instanceof Penguin && obj.getPseudoSymbol().equals(name)) {
                    return (Penguin) obj;
                }
            }
        }
        return null;
    }

    private void displayScoreboard() {
        // Logic to calculate and display scores would go here
        System.out.println("Calculating scores... (To be implemented in ScoreBoard class)");
    }

    private boolean askYesNo(String message) {
        System.out.print(message + " -> ");
        while (true) {
            String input = scanner.next().trim().toUpperCase();
            if (input.equals("Y")) return true;
            if (input.equals("N")) return false;
            System.out.print("Invalid input. Please enter Y or N: ");
        }
    }

    private Direction askDirection(String message) {
        System.out.print(message + " -> ");
        while (true) {
            String input = scanner.next().trim().toUpperCase();
            switch (input) {
                case "U": return Direction.UP;
                case "D": return Direction.DOWN;
                case "L": return Direction.LEFT;
                case "R": return Direction.RIGHT;
                default: System.out.print("Invalid direction. Use U, D, L, R: ");
            }
        }
    }
}