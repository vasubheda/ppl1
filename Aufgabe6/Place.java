public abstract class Place {
    private int waterDispenser;
    private int spray;
    private int umbrella;
    public int waterDispenser() { return waterDispenser; }
    public int spray() { return spray; }
    public int umbrella() { return umbrella; }
    public abstract boolean acceptsWaterDispenser();
    public abstract boolean acceptsSpray();
    public abstract boolean acceptsUmbrella();
    public int scoreWaterDispenser() { return waterDispenser; }
    public int scoreSpray() { return spray; }
    public int scoreUmbrella() { return umbrella; }
    boolean addWaterDispenser() {
        if (!acceptsWaterDispenser()) return false;
        waterDispenser++;
        return true;
    }
    boolean addSpray() {
        if (!acceptsSpray()) return false;
        spray++;
        return true;
    }
    boolean addUmbrella() {
        if (!acceptsUmbrella()) return false;
        umbrella++;
        return true;
    }
}
