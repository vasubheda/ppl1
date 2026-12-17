@Responsible(Responsible.JAY)

public class Umbrella extends Thing{
    @Precondition("p is not null")
    @Postcondition("returns true if p accepts umbrella otherwise false")
    public boolean fitsInto(Place p) {
        return p.acceptsUmbrella();
    }
    @Precondition("p is not null")
    @Postcondition("returns score of umbrellas in p")
    public int score(Place p) {
        return p.scoreUmbrella();
    }
    @Precondition("p is not null")
    @Postcondition("returns true if p accepts umbrellas, then count of umbrellas in p increases by 1. otherwise false")
    protected boolean addTo(Place p) {
        return p.addUmbrella();
    }
}
