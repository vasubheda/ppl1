@Responsible(Responsible.JAY)
@Invariant({
        "spray is always zero",
        "umbrella is never greater than water dispenser"

})
public class Park extends Place{
    @Postcondition("always returns true")
    public boolean acceptsWaterDispenser(){
        return true;
    }
    @Postcondition("always returns false")
    public boolean acceptsSpray(){
        return false;
    }
    @Postcondition("returns true if umbrella less than water dispenser otherwise false")
    public boolean acceptsUmbrella(){
        return umbrella() + 1 <= waterDispenser();
    }
    @Postcondition("returns 2 times umbrella()")
    public int scoreUmbrella(){
        return 2 * umbrella();
    }
}