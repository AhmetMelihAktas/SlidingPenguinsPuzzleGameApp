package manipulation;
import java.util.Comparator;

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