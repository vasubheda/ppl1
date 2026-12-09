import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Dhananjay Sharma
 * Set represents a set of elements of type D as a list in which insertion order stays visible.
 * New elements are add at the front and older elements are moved towards the back.
 * @param <D> the type of elements in the set
 */

// Invariant: elements are kept in insertion order, the most recent element added at the front, no element appears twice
// in the list (compared with ==)
// History constraint:  plus and minus do not modify this, they return a new Set if d is added or removed otherwise they return this itself.
public class Set<D> implements Entity<D, Set<D>>, Iterable<D> {

    private static final class Node<T> {
        private final T value;
        private final Node<T> next;

        private Node(T value, Node<T> next) {
            this.value = value;
            this.next = next;
        }
    }
    private final Node<D> head;
    public Set() {
        this.head = null;
    }
    private Set(Node<D> head) {
        this.head = head;
    }
    private boolean containsIdentical(D target) {
        Node<D> current = head;
        while (current != null) {
            if (current.value== target) {
                return true;
            }
            current = current.next;
        }
        return false;
    }
    private static <T> Node<T> removeIdenticalNode(Node<T> list, T target) {
        if (list== null) {
            return null;
        }
        if (list.value == target) {
            return list.next;
        }
        return new Node<T>(list.value, removeIdenticalNode(list.next, target));
    }

    // Precondition: nothing
    // Postcondition: if d is not already in the list (compared with ==) then return a new Set with d at the front,
    // otherwise returns this unchanged itself
    @Override
    public Set<D> plus(D d) {
        if (containsIdentical(d)) {
            return this;
        }
        return new Set<D>(new Node<D>(d, this.head));
    }

    // Precondition: none
    // Postcondition: if d is in the list(compared with ==), then returns a new Set without d and keeping the order of other
    // of elements unchanged, otherwise returns this unchanged
    @Override
    public Set<D> minus(D d) {
        if (!containsIdentical(d)) {
            return this;
        }
        return new Set<D>(removeIdenticalNode(this.head,d));
    }

    // Precondition: none
    // Postcondition: iterates from front to back over the list, remove is not supported because Set never changes
    @Override
    public Iterator<D> iterator() {
        return new Iterator<D>() {
            private Node<D> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }
            @Override
            public D next() {
                if (current ==null) {
                    throw new NoSuchElementException();
                }
                D val =current.value;
                current = current.next;
                return val;
            }
        };
    }
    // Precondition: none
    // Postcondition: returns the elements from front to back as text
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Set[");
        Node<D> current = head;
        boolean first = true;
        while (current != null) {
            if (!first) {
                sb.append(", ");
            }
            sb.append(current.value);
            first = false;
            current =current.next;
        }
        sb.append("]");
        return sb.toString();
    }
}