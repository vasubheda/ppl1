package Aufgabe3;

import java.util.Random;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * NOTE: Part: Vishwas, Simon and Dhananjay
 * STYLE: procedural module (static methods only, no state) at the boundary between the procedural simulation and the OO classes.
 * GOOD (procedural #4, weak coupling): the simulation reaches Location, Weather, PublicAcceptance, LogInformation and Infrastructure ONLY through this class.
 * If another implementation has different method names, only this file changes.
 * We chose this over calling the getters directly in BudgetSimulation, which would have spread the dependency over the whole loop.
 * precondition for all methods with a location: location is not null.
 */
public final class TeamAdapter {
    private TeamAdapter() {
    }

    // What the PA object returned after the monthly update, translated into simulation terms.
    public static final class PaReport {
        private final double value;
        private final double delta;
        private final List<Integer> causes;

        public PaReport(double value, double delta, List<Integer> causes) {
            this.value = value;
            this.delta = delta;
            this.causes = causes;
        }

        // the honest public acceptance
        public double getValue() {
            return value;
        }

        // change of PA caused by the indicators (negative = got lower)
        public double getDelta() {
            return delta;
        }

        // indicator indexes (SimConstants.TEMP ...) whose threshold was violated
        public List<Integer> getCauses() {
            return causes;
        }
    }

    // --------------------------------------------------------- Location
    public static int wealth(Location location) {
        return location.getWealth();
    }

    public static int connectivity(Location location) {
        return location.getConnectivity();
    }

    public static Climate climate(Location location) {
        return location.getClimate();
    }

    // ---------------------------------------------------- Infrastructure
    /**
     * Adds an investment to the infrastructure of the location.
     * The location already has infrastructure, so an entry with the same name (ignoring case) is built on: for every linked indicator, amount is added to its value in the map of affected indicators.
     * Only if no entry with this name exists, a new one is created.
     *
     * @param measureName name of the bought measure (e.g. "Water reservoir")
     * @param indicators  indicator indexes (SimConstants.TEMP ...) the measure is linked to
     * @param amount      what was added: purchases of a medium-term measure, new whole levels of a long-term one
     *
     * precondition: measureName is not null, indicators contains only valid indicator indexes (0..6).
     * postcondition: the value of every linked indicator in the entry with this name grew by amount.
     * Nothing is changed if indicators is empty or amount <= 0.
     */
    public static void addInfrastructure(Location location, String measureName, int[] indicators, int amount) {
        if (indicators.length == 0 || amount <= 0) {
            return;
        }
        List<Infrastructure> all = location.getInfrastructure();
        for (int i = 0; i < all.size(); i++) {
            Infrastructure existing = all.get(i);
            if (!existing.getName().equalsIgnoreCase(measureName)) {
                continue;
            }
            Map<String, Integer> affected = existing.getAffectedIndicators();
            try {
                for (int indicator : indicators) {
                    affected.merge(SimConstants.INDICATOR_NAMES[indicator], amount, Integer::sum);
                }
                // BAD (OO #10, encapsulation / alias): the adapter changes the map that Infrastructure hands out
                // by its getter, and uses an exception to handle a read-only map (control flow by exception).
                // Better: Infrastructure gets a method add(indicator, amount) and keeps its map private.
            } catch (UnsupportedOperationException readOnlyMap) {
                // the map of the existing entry can not be changed, so the entry is replaced by an extended copy
                Map<String, Integer> copy = new HashMap<>(affected);
                for (int indicator : indicators) {
                    copy.merge(SimConstants.INDICATOR_NAMES[indicator], amount, Integer::sum);
                }
                all.set(i, new Infrastructure(existing.getName(), copy));
            }
            return;
        }
        Map<String, Integer> affected = new HashMap<>();
        for (int indicator : indicators) {
            affected.put(SimConstants.INDICATOR_NAMES[indicator], amount);
        }
        location.addInfrastructure(new Infrastructure(measureName, affected));
    }

    // ------------------------------------------------------------- Weather
    /**
     * Lets the weather of the location create the next day. The simulation gives the last 0..10 days
     * (oldest first, each as double[7]) and the climate coefficient.
     * precondition: climateCoefficient >= SimConstants.A_MIN, called once per simulated day.
     * postcondition: the weather is one day further, last10Days is not changed.
     */
    public static void advanceWeather(Location location, List<double[]> last10Days, double climateCoefficient) {
        location.getWeather().nextDay(last10Days, climateCoefficient);
    }

    /**
     * Lets each calamity check for today and possibly shock the weather of the location.
     * The calamity objects own their own formulas cooldowns and effects the simulation only triggers the daily check.
     * precondition: calamities and random are not null, called once per day after advanceWeather.
     * postcondition: the weather is only changed by the calamities that started today.
     */
    public static void advanceCalamities(Location location, List<Calamity> calamities, double climateCoefficient, Random random) {
        Weather weather = location.getWeather();
        for (Calamity calamity : calamities) {
            calamity.dailyCheck(weather, climateCoefficient, random);
        }
    }

    /**
     * Lets the built infrastructure of the location influence the weather:
     * every infrastructure pulls the indicators it affects a bit back toward normal (resilience).
     * The more was invested in a measure, the stronger but saturating the effect (SimConstants.infrastructureStrength), so infrastructure makes the weather calmer without ever fully controlling it.
     * postcondition: only the weather is changed, the infrastructure stays the same.
     */
    public static void applyInfrastructure(Location location, double climateCoefficient) {
        Weather weather = location.getWeather();
        for (Infrastructure infra : location.getInfrastructure()) {
            for (Map.Entry<String, Integer> entry : infra.getAffectedIndicators().entrySet()) {
                int index = causeToIndicator(entry.getKey());
                if (index < 0) {
                    continue;
                }
                double strength = SimConstants.infrastructureStrength(entry.getValue());
                weather.stabilize(index, strength, climateCoefficient);
            }
        }
    }

    // reads the 7 indicator values of the current day with the 7 getters of the weather
    public static double[] readIndicators(Location location) {
        Weather w = location.getWeather();
        double[] values = new double[SimConstants.INDICATOR_COUNT];
        values[SimConstants.TEMP] = w.getTemp();
        values[SimConstants.WATER] = w.getWater();
        values[SimConstants.CO2] = w.getCo2();
        values[SimConstants.HUMIDITY] = w.getHumidity();
        values[SimConstants.FINE_DUST] = w.getFineDust();
        values[SimConstants.CLOUDINESS] = w.getCloudiness();
        values[SimConstants.WINDSPEED] = w.getWindspeed();
        return values;
    }

    // ------------------------------------------------- Public acceptance
    // gives the monthly indicator means to the PA object, which calculates the honest PA and the causes
    // precondition: monthlyMeans.length == SimConstants.INDICATOR_COUNT.
    // postcondition: the PA of the location is not higher than before, getCauses() has only valid indicator indexes.
    public static PaReport updatePublicAcceptance(Location location, double[] monthlyMeans) {
        PAResult r = location.getPublicAcceptance().update(monthlyMeans);
        List<Integer> causes = new ArrayList<>();
        for (String cause : r.getCauses()) {
            int index = causeToIndicator(cause);
            if (index >= 0) {
                causes.add(index);
            }
        }
        return new PaReport(r.getPa(), r.getDelta(), causes);
    }

    // the improvement of PA through medium-term measures is applied by the simulation
    public static void increasePublicAcceptance(Location location, double gain) {
        location.getPublicAcceptance().increase(gain);
    }

    public static double publicAcceptanceValue(Location location) {
        return location.getPublicAcceptance().getValue();
    }

    // BAD (procedural #7, control flow): PublicAcceptance returns the names of indicators as strings, and this
    // switch (with a lower-case / regex normalisation and many spellings) turns them back into indexes. It came from the PA class
    // and the simulation using different representations. Better: PAResult carries the indicator indexes (or an enum) directly,
    // so this string round trip and the -1 "not found" case disappear.
    // translates the cause names of the PA object (e.g. "Temp", "CO2", "Fine dust") into indicator indexes
    static int causeToIndicator(String cause) {
        String key = cause.toLowerCase().replaceAll("[^a-z0-9]", "");
        switch (key) {
            case "temp":
            case "temperature":
                return SimConstants.TEMP;
            case "water":
            case "waterlevel":
            case "waterlevels":
            case "waterreserve":
                return SimConstants.WATER;
            case "co2":
                return SimConstants.CO2;
            case "humidity":
                return SimConstants.HUMIDITY;
            case "finedust":
            case "finedustlevel":
            case "finedustlevels":
                return SimConstants.FINE_DUST;
            case "cloudiness":
            case "clouds":
                return SimConstants.CLOUDINESS;
            case "windspeed":
            case "wind":
                return SimConstants.WINDSPEED;
            default:
                return -1;
        }
    }

    // --------------------------------------------------------- Log output
    public static void logMonth(Location location, MonthRecord record) {
        location.getLogInformation().addMonth(record);
    }

    public static void logYear(Location location, int year, double climateCoefficient, YearBudget budget) {
        location.getLogInformation().addYear(year, climateCoefficient, budget);
    }
}
