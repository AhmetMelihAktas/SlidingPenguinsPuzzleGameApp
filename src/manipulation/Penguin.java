package manipulation;

import java.util.ArrayList;

public abstract class Penguin implements ITerrain {
    
    private String name;
    private int xPosition;
    private int yPosition;
    private ArrayList<Food> foods;
    private boolean isStunned;
    
    // Ability state
    private boolean abilityActive = false; 

    public enum Direction {
        UP(-1, 0), DOWN(1, 0), LEFT(0, -1), RIGHT(0, 1);
        private final int deltaRow;
        private final int deltaCol;
        Direction(int dr, int dc) { this.deltaRow = dr; this.deltaCol = dc; }
        public int getDeltaRow() { return deltaRow; }
        public int getDeltaCol() { return deltaCol; }
        public Direction getOpposite() {
            switch(this) {
                case UP: return DOWN;
                case DOWN: return UP;
                case LEFT: return RIGHT;
                case RIGHT: return LEFT;
                default: return null;
            }
        }
    }

    public Penguin(String name) {
        this.name = name;
        this.xPosition = 0;
        this.yPosition = 0;
        this.foods = new ArrayList<>();
        this.isStunned = false;
        this.abilityActive = false;
    }

    public abstract boolean shouldStopEarly(); 
    public abstract void loseLightestFood();

    // --- Ability Management ---
    public boolean isAbilityActive() { return abilityActive; }
    
    /**
     * Sets the ability active state. 
     * Subclasses can override this to reset counters (like King/Emperor).
     */
    public void setAbilityActive(boolean active) { 
        this.abilityActive = active; 
    }

    // --- Common Methods ---
    public void addFood(Food f) { foods.add(f); }
    public boolean removeFood(Food f) { return foods.remove(f); }
    public ArrayList<Food> getFoods() { return new ArrayList<>(foods); }
    
    public int getTotalFoodWeight() {
        int total = 0;
        for (Food f : foods) total += f.getWeight();
        return total;
    }

    public boolean isStunned() { return isStunned; }
    public void setStunned(boolean s) { isStunned = s; }
    public String getName() { return name; }

    @Override public String getPseudoSymbol() { return name; }
    @Override public int getX() { return xPosition; }
    @Override public int getY() { return yPosition; }
    @Override public void setPosition(int r, int c) { this.xPosition = r; this.yPosition = c; }
}