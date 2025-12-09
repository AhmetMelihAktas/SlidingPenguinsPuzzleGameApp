package manupilation;

import java.util.Random;

/**
 * Represents the game map and handles the physics/rules of movement.
 * It uses ObjectGenerator to populate the grid.
 */
public class IcyTerrain {

    private TerrainGrid terrainGrid;
    private ObjectGenerator objectGenerator;
    private Random random;

    // Constants for game setup
    private final int PENGUIN_COUNT = 3;
    private final int HAZARD_COUNT = 15;
    private final int FOOD_COUNT = 20;

    public IcyTerrain() {
        this.terrainGrid = new TerrainGrid();
        this.objectGenerator = new ObjectGenerator();
        this.random = new Random();
        
        generateTerrain();
    }

    /**
     * Populates the grid with penguins, hazards, and food.
     */
    private void generateTerrain() {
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

            // Rule: Penguins must start on the edges
            boolean isEdge = (r == 0 || r == 9 || c == 0 || c == 9);

            if (isEdge) {
                // Use the generator for random type
                Penguin newPenguin = objectGenerator.generateRandomPenguin(names[placedCount]);
                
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

            Hazard newHazard = objectGenerator.generateRandomHazard();

            if (placeObjectAt(r, c, newHazard)) {
                placedCount++;
            }
        }
    }

    private void placeFoodItems() {
        int placedCount = 0;
        while (placedCount < FOOD_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);

            Food newFood = objectGenerator.generateRandomFood();

            if (placeObjectAt(r, c, newFood)) {
                placedCount++;
            }
        }
    }

    // ... [placeObjectAt, removeObjectAt, moveOneStep, slideObject methods remain the same as previous discussions] ...
    
    // For completeness of the example, here is the wrapper for placement:
    public boolean placeObjectAt(int row, int col, ITerrain obj) {
        if (row < 0 || row >= terrainGrid.getRows() || col < 0 || col >= terrainGrid.getCols()) {
            return false;
        }
        ITerrain currentObj = terrainGrid.getObjectAt(row, col);
        if (currentObj instanceof EmptySquare) {
            terrainGrid.placeObject(row, col, obj);
            return true;
        }
        return false;
    }

    public void printStatus() {
        terrainGrid.printGrid();
    }

    public TerrainGrid getTerrainGrid() {
        return terrainGrid;
    }
    
    // ... [Add moveRoyalOneStep and slideObject logic here from previous steps] ...
}