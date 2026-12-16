/*
    NOTE:
    Arbeitaufteilung:
    Dhananjay:  Store, Entity, Set, Check, BackCheck
    Simon: Set2I, Set2, Test.java
    Vishwas: Action, Local, Global, ESet, Justifications (ESet/Set2, Set/ESet, Set/Set2, Check/BackCheck)

    Simon Hahn Use of AI tools (Claude):
        Purpose: The AI was used to understand the assignment and the concepts
        required for it. The process was as follows:

        1. Understanding the assignment:
           I asked the AI how the assignment is meant to be solved in general,
           i.e. which interfaces and classes are required and how they relate
           to each other.

        2. Planning the division of work:
           Together with the AI, I discussed how the assignment could be split
           reasonably among three group members. The final division (see above)
           was decided by the group.

        3. Step-by-step explanation of the approach:
           The AI explained the order in which to proceed: first create all
           interfaces and classes with type parameters and method signatures,
           then define suitable bounds on the type parameters, then introduce
           wildcards, and finally implement the methods (including our own
           containers and iterators) and test them.

        4. Explanation of generics / type parameters:
           I had the AI explain how generic types work in Java (type parameters,
           type parameter substitution, bounded type parameters such as
           <T extends ...>, invariance of generic types, i.e. List<Sub> is not
           a subtype of List<Super>). The AI created its own practice examples,
           unrelated to the assignment itself, and worked through them with me.

        5. Explanation of wildcards:
           The AI explained what wildcards are (?, ? extends T, ? super T),
           what they mean and when to use which one (reading vs. writing access,
           more flexibility with subtype relationships). Again, the AI provided
           practice examples unrelated to the assignment.

           AI was NOT used to generate the Code or the Comments

           Note: This summary of the AI usage was itself written by AI
           (Claude, Anthropic) and afterwards proofread by me.

    Vishwas Vikram Bheda Use of Ai:
        I used AI (Claude) for these reasons:
        1. I translated the assignment to English.
        2. Also to understand and learn the terminology and concepts of genericity: bounded type parameters, wildcards (? extends / ? super) and why raw types and casts are prohibited.
        3. Provided it the slides to understand when to use ? super vs ? extends (e.g. Store<? super K, E>).
        4. Clarified the meaning of "identical" in Store (footnote 1): keys are compared with == and not equals, which is why Action looks up keys with == (Action.findEntry).
        5. I used AI to write small pieces of code (never more than 10 lines at once). The logic was mine, I described what each piece should do and checked and adapted the result.
           Lines: Action.java:34-41
           Code: findEntry(k)
           My logic that I told AI: walk my own linked list (no predefined containers allowed) and return the entry whose key is identical (==) to k, or null.
           Lines: Action.java:55-63
           Code: body of store(k, v)
           My logic that I told AI: ignore k == null, overwrite the value if the key already exists, otherwise add a new entry at the front, so stored(x) for other keys is not affected.
           Lines: ESet.java:18-26
           Code: body of plus()
           My logic that I told AI: for every k from second() and every d from iterator(k), do
           d.store(k, d.stored(k).plus(d)). minus() (ESet.java:33-41) is my copy of it with minus.

        AI was NOT used to design the approach, the class structure, the type parameter bounds,
        the assertions (contracts) or the subtype decisions.

    Dhananjay Sharma Use of Ai: Used Claude:

        1. Translating the assignment and Skriptum to English.
        Used to understand the task, and learn concepts from Skriptum
        and those concepts that are required for solving this assignment in the Claude conversation mode.

        2. Small code fixes(compile error) in the Check and BackCheck, specifically in stored method.

        3. AI is used in Set.java, in toString method specifically in while loop block.
           AI used in containsIdentical and removeIdenticalNode, specifically for while loop and if check. Logic is mine,
           including idea of building a new list without changing the old one, is mine.
           81-91 lines is AI used, inner class and the iterator() method I wrote myself.

        4. Suggestion in code by AI, mechanical part, like long instead of int for count field, that can prevent overflow
        at runtime.

        AI was not used for design decision, commenting, assertions and code block of more than 10 lines.
*/

