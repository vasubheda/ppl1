/*
    NOTE:
    Arbeitaufteilung:
    Simon:  Store, Entity, Set, Check, BackCheck
    Vishwas: Set2I, Set2, Test.java
    Jay: Action, Local, Global, ESet

    Simon Hahn Use of Ai:
        #TODO

    Vishwas Vikram Bheda Use of Ai:
        #TODO

    Dhananjay Sharma Use of Ai: Used Claude:
        #TODO
*/

/*
    Sub-Type Relationships (with Counterexamples):
    ESet is Subtype of Set2:
    Set2 is NOT Subtype of ESet:
    Set is NOT Subtype of Set2:
    Set2 is NOT Subtype of Set:
    Set is NOT Subtype of ESet:
    ESet is NOT Subtype of Set:
    Check is NOT Subtype of BackCheck:
    BackCheck is NOT Subtype of Check:
*/

import java.util.Iterator;

public class Test {

    public static void main(String[] args) {
    }

    /**
     * inserts every element of source into target with add.
     */

    private static <T> void addAll(Set2I<? super T, ?, ?> target, Iterable<? extends T> source) {
        Iterator<? extends T> it = source.iterator();
        while (it.hasNext()) {
            target.add(it.next());
        }
    }

    /**
     * inserts every element of source into target with add2
     */
    private static <T> void addAll2(Set2I<?, ? super T, ?> target, Iterable<? extends T> source) {
        Iterator<? extends T> it = source.iterator();
        while (it.hasNext()) {
            target.add2(it.next());
        }
    }

    private static int count(Iterator<?> it) {
        int n = 0;
        while (it.hasNext()) {
            it.next();
            n++;
        }
        return n;
    }

    private static String list(Iterator<?> it) {
        StringBuilder sb = new StringBuilder("[");
        while (it.hasNext()) {
            sb.append(it.next()).append(it.hasNext() ? ", " : "");
        }
        return sb.append("]").toString();
    }

    private static void check(String what, boolean ok) {
        System.out.println((ok ? "  OK    " : "  FAIL  ") + what);
    }
}