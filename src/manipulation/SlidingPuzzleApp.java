package manipulation;

/**
 * Main entry point for the Sliding Penguins Puzzle Game.
 * This class simply initializes the GameMenu and starts the game loop.
 */
public class SlidingPuzzleApp {

    public static void main(String[] args) {
        // Create and start the game menu controller
        GameMenu gameMenu = new GameMenu();
        gameMenu.start();
    }
}