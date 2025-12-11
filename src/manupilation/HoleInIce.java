package manupilation;

public class HoleInIce extends Hazard {
    private boolean isPlugged;

    public HoleInIce() {
        this.isPlugged = false;
    }

    public boolean isPlugged() {
        return isPlugged;
    }

    public void setPlugged(boolean plugged) {
        isPlugged = plugged;
    }   
    
}
