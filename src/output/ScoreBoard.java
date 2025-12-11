package output;

import java.util.List;
import manipulation.Penguin;

public class ScoreBoard {
    public void displayScores(List<Penguin> penguins) {
        System.out.println("\nSCOREBOARD FOR THE PENGUINS *****");
        
        // Puanlara göre sırala (Büyükten küçüğe)
        penguins.sort((p1, p2) -> p2.getTotalFoodWeight() - p1.getTotalFoodWeight());

        int rank = 1;
        for (Penguin p : penguins) {
            System.out.println(rank + "st place: " + p.getName() + " (" + p.getClass().getSimpleName() + ")");
            System.out.println("---> Total weight: " + p.getTotalFoodWeight() + " units");
            rank++;
        }
    }
}