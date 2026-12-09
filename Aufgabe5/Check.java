/**
 * Dhananjay Sharma
 * Check is a class whose objects count calls of stored while testing
 * key is always a check object
 * @param <V> type of the stored value
 *
 * Invariant: count is never -ve
 * History constraint: count never decreases
 */

public class Check<V> implements Store<Check<V>, V> {
    private static final class Entry<K, T> {
        private final K key;
        private T value;
        private final Entry<K, T> next;
        private Entry(K key, T value, Entry<K, T> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }
    private long count;
    private Entry<Check<V>, V> entries;
    // Precondition: none
    // Postcondition: creates a check object with count 0 and nothing stored in it
    public Check(){
        this.count = 0;
        this.entries = null;
    }
    // Precondition: k cant be null while v maybe null
    // Postcondition: creates a check object with count 0 in which v is stored for k
    public Check(Check<V> k, V v) {
        this.count = 0;
        this.entries = new Entry<Check<V>, V>(k, v, null);
    }
    // Precondition: none
    // Postcondition: returns the entry whose key k(compared with ==) or null if there is nothing
    private Entry<Check<V>, V> findEntry(Check<V> k) {
        Entry<Check<V>, V> current = entries;
        while (current != null) {
            if (current.key == k) {
                return current;
            }
            current = current.next;
        }
        return null;
    }
    // Precondition: none
    // Postcondition: it increases the count by 1 million and increase the count of k by 1.
    // then returns the value stored for k(compared with ==) or null if nothing is stored for k
    @Override
    public V stored(Check<V> k) {
        this.count += 1_000_000;
        if (k != null) {
            k.count += 1;
        }
        Entry<Check<V>, V> found = findEntry(k);
        if (found != null) {
            return found.value;
        }
        return null;
    }
    // Precondition : k cant be null but v maybe null
    // Postcondition: after store call stored k return v. For every key x not equal k, stored x remains unchanged
    @Override
    public void store(Check<V> k, V v) {
        if (k == null) {
            return;
        }
        Entry<Check<V>, V> found = findEntry(k);
        if (found != null) {
            found.value = v;
        } else {
            this.entries = new Entry<Check<V>, V>(k, v, this.entries);
        }
    }
    // Precondition: none
    // Postcondition: returns the count as text
    @Override
    public String toString() {
        return Long.toString(this.count);
    }
}