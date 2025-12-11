package manipulation;

import java.util.Random;
import manipulation.Penguin.Direction;

/**
 * Represents the game map and handles the physics, movement rules, and object placement.
 * It acts as the central engine for the game logic.
 */
public class IcyTerrain {

    private TerrainGrid terrainGrid;
    private ObjectGenerator objectGenerator;
    private Random random;

    // Singleton instance to allow objects to access the terrain if needed (Backward compatibility)
    public static IcyTerrain activeTerrain; 

    // Game Constants
    private final int PENGUIN_COUNT = 3;
    private final int HAZARD_COUNT = 15;
    private final int FOOD_COUNT = 20;

    public IcyTerrain() {
        activeTerrain = this;
        this.terrainGrid = new TerrainGrid();
        this.objectGenerator = new ObjectGenerator();
        this.random = new Random();
        
        generateTerrain();
    }

    /**
     * Generates the initial map by placing penguins, hazards, and food items.
     */
    private void generateTerrain() {
        System.out.println("Generating 10x10 icy terrain...");
        placePenguins();
        placeHazards();
        placeFoodItems();
    }

    private void placePenguins() {
        int placedCount = 0;
        String[] names = {"P1", "P2", "P3"};

        while (placedCount < PENGUIN_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);

            // Rule: Penguins must start on the edges (Row 0/9 or Col 0/9)
            boolean isEdge = (r == 0 || r == 9 || c == 0 || c == 9);

            if (isEdge) {
                Penguin newPenguin = objectGenerator.generateRandomPenguin(names[placedCount]);
                // Ensure the spot is empty before placing
                if (placeObjectAt(r, c, newPenguin)) {
                    placedCount++;
                }
            }
        }
    }

    private void placeHazards() {
        int placedCount = 0;
        while (placedCount < HAZARD_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);
            // Place a random hazard if the spot is valid
            if (placeObjectAt(r, c, objectGenerator.generateRandomHazard())) {
                placedCount++;
            }
        }
    }

    private void placeFoodItems() {
        int placedCount = 0;
        while (placedCount < FOOD_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);
            // Place a random food item
            if (placeObjectAt(r, c, objectGenerator.generateRandomFood())) {
                placedCount++;
            }
        }
    }

    // =============================================================
    // MOVEMENT & PHYSICS ENGINE
    // =============================================================

    /**
     * Handles the sliding logic for any object (Penguin, LightIceBlock, SeaLion).
     * It moves the object in the given direction until it hits an obstacle or stops.
     * * @param slider The object attempting to slide.
     * @param dir The direction of movement.
     */
    public void slideObject(ITerrain slider, Direction dir) {
        if (dir == null) return;

        boolean keepSliding = true;

        while (keepSliding) {
            int currentRow = slider.getX(); // Using interface method
            int currentCol = slider.getY();
            
            // Calculate delta (change in coordinates)
            int dr = 0, dc = 0;
            switch (dir) {
                case UP -> { dr = -1; dc = 0; }
                case DOWN -> { dr = 1; dc = 0; }
                case LEFT -> { dr = 0; dc = -1; }
                case RIGHT -> { dr = 0; dc = 1; }
            }

            int nextRow = currentRow + dr;
            int nextCol = currentCol + dc;

            // 1. Check Bounds (Falling into water)
            if (!isValidCoordinate(nextRow, nextCol)) {
                handleFallIntoWater(slider);
                keepSliding = false; // Object removed, loop ends
                break;
            }

            ITerrain target = terrainGrid.getObjectAt(nextRow, nextCol);

            // ---------------------------------------------------------
            // ROCKHOPPER PENGUIN LOGIC (JUMP OVER HAZARD)
            // ---------------------------------------------------------
            boolean jumpSuccess = false;
            // If it is a Rockhopper Penguin AND it is about to hit a Hazard
            if (slider instanceof RockhopperPenguin && target instanceof Hazard) {
                RockhopperPenguin rp = (RockhopperPenguin) slider;
                
                // Only jump if the ability is activated
                if (rp.isPreparedToJump()) {
                    int jumpRow = nextRow + dr; // Landing spot (1 square behind hazard)
                    int jumpCol = nextCol + dc;

                    // Check if landing spot is safe
                    if (isValidCoordinate(jumpRow, jumpCol)) {
                         ITerrain jumpTarget = terrainGrid.getObjectAt(jumpRow, jumpCol);
                         
                         // Can only land on empty squares
                         if (jumpTarget instanceof EmptySquare) {
                             moveOneStep(slider, jumpRow, jumpCol); // Move 2 steps instantly
                             rp.setPreparedToJump(false); // Ability consumed
                             jumpSuccess = true;
                         }
                    } else {
                        // Jumped into water
                        handleFallIntoWater(slider);
                        keepSliding = false;
                        break;
                    }
                }
            }
            // If jump was successful, skip the rest of the loop and continue sliding
            if (jumpSuccess) continue; 
            // ---------------------------------------------------------


            // 2. Normal Movement Logic
            // Check if the target cell is passable (Empty or Plugged Hole)
            boolean isPassable = (target instanceof EmptySquare);
            if (target instanceof HoleInIce && ((HoleInIce) target).isPlugged()) {
                 isPassable = true;
            }

            if (isPassable) {
                // Move one step forward
                moveOneStep(slider, nextRow, nextCol);
                
                // Special Rule: King/Emperor Penguin stops early based on their ability
                if (slider instanceof Penguin && ((Penguin) slider).shouldStopEarly()) {
                    keepSliding = false;
                }
            } 
            else {
                // Collision occurred (Food, Hazard, or another Penguin)
                resolveCollision(slider, target, dir);
                keepSliding = false; // Stop moving after collision
            }
        }
    }

    /**
     * Handles collision logic between two objects.
     */
    private void resolveCollision(ITerrain slider, ITerrain target, Direction dir) {
        // Scenario A: Penguin collects Food
        if (slider instanceof Penguin && target instanceof Food) {
            Penguin p = (Penguin) slider;
            p.addFood((Food) target); // Add to inventory
            removeObjectAt(target.getX(), target.getY()); // Remove food from map
            
            // Move penguin to food's location and stop
            moveOneStep(slider, target.getX(), target.getY());
            return;
        }

        // Scenario B: Penguin hits another Penguin
        if (slider instanceof Penguin && target instanceof Penguin) {
            // Slider stops (implicit). Target starts sliding in the same direction.
            // Note: Recursion allows chain reactions.
            // Cast to ISlidable if your interface supports it, or use Penguin logic
            slideObject(target, dir); 
            return;
        }

        // Scenario C: Interaction with Hazards
        if (target instanceof Hazard) {
            handleHazardCollision(slider, (Hazard) target, dir);
        }
    }

    private void handleHazardCollision(ITerrain slider, Hazard hazard, Direction dir) {
        int r = slider.getX();
        int c = slider.getY();

        if (hazard instanceof HoleInIce) {
            // The object falls into the hole and is removed
            removeObjectAt(r, c); 
            System.out.println(slider.getPseudoSymbol() + " fell into a Hole in Ice!");

            // If a sliding object (IceBlock/SeaLion) falls, it plugs the hole
            if (slider instanceof LightIceBlock || slider instanceof SeaLion) {
                ((HoleInIce) hazard).setPlugged(true);
                System.out.println("The hole is now plugged!");
            }
        }
        else if (hazard instanceof HeavyIceBlock) {
            // Slider stops. If it's a penguin, apply penalty.
            if (slider instanceof Penguin) {
                ((Penguin) slider).loseLightestFood();
                System.out.println("Penguin hit HeavyIceBlock and lost food!");
            }
        }
        else if (hazard instanceof LightIceBlock) {
            // Slider stops, the block starts sliding
            slideObject(hazard, dir);
            
            // If a penguin hit it, apply stun penalty
            if (slider instanceof Penguin) {
                ((Penguin) slider).setStunned(true);
            }
        }
        else if (hazard instanceof SeaLion) {
            // Bounce Logic:
            // 1. SeaLion moves in the direction of impact
            slideObject(hazard, dir);

            // 2. Penguin bounces back (Opposite Direction)
            Direction opposite = getOppositeDirection(dir);
            slideObject(slider, opposite);
        }
    }

    /**
     * Special movement logic for Royal Penguin (Safe Step).
     * Moves only one square without sliding.
     */
    public void moveRoyalOneStep(RoyalPenguin rp, Direction dir) {
        int dr = 0, dc = 0;
        switch (dir) {
            case UP -> { dr = -1; dc = 0; }
            case DOWN -> { dr = 1; dc = 0; }
            case LEFT -> { dr = 0; dc = -1; }
            case RIGHT -> { dr = 0; dc = 1; }
        }

        int nextR = rp.getX() + dr;
        int nextC = rp.getY() + dc;

        if (!isValidCoordinate(nextR, nextC)) {
            handleFallIntoWater(rp);
            return;
        }

        ITerrain target = terrainGrid.getObjectAt(nextR, nextC);
        
        // Royal Penguin only moves if the target is empty
        if (target instanceof EmptySquare) {
            moveOneStep(rp, nextR, nextC);
        } else {
            // If blocked, treat as a collision or invalid move
            resolveCollision(rp, target, dir);
        }
    }

    // =============================================================
    // HELPER METHODS
    // =============================================================

    /**
     * Low-level method to move an object from its current position to a new one.
     */
    private void moveOneStep(ITerrain obj, int newR, int newC) {
        int oldR = obj.getX();
        int oldC = obj.getY();
        
        // Remove from old grid position
        terrainGrid.removeObject(oldR, oldC);
        // Place at new grid position
        terrainGrid.placeObject(newR, newC, obj);
    }

    private void handleFallIntoWater(ITerrain obj) {
        int r = obj.getX();
        int c = obj.getY();
        removeObjectAt(r, c);
        System.out.println(obj.getPseudoSymbol() + " fell into the water!");
    }

    /**
     * Places an object at the specified coordinates if valid and empty.
     */
    public boolean placeObjectAt(int row, int col, ITerrain obj) {
        if (!isValidCoordinate(row, col)) return false;
        
        ITerrain currentObj = terrainGrid.getObjectAt(row, col);
        if (currentObj instanceof EmptySquare) {
            terrainGrid.placeObject(row, col, obj);
            return true;
        }
        return false;
    }

    /**
     * Removes an object from the grid.
     */
    public void removeObjectAt(int row, int col) {
        terrainGrid.removeObject(row, col);
    }

    private boolean isValidCoordinate(int r, int c) {
        return r >= 0 && r < terrainGrid.getRows() && c >= 0 && c < terrainGrid.getCols();
    }
    
    private Direction getOppositeDirection(Direction dir) {
        switch (dir) {
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            case RIGHT: return Direction.LEFT;
            default: return Direction.UP;
        }
    }

    public void printStatus() {
        terrainGrid.printGrid();
    }

    public TerrainGrid getTerrainGrid() {
        return terrainGrid;
    }
}