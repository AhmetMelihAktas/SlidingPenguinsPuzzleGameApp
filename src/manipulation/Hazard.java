package manipulation;

/**
 * Abstract base class for all hazards.
 * Implements ITerrain so it can be stored in the TerrainGrid.
 */
public abstract class Hazard implements ITerrain {
    private int xPosition = 0;
    private int yPosition = 0;

    @Override
    public abstract String getPseudoSymbol();

    @Override
    public int getX() { 
        return xPosition; 
    }

    @Override
    public int getY() { 
        return yPosition;
    }

    @Override
    public void setPosition(int row, int col) {
        this.xPosition = row;
        this.yPosition = col;
    }
}