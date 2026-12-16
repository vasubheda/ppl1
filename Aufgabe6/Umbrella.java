@Responsible(Responsible.JAY)
public class Umbrella extends Thing{
    public boolean fitsInto(Place p) {
        return p.acceptsUmbrella();
    }
    public int score(Place p) {
        return p.scoreUmbrella();
    }
    protected boolean addTo(Place p) {
        return p.addUmbrella();
    }
}
