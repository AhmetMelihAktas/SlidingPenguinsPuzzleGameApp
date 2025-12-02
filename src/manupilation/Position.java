package manupilation;

/**
 * Represents a grid position for pieces in the Sliding Penguins Puzzle game.
 * Use either two integer coordinates (`new Position(x, y)` / `setPosition(x, y)`)
 * or a one-dimensional integer array (`new Position(new int[]{x, y})` /
 * `setPosition(new int[]{x, y})`).
 *
 * @author Arda Aksoy
 */
public class Position {
	private int x;
	private int y;


	public Position() {
		this.x = 0;
		this.y = 0;
	}


	public Position(int x, int y) {
		validate(x, y);
		this.x = x;
		this.y = y;
	}


	public Position(int[] pos) {
		setPosition(pos);
	}

    public Position(Position pos) {
        setPosition(pos.getX(), pos.getY());
    }


	public void setPosition(int x, int y) {
		validate(x, y);
		this.x = x;
		this.y = y;
	}


	public void setPosition(int[] pos) {
		if (pos == null) {
			System.out.println("null object.");
		}
		if (pos.length < 2) {
			System.out.println("array is short/long.");
		}
		setPosition(pos[0], pos[1]);
	}


	public int[] getPosition() {
		return new int[]{this.x, this.y};
	}

	public int getX() {
		return this.x;
	}

	public int getY() {
		return this.y;
	}

	private void validate(int x, int y) {
		if (x<0 || x>9 || y<0 || y>9) {
			System.out.println("array is short/long.");
		}
	}

	@Override
	public String toString() {
		return "(" + x + ", " + y + ")";
	}
}
