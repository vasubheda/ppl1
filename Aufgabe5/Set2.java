import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * Implementation of Set2I with two singly linked lists, one for the entries and one for the keys.
 */
public class Set2<D extends Store<? super K, ? extends E>, K, E> implements Set2I<D, K, E> {

    private Node<D> entries;   // first node of the entry list, null if empty
    private Node<K> keys;      // first node of the key list, null if empty

    // which entries an EntryIter returns
    private static final int ALL = 0;
    private static final int STORED = 1;
    private static final int NOT_STORED = 2;
    private static final int STORED_FOR_EVERY_KEY = 3;

    public void add(D d) {
        if (!contains(entries, d)) {
            entries= new Node<D>(d, entries);
        }
    }

    public void add2(K k) {
        if (!contains(keys, k)) {
            keys = new Node<K>(k, keys);
        }
    }

    public Iterator<D> iteratorAll() {
        return new EntryIter(ALL, null);
    }

    public Iterator<D> iterator(K k) {
        return new EntryIter(STORED, k);
    }

    public Iterator<D> iteratorNull(K k) {
        return new EntryIter(NOT_STORED, k);
    }

    public Iterator<D> iterator() {
        return new EntryIter(STORED_FOR_EVERY_KEY, null);
    }

    public Iterator<K> second() {
        return new KeyIter();
    }

    /**
     * Postcondition: returns true if d.stored(k) != null for every key k.
     */
    private boolean storedForEveryKey(D d) {
        for (Node<K> n = keys; n != null; n = n.next) {
            if (d.stored(n.elem) == null) {
                return false;
            }
        }
        return true;
    }

    public String toString() {
        return "entries: " + text(entries) + ", keys:" + text(keys);
    }

    /** Node of a singly linked list. */
    private static class Node<T> {
        private final T elem;
        private Node<T> next;

        private Node(T elem, Node<T> next) {
            this.elem = elem;
            this.next =next;
        }
    }

    /**
     * Postcondition: returns true if x is contained in the list starting at n
     */
    private static <T> boolean contains(Node<T> n, T x) {
        for (; n != null; n = n.next) {
            if (n.elem == x) {
                return true;
            }
        }
        return false;
    }

    /**
     * Precondition: target is a node of the list starting at head.
     * Postcondition: target is removed from the list. Returns the first node of the resulting list.
     */
    private static <T> Node<T> unlink(Node<T> head, Node<T> target) {
        if (head == target) {
            return head.next;
        }
        for (Node<T> n = head; n.next != null; n = n.next) {
            if (n.next == target) {
                n.next = target.next;
                break;
            }
        }
        return head;
    }

    /**
     * Postcondition: returns the elements of the list starting at n as text
     */
    private static <T> String text(Node<T> n) {
        String s = "[";
        for (; n != null; n = n.next) {
            s += n.elem;
            if (n.next != null) {
                s += ", ";
            }
        }
        return s + "]";
    }

    /**
     * Iterator over the entries of the kind given in the constructor.
     */
    private class EntryIter implements Iterator<D> {
        private final int kind;
        private final K key;
        private Node<D> pos;    // node returned by the next call of next()  if empty -> null
        private Node<D> last;   // node last returned by next() if remove() not allowed --> null

        private EntryIter(int kind, K key) {
            this.kind = kind;
            this.key = key;
            this.pos = skip(entries);
        }

        /**
         * Postcondition: returns true if d belongs to the entries this iterator returns.
         */
        private boolean accept(D d) {
            if (kind == STORED) {
                return d.stored(key) != null;
            }
            if (kind == NOT_STORED) {
                return d.stored(key) == null;
            }
            if (kind == STORED_FOR_EVERY_KEY) {
                return storedForEveryKey(d);
            }
            return true;
        }

        /**
         * Postcondition: returns the first node starting at n whose entry is accepted null if there is none.
         */
        private Node<D> skip(Node<D> n) {
            while (n != null && !accept(n.elem)) {
                n = n.next;
            }
            return n;
        }

        public boolean hasNext() {
            return pos != null;
        }

        public D next() {
            if (pos == null) {
                throw new NoSuchElementException();
            }
            last = pos;
            pos = skip(pos.next);
            return last.elem;
        }

        public void remove() {
            if (last == null) {
                throw new IllegalStateException();
            }
            entries = unlink(entries, last);
            last = null;
        }
    }

    /** Iterator over all keys. */
    private class KeyIter implements Iterator<K> {
        private Node<K> pos = keys;
        private Node<K> last;

        public boolean hasNext() {
            return pos != null;
        }

        public K next() {
            if (pos == null) {
                throw new NoSuchElementException();
            }
            last = pos;
            pos = pos.next;
            return last.elem;
        }

        public void remove() {
            if (last ==null) {
                throw new IllegalStateException();
            }
            keys = unlink(keys, last);
            last = null;
        }
    }
}
