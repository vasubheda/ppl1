@Responsible(Responsible.JAY)

public class WaterDispenser extends Thing{
    @Precondition("p is not NULL")
    @Postcondition("returns true if p accepts water dispensers otherwise false")
    public boolean fitsInto(Place p){
        return p.acceptsWaterDispenser();
    }

    @Precondition("p is not NULL")
    @Postcondition("returns the score of water dispenser in p")
    public int score(Place p) {
        return p.scoreWaterDispenser();
    }

    @Precondition("p is not NULL")
    @Postcondition("returns true if p accepts water dispensers then count of water dispensers in p increases by 1 otherwise false")
    protected boolean addTo(Place p) {
        return p.addWaterDispenser();
    }
}