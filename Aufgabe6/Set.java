@Responsible(Responsible.VISHWAS)
@Invariant({
        "No element is null.",
        "No two elements are identical (compared with ==).",
        "size() equals the number of elements returned by a new iterator."
})
@HistoryConstraint({
        "Elements are never removed, so size() never decreases.",
        "The relative order of the elements never changes."
})
@AIUse(
        person = Responsible.VISHWAS,
        tool = "Claude Code (model: Claude Opus 5.5)",
        purpose = "To add the logic inside `add`",
        prompt = """
        I want to write the logic of adding the node in the set, the logic goes like this :
        if the first node is null, assign the new element to 'first'
        or else, add the new element in 'last.next'
        then move the pointer of 'last' to the newly added 'node'
        then increase the size by 1.
        The check of 'if element is null or if the element is already in the set' is already done, so you only need to add the logic I told you, and nothing else, and no comments.
        """
)
public class Set {
    private Node first;
    private Node last;
    private int size;

    @Postcondition("The set is empty.")
    public Set() {
    }

    @Postcondition({
            "If element is neither null nor already in the set, it has been added as the last element.",
            "Otherwise the set is unchanged."
    })
    public void add(Object element) {
        if (element == null || contains(element)) {
            return;
        }
        Node node = new Node(element);
        if (first == null) {
            first = node;
        } else {
            last.next = node;
        }
        last = node;
        size++;
    }

    @Postcondition("Returns the number of elements in the set.")
    public int size() {
        return size;
    }

    @Postcondition("Returns a new iterator over all elements in the order in which they were added.")
    public Iter iterator() {
        return new Iter(first);
    }

    @Postcondition("Returns true if and only if an element identical to the given one is in the set.")
    private boolean contains(Object element) {
        Iter iter = iterator();
        while (iter.hasNext()) {
            if (iter.next() == element) {
                return true;
            }
        }
        return false;
    }

    @Responsible(Responsible.VISHWAS)
    @Invariant("element is not null.")
    private static class Node {
        private final Object element;
        private Node next;

        @Precondition("element is not null.")
        @Postcondition("The node contains element and has no successor.")
        private Node(Object element) {
            this.element = element;
        }
    }

    @Responsible(Responsible.VISHWAS)
    @HistoryConstraint("Each element is returned at most once by next().")
    public static class Iter {
        private Node current;

        @Postcondition("The iteration starts at the given node; it is empty if start is null.")
        private Iter(Node start) {
            current = start;
        }

        @Postcondition("Returns true if and only if next() would return an element.")
        public boolean hasNext() {
            return current != null;
        }

        @Postcondition("Returns the next element and advances, or returns null if there is none.")
        public Object next() {
            if (current == null) {
                return null;
            }
            Object element = current.element;
            current = current.next;
            return element;
        }
    }
}
