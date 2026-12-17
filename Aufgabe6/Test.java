@Responsible(Responsible.SIMON)
@ProgramUnits({Responsible.class, AIUse.class, AIUses.class, Precondition.class, Postcondition.class, Invariant.class,
               HistoryConstraint.class, ProgramUnits.class, Thing.class, WaterDispenser.class, Spray.class, Umbrella.class,
               Place.class, Park.class, SportsPlayGround.class, OutdoorSeating.class, Set.class, City.class, Report.class, Test.class})

@AIUse(
        person = Responsible.SIMON,
        tool = "Claude (claude.ai, model: Claude Opus 5.5)",
        purpose = "Explanation of the assignment, the approach and the possible work split for the group.",
        prompt = """
                [Anhang: aufgabe6.pdf]
                [Anhang: aufgabe1.pdf]
                Ich habe eine programmieraufgabe bitte sag mir wie wir als gruppe vorgehen können und wie wir die arbeitsaufteilung auf drei machen können achte auf die KI vorgaben in Aufgabe1 ."""
)

@AIUse(
        person = Responsible.SIMON,
        tool = "Claude (claude.ai, model: Claude Opus 5.5)",
        purpose = "writing of the AIUse Annonations",
        prompt = "Schreib mir die AIUse Annonations für den chat den wir bis jetzt hatten."
)

@AIUse(
        person = Responsible.SIMON,
        tool = "Claude (claude.ai, model: Claude Opus 5.5)",
        purpose = "reviewed a TU Wien Java assignment (Programmierparadigmen Aufgabe 6) by comparing it against the PDF spec, compiling and running it, pointing out missing or faulty parts like the swapped Part A/B labels and the broken assertion strings",
        prompt = "Ich habe eine aufgabe für dich und den dazugehörigen Code sag mir ob die Aufgabe richtig erfüllt wurde oder ob etwas fehlt oder etwas verbotenes gemacht wurde. acte darauf die AIUse Regel einzuhalten"
)



public class Test {

    @Postcondition({"prints the data of Part B for the 3 Cities" ,
                    "and then tests normal and edge cases for Part A"})
    public static void main(String[] args) {
        System.out.println("Part A: ");
        System.out.println();
        for (int run = 1; run <= 3; run++) {
            System.out.println("City run: " + run);
            System.out.println();
            City.main(args);
            testWholeCity();
            System.out.println();
        }


        System.out.println();
        testPark();
        testSportsPlayGround();
        testOutdoorSeating();
        testThing();
        testNoPlace();
        testBestPlace();

        System.out.println("Part B: ");
        Report.print(Test.class);
    }

    @Postcondition("prints OK or WRONG (Based on isOK) followed by a String")
    private static void check(String string, boolean isOK) {
        if (isOK) {
            System.out.println(" OK: " + string);
        } else {
            System.out.println(" WRONG: " + string);
        }
    }

    @Postcondition("tests the rules of a park")
    private static void testPark() {
        System.out.println("park: ");
        Park p = new Park();
        check("no spray in a park", !new Spray().installAt(p));
        check("no umbrella without water dispenser", !new Umbrella().installAt(p));
        check("water dispenser is accepted", new WaterDispenser().installAt(p));
        check("1 umbrella with 1 water dispenser is ok", new Umbrella().installAt(p));
        check("2nd umbrella with 1 water dispenser is refused", !new Umbrella().installAt(p));
        check("counts are water 1, spray 0, umbrella 1", p.waterDispenser() == 1 && p.spray() == 0 && p.umbrella() == 1);
    }

    @Postcondition("tests the rules of sports and play ground")
    private static void testSportsPlayGround() {
        System.out.println("sports and play ground: ");
        SportsPlayGround p = new SportsPlayGround();
        check("water dispenser is accepted", new WaterDispenser().installAt(p));
        check("spray is accepted", new Spray().installAt(p));
        check("2nd spray is accepted (any ratio)", new Spray().installAt(p));
        check("no umbrella", !new Umbrella().installAt(p));
        check("counts are water 1, spray 2, umbrella 0", p.waterDispenser() == 1 && p.spray() == 2 && p.umbrella() == 0);
    }

