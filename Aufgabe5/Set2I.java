import java.util.Iterator;

/**
 * A container with two kinds of entries: entries of type D inserted with add and keys of type K inserted with add2.
 * Every entry d is a Store, so that d.stored(k) can be called for every key k and returns an E or null.
 * Entries and keys are compared by identity (==), never by equals.
 * Every iterator supports remove(): it removes the entry last returned by next() from this container.
 */

public interface Set2I<D extends Store<? super K, ? extends E>, K, E> extends Iterable<D> {

    /**
     * Inserts d unless an identical d was already inserted with add.
     */

    void add(D d);

    /**
     * Inserts k unless an identical k was already inserted with add2.
     */

    void add2(K k);

    /**
     * Iterates in any order over all entries inserted with add.
     */

    Iterator<D> iteratorAll();

    /**
     * Iterates in any order over all entries d inserted with add with d.stored(k) != null.
     */

    Iterator<D> iterator(K k);

    /**
     * Iterates in any order over all entries d inserted with add with d.stored(k) == null.
     */

    Iterator<D> iteratorNull(K k);

    /**
     * Iterates in any order over all entries d inserted with add with d.stored(k) != null for every key k inserted with add2 and if there is no key all entries.
     */

    Iterator<D> iterator();

    /**
     * Iterates in any order over all keys inserted with add2.
     */

    Iterator<K> second();
}
