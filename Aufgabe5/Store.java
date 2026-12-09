/**
 * Dhananjay Sharma
 * Store is interface that the associates keys K with values V.
 * Keys are match by identity == and not by equals. Keys must not be null
 * while values can be null.
 * @param <K> type of the keys
 * @param <V> type of the values
 */


public interface Store<K, V> {
    // Precondition: k cant be null and v can be null.
    // Postcondition: after this call stored k returns v, for every other key x not equal k stored x stays unchanged.
    void store(K k, V v);

    // Postcondition: returns exactly the value stored for key k and compared by == or null if nothing is stored for k
    // stored only depends on what is stored in this and k
    V stored(K k);
}