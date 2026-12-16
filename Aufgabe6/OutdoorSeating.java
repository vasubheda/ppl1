@Responsible(Responsible.JAY)
@Invariant({
        "water dispenser is always zero",
        " 4 times the spray is never greater than umbrella"
})
public class OutdoorSeating extends Place{
    @Postcondition("always returns false")
    public boolean acceptsWaterDispenser() {
        return false;
    }
    @Postcondition("returns true if 1 more sprayX4 not greater than umbrella otherwise false")
    public boolean acceptsSpray() {
        return 4 * (spray() + 1) <= umbrella();
    }
    @Postcondition("always returns true")
    public boolean acceptsUmbrella() {
        return true;
    }
    @Postcondition("return 4 times the spray")
    public int scoreSpray() {
        return 4 * spray();
    }
}