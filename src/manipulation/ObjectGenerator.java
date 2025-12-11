package manipulation;

import java.util.Random;

/**
 * A helper factory class responsible for generating random terrain objects
 * such as different types of Penguins, Hazards, and Food items.
 */
public class ObjectGenerator {

    private Random random;

    public ObjectGenerator() {
        this.random = new Random();
    }

    /**
     * Generates a random type of Penguin.
     * @param name The display name (e.g., "P1")
     * @return A specific subclass of Penguin
     */
    public Penguin generateRandomPenguin(String name) {
        int type = random.nextInt(4); // 0 to 3
        switch (type) {
            case 0: return new KingPenguin(name);
            case 1: return new EmperorPenguin(name);
            case 2: return new RoyalPenguin(name);
            case 3: return new RockhopperPenguin(name);
            default: return new KingPenguin(name);
        }
    }

    /**
     * Generates a random type of Hazard.
     * @return A specific subclass of Hazard
     */
    public Hazard generateRandomHazard() {
        int type = random.nextInt(4);
        switch (type) {
            case 0: return new LightIceBlock();
            case 1: return new HeavyIceBlock();
            case 2: return new SeaLion();
            case 3: return new HoleInIce();
            default: return new HoleInIce();
        }
    }

    /**
     * Generates a random Food item with random weight and type.
     * @return A new Food object
     */
    public Food generateRandomFood() {
        // Food class constructor should handle random type/weight generation internally 
        // or we can handle it here if the Food constructor is simple.
        return new Food(); 
    }
}