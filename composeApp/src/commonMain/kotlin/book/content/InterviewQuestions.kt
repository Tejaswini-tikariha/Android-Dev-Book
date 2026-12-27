package book.content

import book.model.InterviewQuestion
import book.model.InterviewTopic

val interviewQuestions: List<InterviewQuestion> =
    javaInterviewQuestions() + kotlinInterviewQuestions() + androidInterviewQuestions() +
        composeInterviewQuestions() + multiplatformInterviewQuestions()

fun interviewQuestionsFor(topic: InterviewTopic): List<InterviewQuestion> =
    interviewQuestions.filter { it.topic == topic }

internal fun q(
    id: String,
    topic: InterviewTopic,
    question: String,
    answer: String,
    language: String,
    example: String,
) = InterviewQuestion(id, topic, question, answer.trimIndent(), language, example.trimIndent())

private fun javaInterviewQuestions() = listOf(
    q(
        "java-jdk",
        InterviewTopic.Java,
        "What is the difference between JDK, JRE, and JVM?",
        """
        I start with the runtime, because that is what actually executes the program. The JVM loads class files, verifies the bytecode, and runs it. It also owns memory management, so the heap, the stacks, and garbage collection live there. The same bytecode can run on a JVM for Windows, Linux, or Android's runtime, which is why people say Java is portable.

        The JRE is the JVM plus the standard libraries a program needs while it runs, such as java.lang, java.util, and java.io. A machine that only runs Java programs historically needed the JRE. The JDK is the JRE plus the tools a developer needs: javac compiles source to bytecode, jar packages classes, javadoc builds documentation, and jlink can build a custom runtime image.

        In an interview I also mention the current packaging. Since Java 11, Oracle no longer ships a separate JRE download. You install a JDK, and that JDK contains the runtime. The distinction still matters: compilation is a JDK job, execution is a JVM job, and the libraries sit between them.
        """,
        "text",
        """
        javac Hello.java    # JDK compiler writes Hello.class
        java Hello          # JVM loads Hello.class and runs main
        """,
    ),
    q(
        "java-equals",
        InterviewTopic.Java,
        "What is the difference between == and equals, and why must hashCode agree with equals?",
        """
        For primitives, == compares the values. For objects, == compares identity: it is true only when both references point to the same object. equals is a method. Object.equals also compares identity until a class overrides it. String, Integer, and a well-written value class override equals to compare the data that makes two instances logically the same.

        hashCode matters as soon as the object is a key in HashMap or HashSet. Those collections use the hash to choose a bucket, then use equals to confirm the key. The contract is: if a.equals(b) is true, a.hashCode() must equal b.hashCode(). The reverse is not required. Two unequal objects may share a hash; that is a collision, and equals sorts it out.

        If you override equals and forget hashCode, a HashMap can store a key and later fail to find an equal key, because the lookup starts in a different bucket. I also keep equals consistent: reflexive, symmetric, transitive, and stable while the object is used as a key. That is why mutable fields used in equals are dangerous as map keys.
        """,
        "java",
        """
        record User(String id) {}

        User a = new User("u1");
        User b = new User("u1");
        System.out.println(a == b);       // false: two objects
        System.out.println(a.equals(b));  // true: same id
        System.out.println(a.hashCode() == b.hashCode()); // true
        """,
    ),
    q(
        "java-oop",
        InterviewTopic.Java,
        "Explain encapsulation, inheritance, polymorphism, and abstraction.",
        """
        Encapsulation means the object owns its state. Fields stay private, and callers go through methods that protect the invariants. If a balance must never be negative, the withdraw method checks that. Callers cannot reach in and break the rule.

        Inheritance lets a subclass reuse and specialize a superclass. I use it when the subclass really is a kind of the parent, and I keep the hierarchy shallow. Prefer composition when the relationship is "has a" rather than "is a", because a deep tree becomes hard to change.

        Polymorphism means one call site can run different implementations. The compiler sees the declared type. At runtime the JVM dispatches to the override on the actual object. Abstraction is how I expose what an object does and hide how it does it, usually with an interface or an abstract class. A payment method can charge without the caller knowing whether the money comes from a card or a wallet.
        """,
        "java",
        """
        interface Pay { int cents(); }

        final class Card implements Pay {
            private final int cents; // encapsulated
            Card(int cents) { this.cents = cents; }
            public int cents() { return cents; }
        }

        static int charge(Pay pay) {
            return pay.cents(); // runtime picks Card.cents
        }
        """,
    ),
    q(
        "java-abstract-interface",
        InterviewTopic.Java,
        "When do you use an abstract class instead of an interface?",
        """
        An interface describes a capability. Unrelated types can implement the same interface, and a class can implement many of them. Since Java 8 an interface can also carry default and static methods, and since Java 9 it can have private methods. So the old line "an interface has no code" is out of date.

        An abstract class is for types that share state or a partial implementation and that should have one parent. It can have constructors, instance fields, and concrete methods. A class can extend only one class, so I do not spend that single inheritance slot unless the shared implementation is real.

        In practice I start with an interface when the important thing is the contract. I choose an abstract class when several subclasses need the same fields and the same helper methods, and I still expose the public contract as an interface if other code should depend on the capability rather than the base class.
        """,
        "java",
        """
        interface Named { String name(); }

        abstract class Account implements Named {
            private final String name;
            Account(String name) { this.name = name; }
            public String name() { return name; }
            abstract int balance();
        }
        """,
    ),
    q(
        "java-overload-override",
        InterviewTopic.Java,
        "What is the difference between overloading and overriding?",
        """
        Overloading means several methods share a name but have different parameter lists. The compiler chooses the overload from the compile-time types of the arguments. Return type alone cannot overload a method. Overloading is resolved early, so it is not polymorphism.

        Overriding means a subclass provides a new body for a method with the same signature as a superclass method. The runtime chooses the override from the actual object. That is dynamic dispatch. The override cannot reduce visibility, and it should keep the same contract. I mark it with @Override so a signature mistake fails at compile time.

        A common trap is a method that looks overridden but is only overloaded, for example equals(MyType) instead of equals(Object). Collections call equals(Object), so the overload is never used.
        """,
        "java",
        """
        class Printer {
            void print(String text) { System.out.println(text); }
            void print(int n) { System.out.println(n); } // overload
        }

        class LoudPrinter extends Printer {
            @Override
            void print(String text) { super.print(text.toUpperCase()); }
        }
        """,
    ),
    q(
        "java-arraylist-linkedlist",
        InterviewTopic.Java,
        "How do ArrayList and LinkedList differ?",
        """
        ArrayList keeps elements in a resizable array. get(index) and set(index) are O(1). Adding at the end is amortized O(1); when the array fills, it copies into a larger array. Inserting or removing in the middle shifts later elements, so that is O(n). The memory layout is compact, which is good for cache and for iteration.

        LinkedList is a doubly linked list. Each node holds the element and links to its neighbors. Inserting or removing a node is cheap once you already have that node, but reaching an index walks the list, so get(index) is O(n). Each node also costs extra memory for the links.

        For almost all application and interview code I use ArrayList. LinkedList is occasionally useful as a deque, but ArrayDeque is usually the better queue or stack. I do not pick LinkedList just because someone said "insertions are faster" without saying how the position is found.
        """,
        "java",
        """
        List<String> names = new ArrayList<>();
        names.add("Ada");
        names.add("Lin");
        System.out.println(names.get(1)); // O(1) index access

        Deque<String> queue = new ArrayDeque<>();
        queue.addLast("first");
        System.out.println(queue.removeFirst());
        """,
    ),
    q(
        "java-hashmap",
        InterviewTopic.Java,
        "How does HashMap store and find a key?",
        """
        HashMap is an array of buckets. To put a key, it calls hashCode, spreads the hash, and maps it to a bucket index. If the bucket is empty, the entry goes there. If another key is already there, Java walks the bucket and uses equals to see whether the key already exists. A new key is appended. In Java 8, a bucket that grows past a threshold is turned into a tree, so a bad hash does not degrade every lookup to a long list.

        get repeats the same steps: hash the key, find the bucket, then equals. A null key is allowed and lives in a dedicated place. HashMap does not preserve insertion order. Load factor and capacity control when the table resizes and rehashes.

        HashMap is not thread-safe. Two threads writing it can lose entries or, in older JDKs, corrupt the structure. For shared maps I use ConcurrentHashMap. The key type must honor the equals and hashCode contract, and the key should not change those fields while it is in the map.
        """,
        "java",
        """
        Map<String, Integer> ages = new HashMap<>();
        ages.put("Ada", 36);
        ages.put("Lin", 29);
        ages.put("Ada", 37); // replaces the value for the same key
        System.out.println(ages.get("Ada")); // 37
        """,
    ),
    q(
        "java-concurrent-map",
        InterviewTopic.Java,
        "How do HashMap, Hashtable, and ConcurrentHashMap differ?",
        """
        HashMap is the ordinary map. It is fast, allows one null key and null values, and is not safe for concurrent writes. Hashtable is the older synchronized map. Every public method locks the whole table, null keys and values are rejected, and it is rarely the right choice in new code because the single lock becomes a bottleneck.

        ConcurrentHashMap is the map I use when threads share mutable key-value state. Reads do not lock the whole map. Updates lock only part of the structure, or use atomic operations, so different threads can proceed together. It rejects null keys and null values, because a null return would be ambiguous with "missing" during a concurrent read.

        I still do not treat a compound action as atomic just because the map is concurrent. Check-then-act belongs in compute, merge, or putIfAbsent. Iterators are weakly consistent: they do not throw ConcurrentModificationException, and they may or may not show a concurrent update.
        """,
        "java",
        """
        ConcurrentHashMap<String, Integer> counts = new ConcurrentHashMap<>();
        counts.merge("java", 1, Integer::sum);
        counts.merge("java", 1, Integer::sum);
        System.out.println(counts.get("java")); // 2
        """,
    ),
    q(
        "java-exceptions",
        InterviewTopic.Java,
        "What is the difference between checked and unchecked exceptions?",
        """
        Checked exceptions are subclasses of Exception that are not subclasses of RuntimeException. The compiler requires the caller to catch them or declare throws. IOException and SQLException are the usual examples. The idea is that the caller can often recover: retry, show a message, or choose another file.

        Unchecked exceptions extend RuntimeException or Error. The compiler does not force a catch. NullPointerException, IllegalArgumentException, and NumberFormatException usually mean the caller passed bad data or the code has a bug. Errors such as OutOfMemoryError are failures an ordinary catch block should not try to handle as normal control flow.

        I do not catch Exception and ignore it. I catch the type I can handle, keep the original cause when I wrap it, and I do not use exceptions for ordinary branching. On Android and in Kotlin callers, checked exceptions from Java still appear, but Kotlin does not force the caller to declare them.
        """,
        "java",
        """
        static int parse(String raw) {
            try {
                return Integer.parseInt(raw); // unchecked if raw is not a number
            } catch (NumberFormatException e) {
                return 0;
            }
        }

        static String read(Path path) throws IOException { // checked
            return Files.readString(path);
        }
        """,
    ),
    q(
        "java-try-with-resources",
        InterviewTopic.Java,
        "What does try-with-resources do, and how is it better than finally?",
        """
        try-with-resources closes every AutoCloseable declared in the try header. The close runs when the block finishes, whether the body returns normally or throws. Resources close in reverse order of declaration, which matches nested streams: the outer wrapper closes before the inner stream.

        A manual finally block can forget the close, or it can throw from close and hide the original exception. try-with-resources keeps the body exception as the primary one and attaches a close failure as a suppressed exception. That is easier to diagnose.

        I use it for files, streams, JDBC connections, and any type that implements AutoCloseable. The resource variable is effectively final. Since Java 9 I can also pass an already opened resource into the header. I still keep the try body small so the resource is not held longer than needed.
        """,
        "java",
        """
        try (var reader = Files.newBufferedReader(Path.of("notes.txt"))) {
            System.out.println(reader.readLine());
        } // reader.close() runs here, even if readLine throws
        """,
    ),
    q(
        "java-stack-heap",
        InterviewTopic.Java,
        "What lives on the stack, and what lives on the heap?",
        """
        Each thread has its own stack. Every method call pushes a frame. The frame holds local primitives and local references for that call. When the method returns, the frame is popped and those locals are gone. A stack overflow comes from unbounded recursion or a frame that is too deep, not from allocating a large object.

        Objects and arrays live on the heap and are shared across threads. A local variable of object type is only a reference on the stack; the object it points to is on the heap. Instance fields live inside the object on the heap. Static fields are tied to the class and stay reachable for as long as the class loader keeps the class alive.

        This split explains two interview bugs. Returning a reference to a local object is fine, because the object stays on the heap while something still points to it. Holding a static reference to a large object keeps that object alive even after every screen is gone.
        """,
        "java",
        """
        static void demo() {
            int n = 3;              // primitive local on this thread's stack
            String name = "Ada";    // reference on the stack, String on the heap
            System.out.println(n + name);
        } // the frame is gone; the String can be collected if nothing else refers to it
        """,
    ),
    q(
        "java-gc",
        InterviewTopic.Java,
        "How does garbage collection decide that an object can be freed?",
        """
        The collector starts from GC roots: live thread stacks, static fields, and JNI references. It traces every object reachable from those roots. Reachable objects stay. Unreachable objects can be reclaimed. The program does not free memory by hand, and System.gc is only a hint. I never write logic that depends on a collection running at a particular moment.

        A Java "leak" usually means an object is unused but still reachable. Classic cases are a static cache that never evicts, a listener that was never removed, or an inner class that holds the outer Activity. The collector cannot reclaim those, because a root still leads to them.

        Modern collectors such as G1 divide the heap into regions and collect young objects more often than old ones. I talk about generations only at a high level: most objects die young, so the collector spends most of its time there. For interview purposes the important skill is finding the reference that kept the object alive.
        """,
        "java",
        """
        static final List<byte[]> CACHE = new ArrayList<>();

        static void remember() {
            CACHE.add(new byte[1_000_000]); // reachable from CACHE, so not collected
        }
        """,
    ),
    q(
        "java-threads",
        InterviewTopic.Java,
        "What is the difference between Thread, Runnable, and an Executor?",
        """
        Runnable is the work: a task with a run method and no result. Thread is one operating-system worker that can run that work. I can subclass Thread, but I prefer to pass a Runnable to a thread, because the task stays separate from the worker. Creating a new Thread for every request is expensive, and an unbounded number of threads can exhaust memory.

        An ExecutorService owns a pool. I submit tasks, the pool reuses workers, and submit returns a Future. A fixed pool bounds how much work runs at once. I shut the pool down when the component stops, otherwise the JVM may stay alive.

        On Android the same idea appears as a background dispatcher or an executor, never as a new Thread started from a button click without a plan for cancellation. The UI thread stays free, and the result comes back to the main thread.
        """,
        "java",
        """
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<Integer> result = pool.submit(() -> 21 * 2);
        System.out.println(result.get()); // 42
        pool.shutdown();
        """,
    ),
    q(
        "java-synchronized-volatile",
        InterviewTopic.Java,
        "When do you use synchronized, volatile, or an atomic class?",
        """
        synchronized gives mutual exclusion and visibility. Only one thread enters a given lock at a time, and releasing the lock publishes the writes made inside it. I use it when several fields must change together, or when a check and an update must happen as one step. The lock object should be private so outside code cannot lock it.

        volatile gives visibility for one field. A write by one thread is seen by a later read on another thread. It does not make count++ atomic, because that is a read, an add, and a write. I use volatile for a flag that one thread sets and others poll, such as a stop signal.

        AtomicInteger and the other atomics give lock-free updates for a single variable: incrementAndGet, compareAndSet, and similar methods. They are a good fit for counters and state flags. If two fields must stay consistent with each other, an atomic on one field is not enough, and I take a lock.
        """,
        "java",
        """
        class Counter {
            private final AtomicInteger value = new AtomicInteger();
            int increment() { return value.incrementAndGet(); }
        }

        volatile boolean stopped;
        void requestStop() { stopped = true; }
        """,
    ),
    q(
        "java-deadlock",
        InterviewTopic.Java,
        "What is a deadlock, and how do you avoid one?",
        """
        A deadlock happens when threads wait forever for locks held by each other. The textbook case is thread A holding lock 1 and waiting for lock 2, while thread B holds lock 2 and waiting for lock 1. Neither can proceed. The JVM does not break that wait on its own.

        I avoid it by locking in a fixed global order, so two threads cannot form a cycle. I keep critical sections short, and I do not call unknown code while holding a lock, because that code might take another lock. A timed tryLock can abandon a wait and recover, which is useful when a timeout is acceptable.

        In an interview I also mention the related failures: livelock, where threads keep reacting and make no progress, and starvation, where a thread never gets the lock. A deadlock is the one where the threads are blocked and stay blocked.
        """,
        "java",
        """
        // Always lock the lower id first so two threads cannot form a cycle.
        void transfer(Account from, Account to, int cents) {
            Account first = from.id < to.id ? from : to;
            Account second = first == from ? to : from;
            synchronized (first) {
                synchronized (second) {
                    from.withdraw(cents);
                    to.deposit(cents);
                }
            }
        }
        """,
    ),
    q(
        "java-strings",
        InterviewTopic.Java,
        "How do String, StringBuilder, and StringBuffer differ?",
        """
        String is immutable. Once created, its characters do not change. Methods such as concat and replace return a new String. That makes String safe to share and safe as a HashMap key. The cost shows up in a loop: repeated concatenation creates a new object on every step.

        StringBuilder is a mutable buffer. append changes the same object, so building text in a loop is cheap. It is not synchronized, and I do not share one builder across threads. StringBuffer is the older synchronized buffer. Its methods lock, which is rarely needed, so new code uses StringBuilder.

        I also mention the string pool only briefly. Literal strings can be interned, which is why == sometimes looks true for equal literals and false for equal strings built at runtime. For value comparison I always use equals.
        """,
        "java",
        """
        StringBuilder out = new StringBuilder();
        for (String word : List.of("Java", "interview")) {
            if (!out.isEmpty()) out.append(' ');
            out.append(word);
        }
        System.out.println(out); // Java interview
        """,
    ),
    q(
        "java-final",
        InterviewTopic.Java,
        "What do final, finally, and finalize mean?",
        """
        final is a modifier. A final variable can be assigned once. A final method cannot be overridden. A final class cannot be extended. For a field, final means the reference cannot be rebound; the object it points to can still be mutable. I use final for constants and for fields that should not change after construction.

        finally is a block that runs after try and catch, whether the try body succeeds, throws, or returns. I use it for cleanup that is not an AutoCloseable, or when I need a side effect such as releasing a lock. Prefer try-with-resources when the cleanup is closing a resource.

        finalize was a method the garbage collector could call before reclaiming an object. It was unpredictable, could resurrect the object, and could delay collection. It is deprecated for removal. I never rely on it. Cleanup belongs in close, or in a lifecycle callback the framework actually guarantees.
        """,
        "java",
        """
        final int limit = 3; // cannot reassign limit

        Lock lock = new ReentrantLock();
        lock.lock();
        try {
            use(limit);
        } finally {
            lock.unlock(); // runs even if use throws
        }
        """,
    ),
    q(
        "java-immutable",
        InterviewTopic.Java,
        "How do you make a class immutable, and why does that help?",
        """
        An immutable object does not change after construction. I make the class final, or I prevent subclasses from adding mutable state. Every field is private and final. The constructor copies incoming mutable values, such as a list or a date, so the caller cannot keep a reference and change the object later. I provide no setters. If a method needs a changed value, it returns a new instance.

        Getters that return a mutable field also copy or wrap it, otherwise a caller can mutate the inside of an "immutable" object. String, Integer, and records with immutable components are the everyday examples.

        Immutability helps interviews and production for the same reason: the object is safe to share across threads without extra locking, and it is safe as a HashMap key because equals and hashCode cannot change while the key is stored.
        """,
        "java",
        """
        public final class LessonId {
            private final String value;
            public LessonId(String value) { this.value = value; }
            public String value() { return value; }
        }

        LessonId id = new LessonId("java-hashmap");
        // no setter; a change would be a new LessonId
        """,
    ),
    q(
        "java-sets",
        InterviewTopic.Java,
        "How do HashSet, LinkedHashSet, and TreeSet differ?",
        """
        All three are Sets: each element appears once, and membership uses the set's equality rule. HashSet is backed by a HashMap. It offers expected O(1) add, remove, and contains. It does not keep insertion order or sorted order. Elements need a correct equals and hashCode.

        LinkedHashSet is a HashSet that also keeps a linked list of entries. Iteration follows insertion order, which is useful when I need uniqueness and a stable display order. The extra links cost a little memory.

        TreeSet is a red-black tree. It keeps elements sorted by natural order or by a Comparator. add, remove, and contains are O(log n). Elements must be mutually comparable, and the ordering should agree with equals. I pick HashSet by default, LinkedHashSet when order of insertion matters, and TreeSet when I need sorted traversal or range queries.
        """,
        "java",
        """
        Set<String> hashed = new HashSet<>(List.of("Kotlin", "Java"));
        Set<String> insertion = new LinkedHashSet<>(List.of("Kotlin", "Java"));
        Set<String> sorted = new TreeSet<>(List.of("Kotlin", "Java"));
        System.out.println(sorted); // [Java, Kotlin]
        """,
    ),
    q(
        "java-comparable-comparator",
        InterviewTopic.Java,
        "What is the difference between Comparable and Comparator?",
        """
        Comparable is the natural order of a type. The class implements compareTo, and that order is used by TreeSet, TreeMap, and Collections.sort when no comparator is given. String and Integer already do this. The compareTo contract should be consistent with equals: if compareTo returns zero, equals should usually be true.

        Comparator is an external ordering. I use it when I need a different order from the natural one, or when the class cannot be changed. A comparator can sort lessons by minutes, then by title. Comparator.comparing and thenComparing make that readable.

        I do not subtract integers in compareTo if the values can overflow. Integer.compare is the safe form. A TreeSet that uses a comparator inconsistent with equals can treat two unequal objects as duplicates, which surprises callers.
        """,
        "java",
        """
        record Lesson(String title, int minutes) implements Comparable<Lesson> {
            public int compareTo(Lesson other) {
                return title.compareTo(other.title);
            }
        }

        List<Lesson> byMinutes = new ArrayList<>(lessons);
        byMinutes.sort(Comparator.comparingInt(Lesson::minutes));
        """,
    ),
    q(
        "java-fail-fast",
        InterviewTopic.Java,
        "What is a fail-fast iterator, and how is it different from a fail-safe one?",
        """
        A fail-fast iterator belongs to collections such as ArrayList and HashMap. The collection keeps a modification count. If the structure changes while I iterate, except through the iterator's own remove, the iterator throws ConcurrentModificationException. That is a best-effort check, not a thread-safety guarantee. It exists to catch a bug early instead of skipping or repeating elements.

        A fail-safe iterator works from a snapshot or from a weakly consistent view, so a concurrent change does not throw. CopyOnWriteArrayList copies the array on write, and its iterator sees the snapshot from the moment the iterator was created. ConcurrentHashMap iterators are weakly consistent: they do not throw, and they may reflect some concurrent updates.

        In a single-threaded loop I remove through Iterator.remove or through removeIf. I do not call list.remove inside a for-each loop. Across threads I choose a concurrent collection rather than hoping the fail-fast check will save me.
        """,
        "java",
        """
        List<String> names = new ArrayList<>(List.of("Ada", "Lin", "Ada"));
        names.removeIf(name -> name.equals("Ada")); // safe removal
        System.out.println(names); // [Lin]
        """,
    ),
    q(
        "java-wait-sleep",
        InterviewTopic.Java,
        "What is the difference between wait, notify, and sleep?",
        """
        sleep is a Thread method. It pauses the current thread for a time and does not release any lock the thread holds. I use it only for a simple delay, and even then a higher-level API is usually better. On Android I never sleep on the main thread.

        wait, notify, and notifyAll belong to Object and must be called while holding the monitor of that object. wait releases the monitor and parks the thread until another thread notifies, the wait times out, or the thread is interrupted. Because of spurious wakeups, I always wait inside a loop that rechecks the condition.

        notify wakes one waiter; notifyAll wakes every waiter. After the wait returns, the thread must reacquire the monitor before it continues. Modern code often uses java.util.concurrent locks, conditions, or blocking queues instead of raw wait and notify, but interviews still ask for the monitor rules.
        """,
        "java",
        """
        synchronized (lock) {
            while (!ready) {
                lock.wait(); // releases lock, waits for notify
            }
            useReadyState();
        }

        synchronized (lock) {
            ready = true;
            lock.notifyAll();
        }
        """,
    ),
    q(
        "java-callable-future",
        InterviewTopic.Java,
        "How do Callable and Future differ from Runnable?",
        """
        Runnable represents work that returns nothing and cannot throw a checked exception from run. It is the original task type for Thread and for many executors. Callable is the task that returns a value and may throw. I use Callable when the background work produces a result, such as a parsed file or a network response.

        Future is the handle for that result. get blocks until the task finishes, and it wraps a task failure in ExecutionException. I can cancel a Future, and isDone tells me whether it has finished. get with a timeout keeps the caller from waiting forever.

        An ExecutorService is what ties them together: submit a Callable, get a Future. In newer Java I may also mention CompletableFuture for chaining, but the interview core is still Runnable for fire-and-forget work and Callable plus Future for a result.
        """,
        "java",
        """
        ExecutorService pool = Executors.newSingleThreadExecutor();
        Future<Integer> future = pool.submit(() -> {
            return Files.readString(Path.of("count.txt")).trim().length();
        });
        System.out.println(future.get());
        pool.shutdown();
        """,
    ),
    q(
        "java-pass-by-value",
        InterviewTopic.Java,
        "Is Java pass by value or pass by reference?",
        """
        Java is always pass by value. The method receives a copy of the argument. For a primitive, that copy is the number or the boolean, so changing the parameter does not change the caller's variable. For an object, the copy is the reference. The method and the caller then point to the same object, so a change to the object's fields is visible to the caller.

        Reassigning the parameter is different. If the method sets the parameter to a new object, only the copy changes. The caller's variable still points to the original object. That is the example I use to show that Java does not pass the variable itself.

        This also explains why a method can fill a list that the caller owns, and why swapping two object parameters inside a method does not swap the caller's variables.
        """,
        "java",
        """
        static void rename(StringBuilder name) {
            name.append(" Lovelace");          // caller sees this
            name = new StringBuilder("Grace"); // only the local copy changes
        }

        StringBuilder name = new StringBuilder("Ada");
        rename(name);
        System.out.println(name); // Ada Lovelace
        """,
    ),
    q(
        "java-static",
        InterviewTopic.Java,
        "What does static mean, and when does a static initializer run?",
        """
        A static field or method belongs to the class, not to one instance. There is one copy of a static field, shared by every instance. A static method has no this and can be called without constructing an object. main is static because the JVM has not created an instance of the class yet.

        A static initializer block runs once, when the class is initialized. Class initialization happens on first active use: constructing an instance, calling a static method, or reading a non-constant static field. The JVM initializes the class under a lock, so two threads do not run the static initializer at the same time.

        I keep static state small and thread-safe. A static mutable cache is a common leak, and a static method that depends on hidden global state is hard to test. Constants that are compile-time values are static final.
        """,
        "java",
        """
        class Counter {
            static int created;
            static {
                created = 0; // runs once, when Counter is initialized
            }
            Counter() { created++; }
        }
        """,
    ),
    q(
        "java-optional",
        InterviewTopic.Java,
        "When should you use Optional, and when should you avoid it?",
        """
        Optional is a container that either holds a value or is empty. It is useful as a return type when a method may have no result, because the caller must face that possibility instead of receiving a silent null. orElse, orElseGet, map, and ifPresent make the empty case explicit.

        I do not use Optional for every field, and I do not use it as a method parameter just to look modern. A parameter that may be absent is often clearer as an overload or as a nullable reference with a documented rule. Optional is also a poor fit for serialization and for entity fields.

        I never call get without checking. isPresent followed by get is the long form; orElseThrow or ifPresent is usually clearer. Optional.of rejects null, Optional.ofNullable accepts it, and Optional.empty is the empty value.
        """,
        "java",
        """
        static Optional<String> findTitle(Map<String, String> titles, String id) {
            return Optional.ofNullable(titles.get(id));
        }

        String title = findTitle(titles, "java-optional").orElse("Untitled");
        """,
    ),
    q(
        "java-string-pool",
        InterviewTopic.Java,
        "What is the string pool, and why can == be true for one pair of equal strings and false for another?",
        """
        The JVM keeps a pool of interned strings. A string literal is interned, so two literals with the same characters usually refer to the same object. That is why "Java" == "Java" can be true. The pool exists because strings are common and immutable, so sharing them saves memory.

        A string built at runtime, for example with new String("Java") or with a concatenation that is not a compile-time constant, is a different object even when the characters match. == is then false, while equals is true. intern() looks up or adds the string in the pool, but I do not use it as a substitute for equals.

        In an interview I say the rule plainly: use equals to compare string content. Use == only when I intentionally want identity. The same warning applies to boxed integers outside the cached range.
        """,
        "java",
        """
        String a = "Java";
        String b = "Java";
        String c = new String("Java");
        System.out.println(a == b);      // true: same interned literal
        System.out.println(a == c);      // false: c is a new object
        System.out.println(a.equals(c)); // true: same characters
        """,
    ),
    q(
        "java-erasure",
        InterviewTopic.Java,
        "What is type erasure, and what can you not do with a generic type at runtime?",
        """
        Generics are a compile-time check. After compilation, the JVM sees the raw type. List<String> and List<Integer> are both List at runtime. The compiler inserts casts where a value leaves the generic API. That is why a wrong cast can still throw ClassCastException if unchecked code put the wrong type into the list.

        Because of erasure, I cannot write new T(), new T[10], or value instanceof List<String>. I also cannot overload two methods that erase to the same signature, such as print(List<String>) and print(List<Integer>). A generic class cannot extend Throwable.

        When I need the type at runtime, I pass a Class<T> token, or I keep the type in an array that I create from that token. Interviews often ask this after HashMap, because Map<String, Integer> does not keep String and Integer in the class file.
        """,
        "java",
        """
        static <T> T first(List<T> values, Class<T> type) {
            Object value = values.get(0);
            return type.cast(value); // T is gone at runtime; the token remains
        }

        String title = first(List.of("Java"), String.class);
        """,
    ),
    q(
        "java-wildcards",
        InterviewTopic.Java,
        "What do ? extends T and ? super T mean?",
        """
        A wildcard describes what a generic API accepts. ? extends T is a producer. I can read T values out of List<? extends Number>, because every element is at least a Number. I cannot add a Number to it, because the list might actually be a List<Integer>, and a Double would then be illegal.

        ? super T is a consumer. I can add a T to List<? super Integer>, because the list is Integer or some parent, so an Integer fits. I can only read Object back, because the exact element type is unknown. The usual memory line is PECS: producer extends, consumer super.

        I use extends on a source I only read, such as Collections.max. I use super on a destination I only write, such as a Comparator or a copy target. List<Number> is not a parent of List<Integer>; wildcards are what make the API flexible without breaking type safety.
        """,
        "java",
        """
        static double sum(List<? extends Number> values) {
            double total = 0;
            for (Number value : values) total += value.doubleValue();
            return total; // read is safe; values.add(1) would not compile
        }

        static void addIds(List<? super Integer> out) {
            out.add(1); // write is safe
        }
        """,
    ),
    q(
        "java-streams",
        InterviewTopic.Java,
        "How does a Stream differ from a loop, and why are intermediate operations lazy?",
        """
        A Stream is a pipeline over a source. Intermediate operations such as filter, map, and sorted describe the work. They do not run until a terminal operation such as collect, count, or findFirst asks for a result. That laziness lets the pipeline stop early: findFirst can finish after the first match instead of mapping the whole list.

        A loop is eager and usually easier when I need indexes, checked exceptions, or several results at once. A Stream is a good fit for a transformation that reads as a sequence of steps. I do not reuse a Stream after a terminal operation; the pipeline is consumed.

        Parallel streams are not a free speedup. They use the common ForkJoinPool, and they are a poor fit for small lists, IO, or shared mutable state. In an interview I say I reach for a sequential stream for a clear transformation, and I stay with a loop when the loop is easier to debug.
        """,
        "java",
        """
        List<String> longTitles = List.of("Java", "Kotlin", "Android").stream()
            .filter(title -> title.length() > 4)
            .map(String::toUpperCase)
            .toList(); // terminal operation runs the pipeline
        System.out.println(longTitles); // [KOTLIN, ANDROID]
        """,
    ),
    q(
        "java-nested-classes",
        InterviewTopic.Java,
        "What is the difference between an inner class and a static nested class?",
        """
        A static nested class belongs to the outer class, not to an instance. I can construct it without an outer object: new Outer.Nested(). It cannot read the outer instance fields, because there is no outer instance. I use it for a helper that is part of the outer type but does not need the outer state.

        An inner class, declared without static, holds a hidden reference to the outer instance. It can read the outer fields, including private ones. That hidden reference is the interview trap: if the inner object lives longer than the outer object, the outer object cannot be collected. On Android, a non-static Handler or listener inside an Activity is the classic leak.

        I prefer a static nested class unless the nested object truly needs the outer instance. If a callback must outlive the screen, I do not let it capture the Activity.
        """,
        "java",
        """
        class Lesson {
            private final String title = "HashMap";

            static class Id {
                String value() { return "java-hashmap"; } // no Lesson instance
            }

            class Printer {
                String text() { return title; } // holds the outer Lesson
            }
        }
        """,
    ),
    q(
        "java-access",
        InterviewTopic.Java,
        "How do private, package-private, protected, and public differ?",
        """
        Access modifiers decide who can see a member. private is visible only inside the declaring class. I use it for fields and helpers that are part of the implementation. Package-private, the default when I write no modifier, is visible to other classes in the same package. It is useful for a package that collaborates internally and hides that API from the rest of the app.

        protected is visible in the same package and in subclasses, even subclasses in another package. I use it for a hook that a subclass must override or call. public is visible everywhere the class itself is visible. A public method on a package-private class is still unreachable from outside the package, because the class cannot be named there.

        In an interview I connect this to encapsulation. Fields stay private. I widen access only when a caller has a real reason to use the member. protected is not "public for children"; it is still part of the API a subclass depends on.
        """,
        "java",
        """
        public class Account {
            private int cents;                 // only Account
            void audit() {}                    // same package
            protected void onChanged() {}      // package and subclasses
            public int balance() { return cents; }
        }
        """,
    ),
    q(
        "java-init-order",
        InterviewTopic.Java,
        "In what order do static initializers, instance initializers, and constructors run?",
        """
        When a class is first used, the JVM runs static field initializers and static blocks in the order they appear in the source. That happens once per class loader. After that, creating an instance runs the superclass constructor first. Then the subclass instance field initializers and instance blocks run, and finally the subclass constructor body.

        This order explains a common bug. If a superclass constructor calls an overridable method, the subclass override can run before the subclass fields are initialized. The override then sees default values, not the values the subclass constructor is about to set. I do not call overridable methods from a constructor.

        I also keep constructors simple. Heavy work and calls that can fail belong after the object is fully built. Static initialization should not depend on another class that is still initializing, or the JVM can see a partially built static field.
        """,
        "java",
        """
        class Parent {
            Parent() { System.out.println("parent constructor"); }
        }

        class Child extends Parent {
            { System.out.println("child instance block"); }
            Child() { System.out.println("child constructor"); }
        }
        // new Child() prints: parent constructor, child instance block, child constructor
        """,
    ),
    q(
        "java-autoboxing",
        InterviewTopic.Java,
        "What is autoboxing, and why can Integer == Integer surprise you?",
        """
        Autoboxing converts a primitive to its wrapper, and unboxing converts the wrapper back. The compiler inserts Integer.valueOf and intValue. That is convenient in collections, because List<Integer> cannot hold a raw int. The cost is an object, and unboxing a null wrapper throws NullPointerException.

        == on two Integer values compares identity, not numeric value. The JVM caches Integer objects from -128 to 127. Inside that range, two boxed values can be the same object, so == looks true. Outside that range, boxing usually creates new objects, so == is false even when the numbers match. equals compares the value.

        I use equals, or I unbox and compare primitives, when I mean numeric equality. I also avoid a Map<String, Integer> lookup that I immediately unbox without checking for null.
        """,
        "java",
        """
        Integer a = 127;
        Integer b = 127;
        Integer c = 128;
        Integer d = 128;
        System.out.println(a == b);      // true: cached
        System.out.println(c == d);      // false: two objects
        System.out.println(c.equals(d)); // true: same value
        """,
    ),
    q(
        "java-bigdecimal",
        InterviewTopic.Java,
        "Why should money not be stored in a double, and how does BigDecimal help?",
        """
        double is binary floating point. Many decimal fractions, including 0.1, cannot be stored exactly. Adding money in double can produce a value such as 0.30000000000000004. For display that may look fine after rounding, but for a balance, a tax, or a comparison it is the wrong type.

        BigDecimal stores a decimal value with a scale. I construct it from a String or from BigDecimal.valueOf, not from a double, because the double constructor copies the binary approximation. I choose a rounding mode explicitly when I divide. equals also compares scale, so 1.0 and 1.00 are not equal; compareTo compares numeric value.

        In an interview I say I keep money in integer minor units, such as cents, or in BigDecimal. I do not use double for currency arithmetic.
        """,
        "java",
        """
        BigDecimal price = new BigDecimal("19.99");
        BigDecimal tax = new BigDecimal("1.60");
        BigDecimal total = price.add(tax);
        System.out.println(total); // 21.59

        // new BigDecimal(0.1) would keep the binary approximation. Use the String.
        """,
    ),
    q(
        "java-collection-map",
        InterviewTopic.Java,
        "How do Collection, Collections, and Map differ?",
        """
        Collection is the root interface for groups of elements: List, Set, and Queue. It defines add, remove, contains, size, and iteration. A List keeps order and allows duplicates. A Set rejects duplicates. A Queue is for holding elements until they are processed.

        Map is not a Collection. It stores key-value pairs, and each key appears once. I can view its keys as a Set, its values as a Collection, and its entries as a Set of Map.Entry. Interviews often ask this because people say "the collections framework" and then forget that Map sits beside Collection, not under it.

        Collections, with an s, is a utility class. It has static methods such as sort, unmodifiableList, synchronizedList, and emptyList. I do not confuse Collections.sort with a method on Collection. Arrays is the similar utility class for arrays.
        """,
        "java",
        """
        Collection<String> titles = new ArrayList<>();
        titles.add("Java");

        Map<String, Integer> minutes = new HashMap<>();
        minutes.put("Java", 12);

        Collections.sort((List<String>) titles);
        """,
    ),
    q(
        "java-linkedhashmap",
        InterviewTopic.Java,
        "How does LinkedHashMap differ from HashMap, and how can it act as an LRU cache?",
        """
        LinkedHashMap is a HashMap that also keeps a doubly linked list of entries. By default, iteration follows insertion order. HashMap makes no such promise. I use LinkedHashMap when I need a map and a stable order, for example a screen that shows entries in the order they were added.

        The constructor LinkedHashMap(capacity, loadFactor, true) switches the list to access order. get and put then move the entry to the end. If I override removeEldestEntry to return true when size passes a limit, the eldest entry is dropped after an insertion. That is a small LRU cache.

        The cache is not thread-safe. Across threads I wrap the policy myself or use a concurrent cache. I also do not use access-order iteration while I am reading, because a get mutates the order.
        """,
        "java",
        """
        Map<String, String> cache = new LinkedHashMap<>(16, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > 2;
            }
        };
        cache.put("a", "Java");
        cache.put("b", "Kotlin");
        cache.get("a");
        cache.put("c", "Android"); // drops b, the least recently used
        """,
    ),
    q(
        "java-priorityqueue",
        InterviewTopic.Java,
        "How does PriorityQueue order elements, and what does poll return?",
        """
        PriorityQueue is a binary heap. The head is the least element according to natural order or a Comparator. offer adds an element and restores the heap. poll removes and returns the head. peek looks at the head without removing it. offer and poll are O(log n); peek is O(1).

        Iteration does not walk the queue in priority order. The iterator follows the internal heap array. If I need sorted output, I poll until the queue is empty. The queue does not allow null, because null cannot be compared.

        I use it for a work queue where the next item is the smallest deadline, the highest priority, or the next event time. I do not use it when I need FIFO order; ArrayDeque is the usual queue for that.
        """,
        "java",
        """
        PriorityQueue<Integer> minutes = new PriorityQueue<>();
        minutes.offer(16);
        minutes.offer(8);
        minutes.offer(12);
        System.out.println(minutes.poll()); // 8, the smallest
        System.out.println(minutes.poll()); // 12
        """,
    ),
    q(
        "java-interrupt",
        InterviewTopic.Java,
        "How does thread interruption work, and what should a blocked method do?",
        """
        Interruption is a cooperative signal. interrupt() sets the interrupted flag on the target thread. It does not stop the thread by force. If the thread is blocked in wait, sleep, join, or many blocking queue methods, that call throws InterruptedException and clears the flag. If the thread is running, it keeps running until it checks the flag or calls a blocking method.

        When I catch InterruptedException, I either stop the work or restore the interrupt with Thread.currentThread().interrupt() and return. Swallowing the exception hides the cancellation request, and the caller thinks the thread ignored the stop. A loop that does CPU work should check Thread.currentThread().isInterrupted().

        On Android I prefer coroutine cancellation or a Future cancel over raw threads, but interviews still ask for the flag and the exception. The rule is the same: cancellation is a request, and the worker has to notice it.
        """,
        "java",
        """
        Thread worker = new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(200);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // restore the flag
            }
        });
        worker.start();
        worker.interrupt();
        """,
    ),
    q(
        "java-daemon",
        InterviewTopic.Java,
        "What is a daemon thread, and when does the JVM exit?",
        """
        A daemon thread is a background helper. The JVM exits when only daemon threads remain. A user thread keeps the JVM alive until it finishes. Garbage collection and some timers run as daemon threads. main is a user thread.

        I mark a thread as daemon before start, with setDaemon(true). After start, that call throws. A daemon thread can be stopped abruptly when the JVM exits, so I do not use it for work that must finish, such as writing a file. finally blocks in a daemon thread may never run if the process ends.

        In an application I shut down executors explicitly. Relying on daemon threads to make the process exit is fragile, because another library thread may still be a user thread and keep the JVM alive.
        """,
        "java",
        """
        Thread helper = new Thread(() -> {
            while (true) {
                // background helper; JVM may exit while this is running
            }
        });
        helper.setDaemon(true);
        helper.start();
        """,
    ),
    q(
        "java-classloader",
        InterviewTopic.Java,
        "What does a class loader do, and what is parent-first delegation?",
        """
        A class loader finds the bytes for a class and defines the Class object. The bootstrap loader loads the core JDK classes. The platform and application loaders load the rest. A class is identified by its name and its defining loader, so the same class name loaded by two loaders is two different types.

        Parent-first delegation means a loader asks its parent before it tries to load the class itself. That keeps application code from replacing java.lang.String with a fake. Only if the parent cannot find the class does the child loader look on its own path.

        Android uses its own class loading for APKs and for dynamic features, but the interview idea is the same: classes come from a loader, and a leak can keep a loader alive. A static cache that holds classes from a discarded loader is a real leak in a long-lived process.
        """,
        "java",
        """
        ClassLoader loader = Lesson.class.getClassLoader();
        Class<?> type = loader.loadClass("book.Lesson");
        System.out.println(type.getName());
        System.out.println(type.getClassLoader() == loader);
        """,
    ),
    q(
        "java-copy",
        InterviewTopic.Java,
        "What is the difference between a shallow copy and a deep copy?",
        """
        A shallow copy creates a new outer object and copies the field values. If a field is a reference, both objects point to the same nested object. Changing the nested list through one copy changes what the other copy sees. Object.clone is shallow unless I override it and copy the nested state myself.

        A deep copy also copies the nested objects that the outer object owns. After a deep copy, the two graphs do not share mutable state. Immutable nested values, such as String, can be shared, because nobody can change them.

        I do not use clone in new code if I can write a copy constructor or a factory. clone is easy to get wrong: the class must implement Cloneable, the nested fields must be copied, and the method is protected on Object. For a value object, a copy constructor is clearer.
        """,
        "java",
        """
        final class Lesson {
            final List<String> tags;
            Lesson(List<String> tags) { this.tags = new ArrayList<>(tags); }
            Lesson copy() { return new Lesson(tags); } // deep enough: new list, immutable strings
        }
        """,
    ),
    q(
        "java-serialization",
        InterviewTopic.Java,
        "What does Serializable do, and what are the usual pitfalls?",
        """
        Serializable is a marker interface. It tells Java's built-in serialization that an object graph can be written to a stream and read back. serialVersionUID is the version stamp. If I change the class and leave the old UID, deserialization can fail or restore the wrong shape. If I omit the UID, the compiler generates one from the class shape, and a small change can break compatibility.

        transient fields are skipped. static fields are not part of the object. A deserialized object is created without calling the constructor, so invariants that the constructor enforced may be missing unless readObject checks them. Nested objects must also be serializable, or the write fails.

        I treat Java serialization as a legacy format. It is brittle across versions and unsafe if I deserialize untrusted bytes. For a file or a network payload I prefer an explicit format such as JSON, and I validate the data after reading.
        """,
        "java",
        """
        final class Note implements Serializable {
            private static final long serialVersionUID = 1L;
            private final String text;
            private transient String scratch; // not written
            Note(String text) { this.text = text; }
        }
        """,
    ),
    q(
        "java-enum",
        InterviewTopic.Java,
        "Why is an enum better than a set of int constants?",
        """
        An enum is a real type. Each constant is a singleton instance of that type. The compiler rejects a method that expects Level if I pass an unrelated int. An int constant has no such check, and two unrelated constants can share the same number.

        Enums can have fields, constructors, and methods. I can attach a label or a code to each constant. values() returns the constants, and valueOf parses a name. switch on an enum can be exhaustive. Because each constant is created once, an enum is also a safe singleton when I need one instance with behavior.

        I compare enum constants with ==, because each constant is a single instance. I do not persist the ordinal, because adding a constant in the middle changes later ordinals. I persist the name, or an explicit stable code.
        """,
        "java",
        """
        enum Level {
            BEGINNER(1), INTERMEDIATE(2);
            final int code;
            Level(int code) { this.code = code; }
        }

        Level level = Level.BEGINNER;
        System.out.println(level == Level.BEGINNER); // true
        System.out.println(level.code);              // 1
        """,
    ),
    q(
        "java-threadlocal",
        InterviewTopic.Java,
        "What is ThreadLocal, and how can it leak?",
        """
        ThreadLocal gives each thread its own value. get and set read and write the value for the current thread only. I use it for a per-thread helper that is awkward to pass through every call, such as a date formatter that is not thread-safe, or a request id in a server thread.

        The leak happens in a thread pool. The thread lives after the task finishes, and the ThreadLocal map lives on the thread. If I never call remove, the value stays reachable for as long as the pooled thread lives. On a large object, that is a leak. InheritableThreadLocal also copies the value to child threads, which is rarely what I want in a pool.

        I set the value at the start of the task and remove it in a finally block. I do not use ThreadLocal as a general substitute for passing a parameter.
        """,
        "java",
        """
        static final ThreadLocal<String> REQUEST = new ThreadLocal<>();

        static void handle(String id) {
            REQUEST.set(id);
            try {
                System.out.println(REQUEST.get());
            } finally {
                REQUEST.remove(); // pooled thread must not keep the value
            }
        }
        """,
    ),
    q(
        "java-happens-before",
        InterviewTopic.Java,
        "What does happens-before mean in the Java Memory Model?",
        """
        The Java Memory Model says which writes one thread is guaranteed to see. Without a happens-before edge, a thread can see a stale value, or even see writes in an order that looks impossible. Compiler and CPU reordering are allowed as long as a single thread cannot observe the difference.

        Happens-before comes from program order in one thread, from unlocking a monitor before another thread locks the same monitor, from a volatile write before a later volatile read of the same field, from Thread.start before the started thread runs, and from a thread finishing before another thread returns from join. If action A happens-before action B, B sees A's writes.

        This is why a flag shared across threads should be volatile or protected by a lock. A plain boolean can stay invisible to the other thread. I do not rely on "it worked in my test" as proof that a data race is safe.
        """,
        "java",
        """
        volatile boolean ready;
        String title;

        void publish() {
            title = "Java";
            ready = true; // volatile write happens-before a later read of ready
        }

        void read() {
            if (ready) System.out.println(title); // sees "Java"
        }
        """,
    ),
    q(
        "java-weakhashmap",
        InterviewTopic.Java,
        "How do strong, soft, and weak references differ, and when is WeakHashMap useful?",
        """
        A strong reference is an ordinary reference. As long as it exists, the collector cannot reclaim the object. A weak reference does not keep the object alive. After the only remaining references are weak, the collector may clear them, and get returns null. A soft reference is also reclaimable, but the collector prefers to keep it while memory is plentiful. Soft references were used for memory-sensitive caches.

        WeakHashMap uses weak keys. When a key is no longer strongly reachable, the entry can disappear. That is useful when the key is an object whose lifetime I do not control, and I want metadata to vanish with it. The value is strongly held, so a value that points back to the key can keep the entry alive. I do not use WeakHashMap as a normal cache of strings, because interned or otherwise retained keys never disappear.

        I mention that finalize and cleaners are not a substitute for these references. If I need cleanup, I use an explicit close or a lifecycle callback.
        """,
        "java",
        """
        Map<Object, String> notes = new WeakHashMap<>();
        Object key = new Object();
        notes.put(key, "draft");
        key = null; // the entry may disappear after GC, because the key is only weak
        """,
    ),
    q(
        "java-latches",
        InterviewTopic.Java,
        "How do CountDownLatch, CyclicBarrier, and Semaphore differ?",
        """
        CountDownLatch starts with a count. Threads call countDown when their part is done, and a waiter blocks in await until the count reaches zero. The latch is one-shot: it cannot be reset. I use it when one thread must wait for several tasks to finish, or when several threads must wait for one start signal.

        CyclicBarrier waits for a fixed number of threads to arrive. When the last thread arrives, all of them continue, and the barrier resets for the next round. I use it for a staged computation where each phase waits for every worker.

        Semaphore holds a number of permits. acquire takes a permit and blocks if none remain. release returns a permit. I use it to limit how many threads enter a section, such as at most three concurrent downloads. A mutex is a semaphore with one permit, but ReentrantLock is usually clearer for that case.
        """,
        "java",
        """
        CountDownLatch ready = new CountDownLatch(2);
        Semaphore slots = new Semaphore(3);

        void worker() throws InterruptedException {
            slots.acquire();
            try {
                ready.countDown();
            } finally {
                slots.release();
            }
        }
        """,
    ),
    q(
        "java-blockingqueue",
        InterviewTopic.Java,
        "How does a BlockingQueue implement a producer and consumer?",
        """
        A BlockingQueue adds waiting to a queue. put blocks while the queue is full. take blocks while the queue is empty. That wait is the coordination: a producer does not overflow the queue, and a consumer does not spin on an empty queue. offer and poll with a timeout are the bounded forms.

        ArrayBlockingQueue has a fixed capacity and is backed by an array. LinkedBlockingQueue can be bounded or effectively unbounded. I prefer a bound, because an unbounded queue turns a slow consumer into a memory leak. SynchronousQueue has no capacity: a put waits for a take.

        This is the usual replacement for a hand-written wait and notify loop. The producer puts work, the consumer takes work, and poison values or interruption stop the consumer. I still shut the executor down when the component stops.
        """,
        "java",
        """
        BlockingQueue<String> jobs = new ArrayBlockingQueue<>(8);

        void produce() throws InterruptedException {
            jobs.put("sync-notes"); // waits if the queue is full
        }

        String consume() throws InterruptedException {
            return jobs.take(); // waits if the queue is empty
        }
        """,
    ),
    q(
        "java-completablefuture",
        InterviewTopic.Java,
        "How does CompletableFuture differ from a plain Future?",
        """
        Future lets me wait for one result with get. I cannot attach a callback, and I cannot easily combine two futures. CompletableFuture is a Future that can also be completed by code, and that can chain the next step. thenApply transforms the value. thenCompose chains another asynchronous step. thenCombine joins two independent results.

        exceptionally and handle deal with failure. A stage runs on the thread that completed the previous stage, or on the executor I pass to thenApplyAsync. I do not block the UI thread with join. I also do not start a chain and ignore a failure; an unused failed future can hide the error until later.

        I use CompletableFuture when the work is already callback-shaped. For new Kotlin code, coroutines are often clearer, but Java interviews still expect the Future limitation and the thenApply chain.
        """,
        "java",
        """
        CompletableFuture<String> title = CompletableFuture
            .supplyAsync(() -> "Java")
            .thenApply(String::toUpperCase);
        System.out.println(title.join()); // JAVA
        """,
    ),
)

