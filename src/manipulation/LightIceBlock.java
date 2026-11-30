package manipulation;

/**
 * Represents a light ice block hazard on the game grid.
 * A stationary obstacle that can be pushed by penguins.
 * Displays as "LB" on the grid.
 */
public class LightIceBlock extends Hazard {
    @Override
    public String getPseudoSymbol() {
        return "LB";
    }

    
}
