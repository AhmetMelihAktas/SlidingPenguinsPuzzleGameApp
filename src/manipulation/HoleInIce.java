package manipulation;

/**
 * Represents a hole in the ice that can trap penguins.
 * Can be plugged with the royal penguin's special ability.
 * Displays as "HI" when unplugged or "PH" when plugged.
 */
public class HoleInIce extends Hazard {
    private boolean isPlugged;

    public HoleInIce() {
        this.isPlugged = false;
    }

    public boolean isPlugged() {
        return isPlugged;
    }

    public void setPlugged(boolean plugged) {
        isPlugged = plugged;
    } 

    @Override
    public String getPseudoSymbol() {
        if (isPlugged) {
            return "PH"; // Plugged Hole
        } else {
            return "HI"; // Hole In Ice
        }
    }
}
