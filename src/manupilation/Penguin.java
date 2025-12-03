package manupilation;

import java.util.ArrayList;

/**
 * Abstract class representing a Penguin.
 * Each penguin has a name, position, foods it has collected, and possession state.
 * Penguins can slide in different directions and have special powers.
 *
 * @author Arda Aksoy
 */
public abstract class Penguin implements ITerrain {
	
	private String name;
	private Position position;
	private ArrayList<Food> foods;
	private boolean isPossessed;

	public Penguin(String name, Position position) {
		this.name = name;
		this.position = new Position(position);
		this.foods = new ArrayList<>();
		this.isPossessed = false;
	}
	

	public abstract void slide(Direction direction);

	public enum Direction {
		UP, DOWN, LEFT, RIGHT
	}
	

	public abstract void slide();

	public abstract void specialPower();
	
	/**
	 * Gets the total weight of all foods collected by this penguin.
	 * 
	 * @return the total weight of all foods
	 */
	public int getTotalFoodWeight() {
		int totalWeight = 0;
		for (Food food : foods) {
			totalWeight += food.getWeight();
		}
		return totalWeight;
	}
	
	/**
	 * Adds a food item to the penguin's collection.
	 * 
	 * @param food the food to add
	 */
	public void addFood(Food food) {
		foods.add(food);
	}
	
	/**
	 * Removes a food item from the penguin's collection.
	 * 
	 * @param food the food to remove
	 * @return true if the food was removed, false otherwise
	 */
	public boolean removeFood(Food food) {
		return foods.remove(food);
	}
	

	public ArrayList<Food> getFoods() {
		return new ArrayList<>(foods);
	}
	
	/**
	 * Gets the name of the penguin.
	 * 
	 * @return the penguin's name
	 */
	public String getName() {
		return name;
	}
	

	public void setName(String name) {
		this.name = name;
	}
	

	@Override
	public Position getPosition() {
		return new Position(position);
	}
	

	@Override
	public void setPosition(int row, int col) {
		this.position = new Position(row, col);
	}
	

	@Override
	public void setPosition(int[] pos) {
		this.position = new Position(pos);
	}
	

	@Override
	public void setPosition(Position position) {
		this.position = new Position(position);
	}
	

	public boolean isPossessed() {
		return isPossessed;
	}
	

	public void setPossessed(boolean possessed) {
		isPossessed = possessed;
	}
}
