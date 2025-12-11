package manipulation;



public abstract class Hazard implements ITerrain {
	private int xPosition = 0;
	private int yPosition = 0;

	public abstract String getPseudoSymbol();

	@Override
	public int getX() { 
		return xPosition; 
	}

	@Override
	public int getY() { 
		return yPosition;
	}

	@Override
	public void setPosition(int row, int col) {
		this.xPosition = row;
		this.yPosition = col;
	}


	/*
	 * Interaction hook called when a penguin attempts to move into this hazard.
	 * Default implementation does nothing; subclasses should override.
	*/

	public void interact(Penguin penguin, Penguin.Direction direction) {
		// default: no-op
	}
}
