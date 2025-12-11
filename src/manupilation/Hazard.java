package manupilation;


//NOTE 11.12.2025: Currently default constructor used for all hazards

/**
 * Base Hazard class. Subclasses should override `interact` to implement
 * behavior when a Penguin interacts with the hazard.
 */
public class Hazard {

	/**
	 * Interaction hook called when a penguin attempts to move into this hazard.
	 * Default implementation does nothing; subclasses should override.
	 */
	public void interact(Penguin penguin, Penguin.Direction direction) {
		// default: no-op
	}
}
