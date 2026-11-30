package manipulation;
import java.util.Comparator;

/**
 * RockhopperPenguin extends the Penguin class with a jumping special ability.
 * Can prepare to jump over obstacles or food items.
 * Loses the lightest food item from its inventory.
 */
public class RockhopperPenguin extends Penguin {
    private boolean preparedToJump = false;
    public RockhopperPenguin(String name) { super(name); }

    public boolean isPreparedToJump() { return preparedToJump; }
    public void setPreparedToJump(boolean p) { this.preparedToJump = p; }

    @Override public boolean shouldStopEarly() { return false; }
    @Override public void loseLightestFood() {
        getFoods().stream().min(Comparator.comparingInt(Food::getWeight))
                  .ifPresent(this::removeFood);
    }
}