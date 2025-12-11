package manipulation;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents the 10x10 grid data structure using nested ArrayLists.
 * Handles low-level placement and retrieval of objects.
 */
public class TerrainGrid {

    private List<List<ITerrain>> grid;
    private final int ROWS = 10;
    private final int COLS = 10;

    public TerrainGrid() {
        this.grid = new ArrayList<>();
        initializeGrid();
    }

    /**
     * Fills the grid with EmptySquare objects initially.
     */
    private void initializeGrid() {
        for (int i = 0; i < ROWS; i++) {
            List<ITerrain> row = new ArrayList<>();
            for (int j = 0; j < COLS; j++) {
                row.add(new EmptySquare(i, j)); 
            }
            grid.add(row);
        }
    }

    public boolean placeObject(int row, int col, ITerrain obj) {
        if (isValidCoordinate(row, col)) {
            grid.get(row).set(col, obj);
            obj.setPosition(row, col);
            return true;
        }
        return false;
    }

    public void removeObject(int row, int col) {
        if (isValidCoordinate(row, col)) {
            // Replacing with a new EmptySquare effectively removes the object
            grid.get(row).set(col, new EmptySquare(row, col));
        }
    }

    public ITerrain getObjectAt(int row, int col) {
        if (isValidCoordinate(row, col)) {
            return grid.get(row).get(col);
        }
        return null;
    }

    public void printGrid() {
        System.out.println("   -----------------------------------------");
        for (int i = 0; i < ROWS; i++) {
            System.out.print(String.format("%2d |", i));
            for (int j = 0; j < COLS; j++) {
                ITerrain obj = grid.get(i).get(j);
                System.out.printf(" %-3s", obj.getPseudoSymbol());
            }
            System.out.println("|");
        }
        System.out.println("   -----------------------------------------");
    }

    private boolean isValidCoordinate(int row, int col) {
        return row >= 0 && row < ROWS && col >= 0 && col < COLS;
    }

    public int getRows() { return ROWS; }
    public int getCols() { return COLS; }
}