/*
    Sub-Type Relationships (with Counterexamples):
    ESet is Subtype of Set2:
        Cause: ESet<D, K, E> extends Set2<D, K, E> and only adds plus() and minus(), everything else is inherited.
        plus()/minus() only replace values inside the entries (any client can do that with d.store), never entries
        or keys, so all Set2 assertions still hold.
        Example: ESet a is used as Set2 (eAsSet2 = a), the same checkSet2 assertions hold as for a normal Set2.
    Set2 is NOT Subtype of ESet:
        Cause: Set2 has no plus() and minus(), and Set2 allows E that is no Entity.
        Counterexample: Set2<Check<Integer>, Check<Integer>, Integer> is required, Integer is no Entity.
    Set is NOT Subtype of Set2:
        Cause: Set is a list of elements, it has no entries and keys, so no add, add2, second() or iterator(k).
        Set2 needs entries that are a Store, the elements of a Set can be anything.
        Counterexample: Set<String> is required (in Check<Set<String>>), String is no Store, so there is no Set2 for it.
    Set2 is NOT Subtype of Set:
        Cause: Set2 is no Entity, it has no plus(d)/minus(d) that return a new Set. Set never changes after it is
        created, Set2 does. Set's iterator goes over all elements front to back, Set2's iterator() only over entries
        with values for all keys, in any order.
        Counterexample: after s2.add(x) the same Set2 s2 has one more entry, a Set s can never get one more element.
    Set is NOT Subtype of ESet:
        Cause: Set is a list of elements, it has no entries and keys, so no add, add2, second() or iterator(k).
        Counterexample: a Set<String> has no add2(k), so it cannot be used where an ESet is expected.
    ESet is NOT Subtype of Set:
        Cause: ESet is no Entity. Set never changes after it is created (plus(d)/minus(d) return a new Set),
        ESet changes like Set2.
        Counterexample: after e.add(x) the same ESet e has one more entry, a Set s can never get one more element.
    Check is NOT Subtype of BackCheck:
        Cause: Check<V> is a Store<Check<V>, V>, BackCheck is a Store<BackCheck, Set<BackCheck>>. Check would have
        to be Store twice with different type arguments, Java does not allow that. Check's V can be anything,
        BackCheck's value is always a Set<BackCheck>.
        Counterexample: Check<String> is required, its stored(k) returns a String, not a Set<BackCheck>.
    BackCheck is NOT Subtype of Check:
        Cause: BackCheck extends Check<Set<BackCheck>> would make BackCheck a Store<Check<Set<BackCheck>>, ...>,
        but it has to be a Store<BackCheck, ...>, the same interface twice with different type arguments
        (compiler error: "Store cannot be inherited with different arguments").
        Counterexample: Check<Set<BackCheck>>.stored(k) accepts every Check<Set<BackCheck>> as key,
        BackCheck.stored(k) only a BackCheck.
*/

import java.util.Iterator;
import java.util.List;

public class Test {

    // keys are compared with ==, so the same String objects are used everywhere
    static final String HEAT = "heat";
    static final String RAIN = "rain";

