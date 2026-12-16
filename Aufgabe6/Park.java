public class Park extends Place{
    public boolean acceptsWaterDispenser(){
        return true;
    }
    public boolean acceptsSpray(){
        return false;
    }
    public boolean acceptsUmbrella(){
        return umbrella() + 1 <= waterDispenser();
    }
    public int scoreUmbrella(){
        return 2 * umbrella();
    }
}