    @Postcondition("tests the rules of outdoor seating")
    private static void testOutdoorSeating() {
        System.out.println("outdoor seating:");
        OutdoorSeating p = new OutdoorSeating();
        check("no water dispenser", !new WaterDispenser().installAt(p));
        for (int i = 0; i < 3; i++) {
            new Umbrella().installAt(p);
        }
        check("no spray with only 3 umbrellas", !new Spray().installAt(p));
        new Umbrella().installAt(p);
        check("1 spray with 4 umbrellas is ok", new Spray().installAt(p));
        check("2nd spray with 4 umbrellas is refused", !new Spray().installAt(p));
        check("counts are water 0, spray 1, umbrella 4",
                p.waterDispenser() == 0 && p.spray() == 1 && p.umbrella() == 4);
    }

    @Postcondition("tests place() and installAt of a thing")
    private static void testThing() {
        System.out.println("thing:");
        WaterDispenser w = new WaterDispenser();
        check("new thing has no place", w.place() == null);
        check("failed install leaves it without place", !w.installAt(new OutdoorSeating()) && w.place() == null);
        Park first = new Park();
        w.installAt(first);
        check("after install place() is that place", w.place() == first);
        Park second = new Park();
        check("2nd install is refused and place stays the same", !w.installAt(second) && w.place() == first && second.waterDispenser() == 0);
    }

    @Postcondition("tests that a thing without fitting place stays without place")
    private static void testNoPlace() {
        System.out.println("city, no fitting place:");
        City city = new City();
        city.addPlace(new SportsPlayGround());
        Umbrella u = new Umbrella();
        city.addThing(u);
        check("umbrella with only a sports ground stays without place", u.place() == null);
        check("it is still in the set of things", city.things().size() == 1);
    }

    @Postcondition("tests that addThing chooses a fitting place with the smallest score")
    private static void testBestPlace() {
        System.out.println("city, best place:");
        City city = new City();
        Park full = new Park();
        Park empty = new Park();
        new WaterDispenser().installAt(full);
        new WaterDispenser().installAt(full);
        city.addPlace(full);
        city.addPlace(empty);
        WaterDispenser w = new WaterDispenser();
        city.addThing(w);
        check("water dispenser goes to the park with fewer water dispensers", w.place() == empty);

        City city2 = new City();
        Park park = new Park();
        OutdoorSeating seating = new OutdoorSeating();
        city2.addPlace(park);
        city2.addPlace(seating);
        Umbrella u = new Umbrella();
        city2.addThing(u);
        check("umbrella skips a park without water dispenser", u.place() == seating);
    }

    @Postcondition({"builds a city with 30 places and 600 random things the same way as City.run",
                    "checks that every thing has a place and that the rules of every kind of place hold"})
    private static void testWholeCity() {
        City city = new City();
        Set parks = new Set();
        Set grounds = new Set();
        Set seatings = new Set();
        for (int i = 0; i < 10; i++) {
            Park park = new Park();
            SportsPlayGround ground = new SportsPlayGround();
            OutdoorSeating seating = new OutdoorSeating();
            city.addPlace(park);
            city.addPlace(ground);
            city.addPlace(seating);
            parks.add(park);
            grounds.add(ground);
            seatings.add(seating);
        }
        for (int i = 0; i < 600; i++) {
            city.newThing();
        }

        int installed = 0;
        Set.Iter things = city.things().iterator();
        while (things.hasNext()) {
            if (((Thing) things.next()).place() != null) {
                installed++;
            }
        }
        check("every thing has a place", installed == 600);

        boolean ok = true;
        Set.Iter it = parks.iterator();
        while (it.hasNext()) {
            Place p = (Place) it.next();
            if (p.spray() != 0 || p.umbrella() > p.waterDispenser()) {
                ok = false;
            }
        }
        check("every park: no spray, umbrellas <= water dispensers", ok);

        ok = true;
        it = grounds.iterator();
        while (it.hasNext()) {
            if (((Place) it.next()).umbrella() != 0) {
                ok = false;
            }
        }
        check("every sports and play ground: no umbrella", ok);

        ok = true;
        it = seatings.iterator();
        while (it.hasNext()) {
            Place p = (Place) it.next();
            if (p.waterDispenser() != 0 || 4 * p.spray() > p.umbrella()) {
                ok = false;
            }
        }
        check("every outdoor seating: no water dispenser, 4 * sprays <= umbrellas", ok);
    }
}
