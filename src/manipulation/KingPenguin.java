package manipulation;

public class KingPenguin extends Penguin{
    public KingPenguin(String name, Position position) {
        super(name, position);
    }

    public KingPenguin(String name) {
        super(name);
    }

    @Override
    public String getPseudoSymbol() {
        return this.getName();
    }
   
}
