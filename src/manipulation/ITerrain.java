package manipulation;

/**
 * Common interface for all objects on the map (Penguins, Food, Hazards, EmptySquare).
 * It ensures every object knows its position and has a symbol for display.
 */

//When initially created, objects are at 0-0, their position is then set by setx and sety
public interface ITerrain {

    /**
     * Returns the symbol used to draw this object on the console grid.
     * Examples: "P1", "Kr", "HB", "  "
     * @return The string representation (2-3 chars max recommended)
     */
    String getPseudoSymbol();

    /**
     * Gets the row index (x-coordinate) of the object.
     * @return row index (0-9)
     */
    int getX();

    /**
     * Gets the column index (y-coordinate) of the object.
     * @return column index (0-9)
     */
    int getY();

    /**
     * Updates the object's position on the grid.
     * @param row New row index
     * @param col New column index
     */
    void setPosition(int row, int col);
}