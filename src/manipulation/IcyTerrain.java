package manipulation;

import java.util.ArrayList; // ArrayList importu gerekli
import java.util.List;
import java.util.Random;
import manipulation.Penguin.Direction;

/**
 * Represents the game map and handles the physics, movement rules, and object placement.
 * Includes console output for collision and eating events with specific formatting.
 */
public class IcyTerrain {

    private TerrainGrid terrainGrid;
    private ObjectGenerator objectGenerator;
    private Random random;

    // Listeyi burada tanımlıyoruz ama henüz 'null'
    private List<Penguin> allPenguins;

    public static IcyTerrain activeTerrain; 

    private final int PENGUIN_COUNT = 3;
    private final int HAZARD_COUNT = 15;
    private final int FOOD_COUNT = 20;

    public IcyTerrain() {
        activeTerrain = this;
        this.terrainGrid = new TerrainGrid();
        this.objectGenerator = new ObjectGenerator();
        this.random = new Random();
        
        // --- HATA BURADAYDI: LİSTE BAŞLATILMAMIŞTI ---
        // Bu satırı ekleyerek NullPointerException hatasını çözüyoruz:
        this.allPenguins = new ArrayList<>(); 
        
        generateTerrain();
    }

    private void generateTerrain() {
        System.out.println("Generating 10x10 icy terrain...");
        placePenguins();
        placeHazards();
        placeFoodItems();
    }