    public static void main(String[] args) {

        // test data
        Action<String> tree = new Action<String>("plant tree");
        Action<String> blinds = new Action<String>("mount blinds");
        Local<String> park = new Local<String>("green park", 5000.0);
        Local<String> roof = new Local<String>("green roof", 300.0);
        Global<String> tax = new Global<String>("CO2 tax", "next 20 years");
        Global<String> moor = new Global<String>("rewet moors", "next 50 years");
        tree.store(HEAT, new Set<Action<String>>().plus(blinds));
        park.store(HEAT, new Set<Action<String>>().plus(tree));
        tax.store(RAIN, new Set<Action<String>>().plus(moor));

        Check<String> s1 = new Check<String>();
        Check<String> s2 = new Check<String>();
        s1.store(s1, "x");
        Set2<Check<String>, Check<String>, String> checkStr = new Set2<Check<String>, Check<String>, String>();
        addAll(checkStr, List.of(s1, s2));
        addAll2(checkStr, List.of(s1));
        System.out.println("Set2<Check<String>, ...>        " + checkStr);

        Check<Integer> i1 = new Check<Integer>();
        i1.store(i1, 1);
        Set2<Check<Integer>, Check<Integer>, Integer> checkInt = new Set2<Check<Integer>, Check<Integer>, Integer>();
        addAll(checkInt, List.of(i1));
        addAll2(checkInt, List.of(i1));
        System.out.println("Set2<Check<Integer>, ...>       " + checkInt);

        Check<Set<String>> t1 = new Check<Set<String>>();
        t1.store(t1, new Set<String>().plus("a"));
        Set2<Check<Set<String>>, Check<Set<String>>, Set<String>> checkSet =
                new Set2<Check<Set<String>>, Check<Set<String>>, Set<String>>();
        addAll(checkSet, List.of(t1));
        addAll2(checkSet, List.of(t1));
        System.out.println("Set2<Check<Set<String>>, ...>   " + checkSet);

        BackCheck b1 = new BackCheck();
        BackCheck b2 = new BackCheck();
        b1.store(b1, new Set<BackCheck>());
        Set2<BackCheck, BackCheck, Set<BackCheck>> back = new Set2<BackCheck, BackCheck, Set<BackCheck>>();
        addAll(back, List.of(b1, b2));
        addAll2(back, List.of(b1));
        System.out.println("Set2<BackCheck, ...>            " + back);


        Set2<Action<String>, String, Set<Action<String>>> actions = new Set2<Action<String>, String, Set<Action<String>>>();
        addAll(actions, List.of(tree, blinds, park, tax));
        addAll2(actions, List.of(HEAT, RAIN));
        System.out.println("Set2<Action<String>, ...>       " + actions);

        Set2<Local<String>, String, Set<Action<String>>> locals = new Set2<Local<String>, String, Set<Action<String>>>();
        addAll(locals, List.of(park, roof));
        addAll2(locals, List.of(HEAT));
        System.out.println("Set2<Loal<String>, ...>        " + locals);

        Set2<Global<String>, String, Set<Action<String>>> globals = new Set2<Global<String>, String, Set<Action<String>>>();
        addAll(globals, List.of(tax, moor));
        addAll2(globals, List.of(RAIN));
        System.out.println("Set2<Global<String>, ...>       " + globals);

        ESet<BackCheck, BackCheck, Set<BackCheck>> eBack = new ESet<BackCheck, BackCheck, Set<BackCheck>>();
        addAll(eBack, List.of(b1, b2));
        addAll2(eBack, List.of(b1));
        System.out.println("ESet<BackCheck, ...>            " + eBack);

        ESet<Action<String>, String, Set<Action<String>>> a = new ESet<Action<String>, String, Set<Action<String>>>();
        addAll(a, List.of(tree, blinds));
        addAll2(a, List.of(HEAT));
        System.out.println("ESet<Action<String>, ...>  a    " + a);

        ESet<Local<String>, String, Set<Action<String>>> b = new ESet<Local<String>, String, Set<Action<String>>>();
        addAll(b, List.of(park, roof));
        addAll2(b, List.of(HEAT));
        System.out.println("ESet<Local<String>, ...>   b    " + b);

        ESet<Global<String>, String, Set<Action<String>>> c = new ESet<Global<String>, String, Set<Action<String>>>();
        addAll(c, List.of(tax, moor));
        addAll2(c, List.of(RAIN));
        System.out.println("ESet<Global<String>, ...>  c    " + c);

        System.out.println();

        Iterator<Local<String>> itB = b.iteratorAll();
        while (itB.hasNext()) {
            Local<String> l = itB.next();
            System.out.println("from b: " + l + ", area " + l.area() + " m2");
            a.add(l);
        }
        Iterator<Global<String>> itC = c.iteratorAll();
        while (itC.hasNext()) {
            Global<String> g = itC.next();
            System.out.println("from c: " + g + ", effective " + g.duration());
            a.add(g);
        }
        System.out.println("a now: " + show(a.iteratorAll()));
        check("a has 2 + 2 + 2 = 6 entries", count(a.iteratorAll()) == 6);


        System.out.println();

        Set2<Action<String>, String, Set<Action<String>>> normal = new Set2<Action<String>, String, Set<Action<String>>>();
        addAll(normal, List.of(tree, blinds, park));
        addAll2(normal, List.of(HEAT));
        checkSet2("normal Set2:", normal, tree);
        Set2<Action<String>, String, Set<Action<String>>> eAsSet2 = a;   // ESet used where a Set2 is expected
        checkSet2("ESet a used as Set2:", eAsSet2, tree);

        System.out.println();

        System.out.println("-- iterators of a Set2 --");
        System.out.println("all entries:            " + show(actions.iteratorAll()));
        System.out.println("keys (second):          " + show(actions.second()));
        System.out.println("iterator(heat):         " + show(actions.iterator(HEAT)) + "   expected: plant tree, green park (any order)");
        System.out.println("iteratorNull(heat):     " + show(actions.iteratorNull(HEAT)) + "   expected: mount blinds, CO2 tax (any order)");
        System.out.println("iterator() heat AND rain: [" + show(actions.iterator()) + "]   expected: nothing");
        check("iterator(heat) gives 2", count(actions.iterator(HEAT)) == 2);
        check("iteratorNull(heat) gives 2", count(actions.iteratorNull(HEAT)) == 2);
        check("iterator() gives 0", count(actions.iterator()) == 0);


        removeFirst(actions.iterator(HEAT));
        check("remove via iterator(heat): 3 entries left", count(actions.iteratorAll()) == 3) ;
        removeFirst(actions.iteratorNull(HEAT));
        check("remove via iteratorNull(heat): 2 entries left", count(actions.iteratorAll()) == 2) ;
        removeFirst(actions.iteratorAll());
        check("remove via iteratorAll: 1 entry left", count(actions.iteratorAll()) == 1) ;
        removeFirst(actions.second());
        check("remove via second: 1 key left", count(actions.second()) == 1) ;
        addAll(actions, List.of(tree, blinds, park, tax));
        addAll2(actions, List.of(HEAT, RAIN));
        check("all put back in: 4 entries, 2 keys", count(actions.iteratorAll()) == 4 && count(actions.second()) == 2) ;
        addAll(actions, List.of(tree));
        check("adding tree again: still 4 entries", count(actions.iteratorAll()) == 4) ;

        Set2<Action<String>, String, Set<Action<String>>> onlyHeat = new Set2<Action<String>, String, Set<Action<String>>>();
        addAll(onlyHeat, List.of(tree, blinds));
        addAll2(onlyHeat, List.of(HEAT));
        removeFirst(onlyHeat.iterator());
        check("remove via iterator(): only blinds left", count(onlyHeat.iteratorAll()) == 1);

        System.out.println("-- Check counts calls of stored --");
        Check<String> k = new Check<String>();
        Check<String> e1 = new Check<String>();
        Check<String> e2 = new Check<String>();
        e1.store(k, "something");
        Set2<Check<String>, Check<String>, String> counted = new Set2<Check<String>, Check<String>, String>();
        addAll(counted, List.of(e1, e2));
        System.out.println("before: k=" + k + " e1=" + e1 + " e2=" + e2);
        count(counted.iterator(k));
        System.out.println("after iterator(k) once: k=" + k + " e1=" + e1 + " e2=" + e2
                + "   expected: k=2 e1=1000000 e2=1000000");
        check("stored called exactly once per entry",
                k.toString().equals("2") && e1.toString().equals("1000000") && e2.toString().equals("1000000"));

        System.out.println("-- BackCheck --");
        b1.store(b2, new Set<BackCheck>().plus(b1));
        System.out.println("b1.stored(b2): " + b1.stored(b2) + ", counters now b1=" + b1 + " b2=" + b2);

        System.out.println("-- ESet plus / minus --");
        System.out.println("tree under heat before plus: " + tree.stored(HEAT));
        a.plus();
        System.out.println("tree under heat after plus:  " + tree.stored(HEAT) + "   expected: tree itself added");
        check("plus put tree into its own set", contains(tree.stored(HEAT), tree));
        a.minus();
        System.out.println("tree under heat after minus: " + tree.stored(HEAT));
        check("minus took tree out again", !contains(tree.stored(HEAT), tree));

        System.out.println("-- Set --");
        Set<String> s = new Set<String>().plus("a").plus("b");
        Set<String> bigger = s.plus("c");
        System.out.println("s = " + s + ", s.plus(c) = " + bigger + ", that minus a = " + bigger.minus("a"));
        check("plus did not change s", count(s.iterator()) == 2);
        check("plus of something already in gives back the same object", s.plus("a") == s);
    }

