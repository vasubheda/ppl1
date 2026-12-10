/**
 * Part : Vishwas
 * This is a measure with worldwide effects.
 *
 * Invariant: duration() != null.
 * Invariant Inherited: description != null (Action).
 * Server-History-Constraint: duration() constant.
 * Server-History-Constraint Inherited: description constant (Action).
 * Client-History-Constraint: none.
 */
public class Global<K> extends Action<K> {

    private final String duration;

    // Precondition: description != null, duration != null.
    // Postcondition: creates a global measure with nothing stored in it.
    public Global(String description, String duration) {
        super(description);
        this.duration = duration;
    }

    // Precondition: none.
    // Postcondition: returns the period in which the measure is globally effective, result != null.
    public String duration() {
        return duration;
    }

    // Precondition: none.
    // Postcondition: returns the description of the measure with its duration.
    @Override
    public String toString() {
        return super.toString() + " (global, " + duration + ")";
    }
}
