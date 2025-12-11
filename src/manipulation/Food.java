package manipulation;

/**
 * Represents food items.
 * Each food has a type, weight, and position on the grid.
 *
 * @author Arda Aksoy
 */
public class Food implements ITerrain {

	public enum FoodType {KRILL, CRUSTECEAN, ANCHOVY, SQUID, MACKEREL}

	private FoodType foodType;
	private int weight;
	private int xPosition = 0;
	private int yPosition = 0;

	public Food(FoodType foodType, int weight, int row, int col) {
		this.foodType = foodType;
		this.weight = weight;
		this.xPosition = row;
		this.yPosition = col;
	}
	

	public Food(Food other) {
		if (other == null) {
			System.out.println("null object.");
		}
		this.foodType = other.foodType;
		this.weight = other.weight;
		this.xPosition = other.getX();
		this.yPosition = other.getY();
	}

	
	public Food() { //Random constructor
		this.foodType = FoodType.values()[new java.util.Random().nextInt(FoodType.values().length)];
		this.weight = new java.util.Random().nextInt(5) + 1; // Random weight between 1 and 5
		this.xPosition = 0; // Default position, can be updated later
		this.yPosition = 0;
	}
	

	
	public FoodType getFoodType() {
		return foodType;
	}

	public void setFoodType(FoodType foodType) {
		this.foodType = foodType;
	}

	public int getWeight() {
		return weight;
	}

	public void setWeight(int weight) {
		this.weight = weight;
	}

	@Override
	public void setPosition(int row, int col) {
		this.xPosition = row;
		this.yPosition = col;
	}

	public int getX() {
		return this.xPosition;
	}

	public int getY() {
		return this.yPosition;
	}





	@Override
	public String getPseudoSymbol(){
		switch (foodType) {
			case KRILL:
				return "Kr";
			case CRUSTECEAN:
				return "Cr";
			case ANCHOVY:
				return "An";
			case SQUID:
				return "Sq";
			case MACKEREL:
				return "Ma";
			default:
				throw new IllegalArgumentException("Somehow the food type is invalid"); //Unchecked exception on purpose
		}
	}

	@Override
	public String toString() {
		return "foodType=" + foodType + ", weight=" + weight + ", xPosition=" + xPosition + ", yPosition=" + yPosition;
	}
}
