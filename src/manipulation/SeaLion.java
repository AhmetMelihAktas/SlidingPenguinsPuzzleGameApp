package manipulation;

/**
 * Represents a sea lion hazard on the game grid.
 * A moving predator that can stun penguins.
 * Displays as "SL" on the grid.
 */
public class SeaLion extends Hazard {
    @Override
    public String getPseudoSymbol() {
        return "SL";
    }

    
}
