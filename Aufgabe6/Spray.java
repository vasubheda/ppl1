@Responsible(Responsible.JAY)
public class Spray extends Thing{
    public boolean fitsInto(Place p){
        return p.acceptsSpray();
    }
    public int score(Place p) {
        return p.scoreSpray();
    }
    protected boolean addTo(Place p) {
        return p.addSpray();
    }
}
