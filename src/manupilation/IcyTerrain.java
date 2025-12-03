package manupilation;

import java.util.*;

public class IcyTerrain {
    
    // Keep a static reference to the active terrain so other objects
    // (like Penguins) can access the grid and removal methods.
    public static IcyTerrain activeTerrain;
    public static final int PENGUIN_COUNT = 3;
    public static final int HAZARD_COUNT = 15;
    public static final int FOOD_COUNT = 20;
    private TerrainGrid terrainGrid; 
    private Random random;

    public IcyTerrain() {
        // set the active terrain reference for global access
        IcyTerrain.activeTerrain = this;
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

    private Food generateRandomFood() {
        // Food sınıfının constructor'ı random ağırlık ve tip belirliyor varsayıyoruz
        return new Food(); 
    }

    private void moveOneStep(ISlidable slider, int oldR, int oldC, int newR, int newC) {
        // 1. Grid'den eski konumu sil (Boşalt)
        removeObjectAt(oldR, oldC);
        
        // 2. Yeni konuma nesneyi koy
        // Not: placeObjectAt kullanmıyoruz çünkü o çakışma kontrolü yapıyor.
        // Biz zaten slideObject içinde yolun boş olduğunu kontrol ettik.
        terrainGrid.placeObject(newR, newC, (ITerrain) slider);
    }

    private void handleFallIntoWater(ISlidable slider) {
        // Nesne haritadan siliniyor
        int r = slider.getX();
        int c = slider.getY();
        removeObjectAt(r, c);
        
        System.out.println(slider.getPseudoSymbol() + " suya düştü!");
        // Eğer penguense "game over" veya "can azalma" mantığı eklenebilir.
    }

    private boolean isValidCoordinate(int r, int c) {
        return r >= 0 && r < terrainGrid.getRows() && c >= 0 && c < terrainGrid.getCols();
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

    // =============================================================
    // SECTION 5: SLIDING
    // =============================================================


    public void slideObject(ISlidable slider, Direction dir) {
        boolean keepSliding = true;

        while (keepSliding) {
            // Current position
            int currentRow = slider.getX(); 
            int currentCol = slider.getY();
            
            // Target position
            int nextRow = currentRow + dir.getDeltaRow();
            int nextCol = currentCol + dir.getDeltaCol();

            // 1. Border check
            if (!isValidCoordinate(nextRow, nextCol)) {
                handleFallIntoWater(slider);
                keepSliding = false; 
                break;
            }

            // 2. What's in the next cell?
            ITerrain target = terrainGrid.getObjectAt(nextRow, nextCol);

            // if EmptySquare, move
            boolean isPassable = (target instanceof EmptySquare);
            
            // HoleInIce check
            if (target instanceof HoleInIce) {
                 if (((HoleInIce) target).isPlugged()) {
                     isPassable = true;
                 }
            }

            if (isPassable) {
                // No collision, move one step
                moveOneStep(slider, currentRow, currentCol, nextRow, nextCol);
                
                // Special ability check (King/Emperor Penguin)
                if (slider.shouldStopEarly()) { 
                    keepSliding = false; 
                }
            } else {
                // Çollision!
                resolveCollision(slider, target, dir);
                keepSliding = false; // Stop sliding after collision
            }
        }
    }

    // =============================================================
    // SECTION 6: COLLISION 
    // =============================================================


    private void resolveCollision(ISlidable slider, ITerrain target, Direction dir) {
    
    // Scenario A: Food Collision
    if (target instanceof Food && slider instanceof Penguin) {
        // 1. Gather food
        ((Penguin) slider).addFood((Food) target);
        
        // 2. Remove food from terrain
        removeObjectAt(target.getX(), target.getY());
        
        // 3. Move penguin into food's position and stop
        moveOneStep(slider, slider.getX(), slider.getY(), target.getX(), target.getY());
        return; 
    }

    // Scenario B: Penguen to Penguen Collision
    if (target instanceof Penguin) {
        // 1. penguen will stop
        // 2. penguen will start sliding
        slideObject((Penguin) target, dir); // Recursive call
        return;
    }

    // Scenario C: Hazards Collision
    if (target instanceof Hazard) {
        handleHazardCollision(slider, (Hazard) target, dir);
    }
}

    private void handleHazardCollision(ISlidable slider, Hazard hazard, Direction dir) {
    
    // 1. HoleInIce 
    if (hazard instanceof HoleInIce) {
        // Sliding object falls into water
        removeObjectAt(slider.getX(), slider.getY()); // Remove from game
        
        if (slider instanceof LightIceBlock || slider instanceof SeaLion) {
             // If LightIceBlock or SeaLion, Fill the hole
             ((HoleInIce) hazard).setPlugged(true); 
        }
    }

    // 2. HeavyIceBlock
    else if (hazard instanceof HeavyIceBlock) {
        // Slider stops
        // If slider is Penguin, it loses its lightest food item
        if (slider instanceof Penguin) {
            ((Penguin) slider).loseLightestFood();
        }
    }

    // 3. LightIceBlock
    else if (hazard instanceof LightIceBlock) {
        // Slider stops
        // LightIceBlock starts sliding
        slideObject((LightIceBlock) hazard, dir);
        
        // If slider is Penguin, it gets stunned
        if (slider instanceof Penguin) {
            ((Penguin) slider).setStunned(true);
        }
    }

    // 4. SeaLion
    else if (hazard instanceof SeaLion) {
        // Penguen returns back
        Direction opposite = dir.getOpposite();
        slideObject(slider, opposite);
        
        // SeaLion starts sliding 
        slideObject((SeaLion) hazard, dir);
    }
}

}