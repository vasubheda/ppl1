import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.TreeSet;
import java.util.function.Function;

@Responsible(Responsible.VISHWAS)
@Invariant("units contains every class listed in @ProgramUnits and all classes nested in them, each exactly once.")
@HistoryConstraint("units does not change after construction.")
@AIUse(
        person = Responsible.VISHWAS,
        tool = "Claude Code (model: Claude Opus 5.5)",
        purpose = "to translate and understand the assignment",
        prompt = """
        I've added the Aufgabe6 pdf, it is currently in german, so I want you to translate the assignment and give me the english version pdf.
        Once you've done that, please read the assignment and read the slides(available here in the folder), explain the content from the slides step by step so that I have the full understanding to solve the assignment, once you've explained slides to me, I will read the slides themselves and ask you my doubts.
"""
)
@AIUse(
        person = Responsible.VISHWAS,
        tool = "Claude Code (model: Claude Opus 5.5)",
        purpose = "to extend printSignaturesAndAssertions() through the logic I decided",
        prompt = """
        In Report.java, extend printSignaturesAndAssertions(), the extension logic is below. You should only generate 10 lines max, and do not change anything else.
        the logic :
        1. Print 4 spaces followed by signature(member)
        2. Call printMemberAssertions(member, "") and then Loop with for (Class<?> supertype : supertypes), reusing the existing local variable supertypes.
        3. In that inner loop, store overridden in a local variable Method overridden.
        4. If overridden is not null, call printMemberAssertions(overridden, from(supertype))

        Use existing helpers members, signature, printMemberAssertions, overridden and from. Do not add comments
        """
)
@AIUse(
        person = Responsible.VISHWAS,
        tool = "Claude Code (model: Claude Opus 5.5)",
        purpose = "To count the units, members and assertions each person is responsible for, to show how the work is being distributed across the team.",
        prompt = """
        In Report.java, after the declarations of unitCount, memberCount and assertionCount, add a loop over 'units' and max =10 lines.
        If responsible(unit).equals(person) - increment unitCount
        add members(unit).size() to memberCount and add countAssertions(unit) to assertionCount, no comments and change nothing else.
"""
)
public class Report {
    private static final String LINE = "=".repeat(80);
    private static final String UNKNOWN = "MISSING @Responsible";

    private final Collection<Class<?>> units = new LinkedHashSet<>();

    @Precondition("listed is not null.")
    private Report(ProgramUnits listed) {
        for (Class<?> unit : listed.value()) {
            addWithNested(unit);
        }
    }

    @Precondition("root is not null.")
    @Postcondition({
            "All data required for Context B about the units listed in @ProgramUnits of root is printed.",
            "If root has no annotation @ProgramUnits, only a message saying so is printed."
    })
    public static void print(Class<?> root) {
        System.out.println();
        System.out.println(LINE);
        System.out.println("CONTEXT B: DATA EXTRACTED BY REFLECTION");
        System.out.println(LINE);
        ProgramUnits listed = root.getAnnotation(ProgramUnits.class);
        if (listed == null) {
            System.out.println(root.getName() + " has no annotation @ProgramUnits, nothing to report.");
            return;
        }
        Report report = new Report(listed);
        report.printUnits();
        report.printResponsible();
        report.printSignaturesAndAssertions();
        report.printAIUses();
        report.printStatistics();
    }

    private void addWithNested(Class<?> unit) {
        if (units.add(unit)) {
            for (Class<?> nested : unit.getDeclaredClasses()) {
                addWithNested(nested);
            }
        }
    }

    private void printUnits() {
        heading("1. Classes, interfaces and annotations");
        for (Class<?> unit : units) {
            System.out.printf("  %-12s%s%n", kind(unit), name(unit));
        }
    }

    private void printResponsible() {
        heading("2. Main responsibility");
        for (Class<?> unit : units) {
            System.out.printf("  %-24s-> %s%n", name(unit), responsible(unit));
        }
    }

