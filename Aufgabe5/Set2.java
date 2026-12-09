import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Implementation of Set2I using two private linked lists, one for the entries (add) and one for the keys (add2).
 * All helper classes are private, so nothing beyond the methods of Set2I is visible from outside.
 */
public class Set2<D extends Store<? super K, ? extends E>, K, E> implements Set2I<D, K, E> {

    private final Chain<D> entries = new Chain<D>();
    private final Chain<K> keys = new Chain<K>();

    public void add(D d) {
        entries.add(d);
    }

    public void add2(K k) {
        keys.add(k);
    }

    public Iterator<D> iteratorAll() {
        return entries.iterator(d -> true);
    }

    public Iterator<D> iterator(K k) {
        return entries.iterator(d -> d.stored(k) != null);
    }

    public Iterator<D> iteratorNull(K k) {
        return entries.iterator(d -> d.stored(k) == null);
    }

    public Iterator<D> iterator() {
        return entries.iterator(this::storedForAllKeys);
    }

    public Iterator<K> second() {
        return keys.iterator(k -> true);
    }

    /**
     * true if d.stored(k) != null for every key k inserted with add2.
     */

    private boolean storedForAllKeys(D d) {
        for (Node<K> n = keys.head; n != null; n = n.next) {
            if (d.stored(n.elem) == null) {
                return false;
            }
        }
        return true;
    }

    public String toString() {
        return "entries " + entries + ", keys " + keys;
    }

    /**
     * decides whether an element is returned by an iterator.
     */

    private interface Filter<T> {
        boolean test(T t);
    }

    private static final class Node<T> {
        private final T elem;
        private Node<T> next;

        private Node(T elem, Node<T> next) {
            this.elem = elem;
            this.next = next;
        }
    }

    /**
     * singly linked list without duplicates compared by identity.
     */

    private static final class Chain<T> {
        private Node<T> head;

        private void add(T x) {
            for (Node<T> n = head; n != null; n = n.next) {
                if (n.elem == x) {
                    return;
                }
            }
            head = new Node<T>(x, head);
        }

        private void unlink(Node<T> target) {
            if (head == target) {
                head = head.next;
                return;
            }
            for (Node<T> n = head; n != null; n = n.next) {
                if (n.next == target) {
                    n.next = target.next;
                    return;
                }
            }
        }

        private Iterator<T> iterator(Filter<? super T> filter) {
            return new FilterIterator<T>(this, filter);
        }

        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (Node<T> n = head; n != null; n = n.next) {
                sb.append(n.elem).append(n.next != null ? ", " : "");
            }
            return sb.append("]").toString();
        }
    }

    /**
     * returns only the elements accepted by the filter; remove() unlinks the last returned one.
     */
    private static final class FilterIterator<T> implements Iterator<T> {
        private final Chain<T> chain;
        private final Filter<? super T> filter;
        private Node<T> next;   // next accepted node, null if there is none
        private Node<T> last;   // node last returned by next(), null if remove is not allowed

        private FilterIterator(Chain<T> chain, Filter<? super T> filter) {
            this.chain = chain;
            this.filter = filter;
            this.next = skip(chain.head);
        }

        private Node<T> skip(Node<T> n) {
            while (n != null && !filter.test(n.elem)) {
                n = n.next;
            }
            return n;
        }

        public boolean hasNext() {
            return next != null;
        }

        public T next() {
            if (next == null) {
                throw new NoSuchElementException();
            }
            last = next;
            next = skip(next.next);
            return last.elem;
        }

        public void remove() {
            if (last == null) {
                throw new IllegalStateException();
            }
            chain.unlink(last);
            last = null;
        }
    }
}