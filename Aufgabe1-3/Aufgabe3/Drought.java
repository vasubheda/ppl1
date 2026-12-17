package Aufgabe3;

/**
 * Part: Dhananjay Sharma
 *
 * Drought: more likely when it is hot, the water reserve is low and the air is dry.
 * F = a*CC + b*RG + c*Temp - d*Water - e*Humidity
 * Effect: temperature up, water reserve down, humidity down.
 *
 * STYLE: object-oriented subclass of Calamity
 * Contract: a valid substitute for Calamity, it needs nothing extra, adds no state
 *
 */
public class Drought extends Calamity {
    private static final double A = 0.8;   // climate coefficient
    private static final double B = 0.25;  // random number
    private static final double C = 0.35;   // temperature
    private static final double D = 0.15;   // water reserve
    private static final double E = 0.15;   // humidity
    private static final double THRESHOLD = 1.0;

    public String getName() {
        return "Drought";
    }
    // precondition: same as in Calamity, nothing extra is needed.
    // postcondition: result is the formula F from above, the weather is only read.
    protected double score(Weather w, double cc, double rg) {
        return A * cc + B * rg + C * norm(w, SimConstants.TEMP) - D * norm(w, SimConstants.WATER)
                - E * norm(w, SimConstants.HUMIDITY);
    }
    protected double threshold() {
        return THRESHOLD;
    }
    // precondition: same as in Calamity.
    // postcondition: temperature went up, water reserve and humidity went down (not over the range), all other indicators stay the same.
    protected void applyEffect(Weather w, double severity) {
        w.changeIndicator(SimConstants.TEMP, shock(SimConstants.TEMP, severity));
        w.changeIndicator(SimConstants.WATER, -shock(SimConstants.WATER, severity));
        w.changeIndicator(SimConstants.HUMIDITY, -shock(SimConstants.HUMIDITY, severity));
    }}