    private void printSignaturesAndAssertions() {
        heading("3. Signatures and assertions ([from X] = inherited from supertype X)");
        for (Class<?> unit : units) {
            if (unit.isAnnotation()) {
                continue;
            }
            System.out.println();
            System.out.println("  " + kind(unit) + " " + name(unit));
            Collection<Class<?>> supertypes = supertypes(unit);
            printTypeAssertions(unit, "");
            for (Class<?> supertype : supertypes) {
                printTypeAssertions(supertype, from(supertype));
            }
            for (Executable member : members(unit)) {
                System.out.println("    " + signature(member));
                printMemberAssertions(member, "");
                for (Class<?> supertype : supertypes) {
                    Method overridden = overridden(member, supertype);
                    if (overridden != null) {
                        printMemberAssertions(overridden, from(supertype));
                    }
                }
            }
        }
    }

    private void printAIUses() {
        heading("4. Use of AI tools");
        for (Class<?> unit : units) {
            printAIUses(unit, name(unit));
            for (Field field : unit.getDeclaredFields()) {
                printAIUses(field, name(unit) + "." + field.getName());
            }
            for (Executable member : members(unit)) {
                printAIUses(member, name(unit) + ": " + signature(member));
            }
        }
    }

    private void printStatistics() {
        heading("5. - 7. Numbers per group member");
        Collection<String> persons = new TreeSet<>(
                List.of(Responsible.JAY, Responsible.SIMON, Responsible.VISHWAS));
        for (Class<?> unit : units) {
            persons.add(responsible(unit));
        }
        System.out.println("  5. = classes, interfaces and annotations");
        System.out.println("  6. = methods and constructors in classes (including implicit default constructors)");
        System.out.println("  7. = assertions in classes and interfaces (inherited ones count only where written)");
        System.out.println();
        System.out.printf("  %-24s%6s%6s%6s%n", "", "5.", "6.", "7.");
        for (String person : persons) {
            int unitCount = 0;
            int memberCount = 0;
            int assertionCount = 0;
            for (Class<?> unit : units) {
                if (responsible(unit).equals(person)) {
                    unitCount++;
                    memberCount += unit.isInterface() ? 0 : members(unit).size();
                    assertionCount += unit.isAnnotation() ? 0 : countAssertions(unit);
                }
            }
            System.out.printf("  %-24s%6d%6d%6d%n", person, unitCount, memberCount, assertionCount);
        }
    }

    private static void heading(String text) {
        System.out.println();
        System.out.println("--- " + text + " ---");
    }

    private static void printTypeAssertions(Class<?> type, String origin) {
        printTexts("Invariant", invariants(type), origin);
        printTexts("History constraint", historyConstraints(type), origin);
    }

    private static void printMemberAssertions(Executable member, String origin) {
        printTexts("  Precondition", preconditions(member), origin);
        printTexts("  Postcondition", postconditions(member), origin);
    }

    private static void printTexts(String label, String[] texts, String origin) {
        for (String text : texts) {
            System.out.println("      " + label + ": " + origin + text);
        }
    }

    private static void printAIUses(AnnotatedElement element, String location) {
        for (AIUse use : element.getAnnotationsByType(AIUse.class)) {
            System.out.println();
            System.out.println("  Location: " + location);
            System.out.println("  Person:   " + use.person());
            System.out.println("  Tool:     " + use.tool());
            System.out.println("  Purpose:  " + use.purpose());
            System.out.println("  Prompt:");
            use.prompt().lines().forEach(line -> System.out.println("    | " + line));
        }
    }

    @Postcondition("Returns the number of assertions written in type itself, without inherited ones.")
    private static int countAssertions(Class<?> type) {
        int count = invariants(type).length + historyConstraints(type).length;
        for (Executable member : members(type)) {
            count += preconditions(member).length + postconditions(member).length;
        }
        return count;
    }

