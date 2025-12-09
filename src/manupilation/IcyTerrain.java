package manupilation;

import java.util.Random;
import manupilation.Penguin.Direction; // Direction enum'ını import et

public class IcyTerrain {

    private TerrainGrid terrainGrid;
    private ObjectGenerator objectGenerator;
    private Random random;

    // Singleton instance (Penguenlerin erişmesi gerekirse diye, opsiyonel)
    public static IcyTerrain activeTerrain; 

    private final int PENGUIN_COUNT = 3;
    private final int HAZARD_COUNT = 15;
    private final int FOOD_COUNT = 20;

    public IcyTerrain() {
        activeTerrain = this; // Kendini aktif harita olarak kaydet
        this.terrainGrid = new TerrainGrid();
        this.objectGenerator = new ObjectGenerator();
        this.random = new Random();
        
        generateTerrain();
    }

    private void generateTerrain() {
        placePenguins();
        placeHazards();
        placeFoodItems();
    }

    // --- PLACEMENT METHODS ---

    private void placePenguins() {
        int placedCount = 0;
        String[] names = {"P1", "P2", "P3"};
        while (placedCount < PENGUIN_COUNT) {
            int r = random.nextInt(10);
            int c = random.nextInt(10);
            if (r == 0 || r == 9 || c == 0 || c == 9) {
                Penguin p = objectGenerator.generateRandomPenguin(names[placedCount]);
                if (placeObjectAt(r, c, p)) placedCount++;
            }
        }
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

    public boolean placeObjectAt(int row, int col, ITerrain obj) {
        if (!isValidCoordinate(row, col)) return false;
        
        ITerrain currentObj = terrainGrid.getObjectAt(row, col);
        if (currentObj instanceof EmptySquare) {
            terrainGrid.placeObject(row, col, obj);
            return true;
        }
        return false;
    }

    public void removeObjectAt(int row, int col) {
        terrainGrid.removeObject(row, col);
    }

    // --- MOVEMENT ENGINE (Eksik Olan Kısım) ---

    public void slideObject(Penguin slider, Direction dir) {
        boolean keepSliding = true;

        while (keepSliding) {
            int currentRow = slider.getPosition().getX();
            int currentCol = slider.getPosition().getY();
            
            // Penguen sınıfındaki Direction enum'ına göre delta değerleri
            // Not: Direction enum'ına getDeltaRow/Col eklemen gerekebilir veya switch-case kullanabilirsin.
            int dr = 0, dc = 0;
            switch (dir) {
                case UP -> { dr = -1; dc = 0; }
                case DOWN -> { dr = 1; dc = 0; }
                case LEFT -> { dr = 0; dc = -1; }
                case RIGHT -> { dr = 0; dc = 1; }
            }

            int nextRow = currentRow + dr;
            int nextCol = currentCol + dc;

            if (!isValidCoordinate(nextRow, nextCol)) {
                handleFallIntoWater(slider);
                keepSliding = false;
                break;
            }

            ITerrain target = terrainGrid.getObjectAt(nextRow, nextCol);

            // Hareket Mantığı (Boşluk mu, Engel mi?)
            if (target instanceof EmptySquare) {
                moveOneStep(slider, nextRow, nextCol);
                // King/Emperor yetenek kontrolü buraya eklenebilir (shouldStopEarly)
            } else if (target instanceof Food) {
                slider.addFood((Food) target); // Yemeği topla
                removeObjectAt(nextRow, nextCol); // Yemeği sil
                moveOneStep(slider, nextRow, nextCol); // Oraya git
                keepSliding = false; // Yemek yiyince durur
            } else {
                // Çarpışma (Hazard veya diğer Penguen)
                // resolveCollision(slider, target); // Bu metodu detaylandırabilirsin
                keepSliding = false;
            }
        }
    }
    
    // Royal Penguin Özel Hareketi
    public void moveRoyalOneStep(RoyalPenguin rp, Direction dir) {
         int r = rp.getPosition().getX();
         int c = rp.getPosition().getY();
         // ... (slideObject ile benzer delta hesabı) ...
         // Sadece 1 kare hareket ettir ve dur.
    }

    private void moveOneStep(ITerrain obj, int newR, int newC) {
        int oldR = obj.getPosition().getX();
        int oldC = obj.getPosition().getY();
        removeObjectAt(oldR, oldC);
        terrainGrid.placeObject(newR, newC, obj);
    }

    private void handleFallIntoWater(ITerrain obj) {
        int r = obj.getPosition().getX();
        int c = obj.getPosition().getY();
        removeObjectAt(r, c);
        System.out.println(obj.getPseudoSymbol() + " fell into water!");
    }

    private boolean isValidCoordinate(int r, int c) {
        return r >= 0 && r < 10 && c >= 0 && c < 10;
    }

    public void printStatus() {
        terrainGrid.printGrid();
    }

    public TerrainGrid getTerrainGrid() {
        return terrainGrid;
    }
}