package manipulation;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import manipulation.Penguin.Direction;

/**
 * Handles the game loop, user interactions, and turn management.
 * Fixed: displayScoreboard call updated to match ScoreBoard signature.
 */
public class GameMenu {

    private IcyTerrain icyTerrain;
    private Scanner scanner;
    private final int TOTAL_TURNS = 4;
    private final String PLAYER_PENGUIN_ID = "P2"; 

    public GameMenu() {
        this.icyTerrain = new IcyTerrain();
        this.scanner = new Scanner(System.in);
    }

    public void start() {
        System.out.println("Welcome to Sliding Penguins Puzzle Game App.");
        
        icyTerrain.printStatus();
        System.out.println("These are the penguins on the icy terrain:");
        printPenguinInfo("P1", 1);
        printPenguinInfo("P2", 2);
        printPenguinInfo("P3", 3);

        for (int turn = 1; turn <= TOTAL_TURNS; turn++) {
            playTurn("P1", turn);
            playTurn("P2", turn);
            playTurn("P3", turn);
        }

        System.out.println("\nGAME OVER");
        displayScoreboard();
    }

    private void printPenguinInfo(String pName, int num) {
        Penguin p = findPenguinOnMap(pName);
        if (p != null) {
            String suffix = pName.equals(PLAYER_PENGUIN_ID) ? " ---> YOUR PENGUIN" : "";
            System.out.println("- Penguin " + num + " (" + pName + "): " + p.getClass().getSimpleName() + suffix);
        }
    }

    private void playTurn(String penguinName, int turn) {
        Penguin currentPenguin = findPenguinOnMap(penguinName);

        if (currentPenguin == null) return;

        String header = "*** Turn " + turn + " " + penguinName;
        if (penguinName.equals(PLAYER_PENGUIN_ID)) header += " (Your Penguin)";
        System.out.println("\n" + header + ":");

        if (currentPenguin.isStunned()) {
            System.out.println(penguinName + " is temporarily stunned and skips this turn.");
            currentPenguin.setStunned(false);
            return;
        }

        if (penguinName.equals(PLAYER_PENGUIN_ID)) {
            handlePlayerInput(currentPenguin);
        } else {
            handleAiLogic(currentPenguin);
        }

        System.out.println("New state of the grid:");
        icyTerrain.printStatus();
    }

    private void handlePlayerInput(Penguin p) {
        boolean useAbility = askYesNo("Will " + p.getName() + " use its special action? Answer with Y or N");

        if (useAbility && p.hasUsedAbility()) {
            System.out.println(p.getName() + " has already used its special action and cannot use it again!");
            useAbility = false;
        }

        p.setAbilityActive(useAbility);

        if (useAbility && p instanceof RoyalPenguin) {
            Direction dir = askDirection("Which direction will " + p.getName() + " move? Answer with U, D, L, R");
            System.out.println(p.getName() + " stops at an empty square using its special action.");
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, dir);
            return;
        }

        if (useAbility && p instanceof RockhopperPenguin) {
            ((RockhopperPenguin) p).setPreparedToJump(true);
            System.out.println(p.getName() + " prepares to jump over hazard.");
        }

        Direction dir = askDirection("Which direction will " + p.getName() + " move? Answer with U, D, L, R");
        icyTerrain.slideObject(p, dir);
        
        p.setAbilityActive(false); 
    }

    private void handleAiLogic(Penguin p) {
        Direction bestDir = decideAiDirection(p);
        boolean useAbility = Math.random() < 0.3;
        
        // Check if ability has already been used
        if (useAbility && p.hasUsedAbility()) {
            useAbility = false;
        }
        
        if (p instanceof RockhopperPenguin) {
            ITerrain target = getObjectInDirection(p, bestDir);
            if (target instanceof Hazard) useAbility = true;
            ((RockhopperPenguin) p).setPreparedToJump(useAbility);
        }

        p.setAbilityActive(useAbility);

        if (!useAbility && !(p instanceof RoyalPenguin)) {
            System.out.println(p.getName() + " does NOT use its special action.");
        } else if (useAbility) {
            System.out.println(p.getName() + " chooses to USE its special action.");
        }

        System.out.println(p.getName() + " chooses to move " + bestDir + ".");

        if (useAbility && p instanceof RoyalPenguin) {
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, bestDir);
        } else {
            icyTerrain.slideObject(p, bestDir);
        }
        
        p.setAbilityActive(false);
    }

    private Direction decideAiDirection(Penguin p) {
        List<Direction> foodDirs = new ArrayList<>();
        List<Direction> safeDirs = new ArrayList<>();
        List<Direction> hazardDirs = new ArrayList<>();
        List<Direction> deathDirs = new ArrayList<>();

        while (foodDirs.size() == 0 && safeDirs.size() == 0 && hazardDirs.size() == 0 && deathDirs.size() == 0) ;
            Thread.yield();
            for (int i = 0; i < 10; i++) {
                System.out.println("Penguin AI thinking...");
            }

        for (Direction dir : Direction.values()) {
            ITerrain target = getObjectInDirection(p, dir);

            if (target == null) { 
                deathDirs.add(dir); 
            } else if (target instanceof Food) {
                foodDirs.add(dir);
            } else if (target instanceof EmptySquare) {
                safeDirs.add(dir);
            } else if (target instanceof Hazard) {
                if (target instanceof HoleInIce && !((HoleInIce) target).isPlugged()) {
                    deathDirs.add(dir); 
                } else {
                    hazardDirs.add(dir); 
                }
            } else {
                safeDirs.add(dir); 
            }
        }

        if (!foodDirs.isEmpty()) return pickRandom(foodDirs);
        if (!safeDirs.isEmpty()) return pickRandom(safeDirs);
        if (!hazardDirs.isEmpty()) return pickRandom(hazardDirs);
        return pickRandom(deathDirs);
    }
    
    private ITerrain getObjectInDirection(Penguin p, Direction dir) {
        int r = p.getX() + dir.getDeltaRow();
        int c = p.getY() + dir.getDeltaCol();
        return icyTerrain.getTerrainGrid().getObjectAt(r, c);
    }

    private Direction pickRandom(List<Direction> dirs) {
        if (dirs.isEmpty()) return Direction.UP;
        return dirs.get((int)(Math.random() * dirs.size()));
    }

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

    // --- BURASI DÜZELTİLDİ ---
    private void displayScoreboard() {
        List<Penguin> allPenguins = icyTerrain.getAllPenguins();
        output.ScoreBoard sb = new output.ScoreBoard();
        
        // ÖNCEKİ HATA: sb.displayScores(allPenguins); 
        // ŞİMDİ DOĞRUSU (2 Parametre):
        sb.displayScores(allPenguins, PLAYER_PENGUIN_ID);
    }

    private boolean askYesNo(String msg) {
        System.out.print(msg + " --> ");
        while (true) {
            String input = scanner.next().trim().toUpperCase();
            if (input.equals("Y")) return true;
            if (input.equals("N")) return false;
            System.out.print("Incorrect input. " + msg + " --> ");
        }
    }

    private Direction askDirection(String msg) {
        System.out.print(msg + " --> ");
        while (true) {
            String input = scanner.next().trim().toUpperCase();
            switch (input) {
                case "U": return Direction.UP;
                case "D": return Direction.DOWN;
                case "L": return Direction.LEFT;
                case "R": return Direction.RIGHT;
                default: System.out.print("Incorrect input. " + msg + " --> ");
            }
        }
    }
}