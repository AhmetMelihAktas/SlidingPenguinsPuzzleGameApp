package output;

import java.util.List;
import manipulation.Penguin;

/**
 * Manages the display of game scores and final rankings.
 * Ranks penguins by total food weight collected during the game.
 * Identifies and highlights the human player's penguin.
 */
public class ScoreBoard {

    /**
     * Displays the final scores of the penguins.
     * @param penguins List of all penguins.
     * @param playerID The ID of the penguin controlled by the human player (e.g., "P2").
     */
    public void displayScores(List<Penguin> penguins, String playerID) {
        System.out.println("\nSCOREBOARD FOR THE PENGUINS *****");
        
        // Sort by total weight (Highest to Lowest)
        penguins.sort((p1, p2) -> p2.getTotalFoodWeight() - p1.getTotalFoodWeight());

        int rank = 1;
        for (Penguin p : penguins) {
            String suffix = "";
            
            // Check if this penguin is the player's penguin
            if (p.getName().equals(playerID)) {
                suffix = " (Your Penguin)";
            }

            System.out.println(rank + "st place: " + p.getName() + " (" + p.getClass().getSimpleName() + ")" + suffix);
            System.out.println("---> Total weight: " + p.getTotalFoodWeight() + " units");
            rank++;
        }
    }
}