    /**
     * Precondition: source contains no null.
     * Postcondition: all elements of source are inserted into s with add.
     */
    static <T> void addAll(Set2I<? super T, ?, ?> s, Iterable<? extends T> source) {
        Iterator<? extends T> it = source.iterator();
        while (it.hasNext()) {
            s.add(it.next());
        }
    }

    /**
     * Precondition: source contains no null.
     * Postcondition: all elements of source are inserted into s with add2.
     */
    static <T> void addAll2(Set2I<?, ? super T, ?> s, Iterable<? extends T> source) {
        Iterator<? extends T> it = source.iterator();
        while (it.hasNext()) {
            s.add2(it.next());
        }
    }

    /**
     * Precondition: inside is an entry of s.
     * Postcondition: the Set2 assertions are checked on s and the results are printed. s has the same entries as before.
     */
    static void checkSet2(String name, Set2<Action<String>, String, Set<Action<String>>> s, Action<String> inside) {
        System.out.println(name);
        int all = count(s.iteratorAll());

        s.add(inside);
        check("adding the same object again changes nothing", count(s.iteratorAll()) == all);

        check("iterator(heat) + iteratorNull(heat) = all entries",
                count(s.iterator(HEAT)) + count(s.iteratorNull(HEAT)) == all);

        boolean ok = true;
        Iterator<Action<String>> it = s.iterator(HEAT);
        while (it.hasNext()) {
            if (it.next().stored(HEAT) == null) {
                ok = false;
            }
        }
        check("iterator(heat) only gives entries with something stored under heat", ok);

        ok = true;
        it = s.iteratorNull(HEAT);
        while (it.hasNext()) {
            if (it.next().stored(HEAT) != null) {
                ok = false;
            }
        }
        check("iteratorNull(heat) only gives entries with nothing stored under heat", ok);

        it = s.iteratorAll();
        Action<String> removed = it.next();
        it.remove();
        check("remove() takes out exactly one entry", count(s.iteratorAll()) == all - 1);
        s.add(removed);
        check("removed entry can be added again", count(s.iteratorAll()) == all);
    }

    /**
     * Postcondition: prints "ok" or "WRONG" followed by what.
     */
    static void check(String what, boolean ok) {
        if (ok) {
            System.out.println("  ok:    " + what);
        } else {
            System.out.println("  WRONG: " + what);
        }
    }

    /**
     * Postcondition: returns the number of remaining elements of it
     */
    static int count(Iterator<?> it) {
        int n = 0;
        while (it.hasNext()) {
            it.next();
            n++;
        }
        return n;
    }

    /**
     * Postcondition: returns the  remaining elements of it as text, separated by ", "
     */
    static String show(Iterator<?> it) {
        String s = "";
        while (it.hasNext()) {
            s += it.next();
            if (it.hasNext()) {
                s += ", ";
            }
        }
        return s;
    }

    /**
     * Precondition: it has at least one element left.
     * Postcondition: the next element of it is removed from the underlying container.
     */
    static void removeFirst(Iterator<?> it) {
        it.next();
        it.remove();
    }

    /**
     * Postcondition: returns true if x is contained in set (identity).
     */
    static boolean contains(Set<Action<String>> set, Action<String> x) {
        for (Action<String> y : set) {
            if (y == x) {
                return true;
            }
        }
        return false;
    }
}
