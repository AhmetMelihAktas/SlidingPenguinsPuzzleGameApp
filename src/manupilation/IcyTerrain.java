package manupilation;

import java.util.*;

public class IcyTerrain {

    private TerrainGrid terrainGrid; 
    private Random random;

    public IcyTerrain() {
        this.terrainGrid = new TerrainGrid();
        this.random = new Random();
        
        generateTerrain();
    }

    // Generating all map
    private void generateTerrain() {
        placePenguins();
        placeHazards();
        placeFoodItems();
    }

    
    // =============================================================
    // SECTION 1: MANAGING OBJECTS (PLACE & REMOVE)
    // =============================================================


    public boolean placeObjectAt(int row, int col, ITerrain obj) {
        // 1. Area border check
        if (row < 0 || row >= terrainGrid.getRows() || col < 0 || col >= terrainGrid.getCols()) {
            return false;
        }
        // 2. Collision Check 
        ITerrain currentObj = terrainGrid.getObjectAt(row, col);

        if (currentObj instanceof EmptySquare) {
            // Place Object
            terrainGrid.placeObject(row, col, obj);
            return true;
        }

        // If are is full return false
        return false;
    }

    public void removeObjectAt(int row, int col) {
        terrainGrid.removeObject(row, col);
    }


    // =============================================================
    // SECTION 2: MAP GENERATOR
    // =============================================================


    // 3 penguins
    private void placePenguins() {
        int placedCount = 0;
        String[] names = {"P1", "P2", "P3"};

        while (placedCount < PENGUIN_COUNT) { // Need PENGUIN_COUNT
            // Rastgele koordinat üret
            int r = random.nextInt(10);
            int c = random.nextInt(10);

            // Rule: Penguins should be in edges
            boolean isEdge = (r == 0 || r == 9 || c == 0 || c == 9);

            if (isEdge) {
                // Random penquin type
                Penguin newPenguin = generateRandomPenguin(names[placedCount]); // Need this random method too
                
                // PlaceObjectAt method checks for empty 
                if (placeObjectAt(r, c, newPenguin)) {
                    placedCount++;
                }
            }
        }
    }

    // 15 hazards
    private void placeHazards() {
        int placedCount = 0;
        while (placedCount < HAZARD_COUNT) { // Need HAZARD_COUNT
            int r = random.nextInt(10);
            int c = random.nextInt(10);

            // Select Random hazard and put it
            Hazard newHazard = generateRandomHazard(); // Need this random method too

            if (placeObjectAt(r, c, newHazard)) {
                placedCount++;
            }
        }
    }
    
    // 20 foods
    private void placeFoodItems() {
        int placedCount = 0;
        while (placedCount < FOOD_COUNT) { // Need FOOD_COUNT
            int r = random.nextInt(10);
            int c = random.nextInt(10);

            // Select Random food and put it
            Food newFood = generateRandomFood(); // Need this random method too

            if (placeObjectAt(r, c, newFood)) {
                placedCount++;
            }
        }
    }


    // =============================================================
    // SECTION 3: HELPER METHODS
    // =============================================================


    private Penguin generateRandomPenguin(String name) {
        int type = random.nextInt(4); // 4 type penguin
        switch (type) {
            case 0: return new KingPenguin(name);
            case 1: return new EmperorPenguin(name);
            case 2: return new RoyalPenguin(name);
            case 3: return new RockhopperPenguin(name);
            default: return new KingPenguin(name);
        }
    }

    private Hazard generateRandomHazard() {
        int type = random.nextInt(4); // 4 type hazard
        switch (type) {
            case 0: return new LightIceBlock();
            case 1: return new HeavyIceBlock();
            case 2: return new SeaLion();
            case 3: return new HoleInIce();
            default: return new HoleInIce();
        }
    }


    // =============================================================
    // SECTION 4: DISPLAY
    // =============================================================


    public void printStatus() {
        terrainGrid.printGrid();
    }

    public TerrainGrid getTerrainGrid() {
        return terrainGrid;
    }
}