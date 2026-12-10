/**
 * Part : Vishwas
 * This is a measure (e.g. "Plant a tree"). For every criterion K it can store a set of further measures.
 *
 * Invariant: description != null, a key occurs at most once (compared with ==).
 * Server-History-Constraint: description constant.
 * Client-History-Constraint: none.
 */
public class Action<K> implements Store<K, Set<Action<K>>> {

    // one key with its value, linked to the next one
    private static final class Entry<T> {
        private final T key;
        private Set<Action<T>> value;
        private final Entry<T> next;

        private Entry(T key, Set<Action<T>> value, Entry<T> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private final String description;
    private Entry<K> entries;

    // Precondition: description != null.
    // Postcondition: creates a measure with nothing stored in it.
    public Action(String description) {
        this.description = description;
    }

    // returns the entry whose key is identical to k, or null
    private Entry<K> findEntry(K k) {
        for (Entry<K> e = entries; e != null; e = e.next) {
            if (e.key == k) {
                return e;
            }
        }
        return null;
    }

    // Precondition: none.
    // Postcondition: returns the value stored under a key identical to k, or null. this and k stay unchanged.
    @Override
    public Set<Action<K>> stored(K k) {
        Entry<K> found = findEntry(k);
        return found == null ? null : found.value;
    }

    // Precondition: k != null, v may be null.
    // Postcondition: stored(k) returns v, stored(x) for every x != k stays unchanged.
    @Override
    public void store(K k, Set<Action<K>> v) {
        if (k == null) {
            return;
        }
        Entry<K> found = findEntry(k);
        if (found != null) {
            found.value = v;
        } else {
            entries = new Entry<K>(k, v, entries);
        }
    }

    // Precondition: none.
    // Postcondition: returns the description of the measure.
    @Override
    public String toString() {
        return description;
    }
}
