package manipulation;

/**
 * Represents a heavy ice block hazard on the game grid.
 * A stationary obstacle that cannot be moved or removed.
 * Displays as "HB" on the grid.
 */
public class HeavyIceBlock extends Hazard {

    @Override
    public String getPseudoSymbol() {
        return "HB";
    }
    
}
