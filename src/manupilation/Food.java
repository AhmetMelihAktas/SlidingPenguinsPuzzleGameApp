package manupilation;

/**
 * Represents food items.
 * Each food has a type, weight, and position on the grid.
 *
 * @author Arda Aksoy
 */
public class Food {

	public enum FoodType {
		KRILL, CRUSTECEAN, ANCHOVY, SQUID, MACKEREL
	}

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

	public void setPosition(Position position) {
		this.position = position;
	}

	@Override
	public String toString() {
		return "foodType=" + foodType + ", weight=" + weight + ", position=" + position;
	}
}
