package manupilation;

import java.util.Scanner;

import manupilation.Penguin.Direction;

import java.util.Random;

public class SlidingPuzzleApp {

    private IcyTerrain icyTerrain;
    private Scanner scanner;
    private Random random;
    private final int TOTAL_TURNS = 4; // [cite: 18]

    // Penguin which is controlled by the player
    private final String PLAYER_PENGUIN_ID = "P2"; 

    public static void main(String[] args) {
        //  Main method starts the app
        SlidingPuzzleApp app = new SlidingPuzzleApp();
        app.run();
    }

    public SlidingPuzzleApp() {
        //  Initialize IcyTerrain
        this.icyTerrain = new IcyTerrain();
        this.scanner = new Scanner(System.in);
        this.random = new Random();
    }

    public void run() {
        System.out.println("Welcome to Sliding Penguins Puzzle Game App.");
        System.out.println("Generating 10x10 icy terrain...");
        
        // First status print
        icyTerrain.printStatus();
        
        // GAME LOOP (4 TURNS)
        for (int turn = 1; turn <= TOTAL_TURNS; turn++) {
            System.out.println("\n*** Turn " + turn + " ***");
            
            // Play turns with order P1, P2, P3
            playTurnFor("P1");
            playTurnFor("P2");
            playTurnFor("P3");
        }

        System.out.println("\n*** GAME OVER ***");
        calculateAndPrintScoreboard();
    }

    private void playTurnFor(String penguinName) {
        // Find the penguin object on the map
        Penguin currentPenguin = findPenguinOnMap(penguinName);

        // If penguin fall into water, skip turn
        if (currentPenguin == null) {
            System.out.println(penguinName + " is no longer in the game.");
            return;
        }

        System.out.println("\nTurn for " + penguinName + " (" + currentPenguin.getClass().getSimpleName() + ")");

        // 2. Determine if Human or Computer
        if (penguinName.equals(PLAYER_PENGUIN_ID)) {
            handlePlayerTurn(currentPenguin); // Player
        } else {
            handleAiTurn(currentPenguin);     // Computer
        }

        // Show map status after the turn
        icyTerrain.printStatus();
    }

    // =============================================================
    // SECTION 1: HUMAN PLAYER LOGIC
    // =============================================================

    private void handlePlayerTurn(Penguin p) {
        System.out.println("---> YOUR PENGUIN");

        // Special Action usage
        boolean useAbility = askYesNo("Will " + PLAYER_PENGUIN_ID + " use its special action? (Y/N)");
        
        // Royal Penguin's special ability
        if (useAbility && p instanceof RoyalPenguin) {
            Direction dir = askDirection("Which direction will " + PLAYER_PENGUIN_ID + " move safely?");
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, dir);
            return;
        }

        // Rockhopper's special ability
        if (useAbility && p instanceof RockhopperPenguin) {
            ((RockhopperPenguin) p).setPreparedToJump(true);
            System.out.println(PLAYER_PENGUIN_ID + " prepared to jump over hazards!");
        }

        // Direction and sliding
        Direction dir = askDirection("Which direction will " + PLAYER_PENGUIN_ID + " slide? (U/D/L/R)");
        icyTerrain.slideObject(p, dir);
    }

    // =============================================================
    // SECTION 2: AI (NPC) LOGIC
    // =============================================================

    private void handleAiTurn(Penguin p) {

        if (p instanceof RoyalPenguin && useAbility) {
            System.out.println(p.getPseudoSymbol() + " uses Special Action (Safe Step).");
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, bestDir);
        } else {
            if (useAbility) System.out.println(p.getPseudoSymbol() + " activated Special Action.");
            icyTerrain.slideObject(p, bestDir);
        }

        // Use ability with 30% chance
        boolean useAbility = random.nextInt(100) < 30;

        // Rockhopper's special ability
        if (p instanceof RockhopperPenguin) {
             ((RockhopperPenguin) p).setPreparedToJump(useAbility);
        }

        // Direction and sliding
        Direction bestDir = decideAiDirection(p);
        System.out.println(p.getPseudoSymbol() + " chooses to move " + bestDir);

        
    }

    /**
     * AI decision logic for choosing direction.:
     * 1. if there is food go there.
     * 2. Else go anywhere which dont have hazard.
     * 3. if you have to fall into water.
     */
    private Direction decideAiDirection(Penguin p) {
        int r = p.getX();
        int c = p.getY();
        Direction[] dirs = Direction.values();
        // Basic Shuffle
        for (int i=0; i<dirs.length; i++) {
            int rand = random.nextInt(dirs.length);
            Direction temp = dirs[i]; dirs[i] = dirs[rand]; dirs[rand] = temp;
        }

        // Select first safe direction
        for (Direction d : dirs) {
            int nr = r + d.getDeltaRow();
            int nc = c + d.getDeltaCol();
            if (nr >= 0 && nr < 10 && nc >= 0 && nc < 10) {
                 return d;
            }
        }
        
        return Direction.UP; 
    }

    // =============================================================
    // SECTION 3: HELPER METHODS & SCOREBOARD
    // =============================================================

    private Penguin findPenguinOnMap(String name) {
        // Search the grid for the penguins
        TerrainGrid grid = icyTerrain.getTerrainGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                ITerrainObject obj = grid.getObjectAt(i, j);
                if (obj instanceof Penguin) {
                    Penguin p = (Penguin) obj;
                    if (p.getPseudoSymbol().equals(name)) { 
                        return p;
                    }
                }
            }
        }
        return null; // Fall into water
    }

    private void calculateAndPrintScoreboard() {
        System.out.println("\nSCOREBOARD FOR THE PENGUINS *****");
        System.out.println("(Implement Score Calculation Here using Penguin objects)");
    }

    // Input Helpers
    private boolean askYesNo(String msg) {
        System.out.print(msg + " --> ");
        while (true) {
            String input = scanner.next().toUpperCase();
            if (input.equals("Y")) return true;
            if (input.equals("N")) return false;
            System.out.print("Invalid input. Please enter Y or N: ");
        }
    }

    private Direction askDirection(String msg) {
        System.out.print(msg + " --> ");
        while (true) {
            String input = scanner.next().toUpperCase();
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