package manupilation;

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
	private Position position;

	public Food(FoodType foodType, int weight, Position position) {
		this.foodType = foodType;
		this.weight = weight;
		this.position = position;
	}
	


	public Food(Food other) {
		if (other == null) {
			System.out.println("null object.");
		}
		this.foodType = other.foodType;
		this.weight = other.weight;
		if (other.position == null) {
			this.position = null;
		} 
        else {
			this.position = new Position(other.position);
		}
	}

	
	public Food() { //Random constructor
		this.foodType = FoodType.values()[new java.util.Random().nextInt(FoodType.values().length)];
		this.weight = new java.util.Random().nextInt(5) + 1; // Random weight between 1 and 5
		this.position = new Position(0, 0); // Default position, can be updated later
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

	public Position getPosition() {
		return position;
	}


	@Override
	public void setPosition(int row, int col) {
		this.position = new Position(row, col);
	}

	public int getX() {
		return position.getX();
	}

	public int getY() {
		return position.getY();
	}





	@Override
	public String getPseudoSymbol() {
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
				return "Food";
		}
	}

	@Override
	public String toString() {
		return "foodType=" + foodType + ", weight=" + weight + ", position=" + position;
	}
}
