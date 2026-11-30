package manipulation;
import java.util.Comparator;

/**
 * KingPenguin extends the Penguin class with enhanced sliding mechanics.
 * Stops sliding after exactly 5 squares when ability is active.
 * Loses the lightest food item from its inventory.
 */
public class KingPenguin extends Penguin {
    private int slideCounter = 0;

    public KingPenguin(String name) { super(name); }

    @Override
    public void setAbilityActive(boolean active) {
        super.setAbilityActive(active);
        this.slideCounter = 0;
    }

    @Override
    public boolean shouldStopEarly() {
        if (!isAbilityActive()) return false;

        slideCounter++;
        if (slideCounter == 5) { // 5. karede dur
            slideCounter = 0;
            return true;
        }
        return false;
    }

    @Override
    public void loseLightestFood() {
        getFoods().stream().min(Comparator.comparingInt(Food::getWeight))
                  .ifPresent(this::removeFood);
    }
}