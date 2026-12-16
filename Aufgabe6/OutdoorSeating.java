public class OutdoorSeating extends Place{
    public boolean acceptsWaterDispenser() {
        return false;
    }
    public boolean acceptsSpray() {
        return 4 * (spray() + 1) <= umbrella();
    }
    public boolean acceptsUmbrella() {
        return true;
    }
    public int scoreSpray() {
        return 4 * spray();
    }
}