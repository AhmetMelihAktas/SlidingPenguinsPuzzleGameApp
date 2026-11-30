package manipulation;
import java.util.Comparator;

/**
 * EmperorPenguin extends the Penguin class with special sliding mechanics.
 * Stops sliding after exactly 3 squares when ability is active.
 * Loses the lightest food item from its inventory.
 */
public class EmperorPenguin extends Penguin {
    private int slideCounter = 0;

    public EmperorPenguin(String name) { super(name); }

    // Yetenek durumu her değiştiğinde (her tur başı) sayacı sıfırla
    @Override
    public void setAbilityActive(boolean active) {
        super.setAbilityActive(active);
        this.slideCounter = 0;
    }

    @Override
    public boolean shouldStopEarly() {
        // Eğer yetenek aktif DEĞİLSE, asla durma (sayacı artırma)
        if (!isAbilityActive()) return false;

        slideCounter++;
        if (slideCounter == 3) { // 3. karede dur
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