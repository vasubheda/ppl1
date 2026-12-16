public abstract class Thing {
    private Place place;
    public Place place() {
        return place;
    }
    public abstract boolean fitsInto(Place p);
    public abstract int score(Place p);
    protected abstract boolean addTo(Place p);
    public boolean installAt(Place p) {
        if (place != null || !addTo(p)) {
            return false;
        }
        place = p;
        return true;
    }
}