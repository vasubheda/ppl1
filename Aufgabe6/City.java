import java.util.Random;

@Responsible(Responsible.SIMON)
@Invariant({"places Set only contains Place objects, things Set only contains Thing objects" ,
            "every thing in things that has a place has a place from places"})
@HistoryConstraint("places and things only grow in objects nothing is ever put out")




public class City {
    private final Set places = new Set();
    private final Set things = new Set();
    private final Random random = new Random();

    @Postcondition({"creates 30 places 10 of each kind and adds 600 random things with newThing",
                    "and prints the statistics of the city"})


    public static void main(String[] args) {
        run().statistics();
    }

    @Postcondition({"returns a city with 30 places and 10 of each kind" ,
                    "600 things of random kinds are added with newThing"})

    static City run() {
        City city = new City();
        for (int i = 0; i < 10; i++) {
            city.addPlace(new Park());
            city.addPlace(new SportsPlayGround());
            city.addPlace(new OutdoorSeating());
        }
        for (int i = 0; i < 600; i++) {
            city.newThing();
        }
        return city;
    }

    @Precondition("p is not NULL")
    @Postcondition("p is in this.places")
    void addPlace(Place p) {
        places.add(p);
    }

    @Postcondition("a new Thing (Random waht Type) was added with addThing")
    void newThing() {
        int kind = random.nextInt(3);
        if (kind == 0) {
            addThing(new WaterDispenser());
        } else if (kind == 1) {
            addThing(new Spray());
        } else {
            addThing(new Umbrella());
        }
    }

    @Precondition("t is not NULL and t has no place yet")
    @Postcondition({"t is in things if some place in places accepts t, t is installed in this place with the smallest score" ,
                    "if two places have the same score the one added first is used" ,
                    "t is always added to things"})
    void addThing(Thing t) {
        things.add(t);

        Set candidates = new Set();
        Set.Iter it = places.iterator();
        while (it.hasNext()) {
            Place p = (Place) it.next();
            if (t.fitsInto(p)) {
                candidates.add(p);
            }
        }

        Place best = null;
        it = candidates.iterator();
        while (it.hasNext()) {
            Place p = (Place) it.next();
            if (best == null || t.score(p) < t.score(best)) {
                best = p;
            }
        }
        if (best != null) {
            t.installAt(best);
        }
    }

    @Postcondition("prints for every place the number of water dispensers, sprays and umbrellas")
    private void statistics() {
        int number = 1;
        Set.Iter it = places.iterator();
        while (it.hasNext()) {
            Place p = (Place) it.next();
            System.out.println("place " + number + ": water dispensers " + p.waterDispenser() + ", sprays " + p.spray() + ", umbrellas " + p.umbrella());
            number++;
        }
    }

    @Postcondition("returns the set of all places")
    Set places() {
        return places;
    }

    @Postcondition("returns the set of all things")
    Set things() {
        return things;
    }

}