private fun kotlinInterviewQuestions() = listOf(
    q(
        "kotlin-vs-java",
        InterviewTopic.Kotlin,
        "What are the main differences between Kotlin and Java?",
        """
        Kotlin compiles to JVM bytecode and can call Java, so the runtime model is familiar: the same heap, the same threads, and the same libraries. The language is stricter and shorter. Types are non-null unless I add ?, so many null pointer failures move to compile time. Classes are final by default. val and var replace the habit of writing final everywhere. Functions are values, and a lot of Java boilerplate becomes a data class, an extension, or a lambda.

        Kotlin has no checked exceptions. A Java method that throws IOException can still throw, but the Kotlin caller is not forced to declare it. Default arguments, named arguments, and properties reduce overload noise. Java sees Kotlin properties as getters and setters, and it sees default arguments as one full method unless I add @JvmOverloads.

        I also mention what stays the same. Kotlin does not remove the need to understand the JVM, Java collections, or Android lifecycle. Interop is part of the job: platform types from Java, SAM conversions, and @JvmStatic on companion members.
        """,
        "kotlin",
        """
        data class User(val id: String, val name: String)

        fun greet(user: User) = "Hello, ${'$'}{user.name}"
        """,
    ),
    q(
        "kotlin-val-var",
        InterviewTopic.Kotlin,
        "What is the difference between val and var?",
        """
        val is a read-only reference. I assign it once, either at declaration or in an initializer. var is a mutable reference and can be reassigned. I prefer val unless the code must rebind the name, because a name that never changes is easier to reason about.

        val does not freeze the object. A val list can still be a MutableList, and I can add to it. What I cannot do is point that val at a different list. If I need the list itself to be read-only, I use List rather than MutableList. Deep immutability is a separate question: the elements can still change.

        In an interview I compare this with Java final. final also means the variable cannot be reassigned. Kotlin makes the choice visible on every property, and a val in a class becomes a getter with no setter.
        """,
        "kotlin",
        """
        val names = mutableListOf("Ada")
        names.add("Lin")                 // allowed: the list can change
        // names = mutableListOf()       // not allowed: val cannot be reassigned

        var title = "Draft"
        title = "Ready"                  // allowed: var can be reassigned
        """,
    ),
    q(
        "kotlin-null-safety",
        InterviewTopic.Kotlin,
        "How does Kotlin null safety work?",
        """
        A type without ? cannot hold null. String is always a string. String? may be a string or null. The compiler will not let me call a member on a nullable value until I prove it is present: a null check, a safe call, or an explicit assertion. After a successful null check, the compiler smart-casts the value to the non-null type.

        This is why Kotlin interviews spend so much time on null. The goal is to move NullPointerException from runtime to compile time. The remaining hole is Java interop. A Java method that returns String is a platform type, written String!, and Kotlin does not force a check. I treat platform types as nullable at the boundary and convert them into a real Kotlin type immediately.

        I avoid !! in ordinary code. It turns the null check off and throws if I was wrong. Prefer a check, ?., or ?:.
        """,
        "kotlin",
        """
        fun lengthOf(text: String?): Int {
            if (text == null) return 0
            return text.length // smart cast to String
        }
        """,
    ),
    q(
        "kotlin-elvis-safe",
        InterviewTopic.Kotlin,
        "What do ?., ?:, and !! do?",
        """
        ?. is the safe call. If the receiver is null, the whole expression becomes null and the rest of the chain is skipped. If the receiver is present, the call runs as usual. I chain safe calls when each step may be missing.

        ?: is the Elvis operator. It supplies a fallback when the left side is null. I use it to turn a nullable result into a default, or to return early with return or throw on the right side. The combination raw?.trim() ?: "Anonymous" is the usual interview example.

        !! asserts that a value is not null. If it is null, the runtime throws NullPointerException. I reserve !! for a case I have already proved, or for a test. In production UI code I treat !! as a smell, because the compiler had already offered a safer path.
        """,
        "kotlin",
        """
        fun displayName(raw: String?): String =
            raw?.trim()?.takeIf { it.isNotEmpty() } ?: "Anonymous"
        """,
    ),
    q(
        "kotlin-lateinit-lazy",
        InterviewTopic.Kotlin,
        "When do you use lateinit instead of lazy?",
        """
        lateinit is for a var that cannot be set in the constructor but will be set before anyone reads it. Framework injection and Android view binding are the usual cases. The property must be a non-null reference type, not a primitive. If I read it too early, Kotlin throws UninitializedPropertyAccessException. I can ask whether it is initialized with ::title.isInitialized.

        lazy is for a val that should be computed on first read and then cached. The lambda runs once, and later reads return the stored value. By default lazy is synchronized, so two threads do not both run the initializer. I use it for an expensive object that not every code path needs.

        The interview distinction is timing and mutability. lateinit is a mutable property filled by someone else. lazy is a read-only value computed by the property itself.
        """,
        "kotlin",
        """
        class Screen {
            lateinit var title: String
            val header: String by lazy { title.uppercase() }

            fun bind(raw: String) {
                title = raw
                println(header)
            }
        }
        """,
    ),
    q(
        "kotlin-data-class",
        InterviewTopic.Kotlin,
        "What does a data class generate?",
        """
        A data class generates equals, hashCode, toString, copy, and componentN functions for the properties declared in the primary constructor. Equality is by those properties, not by identity. That is why a data class is a natural map key or set element, as long as the properties used in equals do not change.

        copy returns a new instance and lets me replace some properties by name. component functions enable destructuring, such as val (id, minutes) = lesson. Properties declared only in the class body are not part of equals, hashCode, toString, or copy.

        I still think about mutability. A data class with a var property can change after it is used as a key. I also do not expect a data class to be a deep copy unless the properties themselves are immutable.
        """,
        "kotlin",
        """
        data class Lesson(val id: String, val minutes: Int)

        val first = Lesson("null-safety", 12)
        val longer = first.copy(minutes = 16)
        println(first == Lesson("null-safety", 12)) // true
        val (id, minutes) = first
        """,
    ),
    q(
        "kotlin-object-companion",
        InterviewTopic.Kotlin,
        "What is the difference between object and companion object?",
        """
        object declares a singleton. The instance is created lazily and safely, and I call its members through the object name. I use it for a stateless helper or for a single shared policy object. It is not a replacement for dependency injection when tests need a fake.

        A companion object belongs to a class. Its members are the Kotlin place for what Java often puts in static methods or fields, including factory functions. From Kotlin I call Counter.fromZero(). From Java the same member is reached through Counter.Companion unless I mark it @JvmStatic. A class can have only one companion.

        I also mention object expressions: an anonymous object can implement an interface on the spot. That is different from a named singleton.
        """,
        "kotlin",
        """
        class Counter private constructor(val start: Int) {
            companion object {
                fun fromZero() = Counter(0)
            }
        }

        val counter = Counter.fromZero()
        """,
    ),
    q(
        "kotlin-sealed",
        InterviewTopic.Kotlin,
        "Why use a sealed class or sealed interface?",
        """
        A sealed type restricts its direct subclasses to the same module and package. The compiler knows the full set of cases. A when on a sealed value can be exhaustive, so if I add a new case the compiler tells me where the when is no longer complete. That is the main reason I use it.

        Sealed types fit UI state, network results, and other closed sets of outcomes: Loading, Ready, and Failed. Each case can carry its own data. A sealed interface is useful when the cases also need to implement another interface or extend another class, because a class can implement several interfaces but extend only one class.

        I prefer a sealed hierarchy over a string status or a set of boolean flags. The when then reads as the interview answer: every state is named, and none is forgotten.
        """,
        "kotlin",
        """
        sealed interface Load {
            data object Loading : Load
            data class Ready(val text: String) : Load
            data class Failed(val message: String) : Load
        }

        fun label(state: Load) = when (state) {
            Load.Loading -> "Loading"
            is Load.Ready -> state.text
            is Load.Failed -> state.message
        }
        """,
    ),
    q(
        "kotlin-extensions",
        InterviewTopic.Kotlin,
        "What is an extension function, and what can it not do?",
        """
        An extension adds a function that is called like a member. Inside the function the receiver is this. The class itself is not modified, and no new member is inserted into the bytecode of that class. The call is resolved statically from the declared type of the receiver, not from the runtime type.

        Because resolution is static, an extension cannot override a member. If a member and an extension have the same signature, the member wins. An extension also cannot access private members of the receiver. It can be declared on a nullable receiver, which is how String?.isNullOrBlank works.

        I use extensions for small, readable helpers on types I do not own. I do not use them to hide a large API or to pretend a utility is part of a class's encapsulation.
        """,
        "kotlin",
        """
        fun String.wordCount(): Int =
            trim().split(Regex("\\s+")).count { it.isNotEmpty() }

        println("Java Kotlin Android".wordCount()) // 3
        """,
    ),
    q(
        "kotlin-coroutines-threads",
        InterviewTopic.Kotlin,
        "How are coroutines different from threads?",
        """
        A thread is an operating-system worker with its own stack. Creating many threads is expensive, and a blocked thread wastes that worker until the blocking call returns. A coroutine is a suspendable computation. It can pause without blocking the thread, and later resume on a thread from a dispatcher. Many coroutines can share a small pool.

        The practical difference is delay versus Thread.sleep. delay suspends the coroutine and frees the thread for other work. Thread.sleep holds the thread. Coroutines do not replace threads: a dispatcher still owns real threads, and a blocking Java call still blocks the thread that runs it. That is why I move blocking IO onto Dispatchers.IO.

        On Android I start UI-related work in a lifecycle-aware scope, and I cancel it when the screen is gone. A coroutine that outlives the screen can update a destroyed view or leak the Activity.
        """,
        "kotlin",
        """
        suspend fun loadTitle(): String {
            delay(100) // suspends, does not block the thread
            return "Interview"
        }
        """,
    ),
    q(
        "kotlin-suspend",
        InterviewTopic.Kotlin,
        "What does suspend mean?",
        """
        A suspend function can pause and resume later without blocking the thread. It may call other suspend functions, and it may call ordinary functions. The compiler turns it into a state machine and adds a Continuation parameter. Each suspension point saves enough state to resume.

        I can call a suspend function from a coroutine or from another suspend function. I cannot call it from ordinary blocking code unless I enter a coroutine builder. runBlocking is for tests and for a main function, not for an Android click handler, because it blocks the current thread.

        suspend does not mean "runs on a background thread". A suspend function can resume on the main thread. The dispatcher decides where it runs. The suspend modifier only means the function is allowed to pause.
        """,
        "kotlin",
        """
        suspend fun fetchUser(id: String): String {
            delay(50)
            return "user-${'$'}id"
        }
        """,
    ),
    q(
        "kotlin-launch-async",
        InterviewTopic.Kotlin,
        "What is the difference between launch and async?",
        """
        launch starts a coroutine and returns a Job. I use it for work that does not produce a value for the caller, such as saving a note or updating a cache. I can cancel the Job, and I can join it if I need to wait for completion. A failure in launch is delivered to the parent or to the CoroutineExceptionHandler, depending on the scope.

        async starts a coroutine and returns a Deferred. I call await to get the value or the exception. async is the right tool when I want two independent results and then combine them. If I never await, a failure can sit unnoticed until the parent is cancelled, so I do not use async when I ignore the result.

        Both inherit the parent scope. Cancelling the parent cancels both. I start them inside a structured scope, not in GlobalScope.
        """,
        "kotlin",
        """
        coroutineScope {
            val title = async { "Kotlin" }
            launch { println("loading") }
            println(title.await())
        }
        """,
    ),
    q(
        "kotlin-dispatchers",
        InterviewTopic.Kotlin,
        "What are Dispatchers, and what is structured concurrency?",
        """
        A dispatcher decides which thread or pool runs a coroutine. Dispatchers.Main runs on the UI thread, which is where I touch views. Default is for CPU work such as sorting or parsing. IO is for blocking disk and network calls, and its pool is larger because those calls spend time waiting. withContext switches dispatcher for a block and then returns.

        Structured concurrency means a coroutine belongs to a parent scope. Cancelling the parent cancels the children. A child failure cancels the parent and the siblings, unless I use a supervisor. That rule keeps work from leaking past the screen that started it. viewModelScope and lifecycleScope are Android scopes with that lifetime.

        I do not start GlobalScope work from a button. It has no parent tied to the UI, so it can finish after the screen is gone and still try to update it.
        """,
        "kotlin",
        """
        suspend fun refresh() = withContext(Dispatchers.IO) {
            // blocking read stays off the main thread
            "notes loaded"
        }
        """,
    ),
    q(
        "kotlin-flow",
        InterviewTopic.Kotlin,
        "What is a Flow, and how is it different from a suspend function that returns a list?",
        """
        A suspend function returns one value. A Flow emits many values over time. It is cold: the builder block runs when a collector starts collecting, and a second collector runs it again. collect is a suspend call. Operators such as map and filter are intermediate and do not run until collection starts. flowOn changes the dispatcher of the upstream flow.

        A list is complete before the caller sees it. A Flow can show the first result while later results are still coming, and it can be cancelled between emissions. That fits search results, database observers, and sensor readings.

        StateFlow is different again: it is hot, it always has a current value, and new collectors receive that value immediately. I use a cold Flow for a stream of work, and StateFlow for screen state.
        """,
        "kotlin",
        """
        fun ticks(): Flow<Int> = flow {
            repeat(3) { index ->
                emit(index)
                delay(100)
            }
        }
        """,
    ),
    q(
        "kotlin-scope-functions",
        InterviewTopic.Kotlin,
        "How do let, run, with, apply, and also differ?",
        """
        The five scope functions differ in two choices: whether the receiver is this or it, and whether the lambda returns its result or the receiver. let and also pass the receiver as it. run, with, and apply use this. apply and also return the receiver, which is useful when I am configuring an object. let, run, and with return the lambda result.

        I use let for a null check: name?.let { greet(it) }. I use apply to fill an object and keep the object as the result. I use also for a side effect such as logging, without changing the value. with is similar to run, but I pass the receiver as an argument.

        In an interview I also say when not to use them. Nesting several scope functions in one expression hides the control flow. A short local variable is often clearer.
        """,
        "kotlin",
        """
        val label = "  Ada  ".trim().let { name ->
            "Hello, ${'$'}name"
        }

        val builder = StringBuilder().apply {
            append("Java")
            append(" and Kotlin")
        }
        """,
    ),
    q(
        "kotlin-collections",
        InterviewTopic.Kotlin,
        "What is the difference between listOf and mutableListOf, and how do they appear in Java?",
        """
        listOf returns a read-only List. The Kotlin type does not expose add or remove. mutableListOf returns a MutableList, which I can change. Read-only is not the same as deeply immutable: if the elements are mutable objects, those objects can still change.

        From Java, both are ordinary java.util.List objects. Java does not see Kotlin's read-only interface, so Java code can still call add on a list that Kotlin typed as List. I do not rely on the Kotlin type to protect a list I pass across the Java boundary. I copy it if the other side must not change it.

        I also mention that listOf may return a fixed-size implementation. Trying to mutate it through a Java reference can throw. The safe rule is to treat a Kotlin read-only list as read-only on the Kotlin side, and to be explicit at the Java boundary.
        """,
        "kotlin",
        """
        val fixed = listOf("Java", "Kotlin")
        val growing = mutableListOf("Java")
        growing.add("Kotlin")
        println(fixed.size + growing.size) // 4
        """,
    ),
    q(
        "kotlin-inline-reified",
        InterviewTopic.Kotlin,
        "What does inline mean, and why does reified need it?",
        """
        An inline function asks the compiler to copy the function body, and the body of its lambda arguments, into the call site. That avoids allocating a lambda object and allows non-local returns from the lambda. I use inline for small higher-order helpers, not for large functions, because the bytecode grows at every call site.

        reified works only on an inline function. Normally a type argument is erased, so I cannot write T::class or check value is T. Because the inline function is copied into the caller, the compiler can replace T with the real type. That is how filterIsInstance and similar helpers know the type at runtime.

        noinline leaves one lambda as a real object, which I need if I store it. crossinline forbids a non-local return from a lambda that may be called from another context. In an interview I keep the answer on the reason: inline enables reified, and reified restores a type that erasure would hide.
        """,
        "kotlin",
        """
        inline fun <reified T> List<*>.firstOfType(): T? =
            firstOrNull { it is T } as T?

        val title = listOf(1, "Kotlin").firstOfType<String>()
        """,
    ),
    q(
        "kotlin-sequences",
        InterviewTopic.Kotlin,
        "How does a Sequence differ from a List when I chain map and filter?",
        """
        A List is eager. Each map or filter walks the whole collection and builds a new collection. That is simple and fine for small lists. A Sequence is lazy. map and filter on a sequence record the work, and nothing runs until a terminal operation such as toList, first, or count asks for a value.

        Laziness helps when I only need the first match, or when the pipeline would otherwise allocate several intermediate lists. each element can pass through the whole chain before the next element starts. Sequences do not automatically make code faster; for a short list the eager version is often clearer and just as fast.

        I also mention that a sequence can be infinite, for example generateSequence, as long as the terminal operation stops. A List cannot be infinite.
        """,
        "kotlin",
        """
        val firstLong = listOf("Java", "Kotlin", "Android")
            .asSequence()
            .map { it.uppercase() }
            .first { it.length > 4 }
        println(firstLong) // KOTLIN
        """,
    ),
    q(
        "kotlin-flow-channel",
        InterviewTopic.Kotlin,
        "How does a Flow differ from a Channel?",
        """
        A Channel is a hot queue between coroutines. A sender puts a value, a receiver takes it, and the value is consumed once. Channels are the tool for communication: one coroutine produces work, another coroutine processes it. If nobody receives, a send can suspend, depending on the channel capacity.

        A Flow is usually cold. The producer block runs for each collector, and it does not start until collection starts. Flow is the tool for a stream of values that a caller observes: database updates, search results, or UI state mapped from data. Operators such as map, debounce, and catch belong to Flow.

        I do not use a Channel as a replacement for StateFlow on a screen. The UI wants the latest state, not a one-time event that disappears if nobody was collecting at that moment. I use a Channel for work handoff, and a Flow for observation.
        """,
        "kotlin",
        """
        val jobs = Channel<String>(capacity = 1)

        launch {
            jobs.send("sync-notes")
        }
        launch {
            val job = jobs.receive()
            println(job)
        }
        """,
    ),
    q(
        "kotlin-stateflow-sharedflow",
        InterviewTopic.Kotlin,
        "How do StateFlow and SharedFlow differ?",
        """
        StateFlow is a hot state holder. It always has a current value, and a new collector immediately receives that value. Updates that are equal to the current value, by equals, are not emitted again. That makes StateFlow a good fit for screen state: the title, the list, the loading flag. On Android I expose StateFlow from a ViewModel and collect it with the lifecycle.

        SharedFlow is a hot event stream. It does not have to have a current value. I configure replay, extra buffer, and what happens when the buffer is full. A replay of zero means a collector that arrives late misses earlier events. That fits one-time events such as "show this message", if I am careful about delivery.

        I do not put screen state in a SharedFlow with no replay, because a collector that starts after rotation would see nothing until the next change. State stays in StateFlow. Events that must not be lost are often modeled as state too, then consumed explicitly.
        """,
        "kotlin",
        """
        private val _notes = MutableStateFlow<List<String>>(emptyList())
        val notes: StateFlow<List<String>> = _notes

        fun replace(next: List<String>) {
            _notes.value = next
        }
        """,
    ),
    q(
        "kotlin-coroutine-exceptions",
        InterviewTopic.Kotlin,
        "How are exceptions handled in coroutines?",
        """
        A failure in a coroutine follows structured concurrency. In a regular Job, a child failure cancels the parent and the other children, then propagates. launch delivers an uncaught failure to the scope. async stores the failure in the Deferred, and await rethrows it. That is why an unused async can hide an error until later.

        I catch exceptions inside the coroutine when I can handle them, the same way I would in ordinary code. A try/catch around launch itself does not catch a failure that happens later inside the coroutine. For a scope that should survive one failed child, I use supervisorScope or a SupervisorJob. Then one child can fail without cancelling its siblings.

        Cancellation is not a normal failure. A cancelled coroutine throws CancellationException, and I rethrow it if I catch a broad Exception. Swallowing cancellation breaks structured concurrency.
        """,
        "kotlin",
        """
        supervisorScope {
            val first = async { error("network") }
            val second = async { "cached notes" }
            val fallback = runCatching { first.await() }.getOrElse { second.await() }
            println(fallback)
        }
        """,
    ),
    q(
        "kotlin-java-interop",
        InterviewTopic.Kotlin,
        "Which annotations matter when Java calls Kotlin?",
        """
        Java does not see Kotlin the way Kotlin does. A property becomes a getter, and a var also becomes a setter. A default argument becomes one method with every parameter, plus synthetic overloads that Kotlin callers use. @JvmOverloads asks the compiler to generate those overloads for Java callers too.

        Companion members are not static unless I add @JvmStatic. Without it, Java calls Notes.Companion.load(). @JvmField exposes a field without a getter. @file:JvmName changes the generated file class name for top-level functions.

        I also watch platform types and nullability. If Java can return null, I annotate the Java API or I treat the result as nullable in Kotlin. A SAM interface from Java can be implemented with a Kotlin lambda. These details matter in a mixed Android codebase, which most interview codebases still are.
        """,
        "kotlin",
        """
        class Notes {
            companion object {
                @JvmStatic
                fun load(limit: Int = 20): List<String> = List(limit) { "note ${'$'}it" }
            }
        }

        // Java can call Notes.load() and Notes.load(5) after @JvmStatic and @JvmOverloads
        """,
    ),
    q(
        "kotlin-value-class",
        InterviewTopic.Kotlin,
        "What is a value class, and when is it useful?",
        """
        A value class wraps one property and, when the compiler can, stores that property without allocating a separate object. I use it to give a primitive or a String a stronger type: UserId instead of a bare String, so I cannot pass a lesson id where a user id is required.

        The class must have exactly one property in the primary constructor. At runtime the wrapper may be erased to the underlying value, which is why it is cheap. There are cases where the wrapper is kept, such as a nullable value class or a generic use, so I do not promise zero allocation in every situation.

        Value classes can have methods and can implement interfaces, but they cannot have state beyond that one property. They are a modeling tool, not a replacement for a data class that carries several fields.
        """,
        "kotlin",
        """
        @JvmInline
        value class UserId(val raw: String)

        fun load(id: UserId) {
            println(id.raw)
        }

        load(UserId("u1"))
        // load("u1") does not compile
        """,
    ),
    q(
        "kotlin-delegation",
        InterviewTopic.Kotlin,
        "What does by delegation do in Kotlin?",
        """
        Class delegation implements an interface by forwarding calls to another object. I write class Repo(store: Store) : Store by store. The compiler generates the forwarding methods, and I override only the ones I want to change. That is composition without hand-written boilerplate, and it is safer than inheriting from a concrete class just to reuse it.

        Property delegation is the by keyword on a property. lazy, observable, and a custom ReadWriteProperty are examples. The delegate owns the getter, and for a var it also owns the setter. This is how a property can be computed, stored in a map, or saved somewhere other than a plain field.

        In an interview I separate the two. Class delegation is about implementing an interface. Property delegation is about how one property is read and written.
        """,
        "kotlin",
        """
        interface Store { fun title(): String }

        class DiskStore : Store {
            override fun title() = "Notes"
        }

        class LoggingStore(private val inner: Store) : Store by inner {
            override fun title(): String {
                println("read title")
                return inner.title()
            }
        }
        """,
    ),
    q(
        "kotlin-unit-nothing",
        InterviewTopic.Kotlin,
        "What is the difference between Unit and Nothing?",
        """
        Unit means the function returns no useful value. It is the Kotlin counterpart of void, but it is a real type with one value. A function that ends without a return still returns Unit. I can pass Unit around, which void cannot do.

        Nothing means the function never returns. throw and an infinite loop have type Nothing. Because Nothing is a subtype of every type, a branch that throws can sit in an expression: val name = raw ?: error("missing"). The compiler knows that branch produces no value.

        Nothing? is the type of null, because null is the value that belongs to no other type. I mention that only if the interviewer asks. The practical distinction is: Unit returns normally with no result, Nothing does not return.
        """,
        "kotlin",
        """
        fun log(message: String): Unit {
            println(message)
        }

        fun fail(message: String): Nothing {
            throw IllegalStateException(message)
        }

        val title: String = readTitle() ?: fail("missing title")
        """,
    ),
    q(
        "kotlin-const-val",
        InterviewTopic.Kotlin,
        "What is the difference between const val and a normal val?",
        """
        A normal val is a read-only property. It can be computed at runtime, and a class val is read through a getter. const val is a compile-time constant. It must be a top-level declaration or a member of an object or companion, and its value must be a String or a primitive known at compile time.

        The compiler inlines a const val at the call site. That matters for annotations, for Java interop, and for values used in places that require a constant, such as a when branch or an annotation argument. A normal val cannot be used there even if its value never changes.

        I use const val for true constants such as a database name or a request key. I use a normal val when the value is computed, when it is not a primitive or String, or when I want a getter rather than an inlined literal.
        """,
        "kotlin",
        """
        const val NOTES_FILE = "notes.txt"
        val createdAt = System.currentTimeMillis() // runtime val, not const

        fun path(dir: String) = "${'$'}dir/${'$'}NOTES_FILE"
        """,
    ),
    q(
        "kotlin-open-final",
        InterviewTopic.Kotlin,
        "Why are Kotlin classes final by default, and when do you mark a class open?",
        """
        A Kotlin class cannot be extended unless I mark it open. Methods and properties are also final unless they are open. Java does the opposite: a class is open unless it is final. Kotlin's default matches the advice to design for inheritance or forbid it. A class that was not designed as a base class should not become one by accident.

        I mark a class open when subclasses are part of the design, and I mark only the members that subclasses may override. An abstract class is already open. An interface is open by nature. data classes, value classes, and enum classes stay closed.

        In an interview I also mention all-open compiler plugins used by frameworks, because a Spring or Android tool sometimes needs to subclass a class. In ordinary application code I leave the default and prefer composition.
        """,
        "kotlin",
        """
        open class Lesson(val title: String) {
            open fun minutes(): Int = 10
        }

        class LongLesson(title: String) : Lesson(title) {
            override fun minutes(): Int = 20
        }
        """,
    ),
    q(
        "kotlin-constructors-init",
        InterviewTopic.Kotlin,
        "How do primary constructors, secondary constructors, and init blocks work?",
        """
        The primary constructor is part of the class header. Its parameters can become properties with val or var. An init block runs as the instance is created, after the primary constructor parameters are available. I use init for checks that must hold for every instance, such as require(minutes > 0).

        A secondary constructor is declared in the class body with constructor. It must call the primary constructor, directly or through another secondary constructor. Code in a secondary constructor runs after the init blocks. I use a secondary constructor when I need another way to build the object, such as from a raw string.

        Property initializers and init blocks run in the order they appear. A secondary constructor body runs after that. I do not read a property in init if a later initializer has not set it yet.
        """,
        "kotlin",
        """
        class Lesson(val title: String, val minutes: Int) {
            init {
                require(minutes > 0) { "minutes must be positive" }
            }

            constructor(raw: String) : this(raw.substringBefore(':'), raw.substringAfter(':').toInt())
        }
        """,
    ),
    q(
        "kotlin-internal",
        InterviewTopic.Kotlin,
        "What does internal mean, and how does it differ from public and private?",
        """
        internal means the declaration is visible inside the same module. A module is a compilation unit, such as a Gradle module or an IntelliJ module. Other modules cannot see an internal class or member, even if they depend on this module. That is stronger than Java package-private in one way and weaker in another: it is not limited to a package, but it stops at the module boundary.

        public is the default and is visible everywhere. private is visible inside the file for top-level declarations, and inside the class for members. protected is visible in the class and its subclasses. Kotlin has no package-private modifier.

        I use internal for an implementation type that other modules should not depend on. From Java, internal names are mangled, so Java callers should not treat them as a stable API.
        """,
        "kotlin",
        """
        internal class NotesCache {
            fun title(id: String): String = id
        }

        class NotesRepository {
            private val cache = NotesCache()
            fun title(id: String) = cache.title(id)
        }
        """,
    ),
    q(
        "kotlin-when",
        InterviewTopic.Kotlin,
        "How is when different from a Java switch?",
        """
        when is an expression or a statement. As an expression it returns a value, so I can assign the result. I can match constants, ranges, types, and arbitrary conditions. There is no fall-through: one branch runs, and I do not write break. If when has no argument, each branch is a boolean condition, which replaces a long if-else chain.

        On a sealed type or an enum, when can be exhaustive. If I omit else and miss a case, the compiler reports it. That is safer than a switch that silently does nothing for a new constant.

        I still use else when the set of values is open. I do not use when as a replacement for polymorphism when each type already has the behavior.
        """,
        "kotlin",
        """
        fun label(minutes: Int): String = when (minutes) {
            in 0..9 -> "short"
            in 10..20 -> "medium"
            else -> "long"
        }
        """,
    ),
    q(
        "kotlin-higher-order",
        InterviewTopic.Kotlin,
        "What is a higher-order function, and what is a function type?",
        """
        A higher-order function takes a function as a parameter, returns a function, or both. map, filter, and repeat are the everyday examples. The parameter has a function type, such as (String) -> Int. I can pass a lambda, a function reference, or a variable that holds a function.

        A lambda is written in braces. If it is the last argument, I can put it outside the parentheses. The last expression in the lambda is its result. it is the implicit name when the lambda has one parameter. A function reference, such as String::length, passes an existing function without wrapping it in braces.

        I keep higher-order functions small and named by what they do. A function that takes several lambdas becomes hard to read. On the JVM, a non-inline lambda becomes an object, which is why small helpers are often inline.
        """,
        "kotlin",
        """
        fun applyToTitle(title: String, transform: (String) -> String): String =
            transform(title)

        val upper = applyToTitle("kotlin") { it.uppercase() }
        val length = applyToTitle("kotlin", String::uppercase)
        """,
    ),
    q(
        "kotlin-map-flatmap",
        InterviewTopic.Kotlin,
        "How do map, filter, and flatMap differ?",
        """
        filter keeps the elements that match a predicate and drops the rest. The result has the same element type. map transforms every element, so the result can have a different type. Neither one flattens nested collections.

        flatMap transforms each element into a collection, then concatenates those collections into one list. I use it when each item produces several results, such as a lesson that has several tags. flatten is the special case that joins a list of lists without a transform.

        These operations on List are eager and allocate a new list at each step. For a short list that is fine. If I only need the first match, a Sequence can stop early. I also do not put a side effect in map; map should only transform.
        """,
        "kotlin",
        """
        val tags = listOf("java,jvm", "kotlin")
            .flatMap { it.split(',') }
            .filter { it.isNotBlank() }
            .map { it.uppercase() }
        println(tags) // [JAVA, JVM, KOTLIN]
        """,
    ),
    q(
        "kotlin-groupby-associate",
        InterviewTopic.Kotlin,
        "How do groupBy and associate differ?",
        """
        groupBy builds a Map from a key to the list of elements that produced that key. If several lessons have the same track, the map value is the list of those lessons. It is the tool for bucketing.

        associate builds a Map from a key to one value. associateBy uses each element as the value and a selector as the key. associateWith uses each element as the key. If two elements produce the same key, the later one wins. I use associate when I want a lookup table, not a list of collisions.

        I choose the function from the shape I need. If a duplicate key would lose data, I use groupBy or I check the keys first. The result maps are read-only Map views, not a promise of deep immutability.
        """,
        "kotlin",
        """
        data class Lesson(val id: String, val track: String)

        val lessons = listOf(Lesson("a", "Java"), Lesson("b", "Java"), Lesson("c", "Kotlin"))
        val byTrack = lessons.groupBy { it.track }     // Java -> two lessons
        val byId = lessons.associateBy { it.id }       // a -> Lesson a
        """,
    ),
    q(
        "kotlin-require-check",
        InterviewTopic.Kotlin,
        "When do you use require, check, and error?",
        """
        require checks an argument. If the condition is false, it throws IllegalArgumentException. I put it at the start of a function or in an init block, so a bad caller fails immediately. requireNotNull does the same for a null argument and returns the non-null value.

        check checks internal state. If the condition is false, it throws IllegalStateException. I use it when the caller did nothing wrong, but the object is not in a state that allows the call, such as reading a connection that was never opened.

        error throws IllegalStateException with a message. I use it in a branch that should be unreachable, or as the right side of ?: when a missing value is a bug. These functions fail fast. I do not use them for a condition the UI should handle as a normal empty result.
        """,
        "kotlin",
        """
        fun open(id: String?) {
            val safeId = requireNotNull(id) { "id is required" }
            require(safeId.isNotBlank()) { "id is blank" }
            check(safeId.startsWith("lesson-")) { "id is not a lesson" }
        }
        """,
    ),
    q(
        "kotlin-backing-property",
        InterviewTopic.Kotlin,
        "What is a backing property, and when is it better than a public var?",
        """
        A backing property is a private mutable property with a public read-only view. The class keeps _notes as MutableStateFlow or MutableList, and exposes notes as StateFlow or List. Callers can read the state, but they cannot replace or mutate it. Only the class writes the private property.

        This is the usual ViewModel pattern. A public var lets any caller assign a new value and skip the rules. A custom getter can also compute a value, but a backing property is the right tool when the storage itself must stay private.

        I name the private property with a leading underscore only as a convention. The public name stays clean. The same idea works for a MutableList exposed as List: I return the list or a copy, depending on whether callers must be isolated from later changes.
        """,
        "kotlin",
        """
        class NotesStore {
            private val _notes = mutableListOf<String>()
            val notes: List<String> get() = _notes

            fun add(note: String) {
                _notes.add(note)
            }
        }
        """,
    ),
    q(
        "kotlin-sealed-enum",
        InterviewTopic.Kotlin,
        "When do you use a sealed class instead of an enum?",
        """
        An enum is a fixed set of constants. Each constant is one instance, and it can carry a small amount of data defined on the enum itself. I use an enum for a closed set of labels, such as Beginner and Advanced, where every case has the same shape.

        A sealed class or sealed interface is a closed set of types. Each case can carry different data: Ready holds text, Failed holds a message, Loading holds nothing. when can still be exhaustive. I use a sealed type when the cases are different shapes of one result.

        If I only need names, an enum is simpler. If one case needs a payload that the others do not have, a sealed type is the clearer model. I do not encode that payload as nullable fields on an enum.
        """,
        "kotlin",
        """
        enum class Level { BEGINNER, ADVANCED }

        sealed interface Load {
            data object Loading : Load
            data class Ready(val text: String) : Load
            data class Failed(val message: String) : Load
        }
        """,
    ),
    q(
        "kotlin-platform-types",
        InterviewTopic.Kotlin,
        "What is a platform type, and why is Java interop a null-safety hole?",
        """
        A platform type is a Java type whose nullability Kotlin does not know. It is written String! in diagnostics. The compiler lets me treat it as String or as String?. If I treat a null Java result as String and call a member, I get a NullPointerException at runtime, often with a message that the platform type was null.

        The safe habit is to convert the value at the boundary. I assign it to a String? and handle null, or I assign it to a String only after I have checked. Nullness annotations on the Java API, such as @Nullable and @NotNull, let Kotlin see a real nullable or non-null type.

        I do not spread platform types through the Kotlin code. Once the value is inside Kotlin, its type should say whether null is allowed.
        """,
        "kotlin",
        """
        fun titleFromJava(raw: String?): String {
            // A Java getter with no annotation arrives as a platform type.
            return raw?.trim().orEmpty()
        }
        """,
    ),
    q(
        "kotlin-coroutinescope",
        InterviewTopic.Kotlin,
        "What is the difference between coroutineScope and CoroutineScope?",
        """
        coroutineScope is a suspend function. It creates a child scope, runs the block, and returns only after every child finishes. If a child fails, the scope cancels the other children and rethrows. I use it inside a suspend function when I need structured parallel work.

        CoroutineScope is an object that holds a coroutine context, including a Job. launch and async are extensions on it. viewModelScope is a CoroutineScope tied to the ViewModel. If I create my own CoroutineScope, I must cancel it when the owner dies, or the coroutines leak.

        The names are close, so I say the difference plainly: coroutineScope waits and is structured by the caller; CoroutineScope is a long-lived owner of coroutines. I do not create a CoroutineScope inside a composable without tying it to the composition or the lifecycle.
        """,
        "kotlin",
        """
        suspend fun loadBoth(): Pair<String, String> = coroutineScope {
            val title = async { "Kotlin" }
            val track = async { "Interview" }
            title.await() to track.await()
        }
        """,
    ),
    q(
        "kotlin-timeout",
        InterviewTopic.Kotlin,
        "What do withTimeout and withTimeoutOrNull do?",
        """
        withTimeout runs a block and cancels it if it does not finish in time. Cancellation throws TimeoutCancellationException, which is a CancellationException. I use it when a missing result is a failure, such as a request that must complete before the screen can continue.

        withTimeoutOrNull does the same work, but it returns null on timeout instead of throwing. I use it when I have a fallback, such as a cached title. The null means timeout or a block that returned null, so I do not use it when those two cases must stay distinct and the block can legitimately return null.

        Timeout cancels the coroutine. The block must be cancellable: delay and suspend calls notice cancellation, but a tight CPU loop or a blocking Java call may not stop until it returns. I still move blocking work off the main thread.
        """,
        "kotlin",
        """
        suspend fun loadTitle(): String {
            return withTimeoutOrNull(1_000) {
                delay(100)
                "Kotlin"
            } ?: "Cached title"
        }
        """,
    ),
    q(
        "kotlin-mutex",
        InterviewTopic.Kotlin,
        "Why use Mutex in coroutines instead of synchronized?",
        """
        synchronized blocks the thread. If a coroutine holds a monitor and then suspends, the thread stays blocked and other coroutines on that thread cannot run. That can stall a dispatcher. Mutex is a coroutine lock. lock suspends the coroutine instead of blocking the thread, and unlock releases it.

        I use withLock so the mutex is released even when the block throws. Only one coroutine holds the mutex at a time. Mutex is not reentrant: the same coroutine cannot lock it twice. If I need that, I redesign the critical section rather than lock again.

        I do not wrap a suspend call in synchronized. I also do not use Mutex for a single counter that AtomicInteger can update. I use Mutex when several pieces of coroutine state must change together.
        """,
        "kotlin",
        """
        val mutex = Mutex()
        var count = 0

        suspend fun increment() {
            mutex.withLock {
                count++
            }
        }
        """,
    ),
    q(
        "kotlin-callbackflow",
        InterviewTopic.Kotlin,
        "What is callbackFlow, and when do you use it?",
        """
        callbackFlow builds a cold Flow from a callback API. Inside the builder I register the listener and send values with trySend. awaitClose suspends until the collector cancels, and that is where I unregister the listener. Without awaitClose, the builder would finish and the listener would have nowhere to send.

        I use it to wrap an Android listener, a location callback, or a Java listener that I do not own. The Flow then fits collect, map, and lifecycle-aware collection. callbackFlow is cold: each collector registers its own listener unless I share the flow.

        I do not use callbackFlow for a value I already have as a StateFlow. I also keep the callback short. If the listener delivers on a binder thread, trySend is the handoff into the Flow.
        """,
        "kotlin",
        """
        fun ticks(source: TickSource): Flow<Int> = callbackFlow {
            val listener = TickSource.Listener { value -> trySend(value) }
            source.addListener(listener)
            awaitClose { source.removeListener(listener) }
        }
        """,
    ),
    q(
        "kotlin-collectlatest",
        InterviewTopic.Kotlin,
        "How do collectLatest and conflate differ?",
        """
        collectLatest starts the collector block for a value, and if a new value arrives before that block finishes, it cancels the block and starts again with the latest value. I use it when only the newest result matters, such as a search query where an old network call should stop.

        conflate does not cancel the collector. If the collector is slow, intermediate values are dropped, and the collector later receives the latest value that arrived while it was busy. The current block always finishes. I use conflate when the work should complete, but skipping stale values is fine.

        Neither one is a replacement for debounce. debounce waits for a pause before emitting. collectLatest and conflate react to a slow collector. I pick the operator from the failure I want to avoid: wasted work, a growing backlog, or too many rapid events.
        """,
        "kotlin",
        """
        suspend fun showLatest(queries: Flow<String>) {
            queries.collectLatest { query ->
                delay(200) // cancelled if a newer query arrives
                println(query)
            }
        }
        """,
    ),
    q(
        "kotlin-statein-sharein",
        InterviewTopic.Kotlin,
        "What do stateIn and shareIn do to a cold Flow?",
        """
        A cold Flow starts its upstream work for each collector. stateIn turns that Flow into a hot StateFlow. It starts collecting in a scope, keeps the latest value, and shares that value with every StateFlow collector. I pass an initial value, and I choose a SharingStarted policy. WhileSubscribed stops the upstream when nobody is collecting, after an optional timeout. Eagerly starts immediately. Lazily starts on the first collector.

        shareIn turns a cold Flow into a SharedFlow. It shares the upstream, but it does not have to keep a current value unless I set replay. I use shareIn for a shared event stream. I use stateIn for screen state.

        The scope must live as long as the sharing should live. In a ViewModel I use viewModelScope and SharingStarted.WhileSubscribed(5_000), so a brief configuration change does not restart the upstream, and a finished screen does not keep the upstream running forever.
        """,
        "kotlin",
        """
        val notes: StateFlow<List<String>> = repository.notes()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList(),
            )
        """,
    ),
    q(
        "kotlin-noncancellable",
        InterviewTopic.Kotlin,
        "What is NonCancellable, and when is it safe to use?",
        """
        When a coroutine is cancelled, suspend calls throw CancellationException. Sometimes I still need a short cleanup, such as closing a resource or writing a final log. withContext(NonCancellable) runs that cleanup without being cancelled. It is the coroutine counterpart of a finally block that must finish.

        I keep the NonCancellable block short. It should not start new long work, and it should not ignore cancellation for the rest of the function. After cleanup, the cancellation still propagates. Swallowing CancellationException without rethrowing breaks structured concurrency.

        I use this sparingly. Most cleanup belongs in try/finally around ordinary code, or in awaitClose for a callbackFlow. NonCancellable is for the case where the cleanup itself must suspend.
        """,
        "kotlin",
        """
        suspend fun load() {
            val file = openTemp()
            try {
                read(file)
            } finally {
                withContext(NonCancellable) {
                    file.closeSuspending()
                }
            }
        }
        """,
    ),
    q(
        "kotlin-exception-handler",
        InterviewTopic.Kotlin,
        "What does CoroutineExceptionHandler do, and what does it not catch?",
        """
        CoroutineExceptionHandler is a last-resort handler for an uncaught exception in a root coroutine. I install it in the scope context. If a launch fails and nobody catches the exception, the handler receives it. It is similar to an uncaught-exception handler for threads.

        It does not catch a failure inside async. That failure is stored in the Deferred and thrown from await. It also does not replace try/catch inside the coroutine. If I can handle the error and show a message, I catch it locally. The handler is for logging or for a crash report after the coroutine has already failed.

        A child failure in a regular scope still cancels the parent. The handler sees the exception only when it reaches the root. I do not use the handler as ordinary control flow.
        """,
        "kotlin",
        """
        val handler = CoroutineExceptionHandler { _, error ->
            println("uncaught: ${'$'}{error.message}")
        }

        val scope = CoroutineScope(SupervisorJob() + handler)
        scope.launch {
            error("sync failed")
        }
        """,
    ),
    q(
        "kotlin-yield",
        InterviewTopic.Kotlin,
        "What does yield do in a coroutine?",
        """
        yield suspends the coroutine and lets the dispatcher run other work, then resumes this coroutine. I use it in a long CPU loop so one coroutine does not monopolize the thread. It is also a cancellation point: if the coroutine was cancelled, yield throws CancellationException.

        yield is not delay. delay waits for a time. yield only gives other coroutines a chance to run. A loop that never suspends can ignore cancellation until the loop ends, so a CPU-heavy coroutine should call yield or ensureActive periodically.

        I do not sprinkle yield through ordinary code. I use it when a function runs long enough on a shared dispatcher that fairness or cancellation matters.
        """,
        "kotlin",
        """
        suspend fun countWords(text: String): Int {
            var count = 0
            for (word in text.split(' ')) {
                if (word.isNotBlank()) count++
                yield() // cancellation point and a chance for other work
            }
            return count
        }
        """,
    ),
    q(
        "kotlin-operators",
        InterviewTopic.Kotlin,
        "How does operator overloading work in Kotlin?",
        """
        Kotlin maps some operators to functions. a + b calls a.plus(b). a[i] calls get. a in list calls contains. I mark the function with operator and use the required name and signature. The compiler then allows the operator syntax.

        I overload an operator only when the meaning is obvious. plus on a money type or a vector is clear. plus on a type where addition is surprising is not. Operator overloading does not let me invent new operator symbols.

        Interviews often ask for plus, get, set, invoke, and contains. invoke lets an object be called like a function. I still keep the named function available when the operator would hide what the code does.
        """,
        "kotlin",
        """
        data class Minutes(val value: Int) {
            operator fun plus(other: Minutes) = Minutes(value + other.value)
        }

        val total = Minutes(10) + Minutes(6)
        println(total.value) // 16
        """,
    ),
    q(
        "kotlin-typealias",
        InterviewTopic.Kotlin,
        "What does typealias do, and what does it not do?",
        """
        typealias gives another name to an existing type. typealias UserId = String lets me write UserId in signatures. The compiler treats UserId and String as the same type. I can still pass a plain String where a UserId is expected. It is a readability tool, not a new type.

        That is the difference from a value class. A value class creates a distinct type, so a lesson id cannot be passed where a user id is required. I use typealias for a long generic type, such as a function type or a map type, and a value class when I need type safety.

        I do not use typealias to hide a type that callers must understand. If the alias makes the signature clearer, it is useful. If it hides that the value is still a String, a value class is the better answer.
        """,
        "kotlin",
        """
        typealias LessonId = String
        typealias LessonMap = Map<LessonId, String>

        fun title(id: LessonId, titles: LessonMap): String? = titles[id]
        // title("java", titles) still compiles: LessonId is String
        """,
    ),
    q(
        "kotlin-data-copy-mutable",
        InterviewTopic.Kotlin,
        "What goes wrong if a data class holds a mutable property or a mutable list?",
        """
        A data class generates equals and hashCode from its constructor properties. If a property is a var, or if it is a MutableList, the value used in equals can change after the object is stored. A HashSet can then fail to find the object, and a HashMap key can become unreachable. The generated equals also does not copy the list, so copy shares the same mutable list unless I copy it myself.

        I keep data-class properties read-only and, when the object is a key or a UI state, immutable. If I need a changed list, I copy the data class with a new list. I do not mutate the list that a previous state still holds.

        The same warning applies to a var in the constructor. copy can replace it, but anything that already hashed the old value is now wrong. For interview state objects, val plus immutable collections is the safe default.
        """,
        "kotlin",
        """
        data class State(val tags: List<String>)

        val first = State(listOf("java"))
        val second = first.copy(tags = first.tags + "kotlin")
        println(first.tags)  // [java]
        println(second.tags) // [java, kotlin]
        """,
    ),
    q(
        "kotlin-ranges",
        InterviewTopic.Kotlin,
        "How do ranges and progressions work in Kotlin?",
        """
        A range is a closed interval. 1..5 includes 1 and 5. until excludes the end, so 0 until size is the usual index loop. downTo counts backward. step changes the stride. These are progressions: they have a start, an end, and a step, and I can iterate them or test membership with in.

        Ranges work on comparable types, including Char and Int. A Char range such as 'a'..'z' is common. in is also the operator for collection membership, which is a different use of the same word.

        I prefer a range loop when I need indexes, and a for-each when I only need elements. I do not use a range to hide a collection transform that map or filter would express more clearly.
        """,
        "kotlin",
        """
        for (index in 0 until 3) {
            println(index) // 0, 1, 2
        }
        val inside = 4 in 1..5
        val letters = ('a'..'c').toList()
        """,
    ),
)