    private void placePenguins() {
        int placedCount = 0;
        String[] names = {"P1", "P2", "P3"};
        
        // Artık 'null' olmadığı için güvenle temizleyebiliriz
        allPenguins.clear(); 

        while (placedCount < PENGUIN_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);
            boolean isEdge = (r == 0 || r == 9 || c == 0 || c == 9);
            
            if (isEdge) {
                Penguin p = objectGenerator.generateRandomPenguin(names[placedCount]);
                
                if (placeObjectAt(r, c, p)) {
                    allPenguins.add(p);
                    placedCount++;
                }
            }
        }
    }

    // --- LİSTEYİ DIŞARIYA GÜVENLE VERMEK İÇİN ---
    public List<Penguin> getAllPenguins() {
        if (allPenguins == null) return new ArrayList<>();
        return new ArrayList<>(allPenguins); 
    }

    private void placeHazards() {
        int placedCount = 0;
        while (placedCount < HAZARD_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);
            if (placeObjectAt(r, c, objectGenerator.generateRandomHazard())) placedCount++;
        }
    }

    private void placeFoodItems() {
        int placedCount = 0;
        while (placedCount < FOOD_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);
            if (placeObjectAt(r, c, objectGenerator.generateRandomFood())) placedCount++;
        }
    }

    // =============================================================
    // MOVEMENT ENGINE (Aynen Kalıyor)
    // =============================================================

    public void slideObject(ITerrain slider, Direction dir) {
        if (dir == null) return;
        boolean keepSliding = true;

        while (keepSliding) {
            int currentRow = slider.getX(); 
            int currentCol = slider.getY();
            
            int dr = dir.getDeltaRow();
            int dc = dir.getDeltaCol();

            int nextRow = currentRow + dr;
            int nextCol = currentCol + dc;

            if (!isValidCoordinate(nextRow, nextCol)) {
                handleFallIntoWater(slider);
                keepSliding = false;
                break;
            }

            ITerrain target = terrainGrid.getObjectAt(nextRow, nextCol);

            boolean jumpSuccess = false;
            if (slider instanceof RockhopperPenguin && target instanceof Hazard) {
                RockhopperPenguin rp = (RockhopperPenguin) slider;
                if (rp.isPreparedToJump()) {
                    int jumpRow = nextRow + dr;
                    int jumpCol = nextCol + dc;
                    if (isValidCoordinate(jumpRow, jumpCol) && 
                        terrainGrid.getObjectAt(jumpRow, jumpCol) instanceof EmptySquare) {
                             moveOneStep(slider, jumpRow, jumpCol);
                             rp.setPreparedToJump(false);
                             jumpSuccess = true;
                    } else {
                        handleFallIntoWater(slider);
                        keepSliding = false;
                        break;
                    }
                }
            }
            if (jumpSuccess) continue; 

            boolean isPassable = (target instanceof EmptySquare);
            if (target instanceof HoleInIce && ((HoleInIce) target).isPlugged()) {
                 isPassable = true;
            }

            if (isPassable) {
                moveOneStep(slider, nextRow, nextCol);
                if (slider instanceof Penguin && ((Penguin) slider).shouldStopEarly()) {
                    keepSliding = false;
                }
            } else {
                resolveCollision(slider, target, dir);
                keepSliding = false; 
            }
        }
    }

    private void resolveCollision(ITerrain slider, ITerrain target, Direction dir) {
        if (slider instanceof Penguin && target instanceof Food) {
            Penguin p = (Penguin) slider;
            Food f = (Food) target;
            
            p.addFood(f); 
            removeObjectAt(target.getX(), target.getY()); 
            
            String rawName = f.getFoodType().toString();
            String foodName = rawName.charAt(0) + rawName.substring(1).toLowerCase();

            System.out.println(p.getPseudoSymbol() + " takes the " + foodName + " on the ground. (Weight=" + f.getWeight() + " units)");
            
            moveOneStep(slider, target.getX(), target.getY());
            return;
        }

        if (slider instanceof Penguin && target instanceof Penguin) {
            slideObject(target, dir); 
            return;
        }

        if (target instanceof Hazard) {
            handleHazardCollision(slider, (Hazard) target, dir);
        }
    }

    private void handleHazardCollision(ITerrain slider, Hazard hazard, Direction dir) {
        int r = slider.getX();
        int c = slider.getY();

        if (hazard instanceof HoleInIce) {
            removeObjectAt(r, c); 
            System.out.println(slider.getPseudoSymbol() + " fell into a Hole in Ice!");
            if (slider instanceof LightIceBlock || slider instanceof SeaLion) {
                ((HoleInIce) hazard).setPlugged(true);
            }
        }
        else if (hazard instanceof HeavyIceBlock) {
            if (slider instanceof Penguin) {
                ((Penguin) slider).loseLightestFood();
                System.out.println("Penguin hit HeavyIceBlock and lost food!");
            }
        }
        else if (hazard instanceof LightIceBlock) {
            slideObject(hazard, dir);
            if (slider instanceof Penguin) ((Penguin) slider).setStunned(true);
        }
        else if (hazard instanceof SeaLion) {
            slideObject(hazard, dir);
            slideObject(slider, dir.getOpposite());
        }
    }

    public void moveRoyalOneStep(RoyalPenguin rp, Direction dir) {
        int nextR = rp.getX() + dir.getDeltaRow();
        int nextC = rp.getY() + dir.getDeltaCol();

        if (!isValidCoordinate(nextR, nextC)) {
            handleFallIntoWater(rp);
            return;
        }
        ITerrain target = terrainGrid.getObjectAt(nextR, nextC);
        if (target instanceof EmptySquare) {
            moveOneStep(rp, nextR, nextC);
        } else {
            resolveCollision(rp, target, dir);
        }
    }

    private void moveOneStep(ITerrain obj, int newR, int newC) {
        int oldR = obj.getX();
        int oldC = obj.getY();
        terrainGrid.removeObject(oldR, oldC);
        terrainGrid.placeObject(newR, newC, obj);
    }

    private void handleFallIntoWater(ITerrain obj) {
        removeObjectAt(obj.getX(), obj.getY());
        System.out.println(obj.getPseudoSymbol() + " fell into the water!");
    }

    public boolean placeObjectAt(int row, int col, ITerrain obj) {
        if (!isValidCoordinate(row, col)) return false;
        if (terrainGrid.getObjectAt(row, col) instanceof EmptySquare) {
            terrainGrid.placeObject(row, col, obj);
            return true;
        }
        return false;
    }

    public void removeObjectAt(int row, int col) {
        terrainGrid.removeObject(row, col);
    }

    private boolean isValidCoordinate(int r, int c) {
        return r >= 0 && r < terrainGrid.getRows() && c >= 0 && c < terrainGrid.getCols();
    }

    public void printStatus() {
        terrainGrid.printGrid();
    }

    public TerrainGrid getTerrainGrid() {
        return terrainGrid;
    }
}