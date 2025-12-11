package manipulation;

import java.util.ArrayList;
import java.util.Random;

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
	private boolean isStunned;
    private boolean hasUsedSpecialPower;
    
	public enum Direction {UP, DOWN, LEFT, RIGHT}

	public Penguin(String name, Position position) {
		this.name = name;
		this.position = new Position(position);
		this.foods = new ArrayList<>();
		this.isPossessed = false;
		isStunned = false;
		hasUsedSpecialPower = false;
	}

	public Penguin(String name) { //Alternative constructor
		this.name = name;
		this.position = new Position(); // Default to (0, 0)
		this.foods = new ArrayList<>();
		this.isPossessed = false;
		isStunned = false;
		hasUsedSpecialPower = false;
	}
	

	public void slide(Direction direction) {
		// Skip movement if stunned
		if (isStunned) {
			isStunned = false;
			return;
		}

		if (direction == null) return;

		int dr = 0, dc = 0;
		switch (direction) {
			case UP -> { dr = -1; dc = 0; }
			case DOWN -> { dr = 1; dc = 0; }
			case LEFT -> { dr = 0; dc = -1; }
			case RIGHT -> { dr = 0; dc = 1; }
		}

		IcyTerrain terrain = IcyTerrain.activeTerrain;
		if (terrain == null) {
            System.out.println("No active terrain.");
        }

		TerrainGrid grid = terrain.getTerrainGrid();

		boolean keepSliding = true;
		while (keepSliding) {
			int currentRow = this.getPosition().getX();
			int currentCol = this.getPosition().getY();

			int nextRow = currentRow + dr;
			int nextCol = currentCol + dc;

			if (nextRow < 0 || nextRow >= 10 || nextCol < 0 || nextCol >= 10) {
				terrain.removeObjectAt(currentRow, currentCol);
				break;
			}

			ITerrain nextObj = grid.getObjectAt(nextRow, nextCol);

			if (nextObj instanceof Hazard) {
				try {
					((Hazard) nextObj).interact(this, direction);
				} catch (Exception e) {
					System.out.println("Error with interaction");
				}
				break;
			} else if (nextObj instanceof Food) {
				Food food = (Food) nextObj;
				this.addFood(food);

				terrain.removeObjectAt(nextRow, nextCol);
				grid.placeObject(nextRow, nextCol, this);
				terrain.removeObjectAt(currentRow, currentCol);
				break;
			} else if (nextObj instanceof EmptySquare) {
				grid.placeObject(nextRow, nextCol, this);
				terrain.removeObjectAt(currentRow, currentCol);
				continue;
			} 
            else {
				break;
			}
		}

		// Reset stun flag after movement
		isStunned = false;
	}

	

	public void slide() {
		// Skip movement if stunned
		if (isStunned) {
			isStunned = false;
			return;
		}

		if (!hasUsedSpecialPower) {
            // 50% chance to use special power
			if (shouldUseSpecialPower()) {
				specialPower();
				isStunned = false;
				return;
			}
		} 


		IcyTerrain terrain = IcyTerrain.activeTerrain;
		if (terrain == null) return;

		TerrainGrid grid = terrain.getTerrainGrid();
		int r = this.getPosition().getX();
		int c = this.getPosition().getY();

		Direction foodDir = findDirectionToFood(grid, r, c);
		if (foodDir != null) {
			slide(foodDir);
			return;
		}

		ArrayList<Direction> safeDirs = findSafeDirections(grid, r, c, 4);
		Direction chosen = chooseDirection(safeDirs);
		slide(chosen);

		// Reset stun flag after movement
		isStunned = false;
	}

	private boolean shouldUseSpecialPower() {
		Random rnd = new Random();
		boolean use = rnd.nextBoolean();
		if (use) {
			hasUsedSpecialPower = true;
		}
		return use;
	}


	private Direction findDirectionToFood(TerrainGrid grid, int r, int c) {
		for (Direction dir : Direction.values()) {
			int dr = 0, dc = 0;
			switch (dir) {
				case UP -> { dr = -1; dc = 0; }
				case DOWN -> { dr = 1; dc = 0; }
				case LEFT -> { dr = 0; dc = -1; }
				case RIGHT -> { dr = 0; dc = 1; }
			}

			int rr = r + dr;
			int cc = c + dc;

			while (rr >= 0 && rr < grid.getRows() && cc >= 0 && cc < grid.getCols()) {
				ITerrain obj = grid.getObjectAt(rr, cc);
				if (obj instanceof EmptySquare) {
					rr += dr; cc += dc;
					continue;
				}

				if (obj instanceof Food) return dir;
				break; // blocked by other object
			}
		}
		return null;
	}


	private ArrayList<Direction> findSafeDirections(TerrainGrid grid, int r, int c, int range) {
		ArrayList<Direction> safeDirs = new ArrayList<>();
		for (Direction dir : Direction.values()) {
			int dr = 0, dc = 0;
			switch (dir) {
				case UP -> { dr = -1; dc = 0; }
				case DOWN -> { dr = 1; dc = 0; }
				case LEFT -> { dr = 0; dc = -1; }
				case RIGHT -> { dr = 0; dc = 1; }
			}

			boolean hazardous = false;
			for (int step = 1; step <= range; step++) {
				int rr = r + dr * step;
				int cc = c + dc * step;
				if (rr < 0 || rr >= grid.getRows() || cc < 0 || cc >= grid.getCols()) break;
				ITerrain obj = grid.getObjectAt(rr, cc);
				if (obj instanceof Hazard) { hazardous = true; break; }
			}

			if (!hazardous) safeDirs.add(dir);
		}
		return safeDirs;
	}


	private Direction chooseDirection(ArrayList<Direction> safeDirs) {
		Random rnd = new Random();
		if (safeDirs == null || safeDirs.isEmpty()) {
			Direction[] all = Direction.values();
			return all[rnd.nextInt(all.length)];
		}
		return safeDirs.get(rnd.nextInt(safeDirs.size()));
	}

	/**
	 * Stuns the penguin, no movement for next turn.
	 */
	public void stun() {
		isStunned = true;
	}

	public void specialPower() {} //Do nothing because i don't know what arda intended this for
	public String getPseudoSymbol() { return name; }
	public int getX() { return position.getX(); }
	public int getY() { return position.getY(); }
	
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
	

	// @Override
	public Position getPosition() {
		return new Position(position);
	}
	

	@Override
	public void setPosition(int row, int col) {
		this.position = new Position(row, col);
	}
	

	// @Override
	public void setPosition(int[] pos) {
		this.position = new Position(pos);
	}
	

	// @Override
	public void setPosition(Position position) {
		this.position = new Position(position);
	}
	

	public boolean isPossessed() {
		return isPossessed;
	}
	/**
	 * return true if stunned.
	 * @return isStunned?
	 */
	public boolean isStunned() {
		return isStunned;
	}
	

	public void setPossessed(boolean possessed) {
		isPossessed = possessed;
	}
}