private fun androidInterviewQuestions() = listOf(
    q(
        "android-lifecycle",
        InterviewTopic.Android,
        "Walk through the Activity lifecycle and say what each method is for.",
        """
        An Activity is one screen the system can create, show, hide, and destroy. I explain the lifecycle as a sequence of callbacks, because the system calls them, not my code.

        onCreate is the first callback. The system calls it when the Activity is created, including after a configuration change. I set the UI, restore small saved state, and create objects that belong to this instance. The screen is not yet visible.

        onStart follows, and the system calls it when the Activity becomes visible. onResume follows that, and the system calls it when the Activity is in the foreground and ready for input. Only between onResume and onPause is the screen interactive.

        onPause is called when the Activity loses focus, for example when a dialog or another Activity comes in front. It must be fast. onStop is called when the Activity is no longer visible. onRestart is called when a stopped Activity is about to start again. onDestroy is the last callback, called when the Activity is finishing or being destroyed so it can be recreated.

        I also mention onSaveInstanceState for small UI state, and onNewIntent when a launch mode reuses the instance. A configuration change runs the destroy path and then onCreate again on a new instance.
        """,
        "kotlin",
        """
        class MainActivity : AppCompatActivity() {
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContentView(R.layout.activity_main) // UI is created here
            }

            override fun onResume() {
                super.onResume() // Activity is now interactive
            }

            override fun onPause() {
                super.onPause() // another screen is taking focus
            }
        }
        """,
    ),
    q(
        "android-oncreate",
        InterviewTopic.Android,
        "What is onCreate for, and when does the system call it?",
        """
        onCreate is the setup callback. The system calls it once for a given Activity instance, immediately after the instance is constructed. That happens on first launch, after process death, and after a configuration change that recreates the Activity. It does not run again just because the user left and came back, unless the instance was destroyed.

        I use onCreate to inflate the layout or call setContent, bind views, read the launching Intent, and restore small state from savedInstanceState. If savedInstanceState is null, this is a fresh start. If it is not null, the Activity was recreated and I restore the query, the scroll position, or another small value.

        I do not start a long network call that I cannot cancel, and I do not assume the window is visible yet. Visibility comes later, in onStart. Heavy work belongs in a ViewModel or a background coroutine, so rotation does not restart it blindly.
        """,
        "kotlin",
        """
        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_main)
            val query = savedInstanceState?.getString("query").orEmpty()
            findViewById<EditText>(R.id.query).setText(query)
        }
        """,
    ),
    q(
        "android-onstart-onresume",
        InterviewTopic.Android,
        "What do onStart and onResume do, and when does the system call them?",
        """
        onStart means the Activity is becoming visible. The system calls it after onCreate, and again after onRestart when the user returns to a stopped Activity. At this point the user can see the screen, but another window may still be in front, so the Activity may not have input focus.

        onResume means the Activity is in the foreground and interactive. The system calls it after onStart, and again when the Activity regains focus after onPause, for example when a dialog closes. This is the right place to resume a camera preview, start an animation that should run only while the user is looking at the screen, or register a listener that should be active only in the foreground.

        The pair matters because visibility and focus are different. A translucent Activity on top can leave mine started but not resumed. I start resources that the visible screen needs in onStart, and I resume exclusive interactive work in onResume.
        """,
        "kotlin",
        """
        override fun onStart() {
            super.onStart()
            locationClient.start() // screen is visible
        }

        override fun onResume() {
            super.onResume()
            cameraPreview.resume() // screen is interactive
        }
        """,
    ),
    q(
        "android-onpause-onstop",
        InterviewTopic.Android,
        "What do onPause and onStop do, and when does the system call them?",
        """
        onPause is called when the Activity is losing foreground focus. Another Activity may be opening, the screen may be locking, or a dialog may be covering part of the window. The Activity may still be partly visible. I keep onPause short: pause the camera preview, stop an animation, and commit a draft that must not be lost. I do not do disk or network work here, because the next Activity cannot resume until onPause returns.

        onStop is called when the Activity is no longer visible. The user opened another screen, or pressed Home. This is the place to release resources that are useful only while the screen is visible, such as a location listener used only by this UI. The Activity instance still exists, and the user can return through onRestart and onStart.

        The order on the way out is onPause, then onStop. If the Activity is finishing or being recreated, onDestroy follows. If the process is killed after onStop, onDestroy may never run, so I do not rely on onDestroy to save user data.
        """,
        "kotlin",
        """
        override fun onPause() {
            super.onPause()
            cameraPreview.pause() // lost focus; keep this fast
        }

        override fun onStop() {
            super.onStop()
            locationClient.stop() // no longer visible
        }
        """,
    ),
    q(
        "android-ondestroy-restart-newintent",
        InterviewTopic.Android,
        "When are onDestroy, onRestart, and onNewIntent called?",
        """
        onDestroy is the last lifecycle callback. The system calls it when the Activity is finishing, because the user pressed Back or the code called finish, and also when the Activity is being destroyed to recreate it for a configuration change. I release resources that belong to this instance. I do not treat onDestroy as guaranteed: if the system kills the process, the callback may never arrive.

        onRestart is called only when a stopped Activity is coming back to the foreground. The path is onStop, later onRestart, then onStart and onResume. It is not called on first launch. I rarely need it, because onStart already runs on every return to the visible state. I use onRestart only for work that should happen on a return, not on the first start.

        onNewIntent is called when an existing instance is reused instead of creating a new one. That happens with singleTop, singleTask, or singleInstance, and with some intent flags. The Activity is already created, so onCreate does not run again. I read the new Intent here and call setIntent so getIntent returns the latest one.
        """,
        "kotlin",
        """
        override fun onNewIntent(intent: Intent) {
            super.onNewIntent(intent)
            setIntent(intent)
            val lessonId = intent.getStringExtra("lessonId")
            showLesson(lessonId)
        }

        override fun onDestroy() {
            super.onDestroy()
            executor.shutdown()
        }
        """,
    ),
    q(
        "android-save-restore",
        InterviewTopic.Android,
        "What are onSaveInstanceState and onRestoreInstanceState for?",
        """
        onSaveInstanceState is the system's request to store a small amount of UI state before the Activity may be destroyed. The system calls it when the user leaves the screen and the process might be killed, and before a configuration change. I put only small values in the Bundle: a typed query, a selected tab, a scroll position. I do not put a bitmap, a list of notes, or a View.

        onRestoreInstanceState is called only when there is a saved Bundle, after onStart. I can restore there, or I can restore in onCreate from savedInstanceState. Both are valid. onCreate receives the Bundle on every recreation, including the case where I rebuild the UI from scratch.

        The order changed in API 28: onSaveInstanceState now runs after onStop, where older platforms called it before onStop. I do not depend on the exact order. I also do not confuse this Bundle with ViewModel state. The Bundle survives process death. The ViewModel survives rotation, but not process death.
        """,
        "kotlin",
        """
        override fun onSaveInstanceState(outState: Bundle) {
            super.onSaveInstanceState(outState)
            outState.putString("query", query)
        }

        override fun onRestoreInstanceState(savedInstanceState: Bundle) {
            super.onRestoreInstanceState(savedInstanceState)
            query = savedInstanceState.getString("query").orEmpty()
        }
        """,
    ),
    q(
        "android-config-change",
        InterviewTopic.Android,
        "What happens on a configuration change such as rotation?",
        """
        By default Android treats rotation, locale change, and similar configuration changes as a reason to destroy the Activity and create a new one. The old instance runs onPause, onStop, onSaveInstanceState, and onDestroy. The new instance runs onCreate with the saved Bundle, then onStart and onResume. Views and local variables from the old instance are gone.

        ViewModel survives that recreation, so screen state that can be rebuilt or that should stay in memory lives there. rememberSaveable, onSaveInstanceState, and a persistent store survive the cases where the process itself may die. I do not store an Activity, a View, or a Context in a ViewModel, because the new Activity would then leak the old one.

        I can handle a configuration change myself with android:configChanges, but then I must update the UI for the new configuration. Interviews usually expect the default: let the system recreate the Activity, and keep state outside it.
        """,
        "kotlin",
        """
        class CounterViewModel : ViewModel() {
            var count by mutableStateOf(0)
                private set
            fun increment() { count++ }
        }

        // After rotation, the new Activity reads the same ViewModel.
        val viewModel: CounterViewModel by viewModels()
        """,
    ),
    q(
        "android-fragment",
        InterviewTopic.Android,
        "How does a Fragment differ from an Activity?",
        """
        An Activity is a window and an entry point. The system creates it from an Intent, and it has a task and a back stack of its own. A Fragment is a reusable piece of UI and behavior hosted by an Activity or by another Fragment. Several fragments can share one Activity, which is how older tablet layouts showed a list and a detail pane together.

        A Fragment has its own lifecycle, and that lifecycle is tied to the host. The important extra callbacks are onCreateView, onViewCreated, and onDestroyView, because the view can be destroyed while the Fragment instance stays alive, for example when the Fragment is on the back stack. I bind views in onViewCreated, and I drop view references in onDestroyView.

        In a Compose app a destination is often a composable rather than a Fragment. Many existing codebases still use Fragments, and interviews still ask how they are added, replaced, and restored. A Fragment must have a public empty constructor, because the system recreates it by reflection.
        """,
        "kotlin",
        """
        class NotesFragment : Fragment(R.layout.notes) {
            override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
                view.findViewById<TextView>(R.id.title).text = "Notes"
            }
        }
        """,
    ),
    q(
        "android-fragment-lifecycle",
        InterviewTopic.Android,
        "Explain the Fragment lifecycle methods and when the system calls them.",
        """
        onAttach is called when the Fragment is attached to its host. I can take the Context here, but I do not touch views yet. onCreate follows, and the system calls it when the Fragment instance is created. I initialize non-view state and read arguments. The view does not exist yet.

        onCreateView is called when the Fragment needs its UI. I inflate or create the view and return it. onViewCreated follows immediately, with the created view. That is where I find views, set adapters, and observe LiveData or Flow with viewLifecycleOwner. onStart and onResume then match the host: the Fragment is visible, then interactive.

        On the way out, onPause and onStop match the host leaving the foreground. onDestroyView is called when the view is destroyed. The Fragment instance may remain, so I clear binding references here. onDestroy destroys the instance. onDetach is called when the Fragment is detached from the host.

        The interview point is the gap between onDestroyView and onDestroy. If I keep a binding after onDestroyView, I leak the old view. That is why observation uses viewLifecycleOwner, not the Fragment itself, when the data should follow the view.
        """,
        "kotlin",
        """
        class NotesFragment : Fragment() {
            private var binding: FragmentNotesBinding? = null

            override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
                binding = FragmentNotesBinding.inflate(inflater, container, false)
                return binding!!.root
            }

            override fun onDestroyView() {
                binding = null // the view is gone; the Fragment may stay on the back stack
                super.onDestroyView()
            }
        }
        """,
    ),
    q(
        "android-fragment-transactions",
        InterviewTopic.Android,
        "How do Fragment transactions work, and what replaced them in newer apps?",
        """
        A Fragment transaction is the older API for changing the fragments in a container. I ask the FragmentManager for a transaction, then add, replace, remove, hide, or show a fragment. add keeps the previous fragment and places the new one in the container. replace removes the current fragment in that container and adds the new one. addToBackStack records the change so Back reverses it.

        commit schedules the transaction on the main thread and returns immediately. commitNow runs it at once, and it cannot be used with addToBackStack in the same way, so I use it only when I need the change before the next line. setReorderingAllowed(true) lets the manager optimize the transaction. commitAllowingStateLoss can lose the change after state is saved, so I avoid it unless I truly accept that.

        The newer replacement inside a Fragment app is the Navigation component: a nav graph names destinations, and NavController navigates with actions and arguments. In a Compose app, Navigation Compose swaps composable destinations instead of fragments. Interviews still expect the transaction verbs, because many production screens still call replace and addToBackStack.
        """,
        "kotlin",
        """
        supportFragmentManager.commit {
            setReorderingAllowed(true)
            replace(R.id.container, NotesFragment())
            addToBackStack("notes")
        }

        // Newer Navigation replacement:
        // findNavController().navigate(R.id.action_home_to_notes)
        """,
    ),
    q(
        "android-fragment-communication",
        InterviewTopic.Android,
        "How should one Fragment talk to another Fragment or to its Activity?",
        """
        Fragments should not call each other directly by casting the host and reaching into another fragment's views. That breaks as soon as the other fragment is not on screen. The usual pattern is a shared ViewModel scoped to the Activity: both fragments read the same state and send events to the ViewModel.

        For a result, the older approach was an interface that the Activity implemented, or setTargetFragment. The current API is the Fragment Result API: one fragment calls setFragmentResult, and the other listens with setFragmentResultListener. Arguments still go into the Fragment through a Bundle, often built by a newInstance factory, because the system recreates the fragment and needs those arguments.

        Child fragments use childFragmentManager, not the Activity's supportFragmentManager. A parent fragment that hosts children must remember that the child's view lifecycle is nested inside the parent's view lifecycle.
        """,
        "kotlin",
        """
        // Listener fragment
        setFragmentResultListener("pickLesson") { _, bundle ->
            openLesson(bundle.getString("lessonId"))
        }

        // Picker fragment
        setFragmentResult("pickLesson", bundleOf("lessonId" to "kotlin-null"))
        """,
    ),
    q(
        "android-app-components",
        InterviewTopic.Android,
        "What are the Android app components, and what is each one for?",
        """
        Android has four classic components, and each one is an entry point the system can start.

        An Activity is a screen with a UI. The user interacts with it, and it owns the window. A Service runs work that has no UI of its own, such as music playback or a download the user started. A BroadcastReceiver reacts to a broadcast, for example a system event or a message from another part of the app. A ContentProvider shares structured data through a URI, and it is also how some libraries initialize themselves.

        The Application object is not one of those four, but interviews often add it. The system creates it before any component, and onCreate there is the place for process-wide setup. Every component must be declared in the manifest, except a receiver that I register in code.

        I choose the component from the job. A screen is an Activity. Deferrable background work is usually WorkManager, not a raw Service. A short reaction to an event is a receiver. Shared data for other apps is a provider.
        """,
        "xml",
        """
        <application android:name=".NotesApp">
            <activity android:name=".MainActivity" android:exported="true" />
            <service android:name=".PlaybackService" android:exported="false" />
            <receiver android:name=".AlarmReceiver" android:exported="false" />
            <provider
                android:name=".NotesProvider"
                android:authorities="com.example.notes"
                android:exported="false" />
        </application>
        """,
    ),
    q(
        "android-service-lifecycle",
        InterviewTopic.Android,
        "Explain the Service lifecycle methods and the difference between started and bound services.",
        """
        A Service has no UI. The system calls onCreate once, when the service instance is created. After that the path depends on how the service was started.

        A started service is launched with startService or startForegroundService. The system then calls onStartCommand with the Intent, and I return START_STICKY, START_NOT_STICKY, or START_REDELIVER_INTENT to say what should happen if the process is killed. The service keeps running until it calls stopSelf or someone calls stopService. Then the system calls onDestroy.

        A bound service is connected with bindService. The system calls onBind, and I return an IBinder that the client uses. When the last client unbinds, the system calls onUnbind. If a client binds again after that, onRebind runs if onUnbind returned true. A service that was only bound is destroyed when the last client unbinds.

        A foreground service must show a notification and call startForeground, because the user should know the work is running. Background started services are heavily restricted. For deferrable work I use WorkManager instead of a started background service.
        """,
        "kotlin",
        """
        class SyncService : Service() {
            override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
                startSync()
                return START_NOT_STICKY
            }

            override fun onBind(intent: Intent?): IBinder? = null

            override fun onDestroy() {
                stopSync()
                super.onDestroy()
            }
        }
        """,
    ),
    q(
        "android-broadcast",
        InterviewTopic.Android,
        "What is a BroadcastReceiver, and when does the system call onReceive?",
        """
        A BroadcastReceiver is an entry point for a broadcast Intent. The system calls onReceive when a matching broadcast is delivered. The call runs on the main thread, and the process may be considered idle again as soon as onReceive returns. I keep onReceive short. If work will take longer, I hand it to WorkManager or another scheduled job, and I do not start a long thread and assume the process will stay alive.

        I can register a receiver in the manifest, or in code with registerReceiver. Manifest registration can wake the app, but implicit broadcasts are restricted from Android 8, so a manifest receiver is mainly for explicit or exempt system broadcasts. A context-registered receiver lives only while that context is registered, and I unregister it in the matching lifecycle callback, usually onStop or onDestroy.

        sendBroadcast delivers to matching receivers. An ordered broadcast can be passed from one receiver to the next. For events inside one app, a Flow or a shared ViewModel is often clearer than a broadcast.
        """,
        "kotlin",
        """
        class AlarmReceiver : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                // Called on the main thread. Keep this short.
                WorkManager.getInstance(context).enqueue(syncRequest())
            }
        }
        """,
    ),
    q(
        "android-content-provider",
        InterviewTopic.Android,
        "What is a ContentProvider, and what are its main methods for?",
        """
        A ContentProvider shares structured data through a content URI. Other apps, or other parts of the system, call a ContentResolver, and the resolver routes the call to the provider. Room and many libraries also use a provider internally, sometimes only to initialize.

        onCreate is called on the main thread when the provider is created, which can be before Application.onCreate. I keep it light and only open what the provider needs. query, insert, update, delete, and getType are the data methods. They run on binder threads, so they must be thread-safe. query returns a Cursor. insert returns the URI of the new row. getType returns the MIME type for a URI.

        I declare an authority in the manifest. android:exported controls whether other apps can call it. Inside query I match the URI with a UriMatcher so a collection URI and an item URI take different paths. Interviews still ask for these method names even when the app itself uses Room.
        """,
        "kotlin",
        """
        class NotesProvider : ContentProvider() {
            override fun onCreate(): Boolean = true

            override fun query(
                uri: Uri, projection: Array<String>?, selection: String?,
                selectionArgs: Array<String>?, sortOrder: String?,
            ): Cursor? = notesCursor(uri)

            override fun getType(uri: Uri): String =
                "vnd.android.cursor.dir/vnd.example.note"

            override fun insert(uri: Uri, values: ContentValues?): Uri? = null
            override fun delete(uri: Uri, selection: String?, args: Array<String>?) = 0
            override fun update(uri: Uri, values: ContentValues?, selection: String?, args: Array<String>?) = 0
        }
        """,
    ),
    q(
        "android-application",
        InterviewTopic.Android,
        "What is the Application class, and when is its onCreate called?",
        """
        Application is the process-wide object. The system creates one instance when the app process starts, before any Activity, Service, or receiver is created. I declare it in the manifest with android:name. If I do not, the system uses the base Application class.

        Application.onCreate is the place for setup that every component needs: a logger, a dependency graph, or a library that must start once. I keep it fast, because every cold start waits for it. I do not start a screen here, and I do not assume an Activity exists.

        The Application context lives as long as the process. It is the right context for a singleton that must outlive a screen. It is the wrong context for a dialog or for inflating a layout that needs a theme from an Activity. Holding an Activity in the Application is a leak, because the Activity cannot be destroyed while that reference remains.
        """,
        "kotlin",
        """
        class NotesApp : Application() {
            override fun onCreate() {
                super.onCreate()
                NotesGraph.init(this) // process-wide setup, kept short
            }
        }
        """,
    ),
    q(
        "android-intent",
        InterviewTopic.Android,
        "What is the difference between an explicit and an implicit Intent?",
        """
        An Intent is a message that asks the system to start a component or deliver an action. An explicit Intent names the target class, usually another Activity in my app. The system does not need to search: it starts that component and delivers the extras. I use explicit Intents for navigation inside the app.

        An implicit Intent names an action, and optionally data and a category, such as ACTION_VIEW with an https URI. The system finds a matching component from the manifest filters. I use that to open a link, share text, or ask another app to take a photo. If nothing matches, startActivity throws ActivityNotFoundException, so I check or catch that case.

        Extras carry small values. Large data belongs in a database or a file, and the Intent carries only an id. On newer Android versions I also declare exported components carefully, because an exported Activity can be started by another app.
        """,
        "kotlin",
        """
        val open = Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com"))
        startActivity(open)

        val next = Intent(this, DetailActivity::class.java)
        next.putExtra("lessonId", "kotlin-null")
        startActivity(next)
        """,
    ),
    q(
        "android-launch-mode",
        InterviewTopic.Android,
        "What do the Activity launch modes standard, singleTop, singleTask, and singleInstance mean?",
        """
        standard is the default. Every start creates a new instance and pushes it onto the task. Opening the same screen twice stacks two copies. I leave most screens on standard.

        singleTop reuses the instance if it is already at the top of the task. The system does not create a new one, and it delivers the new Intent to onNewIntent. If the instance exists but is not on top, the system still creates a new one. I use singleTop for a screen that should not stack copies of itself, such as a notification target that is already showing.

        singleTask keeps at most one instance in the task. If it already exists, the system brings it forward, clears the Activities above it, and calls onNewIntent. singleInstance is stricter: the Activity lives in its own task, and no other Activity shares that task. I use these sparingly, because they change Back behavior in ways users notice.

        Launch mode is declared on the activity in the manifest, or requested with Intent flags such as FLAG_ACTIVITY_SINGLE_TOP.
        """,
        "xml",
        """
        <activity
            android:name=".InboxActivity"
            android:launchMode="singleTop"
            android:exported="false" />
        """,
    ),
    q(
        "android-activity-result",
        InterviewTopic.Android,
        "How did startActivityForResult work, and what replaced it?",
        """
        The older API was startActivityForResult. I started another Activity with a request code, and when that Activity finished, the system called onActivityResult on the first Activity with the same request code, a result code, and an optional Intent. The second Activity called setResult before finish. This still appears in older codebases, and interviews still ask for the pair of methods.

        The replacement is the Activity Result API. I register a launcher with registerForActivityResult and a contract, such as StartActivityForResult, PickContact, or RequestPermission. I call launch when the user acts, and the callback receives a typed result. The launcher must be registered before the Activity or Fragment is started, usually as a field, so the result can be delivered after recreation.

        The new API is safer because the request code is no longer a magic number, and the contract describes the result type. onActivityResult is deprecated. I can still explain it, then say I would write registerForActivityResult in new code.
        """,
        "kotlin",
        """
        private val pickLesson = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == RESULT_OK) {
                openLesson(result.data?.getStringExtra("lessonId"))
            }
        }

        fun openPicker() {
            pickLesson.launch(Intent(this, PickerActivity::class.java))
        }

        // Older API interviews still ask about:
        // startActivityForResult(Intent(this, PickerActivity::class.java), 42)
        // override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?)
        """,
    ),
    q(
        "android-permissions",
        InterviewTopic.Android,
        "How do runtime permissions work, and what replaced onRequestPermissionsResult?",
        """
        Dangerous permissions, such as camera or location, need a runtime grant from Android 6. I check ContextCompat.checkSelfPermission. If the permission is missing, I explain why I need it and then request it. The user can grant, deny, or deny and stop asking. A denial is not a crash: the feature stays off, and I show a path to settings if the user later wants it.

        The older request was ActivityCompat.requestPermissions, and the answer arrived in onRequestPermissionsResult with a request code and a grant array. That callback is the permission counterpart of onActivityResult, and interviews still mention it.

        The replacement is the Activity Result API with RequestPermission or RequestMultiplePermissions. I register the launcher, call launch with the permission name, and handle the Boolean result in the callback. The lifecycle rule is the same: register before the component is started, so a result can arrive after rotation.
        """,
        "kotlin",
        """
        private val cameraPermission = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) openCamera() else showPermissionRationale()
        }

        fun onTakePhoto() {
            cameraPermission.launch(Manifest.permission.CAMERA)
        }

        // Older callback:
        // override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray)
        """,
    ),
    q(
        "android-compose-views",
        InterviewTopic.Android,
        "How does Jetpack Compose differ from the older View system?",
        """
        The View system builds a tree of View objects. I inflate XML or create views in code, then mutate them: findViewById, setText, setVisibility. The UI is a set of objects that I update when data changes. Adapters, listeners, and view binding are the usual tools.

        Compose describes the UI as functions of state. A composable reads state and declares what the screen should look like. When that state changes, Compose recomposes the functions that read it and updates the tree. I do not reach into a Text and set its string; I change the state, and the composable runs again.

        Compose sits in an Activity through setContent, often in a ComponentActivity. It can host an older View with AndroidView, and a View screen can host Compose with ComposeView. Interviews expect both models, because many apps are mixed.
        """,
        "kotlin",
        """
        class MainActivity : ComponentActivity() {
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContent { Greeting(name = "Android") }
            }
        }

        @Composable
        fun Greeting(name: String) {
            Text(text = "Hello, ${'$'}name")
        }
        """,
    ),
    q(
        "android-recomposition",
        InterviewTopic.Android,
        "What is recomposition, and what triggers it?",
        """
        Recomposition is Compose running a composable again because a snapshot state it read has changed. The first composition creates the UI. Later recompositions update only the parts whose inputs changed. A composable can run many times, so it must be safe to call again: no hidden writes, and no one-shot work in the body.

        Reading a plain var does not trigger recomposition. Reading mutableStateOf, mutableIntStateOf, or a StateFlow collected as state does. When I write to that state, Compose schedules the composables that read it. remember keeps a value across recomposition so a new object is not created on every pass.

        Side effects belong in event handlers or in effect APIs such as LaunchedEffect and DisposableEffect. A network call in the composable body can run again on the next recomposition. I also keep parameters stable where I can, so Compose can skip a composable whose inputs did not change.
        """,
        "kotlin",
        """
        @Composable
        fun Counter() {
            var count by remember { mutableStateOf(0) }
            Button(onClick = { count++ }) {
                Text("Count: ${'$'}count") // reads count, so a write recomposes this
            }
        }
        """,
    ),
    q(
        "android-remember",
        InterviewTopic.Android,
        "What is the difference between remember and rememberSaveable?",
        """
        remember stores a value in the composition. It survives recomposition, so a counter or a scroll state is not reset just because the composable ran again. It does not survive the Activity being destroyed. After rotation, remember starts from the initial value again.

        rememberSaveable also writes the value into saved instance state, using a Saver for types that are not already saveable. It survives rotation, and for supported types it survives process recreation. I use it for UI state the user would hate to lose, such as a typed query or a selected tab.

        rememberSaveable is not a database. I keep only small values there. A list of notes belongs in a ViewModel and in storage. A ViewModel survives rotation without being written to the Bundle, but it does not survive process death, so important user data still goes to disk.
        """,
        "kotlin",
        """
        @Composable
        fun SearchBox() {
            var query by rememberSaveable { mutableStateOf("") }
            TextField(value = query, onValueChange = { query = it })
        }
        """,
    ),
    q(
        "android-viewmodel",
        InterviewTopic.Android,
        "What is a ViewModel responsible for, and what is onCleared for?",
        """
        A ViewModel holds screen state and talks to the data layer. The system keeps it across configuration changes, so the Activity or Fragment can be destroyed and the new one receives the same ViewModel. The UI observes state and sends events. The ViewModel does not hold an Activity, a View, a binding, or a Compose context.

        I load data in viewModelScope. That scope is cancelled when the ViewModel is cleared, so a request does not finish into a screen that is already gone. State is exposed as StateFlow or Compose state, not as a public mutable field the UI can rewrite.

        onCleared is the ViewModel callback. The system calls it when the screen is finished for good: the Activity is finishing, not merely rotating. I release resources that the ViewModel owns. I do not use onCleared for work that must survive process death. User data is saved before that point, in storage.
        """,
        "kotlin",
        """
        class NotesViewModel : ViewModel() {
            private val _notes = MutableStateFlow<List<String>>(emptyList())
            val notes: StateFlow<List<String>> = _notes

            fun load() {
                viewModelScope.launch {
                    _notes.value = listOf("null safety", "lifecycle")
                }
            }

            override fun onCleared() {
                // Screen is finished, not just rotated.
            }
        }
        """,
    ),
    q(
        "android-stateflow-livedata",
        InterviewTopic.Android,
        "How do StateFlow and LiveData differ?",
        """
        LiveData is the older lifecycle-aware holder. It knows about LifecycleOwner, so an observer that is stopped does not receive updates, and it receives the latest value when it starts again. It was the usual choice with XML views and ViewModels. It is still common in existing code, and interviews still ask for it.

        StateFlow is a Kotlin Flow that always has a current value. It is not lifecycle-aware by itself. In a View screen I collect it with repeatOnLifecycle. In Compose I use collectAsStateWithLifecycle, so collection stops when the screen is stopped and resumes with the latest value. StateFlow fits coroutines naturally, and it can be mapped with Flow operators.

        I prefer StateFlow for new Kotlin screens. I can still read LiveData, and I can convert between them with asLiveData and asFlow. The lifecycle rule is the same in both models: do not update a destroyed UI, and do not keep collecting while the screen is stopped if the work is expensive.
        """,
        "kotlin",
        """
        @Composable
        fun NotesRoute(viewModel: NotesViewModel) {
            val notes by viewModel.notes.collectAsStateWithLifecycle()
            Text("Notes: ${'$'}{notes.size}")
        }

        // Older View observation:
        // viewModel.notes.observe(viewLifecycleOwner) { notes -> render(notes) }
        """,
    ),
    q(
        "android-mvvm",
        InterviewTopic.Android,
        "What is MVVM on Android?",
        """
        MVVM splits a screen into three roles. The View is the Activity, Fragment, or composable. It shows state and forwards user events. It does not open the database. The ViewModel exposes state and handles those events. It survives rotation and does not know about buttons or view ids. The Model is the data layer: repositories, Room, and network sources.

        The flow is one direction for state and the other for events. The user taps Refresh. The View calls a ViewModel function. The ViewModel asks the repository, then publishes a new state. The View renders that state. Because state lives outside the Activity, rotation does not lose the loaded list, and a unit test can drive the ViewModel without inflating a layout.

        I mention the older patterns only to place MVVM. MVC and MVP put more logic in the Activity or in a presenter that holds a view reference. MVVM became the usual Android answer because ViewModel and lifecycle-aware observation match the Activity lifecycle.
        """,
        "kotlin",
        """
        @Composable
        fun NotesScreen(state: List<String>, onRefresh: () -> Unit) {
            Column {
                Button(onClick = onRefresh) { Text("Refresh") }
                state.forEach { Text(it) }
            }
        }
        """,
    ),
    q(
        "android-anr",
        InterviewTopic.Android,
        "What is an ANR, and how do you avoid one?",
        """
        ANR means application not responding. The system shows it when the main thread cannot finish input handling, a broadcast, or a lifecycle callback in time. The user sees a frozen screen. Common causes are disk reads, network calls, large JSON parsing, or a lock held on the main thread.

        I avoid it by keeping the main thread for UI and lifecycle work only. Blocking IO moves to Dispatchers.IO or to another background executor, and only the result comes back to the main thread. A BroadcastReceiver follows the same rule: onReceive returns quickly, and longer work is scheduled elsewhere.

        During development, StrictMode can catch accidental main-thread disk or network access. In an interview I also connect ANR to the lifecycle: a slow onPause delays the next Activity, and a slow Application.onCreate delays the whole cold start.
        """,
        "kotlin",
        """
        lifecycleScope.launch {
            val text = withContext(Dispatchers.IO) {
                File(filesDir, "notes.txt").readText()
            }
            binding.body.text = text // back on the main thread
        }
        """,
    ),
    q(
        "android-lists",
        InterviewTopic.Android,
        "How do RecyclerView and LazyColumn show a long list?",
        """
        RecyclerView is the View system's long list. It creates a small set of item views and reuses them. onCreateViewHolder inflates a row when the pool needs a new holder. onBindViewHolder is called when a holder is about to show a position, and I put the data for that row into the views. As the user scrolls, the same holders are rebound. The Adapter supplies the data, and the LayoutManager places the rows.

        I keep onBindViewHolder cheap, because it runs often. I do not inflate a new row there. DiffUtil or ListAdapter computes the difference between the old list and the new list, so RecyclerView can animate only the rows that changed.

        LazyColumn is the Compose equivalent. It composes the visible items plus a small buffer, and it drops items that scroll away. I give items a stable key so Compose can keep item state when the list changes. For a static short column I can use Column, but a long list belongs in LazyColumn.
        """,
        "kotlin",
        """
        @Composable
        fun LessonList(titles: List<String>) {
            LazyColumn {
                items(titles, key = { it }) { title ->
                    Text(title, modifier = Modifier.padding(12.dp))
                }
            }
        }

        // RecyclerView reuse:
        // override fun onBindViewHolder(holder: Holder, position: Int) {
        //     holder.title.text = titles[position]
        // }
        """,
    ),
    q(
        "android-workmanager",
        InterviewTopic.Android,
        "When do you use WorkManager instead of a Service?",
        """
        WorkManager is for deferrable work that should finish even if the user leaves the app or the device restarts, such as uploading notes or syncing a catalog. I describe constraints, for example network connected or charging, and WorkManager runs the Worker when those constraints are met. The work is persisted, so process death does not lose it.

        A foreground Service is for work the user is actively aware of and that must keep running now, such as navigation, music, or a workout. It shows a notification. A raw background started Service is the older approach, and the system now limits it heavily. JobScheduler and AlarmManager are the older scheduling APIs that WorkManager chooses among under the hood, depending on the API level.

        I do not use WorkManager for a download the user is watching on screen, and I do not use a Service for a sync that can wait until the network is back. The interview answer is about lifetime and urgency, not about which API is newest.
        """,
        "kotlin",
        """
        val request = OneTimeWorkRequestBuilder<SyncNotesWorker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(context).enqueue(request)
        """,
    ),
    q(
        "android-asynctask",
        InterviewTopic.Android,
        "What was AsyncTask, and what replaced it?",
        """
        AsyncTask was the older helper for a short background job that ends by updating the UI. doInBackground ran on a worker thread. onPostExecute ran on the main thread with the result. onPreExecute and onProgressUpdate also ran on the main thread. Interviews still mention those method names, because older codebases used them for loads and downloads.

        AsyncTask is deprecated. It was easy to leak an Activity, because the task often held the screen and finished after rotation. It also had changing thread-pool behavior across API levels, and it was a poor fit for work that should survive the screen.

        The replacements depend on the lifetime. A screen load belongs in a coroutine on viewModelScope, with the result published as state. Deferrable work belongs in WorkManager. A callback that must touch a view can still use a lifecycle-aware scope. I do not start a new AsyncTask in new code.
        """,
        "kotlin",
        """
        viewModelScope.launch {
            val notes = withContext(Dispatchers.IO) { repository.load() }
            _notes.value = notes
        }

        // Older AsyncTask shape:
        // doInBackground(...) runs off the main thread
        // onPostExecute(result) runs on the main thread
        """,
    ),
    q(
        "android-hilt",
        InterviewTopic.Android,
        "What problem does dependency injection solve, and what does Hilt add?",
        """
        Dependency injection means a class receives its collaborators instead of constructing them. NotesViewModel receives NotesRepository. I can pass a fake repository in a test, and the construction of the real graph lives in one place. Without injection, screens construct databases and network clients directly, and those screens become hard to test and hard to change.

        Hilt builds on Dagger and knows Android lifetimes. I mark the Application with @HiltAndroidApp. I mark an Activity or Fragment with @AndroidEntryPoint. A ViewModel uses @HiltViewModel and @Inject constructor. Modules provide types that I cannot annotate, such as a Room database. The generated component creates objects with the right scope: singleton for the process, activity scope for one screen, viewModel scope for one ViewModel.

        I still keep Android framework objects out of places they do not belong. A ViewModel can take an Application context if it truly needs a context, but it should not take an Activity. Hilt does not replace architecture; it only supplies the objects that architecture already named.
        """,
        "kotlin",
        """
        @HiltViewModel
        class NotesViewModel @Inject constructor(
            private val repository: NotesRepository,
        ) : ViewModel()
        """,
    ),
    q(
        "android-process-death",
        InterviewTopic.Android,
        "What is process death, and what state should survive it?",
        """
        The system can kill a background process to reclaim memory. The user may return minutes later. Android then creates a new process and a new Activity. ViewModel state is gone, because the process that held it is gone. Saved instance state is restored from the Bundle. Data written to disk is still there.

        I keep only small UI state in the Bundle or in rememberSaveable: the query, the selected tab, the scroll position. I keep screen state that can be reloaded in the ViewModel, so rotation is cheap. I write user data such as notes to a database or a file. On return, onCreate restores the small state and the ViewModel reloads the rest.

        I do not assume onDestroy ran. Process death can happen after onStop without a destroy callback. Anything that must survive has to be saved before the app is no longer in the foreground.
        """,
        "kotlin",
        """
        override fun onSaveInstanceState(outState: Bundle) {
            super.onSaveInstanceState(outState)
            outState.putString("query", query) // survives process death
        }

        // Notes themselves are loaded again from the repository.
        viewModel.load()
        """,
    ),
    q(
        "android-context",
        InterviewTopic.Android,
        "What is the difference between an Activity context and the Application context?",
        """
        Context is the handle to the app environment: resources, files, starting components, and system services. An Activity is a Context, and it also carries the theme and the window. I use the Activity context to inflate a themed layout, show a dialog, or start another Activity.

        The Application context lives as long as the process. I use it for a singleton, a database, or a WorkManager call that must not hold a screen. It does not have the Activity theme, so inflating UI with it can crash or look wrong. getApplicationContext from an Activity returns that longer-lived context.

        The leak to avoid is storing an Activity context in a static field, a singleton, or a ViewModel. The Activity is destroyed on rotation, but the stored reference keeps the old instance and its views alive. If a long-lived object needs a context, I pass the Application context.
        """,
        "kotlin",
        """
        class NotesRepository(context: Context) {
            private val appContext = context.applicationContext
            private val file = File(appContext.filesDir, "notes.txt")
        }

        // Dialogs and inflation stay on the Activity:
        // AlertDialog.Builder(activity).setMessage("Saved").show()
        """,
    ),
    q(
        "android-task-back-stack",
        InterviewTopic.Android,
        "What is a task, and how does the Back stack work?",
        """
        A task is a stack of Activities that the user treats as one job. When I start a new Activity, the system pushes it onto the current task. Back pops the top Activity and resumes the one below, which receives onRestart, onStart, and onResume. Finishing the last Activity leaves the task.

        Launch modes and Intent flags change that stack. singleTop may reuse the top Activity. singleTask may clear Activities above an existing instance. FLAG_ACTIVITY_CLEAR_TOP finishes the Activities above the target. I mention these only after I have explained the default stack, because most screens should keep the default.

        Fragments have a separate back stack inside the Activity. A fragment transaction with addToBackStack is reversed by Back before the Activity itself finishes. In a Compose app, the navigation back stack plays the same role for destinations. Interviews often ask which Back stack is involved, because popping a fragment is not the same as finishing the Activity.
        """,
        "kotlin",
        """
        startActivity(Intent(this, DetailActivity::class.java)) // push Detail
        // Back finishes Detail and returns to this Activity.

        supportFragmentManager.commit {
            replace(R.id.container, DetailFragment())
            addToBackStack("detail") // Back pops the fragment first
        }
        """,
    ),
    q(
        "android-handler-looper",
        InterviewTopic.Android,
        "What do Handler, Looper, and the main thread do?",
        """
        A Looper is a loop that takes messages from a queue and dispatches them. The main thread has a Looper, which is why UI work and lifecycle callbacks run there. A Handler is bound to one Looper. post puts a Runnable on that queue. sendMessage puts a Message. The Handler's handleMessage, or the posted Runnable, runs on the Looper's thread.

        I use a main-thread Handler when a background thread has a result and the UI must update. I do not create a Handler on a thread that has no Looper. HandlerThread is the older way to own a background Looper. In new code I prefer coroutines and the main dispatcher, but interviews still ask for Handler because many APIs and older screens use it.

        A delayed post is not a reliable timer for exact work, and a Handler that holds an Activity can leak if the message stays queued after the Activity is destroyed. I remove callbacks in onDestroy when I posted them from the screen.
        """,
        "kotlin",
        """
        val main = Handler(Looper.getMainLooper())

        fun showTitle(title: String) {
            main.post {
                binding.title.text = title // runs on the main thread
            }
        }
        """,
    ),
    q(
        "android-pendingintent",
        InterviewTopic.Android,
        "What is a PendingIntent, and why do mutability flags matter?",
        """
        A PendingIntent is a token that lets another app, or the system, perform an action on my behalf later. The usual cases are a notification tap, an alarm, and a widget. The token describes the Intent and the kind of component: activity, service, or broadcast. When the holder fires it, the system starts that component as if my app had started it.

        I choose FLAG_IMMUTABLE unless the holder must fill in the Intent. FLAG_MUTABLE is required for some older APIs that add extras, but a mutable PendingIntent can be changed by the holder. On Android 12 and later I must set one of those two flags. I also set a unique request code when two PendingIntents must stay distinct.

        FLAG_UPDATE_CURRENT replaces the extras of an existing matching PendingIntent. FLAG_CANCEL_CURRENT cancels the old one. I do not put a mutable PendingIntent in a notification unless the API requires it.
        """,
        "kotlin",
        """
        val open = Intent(context, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            context,
            0,
            open,
            PendingIntent.FLAG_IMMUTABLE,
        )
        """,
    ),
    q(
        "android-notifications",
        InterviewTopic.Android,
        "What is a notification channel, and what must a notification include?",
        """
        From Android 8, every notification belongs to a channel. The channel has an id, a name, and an importance. The user controls the channel: sound, vibration, and whether it can interrupt. I create the channel before I post, and I do not change the user's importance after creation. A foreground service notification uses a channel too.

        A notification needs a small icon, a title, and text. I attach a PendingIntent so a tap opens the right screen. On Android 13 and later, posting notifications also needs the POST_NOTIFICATIONS permission. Without the permission or the channel, the notification does not appear.

        I keep notification work off the assumption that the app process is alive. The tap starts an Activity through the PendingIntent. I do not start a long job inside the tap path without moving that job to WorkManager or a foreground service when the work needs a lifetime.
        """,
        "kotlin",
        """
        val channel = NotificationChannel("sync", "Sync", NotificationManager.IMPORTANCE_LOW)
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)

        val notification = NotificationCompat.Builder(context, "sync")
            .setSmallIcon(R.drawable.ic_sync)
            .setContentTitle("Notes synced")
            .setContentIntent(pending)
            .build()
        """,
    ),
    q(
        "android-parcelable",
        InterviewTopic.Android,
        "How do Parcelable and Serializable differ on Android?",
        """
        Serializable is the Java marker. The platform writes the object graph with reflection. It is simple and slow, and it creates temporary objects. Parcelable is the Android interface. I write the fields into a Parcel and read them back. It is more code by hand, and it is the usual choice for Intent extras and saved state.

        A Parcelable must write fields in a stable order and read them in the same order. Kotlin @Parcelize generates that code. I keep the parceled object small. A large object graph in an Intent can throw TransactionTooLargeException. I pass an id and load the rest from storage.

        I do not put a Parcelable in saved state if a simple String or Int will do. And I do not use Serializable for a hot path just because it is shorter to write.
        """,
        "kotlin",
        """
        @Parcelize
        data class LessonArgs(val id: String, val minutes: Int) : Parcelable

        intent.putExtra("lesson", LessonArgs("kotlin-null", 12))
        val args = intent.getParcelableExtra("lesson", LessonArgs::class.java)
        """,
    ),
    q(
        "android-savedstate",
        InterviewTopic.Android,
        "What is SavedStateHandle, and when is it better than onSaveInstanceState?",
        """
        SavedStateHandle is a key-value store owned by a ViewModel. The system saves it with the Activity or Fragment state and gives it back after process death. I read and write it in the ViewModel, so the screen does not have to pass the Bundle through onCreate. getLiveData and getStateFlow expose a value that the UI can observe.

        onSaveInstanceState is still the Activity callback that stores the Bundle. SavedStateHandle is the ViewModel-friendly form of that same small state. I put a query, a selected id, or another small value there. I do not put a list of notes or a bitmap there.

        The ViewModel itself survives rotation but not process death. SavedStateHandle is what lets the new ViewModel recover the small inputs and reload the rest. That is the interview distinction: ViewModel for recreation, SavedStateHandle for process death of small UI state.
        """,
        "kotlin",
        """
        class SearchViewModel(private val state: SavedStateHandle) : ViewModel() {
            val query: StateFlow<String> = state.getStateFlow("query", "")

            fun update(next: String) {
                state["query"] = next
            }
        }
        """,
    ),
    q(
        "android-repeatonlifecycle",
        InterviewTopic.Android,
        "How do lifecycleScope, viewModelScope, and repeatOnLifecycle differ?",
        """
        lifecycleScope is tied to a LifecycleOwner, such as an Activity or Fragment. It is cancelled when that owner is destroyed. viewModelScope is tied to a ViewModel. It is cancelled in onCleared, when the screen is finished, not when the Activity merely rotates. I load screen data in viewModelScope so rotation does not restart the request.

        repeatOnLifecycle starts a block when the lifecycle reaches a state, usually STARTED, and cancels the block when the lifecycle falls below that state. I use it to collect a Flow while the screen is visible and stop collection when the screen is stopped. launchWhenStarted is the older API; it suspends instead of cancelling, so the upstream can keep running. repeatOnLifecycle is the current answer.

        In Compose, collectAsStateWithLifecycle plays the same role. I do not collect a UI Flow in lifecycleScope without a lifecycle repeat, or collection can continue while the screen is stopped.
        """,
        "kotlin",
        """
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.notes.collect { notes -> render(notes) }
            }
        }
        """,
    ),
    q(
        "android-room",
        InterviewTopic.Android,
        "What is Room, and what are the roles of Entity, Dao, and Database?",
        """
        Room is the persistence library over SQLite. An Entity is a table: a data class with a primary key and columns. A Dao is the query interface. I declare insert, update, delete, and query methods, and Room generates the implementation. A Database class lists the entities and the version, and it exposes the Daos.

        I do not call a Dao query on the main thread. A query that returns Flow or a suspend function can run off the main thread. A schema change needs a Migration, or the database fails to open. exportSchema helps me see the schema in review.

        Room is not a replacement for a repository. The repository decides when to read the database and when to fetch from the network. The ViewModel talks to the repository, not to the Dao from the Activity.
        """,
        "kotlin",
        """
        @Entity
        data class Note(@PrimaryKey val id: String, val text: String)

        @Dao
        interface NoteDao {
            @Query("SELECT * FROM Note")
            fun observe(): Flow<List<Note>>

            @Insert
            suspend fun insert(note: Note)
        }
        """,
    ),
    q(
        "android-datastore",
        InterviewTopic.Android,
        "How does DataStore differ from SharedPreferences?",
        """
        SharedPreferences stores small key-value pairs. Reads can block, writes with commit block the caller, and apply writes asynchronously without a safe completion signal. A listener can also be called on the wrong assumption about threading. It is still common in older code, and interviews still mention it.

        DataStore is the replacement for that small state. Preferences DataStore stores keys. Proto DataStore stores a typed object. Reads and writes are asynchronous, and the data is exposed as a Flow. A write is transactional: it succeeds or fails as one update. I collect the Flow with the lifecycle, the same way I collect other UI data.

        I use DataStore for settings such as a theme flag. I do not use it for a list of notes. That belongs in Room. I also do not call SharedPreferences.edit().commit() on the main thread.
        """,
        "kotlin",
        """
        val DARK = booleanPreferencesKey("dark")

        suspend fun setDark(context: Context, dark: Boolean) {
            context.dataStore.edit { prefs -> prefs[DARK] = dark }
        }

        val dark: Flow<Boolean> = context.dataStore.data.map { prefs -> prefs[DARK] ?: false }
        """,
    ),
    q(
        "android-fileprovider",
        InterviewTopic.Android,
        "What is scoped storage, and why share a file through FileProvider?",
        """
        Scoped storage limits direct access to shared folders. An app can still use its own internal files and its own external files directory. Shared media goes through MediaStore. Broad file-path access that older apps used is no longer the normal model, and MANAGE_EXTERNAL_STORAGE is restricted.

        I do not put a file:// URI in an Intent for another app. From Android 7 that can throw FileUriExposedException. FileProvider exposes a content URI, grants temporary read or write permission, and maps that URI to a file I own. The receiving app opens the URI through ContentResolver.

        Internal storage is private to the app and is removed on uninstall. I use it for notes and caches. I use FileProvider when the camera app or a share target must read a file I created.
        """,
        "kotlin",
        """
        val file = File(context.filesDir, "notes.txt")
        val uri = FileProvider.getUriForFile(context, "${'$'}{context.packageName}.files", file)
        val share = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        """,
    ),
    q(
        "android-navigation",
        InterviewTopic.Android,
        "What does the Navigation component add over manual Fragment transactions?",
        """
        Manual transactions call replace, addToBackStack, and commit. The screen owns the container id, the fragment class, and the Back behavior. That works, and interviews still ask for it, but each screen repeats the same wiring.

        The Navigation component puts destinations and actions in a nav graph. NavController navigates to a destination, passes arguments, and manages the back stack. The NavHost is the container. Safe Args can generate typed argument classes. Up and Back follow the graph instead of ad hoc fragment calls.

        In a Compose app, Navigation Compose does the same job with composable destinations and routes. I still think in destinations and a back stack. I do not mix a manual fragment replace with a NavController on the same container, because the two stacks then disagree.
        """,
        "kotlin",
        """
        findNavController().navigate(
            R.id.action_home_to_detail,
            bundleOf("lessonId" to "kotlin-null"),
        )

        // Older transaction this replaces:
        // supportFragmentManager.commit { replace(R.id.container, DetailFragment()) }
        """,
    ),
    q(
        "android-compose-effects",
        InterviewTopic.Android,
        "When do you use LaunchedEffect and DisposableEffect?",
        """
        A composable can run many times. Work that must happen because the screen entered composition does not belong in the composable body. LaunchedEffect starts a coroutine when it enters composition, keyed by the values I pass. If a key changes, the old coroutine is cancelled and a new one starts. When the composable leaves, the coroutine is cancelled. I use it for a load that should follow a lesson id.

        DisposableEffect is for a listener or a callback that must be registered and then removed. The block registers, and onDispose unregisters. I use it for a lifecycle observer, a sensor, or a callbackFlow-style registration that is tied to composition.

        I do not launch a coroutine from the composable body. I do not use LaunchedEffect for a click; a click belongs in the event handler, which can call a ViewModel function. rememberCoroutineScope is for that event-driven launch.
        """,
        "kotlin",
        """
        @Composable
        fun LessonRoute(id: String, viewModel: LessonViewModel) {
            LaunchedEffect(id) {
                viewModel.load(id) // restarts if id changes; cancelled on leave
            }
        }
        """,
    ),
    q(
        "android-modifier",
        InterviewTopic.Android,
        "Why does Modifier order matter in Compose?",
        """
        A Modifier is a chain, and the order is the layout and drawing order. padding before background pads outside the background. background before padding paints first and then insets the content. clickable before padding makes the padding part of the click target. The same modifiers in a different order produce a different screen.

        size, fillMaxWidth, and wrap constraints also depend on what came before. A parent passes constraints down. A modifier can change those constraints before the next modifier or the composable sees them. That is why a clickable that is too small is often a modifier-order bug, not a missing click handler.

        I read a modifier chain from the outside in, and I put clickable on the area the user should hit. I do not assume that two chains with the same modifiers behave the same.
        """,
        "kotlin",
        """
        Text(
            text = "Save",
            modifier = Modifier
                .clickable(onClick = onSave) // includes the padding in the hit area
                .background(Color.DarkGray)
                .padding(12.dp),
        )
        """,
    ),
    q(
        "android-doze",
        InterviewTopic.Android,
        "What are Doze and app standby, and how do they affect background work?",
        """
        Doze starts when the device is idle, unplugged, and still. The system defers network, jobs, syncs, and alarms so the device can sleep. App standby puts an unused app in a bucket and limits how often that app can run background work. Both exist to save battery, and both mean "I scheduled it" is not the same as "it runs now".

        WorkManager and JobScheduler respect these limits. An exact alarm is restricted and needs a declared use. A foreground service can keep user-visible work running, but it must show a notification and, on newer versions, declare a service type. I do not fight Doze with a repeating wakeup for ordinary sync.

        If the user is waiting, I do the work in the foreground or in a foreground service. If the work can wait, I enqueue it with constraints and let the system choose the window.
        """,
        "kotlin",
        """
        val request = OneTimeWorkRequestBuilder<SyncNotesWorker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        WorkManager.getInstance(context).enqueue(request) // may wait for Doze to lift
        """,
    ),
    q(
        "android-retrofit",
        InterviewTopic.Android,
        "How does Retrofit turn an HTTP API into a Kotlin interface?",
        """
        Retrofit describes the API as an interface. Annotations name the method, the path, and the query or body. Retrofit generates the implementation. A suspend function returns the parsed body, or I use a Call if I am in older Java code. A converter, such as a JSON converter, turns the response into a data class.

        The call must not run on the main thread. A suspend function still has to be called from a coroutine, and I usually switch to Dispatchers.IO around blocking setup only if needed; the suspend call itself waits without blocking. I handle HTTP errors and IO failures separately. A 404 is not the same as no network.

        OkHttp is the client under Retrofit. An interceptor can add a header or log a request. I keep the base URL and the client in one place, and the ViewModel talks to a repository rather than calling Retrofit from the Activity.
        """,
        "kotlin",
        """
        interface NotesApi {
            @GET("notes/{id}")
            suspend fun note(@Path("id") id: String): NoteDto
        }

        suspend fun load(api: NotesApi, id: String): NoteDto =
            withContext(Dispatchers.IO) { api.note(id) }
        """,
    ),
    q(
        "android-leaks",
        InterviewTopic.Android,
        "What commonly leaks an Activity, and how do you avoid it?",
        """
        An Activity leaks when something that lives longer than the Activity still points to it. The usual causes are a static field, a singleton, a ViewModel that stored the Activity, a non-static inner Handler or listener, and a coroutine that outlives the screen and still updates a view. After rotation, the old Activity and its views stay in memory.

        I pass the Application context to long-lived objects. I observe with the view lifecycle, and I clear a Fragment binding in onDestroyView. I cancel UI work with lifecycleScope or viewModelScope. I unregister a receiver or a listener in the matching stop or destroy callback. LeakCanary can confirm a leak in debug builds.

        A leak is not only wasted memory. The leaked Activity can still receive a callback and crash, or it can hold a large bitmap. The fix is to match the lifetime of the reference to the lifetime of the screen.
        """,
        "kotlin",
        """
        class NotesViewModel : ViewModel() {
            // Do not store an Activity or a View here.
            fun load() {
                viewModelScope.launch { repository.load() }
            }
        }
        """,
    ),
    q(
        "android-back-dispatcher",
        InterviewTopic.Android,
        "How does OnBackPressedDispatcher replace onBackPressed?",
        """
        onBackPressed was the Activity callback for the Back button or gesture. It is deprecated. The current API is OnBackPressedDispatcher. A screen registers an OnBackPressedCallback with a LifecycleOwner. When Back arrives, the dispatcher calls the enabled callback with the highest priority. If no callback handles it, the default behavior finishes the Activity or pops the navigation stack.

        The callback can be enabled only while the screen has something to intercept, such as an open drawer or an unsaved edit. When the callback is disabled or removed, Back returns to the normal stack behavior. Predictive Back on newer Android versions also uses this dispatcher.

        I register with the lifecycle so the callback is removed when the owner is destroyed. I do not override onBackPressed in new code. Fragment and Navigation back stacks still pop first when they have entries; the dispatcher is how custom handling joins that flow.
        """,
        "kotlin",
        """
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerOpen) closeDrawer() else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
        """,
    ),
)
