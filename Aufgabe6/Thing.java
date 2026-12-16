@Responsible(Responsible.JAY)
@Invariant({"place is NULL if and only if installAt has never worked",
        "if place is not NULL this thing is counted in that place"})
@HistoryConstraint("Once place is not NULL, it never changes")
@AIUse(
        person = Responsible.JAY,
        tool = "Claude Chat",
        purpose = "translating and understanding the exercise and notes to English",
        prompt = "1. Translate this assignment to English. Keep the format as same as original pdf." +
                "2. Now refer to the attached notes in the project. " +
                "Explain all the concepts which will be going to use in this assignment and assignment also has mentioned the topic section which will use full." +
                "3. give all the requiment in the classes which mentioned is the assignment clearly in points"
)
public abstract class Thing{
    private Place place;

    @Postcondition("return the place if it is installed otherwise NULL")
    public Place place() {
        return place;
    }

    @Precondition("p is not NULL")
    @Postcondition("returns true if p accepts this kind of thing otherwise false and nothing changes")
    public abstract boolean fitsInto(Place p);

    @Precondition("p is not NULL")
    @Postcondition("returns the score of p for this kind of thing and score is never negative")
    public abstract int score(Place p);

    @Precondition("p is not NULL")
    @Postcondition("returns true if p accepts this kind of thing then its count in p increases by 1, otherwise returns false and nothing changes")
    protected abstract boolean addTo(Place p);
    @Precondition("the place p not NULL")
    @Postcondition({"return true if this thing was not install",
            "otherwise return false and nothing changes"})
    public boolean installAt(Place p) {
        if (place != null || !addTo(p)) {
            return false;
        }
        place = p;
        return true;
    }
}