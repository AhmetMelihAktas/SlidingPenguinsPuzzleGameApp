package manupilation;

/**
 * Represents an empty cell on the grid.
 * It implements ITerrainObject to be stored in the generic list.
 */
public class EmptySquare implements ITerrain {

    private int row;
    private int col;

    public EmptySquare(int row, int col) {
        this.row = row;
        this.col = col;
    }

    @Override
    public String getPseudoSymbol() {
        return "   "; // Returns blank space or "1" as per legacy requirement
    }

    @Override
    public int getX() { return row; }

    @Override
    public int getY() { return col; }

    @Override
    public void setPosition(int x, int y) {
        this.row = x;
        this.col = y;
    }
}