import java.util.Iterator;

/**
 * Container with entries of type D inserted with add and keys of type K inserted with add2.
 * Every entry d is a Store, so d.stored(k) can be called for every key k and returns an E or null.
 *
 * Invariant: an object is contained at most once as entry and at most once as key
 * History constraint: entries and keys are only removed through remove() of an iterator.
 * All iterators return their elements in any order. remove() removes the element last returned by next() from the container
 */
public interface Set2I<D extends Store<? super K, ? extends E>, K, E> extends Iterable<D> {

    /**
     * Precondition:d != null
     * Postcondition: d is contained as entry nothing changes if d already in
     */
    void add(D d);

    /**
     * Precondition: k != null.
     * Postcondition: k is contained as key nothing changes if k already in
     */
    void add2(K k);

    /**
     * Postcondition: returns an iterator over all entries.
     */
    Iterator<D> iteratorAll();

    /**
     * Precondition: k != null.
     * Postcondition: returns an iterator over all entries d with d.stored(k) != null
     */
    Iterator<D> iterator(K k);

    /**
     * Precondition: k != null.
     * Postcondition: returns an iterator over all entries d with d.stored(k) == null
     */
    Iterator<D> iteratorNull(K k);

    /**
     * Postcondition: returns an iterator over all entries d with d.stored(k) != null for every key k.
     * If there are no keys, it returns all entries.
     */
    Iterator<D> iterator();

    /**
     * Postcondition: returns an iterator over all keys.
     */
    Iterator<K> second();
}
