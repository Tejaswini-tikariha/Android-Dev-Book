package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun javaLessons(): List<Lesson> = listOf(
    lesson(
        id = "java-first-program",
        title = "A first Java program",
        track = Track.Java,
        level = Level.Beginner,
        minutes = 12,
        summary = "How a Java source file becomes a running program, and what main means.",
    ) {
        p("Java source lives in a file whose name matches the public class. The compiler, javac, turns that source into bytecode. The Java Virtual Machine, java, runs the bytecode. You do not need to memorize the tools on day one, but you should know that source is not what the machine executes.")
        api(
            name = "class",
            definition = "A class is a named unit of Java code. A public class must live in a file with the same name.",
            signature = "public class Name { ... }",
            example = """

public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello");
    }
}
            """,
        )
        api(
            name = "main",
            definition = "main is the entry point the JVM calls when you run a class. The classic form is public, static, returns void, and takes an array of strings.",
            signature = "public static void main(String[] args)",
            example = """

public static void main(String[] args) {
    System.out.println(args.length);
}
            """,
        )
        api(
            name = "System.out.println",
            definition = "println writes a line of text to standard output. It is the usual first way to see a value.",
            signature = "void println(String text)",
            example = """

System.out.println("ready");
System.out.println(2 + 2);
            """,
        )
        p("From a terminal, the two commands are javac Hello.java and java Hello. Modern JDKs can also run a single source file with java Hello.java. Android does not use main as the app entry point; an Activity is started by the system. The language rules are the same.")
        note("Package and file", "If the file starts with package com.example;, the class belongs to that package and the folders on disk follow the package name. Small examples in this book omit the package so the page stays short.")
    },
    lesson(
        id = "java-syntax",
        title = "Syntax, names, and comments",
        track = Track.Java,
        level = Level.Beginner,
        minutes = 10,
        summary = "Statements, blocks, identifiers, and the comment forms Java accepts.",
    ) {
        p("Java is case-sensitive. Hello and hello are different names. A statement usually ends with a semicolon. A block is a pair of braces. Whitespace is free, but consistent indentation is how people read the structure.")
        api(
            name = "identifier",
            definition = "An identifier is a name you give a class, method, or variable. It starts with a letter, underscore, or dollar sign, and continues with letters or digits. Convention uses camelCase for variables and methods, and PascalCase for classes.",
            signature = "letter (letter | digit)*",
            example = """

int lessonCount = 3;
String readerName = "Tejaswini";
            """,
        )
        api(
            name = "// comment",
            definition = "A line comment runs from // to the end of the line. The compiler ignores it.",
            signature = "// text",
            example = """

int pages = 40; // a short chapter
            """,
        )
        api(
            name = "/* comment */",
            definition = "A block comment can span lines. Javadoc comments start with /** and are read by documentation tools.",
            signature = "/* text */",
            example = """

/** Prints a greeting. */
public static void greet() {
    /* temporary */ 
    System.out.println("hi");
}
            """,
        )
        h("Reserved words")
        p("Words such as class, if, public, and return are reserved. You cannot use them as names. Newer contextual words, such as var and record, have special meaning only in certain positions.")
        note("Semicolons", "A missing semicolon is one of the most common beginner errors. The compiler usually points at the next line, because that is where it noticed the statement never ended.")
    },
    lesson(
        id = "java-types",
        title = "Types and variables",
        track = Track.Java,
        level = Level.Beginner,
        minutes = 14,
        summary = "Primitive types, reference types, declaration, and assignment.",
    ) {
        p("Every variable in Java has a type. The type says what values the variable can hold and what operations are legal. Primitive types hold the value itself. Reference types hold a reference to an object, or null.")
        h("Primitive types")
        bullets("byte, short, int, long: whole numbers. int is the usual choice.", "float and double: floating-point numbers. double is the usual choice.", "char: a single UTF-16 code unit, written in single quotes.", "boolean: true or false.")
        api(
            name = "variable declaration",
            definition = "A declaration introduces a name and a type. Assignment gives it a value. You may do both at once.",
            signature = "Type name = value;",
            example = """

int count = 3;
double price = 4.5;
boolean open = true;
char grade = 'A';
String title = "Java";
            """,
        )
        api(
            name = "final",
            definition = "final means the variable cannot be assigned again after it is initialized. It does not make an object immutable.",
            signature = "final Type name = value;",
            example = """

final int maxLessons = 12;
// maxLessons = 13; // does not compile
            """,
        )
        api(
            name = "var",
            definition = "Since Java 10, var asks the compiler to infer the local variable type from the initializer. The variable still has a fixed type.",
            signature = "var name = value;",
            example = """

var title = "Kotlin"; // String
var pages = 20;       // int
            """,
            note = "var is for local variables only. Fields and method parameters still need an explicit type.",
        )
        api(
            name = "String",
            definition = "String is a reference type for text. Strings are immutable: methods return a new string rather than changing the old one.",
            signature = "String name",
            example = """

String book = "Reader";
String shouted = book.toUpperCase();
            """,
        )
        note("null", "A reference variable may be null, which means it refers to no object. Calling a method on null throws NullPointerException. Primitives cannot be null. Kotlin later makes this distinction part of the type.")
    },
    lesson(
        id = "java-operators",
        title = "Operators, strings, and conversion",
        track = Track.Java,
        level = Level.Beginner,
        minutes = 12,
        summary = "Arithmetic, comparison, logic, string concatenation, and casts.",
    ) {
        p("Operators combine values. Arithmetic operators work on numbers. Comparison operators produce a boolean. Logical operators combine booleans. The plus operator also concatenates strings.")
        api(
            name = "+ - * / %",
            definition = "The arithmetic operators add, subtract, multiply, divide, and take the remainder. Integer division drops the fraction.",
            signature = "a + b, a - b, a * b, a / b, a % b",
            example = """

int pages = 7 / 2;      // 3
int leftover = 7 % 2;   // 1
double half = 7 / 2.0;  // 3.5
            """,
        )
        api(
            name = "== and equals",
            definition = "== compares primitive values, or whether two references point at the same object. equals compares the contents of objects such as strings.",
            signature = "a == b    a.equals(b)",
            example = """

String a = new String("hi");
String b = new String("hi");
boolean sameObject = a == b;       // false
boolean sameText = a.equals(b);    // true
            """,
        )
        api(
            name = "&& || !",
            definition = "&& is and, || is or, and ! is not. && and || stop as soon as the result is known.",
            signature = "condition && other",
            example = """

boolean ready = pages > 0 && title != null;
            """,
        )
        api(
            name = "cast",
            definition = "A cast asks for a conversion. Widening, such as int to double, is implicit. Narrowing needs an explicit cast and can lose information.",
            signature = "(TargetType) value",
            example = """

double raw = 9.7;
int whole = (int) raw; // 9
            """,
        )
        api(
            name = "Integer.parseInt",
            definition = "parseInt reads an int from a string. It throws NumberFormatException if the text is not a number.",
            signature = "static int parseInt(String text)",
            example = """

int minutes = Integer.parseInt("12");
            """,
        )
        p("String concatenation with + converts the other operand to text. Prefer this for short messages. For many pieces in a loop, StringBuilder avoids creating a new string on every step.")
    },
    lesson(
        id = "java-control",
        title = "Control flow",
        track = Track.Java,
        level = Level.Beginner,
        minutes = 14,
        summary = "if, switch, while, for, and the enhanced for loop.",
    ) {
        p("Control flow chooses which statements run, and how many times. Conditions are boolean expressions. Braces are optional for a single statement, but always using braces avoids a classic bug when a second line is added later.")
        api(
            name = "if / else",
            definition = "if runs a block when the condition is true. else runs when it is false. else if chains more tests.",
            signature = "if (condition) { ... } else { ... }",
            example = """

if (minutes < 10) {
    System.out.println("short");
} else if (minutes < 20) {
    System.out.println("medium");
} else {
    System.out.println("long");
}
            """,
        )
        api(
            name = "switch",
            definition = "switch chooses a branch from a value. Classic switch uses case labels and break. Since Java 14, switch can be an expression with arrows.",
            signature = "switch (value) { case x -> ... }",
            example = """

String label = switch (level) {
    case 0 -> "beginner";
    case 1 -> "intermediate";
    default -> "advanced";
};
            """,
        )
        api(
            name = "while",
            definition = "while repeats a block while the condition stays true. The condition is checked before each pass.",
            signature = "while (condition) { ... }",
            example = """

int n = 3;
while (n > 0) {
    System.out.println(n);
    n--;
}
            """,
        )
        api(
            name = "for",
            definition = "The classic for loop has an initializer, a condition, and an update. The enhanced for walks an array or Iterable.",
            signature = "for (init; condition; update) { ... }",
            example = """

for (int i = 0; i < 3; i++) {
    System.out.println(i);
}
for (String name : names) {
    System.out.println(name);
}
            """,
        )
        api(
            name = "break and continue",
            definition = "break leaves the nearest loop or switch. continue skips to the next pass of the loop.",
            signature = "break;    continue;",
            example = """

for (int i = 0; i < 5; i++) {
    if (i == 2) continue;
    if (i == 4) break;
    System.out.println(i);
}
            """,
        )
    },
    lesson(
        id = "java-methods",
        title = "Methods",
        track = Track.Java,
        level = Level.Beginner,
        minutes = 12,
        summary = "Declaring methods, parameters, return values, and overloading.",
    ) {
        p("A method is a named block that can take inputs and return a result. Methods live inside a class. static methods belong to the class. Instance methods belong to an object and can use its fields.")
        api(
            name = "method declaration",
            definition = "A method declaration names the result type, the method, and the parameters. void means there is no result.",
            signature = "ReturnType name(Type param) { ... }",
            example = """

static int minutesFor(int pages) {
    return pages * 2;
}

static void printTitle(String title) {
    System.out.println(title);
}
            """,
        )
        api(
            name = "return",
            definition = "return ends the method. In a method that returns a value, return must provide a value of that type.",
            signature = "return expression;",
            example = """

static boolean isShort(int minutes) {
    return minutes < 10;
}
            """,
        )
        api(
            name = "overloading",
            definition = "Overloading means several methods share a name and differ in their parameter lists. The compiler picks the match from the arguments.",
            signature = "name(TypeA a) and name(TypeB b)",
            example = """

static String label(int minutes) {
    return minutes + " min";
}
static String label(String title) {
    return title;
}
            """,
        )
        p("Parameters are passed by value. For a primitive, the method receives a copy of the number. For an object, the method receives a copy of the reference, so it can change the object but cannot make the caller's variable point somewhere else.")
        note("main again", "main is just a method with a special name and signature. Everything you learn about parameters and return values applies to the methods you write yourself.")
    },
    lesson(
        id = "java-oop",
        title = "Classes and objects",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Fields, constructors, encapsulation, and the difference between class and instance.",
    ) {
        p("A class describes a kind of object. An object is one instance, with its own field values. new allocates the object and calls a constructor.")
        api(
            name = "constructor",
            definition = "A constructor has the same name as the class and no return type. If you write none, Java supplies a no-argument constructor, until you write any constructor of your own.",
            signature = "ClassName(parameters) { ... }",
            example = """

public class Lesson {
    private final String title;
    private int minutes;

    public Lesson(String title, int minutes) {
        this.title = title;
        this.minutes = minutes;
    }

    public String title() {
        return title;
    }
}
            """,
        )
        api(
            name = "new",
            definition = "new creates an object and returns a reference to it.",
            signature = "new ClassName(arguments)",
            example = """

Lesson first = new Lesson("Types", 14);
System.out.println(first.title());
            """,
        )
        api(
            name = "this",
            definition = "this is the current object. Use it to distinguish a field from a parameter with the same name.",
            signature = "this.field",
            example = """

this.minutes = minutes;
            """,
        )
        api(
            name = "private and public",
            definition = "private members are visible only inside the class. public members are visible everywhere. Encapsulation means keeping fields private and exposing behavior through methods.",
            signature = "private Type field;",
            example = """

private int minutes;
public int minutes() { return minutes; }
            """,
        )
        p("A static field is shared by the class. An instance field belongs to one object. Prefer instance state for data that differs between objects, such as a lesson title.")
        note("Getters", "Older Java code often names accessors getTitle and setMinutes. Newer code sometimes uses the field name as the method name, as records do. Both styles appear in Android projects.")
    },
    lesson(
        id = "java-inheritance",
        title = "Inheritance, interfaces, and records",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 16,
        summary = "extends, implements, overriding, abstract classes, and records.",
    ) {
        p("Inheritance lets a class reuse and specialize another class. An interface names a contract without storing instance fields. Prefer interfaces for capabilities, and keep inheritance shallow.")
        api(
            name = "extends",
            definition = "extends names the superclass. A class has one direct superclass. Object is the root of every class.",
            signature = "class Child extends Parent",
            example = """

class TextLesson extends Lesson {
    TextLesson(String title) {
        super(title, 10);
    }
}
            """,
        )
        api(
            name = "implements",
            definition = "implements lists the interfaces a class promises to fulfill. A class may implement several interfaces.",
            signature = "class Name implements Interface",
            example = """

interface Readable {
    String title();
}

class Lesson implements Readable {
    public String title() { return "Methods"; }
}
            """,
        )
        api(
            name = "@Override",
            definition = "Override replaces a superclass or interface method. The annotation asks the compiler to check that a method is really being overridden.",
            signature = "@Override ReturnType name(...)",
            example = """

@Override
public String toString() {
    return title();
}
            """,
        )
        api(
            name = "interface default method",
            definition = "A default method gives an interface a body. Implementing classes may override it. This lets an interface grow without breaking old implementors.",
            signature = "default ReturnType name() { ... }",
            example = """

interface Readable {
    String title();
    default boolean hasTitle() {
        return title() != null && !title().isEmpty();
    }
}
            """,
        )
        api(
            name = "record",
            definition = "A record, since Java 16, is a compact immutable data carrier. The compiler writes the constructor, accessors, equals, hashCode, and toString.",
            signature = "record Name(Type field, ...)",
            example = """

record LessonCard(String title, int minutes) {}

LessonCard card = new LessonCard("Records", 8);
System.out.println(card.title());
            """,
        )
        note("sealed types", "A sealed class or interface, since Java 17, lists which types may extend it. Pattern matching switch can then cover every case. You will see this again in the modern Java lesson.")
    },
    lesson(
        id = "java-collections",
        title = "Collections",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 16,
        summary = "List, Set, Map, and the implementations you will actually meet.",
    ) {
        p("The collections framework stores groups of objects. Program to the interface: List, Set, or Map. Choose the implementation for its behavior. Generics, covered next, keep the element type honest.")
        api(
            name = "List",
            definition = "A List is an ordered sequence that allows duplicates. ArrayList is the usual implementation. get and add are the everyday calls.",
            signature = "List<E>  E get(int index)  boolean add(E item)",
            example = """

List<String> titles = new ArrayList<>();
titles.add("Types");
titles.add("Methods");
String first = titles.get(0);
            """,
        )
        api(
            name = "ArrayList",
            definition = "ArrayList stores elements in a resizable array. Lookup by index is fast. Inserting in the middle moves later elements.",
            signature = "class ArrayList<E> implements List<E>",
            example = """

List<Integer> minutes = new ArrayList<>(List.of(8, 12, 16));
            """,
        )
        api(
            name = "Set",
            definition = "A Set stores unique elements. HashSet is the usual implementation and does not promise order. LinkedHashSet keeps insertion order.",
            signature = "boolean add(E item)  boolean contains(Object item)",
            example = """

Set<String> tracks = new HashSet<>();
tracks.add("Java");
tracks.add("Java");
System.out.println(tracks.size()); // 1
            """,
        )
        api(
            name = "Map",
            definition = "A Map stores keys to values. HashMap is the usual implementation. get returns null when the key is absent, unless you use getOrDefault.",
            signature = "V get(Object key)  V put(K key, V value)",
            example = """

Map<String, Integer> minutes = new HashMap<>();
minutes.put("Types", 14);
int value = minutes.getOrDefault("Types", 0);
            """,
        )
        api(
            name = "List.of / Map.of",
            definition = "The factory methods create small unmodifiable collections. Adding to them throws UnsupportedOperationException.",
            signature = "static <E> List<E> of(E... items)",
            example = """

List<String> levels = List.of("beginner", "intermediate", "advanced");
            """,
        )
        note("Older collections", "Vector, Hashtable, Stack, and Enumeration are synchronized legacy types. New code uses ArrayList, HashMap, Deque, and Iterator. You will still see the old names in older Android and Java code.")
    },
    lesson(
        id = "java-exceptions",
        title = "Exceptions",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Checked and unchecked failures, try, catch, finally, and throwing.",
    ) {
        p("An exception is an object that reports failure by unwinding the call stack until something catches it. If nothing catches it, the thread ends and the stack trace is printed.")
        api(
            name = "try / catch",
            definition = "try wraps code that might fail. catch handles a matching exception type. More specific catches come first.",
            signature = "try { ... } catch (Type name) { ... }",
            example = """

try {
    int minutes = Integer.parseInt(text);
    System.out.println(minutes);
} catch (NumberFormatException error) {
    System.out.println("not a number");
}
            """,
        )
        api(
            name = "finally",
            definition = "finally runs whether the try succeeded or failed. Use it for cleanup. try-with-resources is the better form when a resource has a close method.",
            signature = "finally { ... }",
            example = """

try {
    read();
} finally {
    System.out.println("done");
}
            """,
        )
        api(
            name = "throw",
            definition = "throw raises an exception. Checked exceptions must be declared or caught. Unchecked exceptions, subclasses of RuntimeException, need not be declared.",
            signature = "throw new ExceptionType(message);",
            example = """

if (minutes < 0) {
    throw new IllegalArgumentException("minutes");
}
            """,
        )
        api(
            name = "throws",
            definition = "throws on a method signature declares the checked exceptions the method may raise.",
            signature = "void read() throws IOException",
            example = """

static String load(Path path) throws IOException {
    return Files.readString(path);
}
            """,
        )
        api(
            name = "try-with-resources",
            definition = "try-with-resources closes each resource at the end of the block, even if the block throws. The resource type must implement AutoCloseable.",
            signature = "try (Resource r = open()) { ... }",
            example = """

try (BufferedReader reader = Files.newBufferedReader(path)) {
    return reader.readLine();
}
            """,
        )
        note("Do not swallow", "An empty catch hides failure. Catch only what you can handle, and let the rest travel. On Android, an uncaught exception on the main thread crashes the app, which is preferable to silent wrong state.")
    },
    lesson(
        id = "java-generics",
        title = "Generics",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Type parameters, bounds, wildcards, and erasure.",
    ) {
        p("Generics let a class or method work with a type that is chosen later. List<String> is a list of strings. The compiler checks that you do not put an Integer into it.")
        api(
            name = "type parameter",
            definition = "A type parameter is a placeholder in angle brackets. E usually means element, K key, V value, and T a general type.",
            signature = "class Box<T> { T value; }",
            example = """

class Box<T> {
    private final T value;
    Box(T value) { this.value = value; }
    T get() { return value; }
}

Box<String> title = new Box<>("Generics");
            """,
        )
        api(
            name = "generic method",
            definition = "A method can declare its own type parameters before the return type.",
            signature = "<T> T first(List<T> items)",
            example = """

static <T> T first(List<T> items) {
    return items.get(0);
}
            """,
        )
        api(
            name = "bound",
            definition = "A bound limits the type parameter. extends means the type must be that class or a subtype, or implement that interface.",
            signature = "<T extends Bound>",
            example = """

static <T extends Comparable<T>> T max(T a, T b) {
    return a.compareTo(b) >= 0 ? a : b;
}
            """,
        )
        api(
            name = "wildcard",
            definition = "? extends T means a producer you only read. ? super T means a consumer you only write. This is the PECS rule: producer extends, consumer super.",
            signature = "List<? extends Number>",
            example = """

static double sum(List<? extends Number> numbers) {
    double total = 0;
    for (Number n : numbers) total += n.doubleValue();
    return total;
}
            """,
        )
        note("Erasure", "Java generics are erased at runtime. List<String> and List<Integer> are both List to the JVM. You cannot write new T[] or ask whether an object is List<String>. Kotlin generics have the same erasure on the JVM, with reified type parameters available on inline functions.")
    },
    lesson(
        id = "java-streams",
        title = "Streams",
        track = Track.Java,
        level = Level.Advanced,
        minutes = 16,
        summary = "Pipelines that filter, map, and collect, without writing the loop by hand.",
    ) {
        p("A stream describes a pipeline over data. Intermediate operations, such as filter and map, are lazy. A terminal operation, such as collect or forEach, runs the pipeline. A stream is not a collection and can be consumed only once.")
        api(
            name = "stream",
            definition = "stream() on a Collection returns a sequential stream of its elements.",
            signature = "Stream<E> stream()",
            example = """

List<String> titles = List.of("Types", "Streams", "Flow");
titles.stream().forEach(System.out::println);
            """,
        )
        api(
            name = "filter",
            definition = "filter keeps elements that match a predicate.",
            signature = "Stream<T> filter(Predicate<? super T> test)",
            example = """

List<String> longer = titles.stream()
    .filter(title -> title.length() > 5)
    .toList();
            """,
        )
        api(
            name = "map",
            definition = "map transforms each element.",
            signature = "<R> Stream<R> map(Function<? super T, ? extends R> mapper)",
            example = """

List<Integer> lengths = titles.stream()
    .map(String::length)
    .toList();
            """,
        )
        api(
            name = "collect / toList",
            definition = "toList, since Java 16, collects the stream into an unmodifiable list. Older code uses collect(Collectors.toList()).",
            signature = "List<T> toList()",
            example = """

List<String> upper = titles.stream()
    .map(String::toUpperCase)
    .toList();
            """,
        )
        api(
            name = "reduce",
            definition = "reduce combines elements into one value.",
            signature = "T reduce(T identity, BinaryOperator<T> op)",
            example = """

int total = Stream.of(8, 12, 16).reduce(0, Integer::sum);
            """,
        )
        note("When a loop is clearer", "A stream is a good fit for a short pipeline. A loop is a good fit when you need indexes, checked exceptions, or several related updates. Streams do not replace every loop in Android code.")
    },
    lesson(
        id = "java-concurrency",
        title = "Concurrency",
        track = Track.Java,
        level = Level.Advanced,
        minutes = 18,
        summary = "Threads, executors, futures, synchronization, and virtual threads.",
    ) {
        p("Concurrency means more than one task is in progress. Parallelism means they run at the same time. A Java program starts with one main thread. Extra threads can do work while that thread waits, but shared mutable state then needs a plan.")
        api(
            name = "Thread",
            definition = "Thread is the older unit of execution. You pass a Runnable, then call start. Calling run directly does not start a new thread.",
            signature = "void start()    Thread(Runnable task)",
            example = """

Thread worker = new Thread(() -> System.out.println("work"));
worker.start();
worker.join();
            """,
        )
        api(
            name = "ExecutorService",
            definition = "An executor runs tasks on a pool of threads. submit returns a Future. shutdown stops accepting new work.",
            signature = "Future<?> submit(Runnable task)    void shutdown()",
            example = """

ExecutorService pool = Executors.newFixedThreadPool(2);
Future<Integer> answer = pool.submit(() -> 40 + 2);
System.out.println(answer.get());
pool.shutdown();
            """,
        )
        api(
            name = "CompletableFuture",
            definition = "CompletableFuture represents a value that will arrive later. thenApply transforms it. supplyAsync runs work on a pool.",
            signature = "static <U> CompletableFuture<U> supplyAsync(Supplier<U> work)",
            example = """

CompletableFuture<String> title = CompletableFuture
    .supplyAsync(() -> "Concurrency")
    .thenApply(String::toUpperCase);
System.out.println(title.join());
            """,
        )
        api(
            name = "synchronized",
            definition = "synchronized on a method or block lets only one thread hold the lock at a time. It protects a critical section. It does not make a whole design correct by itself.",
            signature = "synchronized (lock) { ... }",
            example = """

synchronized (this) {
    count++;
}
            """,
        )
        api(
            name = "virtual thread",
            definition = "Virtual threads, stable since Java 21, are cheap threads scheduled by the JVM. They suit blocking I/O. They are still threads: shared mutable state still needs care.",
            signature = "Thread.startVirtualThread(Runnable task)",
            example = """

Thread.startVirtualThread(() -> System.out.println("virtual"));
            """,
        )
        note("Android main thread", "Android UI work belongs on the main thread. Network and disk work belong off it. Java threads and executors appear in older Android code. Kotlin coroutines are the usual tool in new Kotlin Android code, and they still end up scheduling work onto threads.")
    },
    lesson(
        id = "java-modern",
        title = "Modern Java features",
        track = Track.Java,
        level = Level.Advanced,
        minutes = 16,
        summary = "Lambdas, switch expressions, text blocks, pattern matching, and sealed types.",
    ) {
        p("Java kept its old forms and added shorter ones. You need both, because a codebase may compile with a new JDK and still contain code written years earlier.")
        api(
            name = "lambda",
            definition = "A lambda is an unnamed function used where a functional interface is expected. A functional interface has one abstract method.",
            signature = "(parameters) -> expression",
            example = """

List<String> titles = new ArrayList<>(List.of("Flow", "Types"));
titles.sort((a, b) -> a.compareTo(b));
            """,
        )
        api(
            name = "method reference",
            definition = "A method reference names an existing method instead of writing the lambda.",
            signature = "Type::method",
            example = """

titles.forEach(System.out::println);
            """,
        )
        api(
            name = "text block",
            definition = "A text block, since Java 15, is a multi-line string literal delimited by three quotes.",
            signature = "\"\"\" text \"\"\"",
            example = """

String json = textBlock();
// A text block opens and closes with three quote characters.
// The body can span lines without escaped newlines.
            """,
        )
        api(
            name = "instanceof pattern",
            definition = "Pattern matching for instanceof, since Java 16, tests the type and binds a variable in one step.",
            signature = "value instanceof Type name",
            example = """

if (value instanceof String text) {
    System.out.println(text.length());
}
            """,
        )
        api(
            name = "sealed interface",
            definition = "A sealed type lists its permitted subtypes. A switch on that type can be exhaustive.",
            signature = "sealed interface Name permits A, B",
            example = """

sealed interface Result permits Ok, Fail {}
record Ok(String value) implements Result {}
record Fail(String message) implements Result {}

static String show(Result result) {
    return switch (result) {
        case Ok ok -> ok.value();
        case Fail fail -> fail.message();
    };
}
            """,
        )
        note("Android language level", "An Android project chooses a Java language level in Gradle. A feature such as records or text blocks is available only if that level and the toolchain support it. The modern Java lesson is still worth reading, because server code and new Android modules use these forms.")
    },
    lesson(
        id = "java-older-apis",
        title = "Older Java APIs still in use",
        track = Track.Java,
        level = Level.Advanced,
        minutes = 14,
        summary = "Date, Calendar, Vector, raw types, and other forms you will meet in existing code.",
    ) {
        p("New code should prefer the newer APIs. Existing code will still compile, and you need to read it without guessing. This lesson defines the older forms and names the replacement.")
        api(
            name = "Date",
            definition = "java.util.Date is a mutable instant. Many methods are deprecated. Prefer java.time.Instant or LocalDate.",
            signature = "class Date",
            example = """

Date old = new Date();
Instant now = Instant.now();
LocalDate today = LocalDate.now();
            """,
        )
        api(
            name = "Calendar",
            definition = "Calendar does date arithmetic with awkward month numbering. Prefer LocalDate and Period.",
            signature = "Calendar.getInstance()",
            example = """

LocalDate nextWeek = LocalDate.now().plusWeeks(1);
            """,
        )
        api(
            name = "Vector",
            definition = "Vector is a synchronized growable array from early Java. Prefer ArrayList, and synchronize yourself only if you must share it.",
            signature = "class Vector<E>",
            example = """

List<String> titles = new ArrayList<>();
            """,
        )
        api(
            name = "Hashtable",
            definition = "Hashtable is a synchronized map that does not allow null keys or values. Prefer HashMap, or ConcurrentHashMap when threads share the map.",
            signature = "class Hashtable<K, V>",
            example = """

Map<String, Integer> minutes = new HashMap<>();
            """,
        )
        api(
            name = "raw type",
            definition = "A raw type drops the generic argument, as in List instead of List<String>. The compiler warns, and casts come back. Always write the type argument in new code.",
            signature = "List raw = new ArrayList();",
            example = """

List<String> titles = new ArrayList<>();
            """,
        )
        api(
            name = "finalize",
            definition = "finalize was a last-chance cleanup hook. It is deprecated and unreliable. Use try-with-resources or Cleaner only for rare native resources.",
            signature = "protected void finalize()",
            example = """

try (InputStream in = Files.newInputStream(path)) {
    in.readAllBytes();
}
            """,
        )
        note("StringBuffer", "StringBuffer is the synchronized older sibling of StringBuilder. Single-threaded code should use StringBuilder.")
    },
    lesson(
        id = "java-catalog",
        title = "Java construct catalog",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 18,
        summary = "A compact catalog of common Java constructs and calls, each with a definition, signature, and example.",
    ) {
        p("This catalog is representative of the constructs a beginner through intermediate reader needs. It is not every method in the JDK. Use search for a name, then open the lesson that teaches the surrounding idea.")
        api(
            name = "package",
            definition = "A package groups related classes and forms part of the class name.",
            signature = "package name;",
            example = """
package book.lessons;
            """,
        )
        api(
            name = "import",
            definition = "import lets you use a class by its short name.",
            signature = "import package.Class;",
            example = """
import java.util.List;
            """,
        )
        api(
            name = "enum",
            definition = "An enum is a fixed set of named constants, optionally with fields and methods.",
            signature = "enum Name { A, B }",
            example = """
enum Level { BEGINNER, INTERMEDIATE, ADVANCED }
            """,
        )
        api(
            name = "array",
            definition = "An array is a fixed-length sequence. Length is a field, not a method.",
            signature = "Type[] name = new Type[length];",
            example = """
int[] minutes = {8, 12, 16};
int n = minutes.length;
            """,
        )
        api(
            name = "String.length",
            definition = "length returns the number of UTF-16 code units.",
            signature = "int length()",
            example = """
int n = "Java".length();
            """,
        )
        api(
            name = "String.substring",
            definition = "substring returns part of the string from begin to end, end exclusive.",
            signature = "String substring(int begin, int end)",
            example = """
String part = "Reader".substring(0, 4);
            """,
        )
        api(
            name = "String.isBlank",
            definition = "isBlank is true when the string is empty or only whitespace. It arrived in Java 11.",
            signature = "boolean isBlank()",
            example = """
boolean empty = "  ".isBlank();
            """,
        )
        api(
            name = "Math.max",
            definition = "max returns the larger of two numbers.",
            signature = "static int max(int a, int b)",
            example = """
int longer = Math.max(8, 12);
            """,
        )
        api(
            name = "Objects.requireNonNull",
            definition = "requireNonNull returns the value, or throws NullPointerException if it is null.",
            signature = "static <T> T requireNonNull(T value)",
            example = """
String title = Objects.requireNonNull(input);
            """,
        )
        api(
            name = "Optional",
            definition = "Optional is a box that may hold one value. Use it as a return type when absence is normal. Do not use it for fields.",
            signature = "Optional<T> ofNullable(T value)",
            example = """
Optional<String> title = Optional.ofNullable(input);
String shown = title.orElse("untitled");
            """,
        )
        api(
            name = "Files.readString",
            definition = "readString reads a whole file as a string. It arrived in Java 11.",
            signature = "static String readString(Path path)",
            example = """
String text = Files.readString(Path.of("notes.txt"));
            """,
        )
        note("Coverage", "This page is a short index. The Java reference chapters that follow are a selected catalog of text, collections, files, time, streams, and concurrency APIs, including older forms. They are not a complete listing of the JDK.")
    },
)
