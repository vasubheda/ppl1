/**
 * Part : Vishwas
 * This is a measure whose effects are limited to a local area.
 *
 * Invariant: area() >= 0.
 * Invariant Inherited: description != null (Action).
 * Server-History-Constraint: area() constant.
 * Server-History-Constraint Inherited: description constant (Action).
 * Client-History-Constraint: none.
 */
public class Local<K> extends Action<K> {

    private final double area;

    // Precondition: description != null, area >= 0.
    // Postcondition: creates a local measure with nothing stored in it.
    public Local(String description, double area) {
        super(description);
        this.area = area;
    }

    // Precondition: none.
    // Postcondition: returns the size of the area in m2 in which the measure takes effect, result >= 0.
    public double area() {
        return area;
    }

    // Precondition: none.
    // Postcondition: returns the description of the measure with its area.
    @Override
    public String toString() {
        return super.toString() + " (local, " + area + " m2)";
    }
}
