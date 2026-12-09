/**
 * Dhananjay Sharma
 * BackCheck is like class Check but without type parameter
 * Invariant: count can never be negative
 * History constraint: count never decreases
 */

public class BackCheck implements Store<BackCheck, Set<BackCheck>> {
    private static final class Entry {
        private final BackCheck key;
        private Set<BackCheck> value;
        private final Entry next;
        private Entry(BackCheck key, Set<BackCheck> value, Entry next){
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }
    private long count;
    private Entry entries;
    // Precondition: none
    // Postcondition: it creates a Backcheck object with count 0 and nothing stored in it.
    public BackCheck(){
        this.count =0;
        this.entries = null;
    }
    // Precondition: k cant be null and v maybe null
    // Postcondition: creates a BackCheck object with count 0 in which v is stored for k
    public BackCheck(BackCheck k, Set<BackCheck> v ){
        this.count = 0;
        this.entries = new Entry(k, v, null);
    }
    // Precondition: none
    // Postcondition: returns the entry whose key k (compared with ==) or null if there is nothing stored
    private Entry findEntry(BackCheck k){
        Entry current = entries;
        while (current != null) {
            if (current.key == k) {
                return current;
            }
            current = current.next;
        } return null;
    }
    // Precondition: none
    // Postcondition: it increases the count by 1 million and increase the count of k by 1.
    // then returns the value stored for k (compared with ==) or null if nothing is stored for k
    @Override
    public Set<BackCheck> stored(BackCheck k){
        this.count += 1_000_000;
        if (k != null) {
            k.count += 1;
        }
        Entry found = findEntry(k);
        if (found !=null){
            return found.value;
        } return null;
    }
    // Precondition : k cant be null but v maybe null
    // Postcondition: after store call stored k return v. For every key x not equal k, stored x remains unchanged
    @Override
    public void store(BackCheck k, Set<BackCheck> v){
        if (k== null) {
            return;
        }
        Entry found = findEntry(k);
        if (found != null) {
            found.value = v;
        } else {
            this.entries = new Entry(k, v,this.entries);
        }
    }
    // Precondition: none
    // Postcondition: returns the count as text
    @Override
    public String toString(){
        return Long.toString(this.count);
    }
}
