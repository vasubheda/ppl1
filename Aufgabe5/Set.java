import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Set represents a set of elements of type D as a list in which insertion order stays visible.
 * New elements are add at the front and older elements are moved towards the back.
 * @param <D> the type of elements in the set
 */

// Invariant: elements are kept in insertion order, front to back
// plus and minus do not mutate this, returning a new Set when changed.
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

    // Adds d as the first list entry if d is not already present identically (==).
    // Otherwise returns this unchanged
    @Override
    public Set<D> plus(D d) {
        if (containsIdentical(d)) {
            return this;
        }
        return new Set<D>(new Node<D>(d, this.head));
    }

    // Removes d if present identically (==), keeping the order of remaining elements.
    // Otherwise returns this unchanged
    @Override
    public Set<D> minus(D d) {
        if (!containsIdentical(d)) {
            return this;
        }
        return new Set<D>(removeIdenticalNode(this.head, d));
    }

    // Iterates from front to back over the list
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
            current = current.next;
        }
        sb.append("]");
        return sb.toString();
    }
}