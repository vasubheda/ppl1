@Responsible(Responsible.JAY)
@Invariant({"waterDispenser, spray and umbrella are never negative" ,
        "atleast one of them is always zero"})
@HistoryConstraint({"waterDispenser, spray and umbrella never decreases"})

public abstract class Place{
    private int waterDispenser;
    private int spray;
    private int umbrella;

    @Postcondition("returns the no. water dispensers at this place")
    public int waterDispenser() { return waterDispenser; }
    @Postcondition("returns the no. sprays at this place")
    public int spray() { return spray; }
    @Postcondition("returns the no. umbrella at this place")
    public int umbrella() { return umbrella; }

    @Postcondition("returns true if one more water dispenser can be added to this place, otherwise false and nothing changes")
    public abstract boolean acceptsWaterDispenser();
    @Postcondition("returns true if one spray can be added to this place, otherwise false and nothing changes")
    public abstract boolean acceptsSpray();
    @Postcondition("returns true if one more umbrella can be added to this place, otherwise false and nothing changes")
    public abstract boolean acceptsUmbrella();

    @Postcondition("returns the score of water dispensers at this place and score is never -ve")
    public int scoreWaterDispenser() { return waterDispenser; }
    @Postcondition("returns the score of spray at this place and score is never -ve")
    public int scoreSpray() { return spray; }
    @Postcondition("returns the score of umbrella at this place and score is never -ve")
    public int scoreUmbrella() { return umbrella; }

    @Postcondition("if acceptsWaterDispenser is true then water dispenser increases by 1 and return true otherwise returns false")
    boolean addWaterDispenser() {
        if (!acceptsWaterDispenser()) return false;
        waterDispenser++;
        return true;
    }
    @Postcondition("if acceptsSpray is true then spray increases by 1 and return true otherwise returns false")
    boolean addSpray() {
        if (!acceptsSpray()) return false;
        spray++;
        return true;
    }
    @Postcondition("if acceptsUmbrella is true then umbrella increases by 1 and return true otherwise returns false")
    boolean addUmbrella() {
        if (!acceptsUmbrella()) return false;
        umbrella++;
        return true;
    }
}
