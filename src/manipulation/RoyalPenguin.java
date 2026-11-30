package manipulation;
import java.util.Comparator;

/**
 * RoyalPenguin extends the Penguin class with the ability to plug holes.
 * Never stops early while sliding.
 * Can use its special action to plug holes in the ice.
 * Loses the lightest food item from its inventory.
 */
public class RoyalPenguin extends Penguin {
    public RoyalPenguin(String name) { super(name); }
    // Royal never stops while sliding; its ability is handled in the GameMenu. 
    @Override public boolean shouldStopEarly() { return false; }
    @Override public void loseLightestFood() {
        getFoods().stream().min(Comparator.comparingInt(Food::getWeight))
                  .ifPresent(this::removeFood);
    }
}
