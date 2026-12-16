public class WaterDispenser extends Thing{
    public boolean fitsInto(Place p){
        return p.acceptsWaterDispenser();
    }
    public int score(Place p) {
        return p.scoreWaterDispenser();
    }
    protected boolean addTo(Place p) {
        return p.addWaterDispenser();
    }
}