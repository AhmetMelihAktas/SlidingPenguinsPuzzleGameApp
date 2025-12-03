package manupilation;

public interface ITerrain {
    String getPseudoSymbol();
    void setPosition(int row, int col);
    void setPosition(int[] pos);
    void setPosition(Position position);
    Position getPosition();
}
