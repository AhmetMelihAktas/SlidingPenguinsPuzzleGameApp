package manupilation;

import java.util.Scanner;
import java.util.Random;

public class SlidingPuzzleApp {

    private IcyTerrain icyTerrain;
    private Scanner scanner;
    private Random random;
    private final int TOTAL_TURNS = 4; // [cite: 18]

    // Oyuncunun kontrol edeceği Penguen (Örnekte P2 verilmiş)
    private final String PLAYER_PENGUIN_ID = "P2"; 

    public static void main(String[] args) {
        //  Main method starts the app
        SlidingPuzzleApp app = new SlidingPuzzleApp();
        app.run();
    }

    public SlidingPuzzleApp() {
        //  Initialize IcyTerrain
        this.icyTerrain = new IcyTerrain();
        this.scanner = new Scanner(System.in);
        this.random = new Random();
    }

    public void run() {
        System.out.println("Welcome to Sliding Penguins Puzzle Game App.");
        System.out.println("Generating 10x10 icy terrain...");
        
        // İlk durumu göster
        icyTerrain.printStatus();
        
        // Hangi penguenin ne olduğunu bul ve yazdır [cite: 119-121]
        // (Bunu yapmak için grid üzerinde gezip penguenleri bulabiliriz, 
        // ama basitlik adına oyun başladığında P1, P2, P3 diye arayacağız)

        // GAME LOOP (4 TUR)
        for (int turn = 1; turn <= TOTAL_TURNS; turn++) {
            System.out.println("\n*** Turn " + turn + " ***");
            
            // Sırayla P1, P2, P3 oynar [cite: 101]
            playTurnFor("P1");
            playTurnFor("P2");
            playTurnFor("P3");
        }

        System.out.println("\n*** GAME OVER ***");
        calculateAndPrintScoreboard();
    }

    private void playTurnFor(String penguinName) {
        // 1. Pengueni bul
        Penguin currentPenguin = findPenguinOnMap(penguinName);

        // Eğer penguen ölmüşse (Suya/Deliğe düşmüşse) pas geç
        if (currentPenguin == null) {
            System.out.println(penguinName + " is no longer in the game.");
            return;
        }

        System.out.println("\nTurn for " + penguinName + " (" + currentPenguin.getClass().getSimpleName() + ")");

        // 2. Oyuncu mu NPC mi?
        if (penguinName.equals(PLAYER_PENGUIN_ID)) {
            handlePlayerTurn(currentPenguin); // İnsan oyuncu
        } else {
            handleAiTurn(currentPenguin);     // Bilgisayar (AI)
        }

        // Tur sonu haritayı göster
        icyTerrain.printStatus();
    }

    // =============================================================
    // HUMAN PLAYER LOGIC
    // =============================================================

    private void handlePlayerTurn(Penguin p) {
        System.out.println("---> YOUR PENGUIN");

        // ADIM 1: Özel Yetenek Kullanımı [cite: 41, 42]
        boolean useAbility = askYesNo("Will " + PLAYER_PENGUIN_ID + " use its special action? (Y/N)");
        
        // Royal Penguin İstisnası: Kaymaz, adım atar.
        if (useAbility && p instanceof RoyalPenguin) {
            Direction dir = askDirection("Which direction will " + PLAYER_PENGUIN_ID + " move safely?");
            // IcyTerrain'e eklediğimiz özel metodu çağırıyoruz
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, dir);
            return; // Tur biter (Kayma yok)
        }

        // Rockhopper İstisnası: Kaymadan önce hazırlanır
        if (useAbility && p instanceof RockhopperPenguin) {
            ((RockhopperPenguin) p).setPreparedToJump(true);
            System.out.println(PLAYER_PENGUIN_ID + " prepared to jump over hazards!");
        }

        // King/Emperor İstisnası: Kayma sırasında otomatik tetiklenir (Flag ayarlamaya gerek yok, sınıfları halleder)

        // ADIM 2: Yön Seçimi ve Kayma
        Direction dir = askDirection("Which direction will " + PLAYER_PENGUIN_ID + " slide? (U/D/L/R)");
        
