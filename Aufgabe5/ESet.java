import java.util.Iterator;

/**
 * Part : Vishwas
 * This is a Set2 whose values are Entities, so every entry d can be combined with (plus) or removed from (minus)
 * its own values. D stores exactly E (not only a subtype), because plus/minus write the result back with d.store.
 *
 * Invariant Inherited: all of Set2.
 * Server-History-Constraint: plus() and minus() never change the entries or keys of the container.
 * Client-History-Constraint: none.
 */
public class ESet<D extends Store<? super K, E>, K, E extends Entity<? super D, ? extends E>> extends Set2<D, K, E> {

    // Precondition: none.
    // Postcondition: for every k from second() and every d from iterator(k), d.stored(k) is replaced by
    // d.stored(k).plus(d). All other values stay unchanged.
    public void plus() {
        Iterator<K> keys = second();
        while (keys.hasNext()) {
            K k = keys.next();
            Iterator<D> it = iterator(k);
            while (it.hasNext()) {
                D d = it.next();
                d.store(k, d.stored(k).plus(d));
            }
        }
    }

    // Precondition: none.
    // Postcondition: for every k from second() and every d from iterator(k), d.stored(k) is replaced by
    // d.stored(k).minus(d). All other values stay unchanged.
    public void minus() {
        Iterator<K> keys = second();
        while (keys.hasNext()) {
            K k = keys.next();
            Iterator<D> it = iterator(k);
            while (it.hasNext()) {
                D d = it.next();
                d.store(k, d.stored(k).minus(d));
            }
        }
    }

    // Precondition: none.
    // Postcondition: returns the entries and keys as text.
    @Override
    public String toString() {
        return "ESet: " + super.toString();
    }
}
