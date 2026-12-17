package Aufgabe3;

/**
 * Originally done by Dhananjay Sharma (Assignment 1, see AI-use declaration there).
 * Assignment 2 change (Vishwas, for "climate update") - The update logic(cause shares, 10 year window) was removed, the yearly update of A is now calculated in ClimateUpdater (based on CO2 and long-term measures) and written back by the simulation.
 *
 * Holds the climate coefficient A of a location.
 * invariant: a >= SimConstants.A_MIN.
 */
public class Climate {
    private double a;

    /** Takes the initial climate coefficient A.
     * precondition: startA >= SimConstants.A_MIN.
     * postcondition: getA() = startA.
     */
    public Climate(double startA) {
        this.a = startA;
    }

    /** gives back the climate coefficient A */
    public double getA() {
        return a;
    }

    /** replaces A; called once per year by the simulation after the yearly update
     * precondition: a >= SimConstants.A_MIN (ClimateUpdater.nextA always gives such a value).
     * postcondition: getA() = a.
     */
    public void setA(double a) {
        this.a = a;
    }
}