    @Postcondition("Returns all direct and indirect supertypes of type, each once and nearer superclasses first.")
    private static Collection<Class<?>> supertypes(Class<?> type) {
        Collection<Class<?>> result = new LinkedHashSet<>();
        collectSupertypes(type, result);
        return result;
    }

    private static void collectSupertypes(Class<?> type, Collection<Class<?>> result) {
        List<Class<?>> direct = new ArrayList<>();
        if (type.getSuperclass() != null) {
            direct.add(type.getSuperclass());
        }
        direct.addAll(Arrays.asList(type.getInterfaces()));
        for (Class<?> supertype : direct) {
            result.add(supertype);
            collectSupertypes(supertype, result);
        }
    }

    @Postcondition("Returns the method of supertype that member overrides or implements, or null if there is none.")
    private static Method overridden(Executable member, Class<?> supertype) {
        if (member instanceof Constructor || !isOverridable(member)) {
            return null;
        }
        for (Method method : supertype.getDeclaredMethods()) {
            if (!method.isSynthetic() && isOverridable(method)
                    && method.getName().equals(member.getName())
                    && Arrays.equals(method.getParameterTypes(), member.getParameterTypes())) {
                return method;
            }
        }
        return null;
    }

    private static boolean isOverridable(Executable member) {
        return !Modifier.isPrivate(member.getModifiers()) && !Modifier.isStatic(member.getModifiers());
    }

    @Postcondition("Returns the constructors, then the methods declared in type, without compiler-generated ones.")
    private static List<Executable> members(Class<?> type) {
        List<Executable> result = new ArrayList<>();
        addSorted(type.getDeclaredConstructors(), result);
        addSorted(type.getDeclaredMethods(), result);
        return result;
    }

    private static void addSorted(Executable[] members, List<Executable> result) {
        Arrays.stream(members)
                .filter(member -> !member.isSynthetic())
                .sorted(Comparator.comparing(Executable::getName).thenComparing(Report::signature))
                .forEach(result::add);
    }

    private static String signature(Executable member) {
        StringBuilder result = new StringBuilder(
                Modifier.toString(member.getModifiers() & Modifier.methodModifiers()));
        if (!result.isEmpty()) {
            result.append(' ');
        }
        if (member instanceof Method method) {
            result.append(method.getReturnType().getSimpleName()).append(' ').append(method.getName());
        } else {
            result.append(member.getDeclaringClass().getSimpleName());
        }
        List<String> parameters = new ArrayList<>();
        for (Class<?> parameter : member.getParameterTypes()) {
            parameters.add(parameter.getSimpleName());
        }
        return result.append('(').append(String.join(", ", parameters)).append(')').toString();
    }

    private static String kind(Class<?> type) {
        if (type.isAnnotation()) {
            return "annotation";
        }
        return type.isInterface() ? "interface" : "class";
    }

    private static String name(Class<?> type) {
        return type.getName().replace('$', '.');
    }

    private static String from(Class<?> type) {
        return "[from " + name(type) + "] ";
    }

    private static String responsible(Class<?> type) {
        Responsible responsible = type.getAnnotation(Responsible.class);
        return responsible == null ? UNKNOWN : responsible.value();
    }

    private static String[] invariants(Class<?> type) {
        return texts(type, Invariant.class, Invariant::value);
    }

    private static String[] historyConstraints(Class<?> type) {
        return texts(type, HistoryConstraint.class, HistoryConstraint::value);
    }

    private static String[] preconditions(Executable member) {
        return texts(member, Precondition.class, Precondition::value);
    }

    private static String[] postconditions(Executable member) {
        return texts(member, Postcondition.class, Postcondition::value);
    }

    @Postcondition("Returns the texts of the annotation of the given kind on element, or an empty array if absent.")
    private static <A extends Annotation> String[] texts(AnnotatedElement element, Class<A> kind,
                                                         Function<A, String[]> value) {
        A annotation = element.getAnnotation(kind);
        return annotation == null ? new String[0] : value.apply(annotation);
    }
}
