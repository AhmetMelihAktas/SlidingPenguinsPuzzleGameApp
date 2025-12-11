package manipulation;
import java.util.Comparator;

public class RoyalPenguin extends Penguin {
    public RoyalPenguin(String name) { super(name); }
    // Royal never stops while sliding; its ability is handled in the GameMenu. 
    @Override public boolean shouldStopEarly() { return false; }
    @Override public void loseLightestFood() {
        getFoods().stream().min(Comparator.comparingInt(Food::getWeight))
                  .ifPresent(this::removeFood);
    }
}
