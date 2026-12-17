@Responsible(Responsible.JAY)

public class Spray extends Thing{
    @Precondition("p is not null")
    @Postcondition("returns true if p accepts spray otherwise false")
    public boolean fitsInto(Place p){
        return p.acceptsSpray();
    }
    @Precondition("p is not null")
    @Postcondition("returns score of sprays in p")
    public int score(Place p) {
        return p.scoreSpray();
    }
    @Precondition("p is not null")
    @Postcondition("returns true if p accepts spray, then count of sprays in p increases by 1. otherwise false")
    protected boolean addTo(Place p) {
        return p.addSpray();
    }
}
