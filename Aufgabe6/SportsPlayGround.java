@Responsible(Responsible.JAY)
@Invariant({
        "umbrella is always is zero"
})
public class SportsPlayGround extends Place{
    @Postcondition("always returns true")
    public boolean acceptsWaterDispenser() {
        return true;
    }
    @Postcondition("always returns true")
    public boolean acceptsSpray() {
        return true;
    }
    @Postcondition("always returns false")
    public boolean acceptsUmbrella() {
        return false;
    }
}