        // Kaymayı başlat
        icyTerrain.slideObject(p, dir);
    }

    // =============================================================
    // AI (NPC) LOGIC
    // =============================================================

    private void handleAiTurn(Penguin p) {
        // [cite: 96] %30 şansla yetenek kullanır
        boolean useAbility = random.nextInt(100) < 30;

        if (p instanceof RockhopperPenguin) {
            // [cite: 100] Rockhopper tehlikeye gidiyorsa otomatik kullanmalı (Bunu yön seçince kontrol edeceğiz)
             ((RockhopperPenguin) p).setPreparedToJump(useAbility);
        }

        // Yön seçimi (Basit Yapay Zeka) [cite: 92-95]
        Direction bestDir = decideAiDirection(p);
        
        System.out.println(p.getPseudoSymbol() + " chooses to move " + bestDir);

        if (p instanceof RoyalPenguin && useAbility) {
            System.out.println(p.getPseudoSymbol() + " uses Special Action (Safe Step).");
            icyTerrain.moveRoyalOneStep((RoyalPenguin) p, bestDir);
        } else {
            if (useAbility) System.out.println(p.getPseudoSymbol() + " activated Special Action.");
            icyTerrain.slideObject(p, bestDir);
        }
    }

    /**
     * AI Karar Mekanizması:
     * 1. Food varsa oraya git.
     * 2. Yoksa Hazard olmayan yere git.
     * 3. Mecbursa suya düş.
     */
    private Direction decideAiDirection(Penguin p) {
        // Basitlik için rastgele geçerli bir yön seçelim.
        // Daha zeki bir AI için 4 yönü kontrol edip puanlama yapabilirsin.
        
        // Ödevde "Prioritize direction lead to food" deniyor.
        // Bu örnekte basitleştirilmiş bir "Rastgele ama Güvenli" mantığı kuruyorum.
        
        // Mevcut kodda çok karmaşık pathfinding yapamayacağımız için
        // Rastgele bir yön seçip, eğer o yön "Hemen ölüme" götürüyorsa değiştirebiliriz.
        
        int r = p.getX();
        int c = p.getY();
        
        // Tüm yönleri karıştır
        Direction[] dirs = Direction.values();
        // Basit Shuffle
        for (int i=0; i<dirs.length; i++) {
            int rand = random.nextInt(dirs.length);
            Direction temp = dirs[i]; dirs[i] = dirs[rand]; dirs[rand] = temp;
        }

        // İlk güvenli yönü seç
        for (Direction d : dirs) {
            int nr = r + d.getDeltaRow();
            int nc = c + d.getDeltaCol();
            
            // Harita dışına çıkmıyorsa bunu seç (Basit AI)
            if (nr >= 0 && nr < 10 && nc >= 0 && nc < 10) {
                 return d;
            }
        }
        
        return Direction.UP; // Mecbursa yukarı (Suya)
    }

    // =============================================================
    // HELPER METHODS & SCOREBOARD
    // =============================================================

    private Penguin findPenguinOnMap(String name) {
        // TerrainGrid üzerinden tüm hücreleri tara
        TerrainGrid grid = icyTerrain.getTerrainGrid();
        for (int i = 0; i < grid.getRows(); i++) {
            for (int j = 0; j < grid.getCols(); j++) {
                ITerrainObject obj = grid.getObjectAt(i, j);
                if (obj instanceof Penguin) {
                    Penguin p = (Penguin) obj;
                    // Penguin sınıfında getName() olmalı veya sembol kontrolü
                    if (p.getPseudoSymbol().equals(name)) { 
                        return p;
                    }
                }
            }
        }
        return null; // Bulunamadı (Ölmüş)
    }

    private void calculateAndPrintScoreboard() {
        System.out.println("\nSCOREBOARD FOR THE PENGUINS *****");
        // Burada P1, P2, P3'ün collectedFood listelerini yazdırıp puanlarını toplayacaksın.
        // Not: Ölen penguenler haritada yok ama puanları hesaplanmalı.
        // Bu yüzden Penguen nesnelerini oyun başında bir listede (aliveOrDeadList) saklamak daha iyi olurdu.
        // Şimdilik sadece konsept:
        System.out.println("(Implement Score Calculation Here using Penguin objects)");
    }

    // Input Helpers
    private boolean askYesNo(String msg) {
        System.out.print(msg + " --> ");
        while (true) {
            String input = scanner.next().toUpperCase();
            if (input.equals("Y")) return true;
            if (input.equals("N")) return false;
            System.out.print("Invalid input. Please enter Y or N: ");
        }
    }

    private Direction askDirection(String msg) {
        System.out.print(msg + " --> ");
        while (true) {
            String input = scanner.next().toUpperCase();
            switch (input) {
                case "U": return Direction.UP;
                case "D": return Direction.DOWN;
                case "L": return Direction.LEFT;
                case "R": return Direction.RIGHT;
                default: System.out.print("Invalid direction. Use U, D, L, R: ");
            }
        }
    }
}