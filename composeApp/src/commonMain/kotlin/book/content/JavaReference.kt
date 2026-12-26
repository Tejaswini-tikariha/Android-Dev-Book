package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun javaReferenceLessons(): List<Lesson> = listOf(
    lesson(
        id = "java-ref-text",
        title = "Java reference: text and numbers",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Selected String, StringBuilder, Math, and wrapper calls, with older forms still seen in code.",
    ) {
        p("These are the text and number calls that show up in ordinary Java and in older Android code. Newer methods sit next to the older ones they replaced.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("String")
        p("String is immutable. Each call returns a new string or a value; it does not edit the original.")
        api(
            name = "String.charAt",
            definition = "charAt returns the UTF-16 code unit at an index.",
            signature = "char charAt(int index)",
            example = """
char first = "Java".charAt(0);
            """,
        )
        api(
            name = "String.indexOf",
            definition = "indexOf returns the first index of a character or substring, or -1 if it is absent.",
            signature = "int indexOf(String text)",
            example = """
int at = "Reader".indexOf("der");
            """,
        )
        api(
            name = "String.contains",
            definition = "contains is true when the string includes the given text.",
            signature = "boolean contains(CharSequence text)",
            example = """
boolean yes = "Kotlin".contains("lin");
            """,
        )
        api(
            name = "String.startsWith",
            definition = "startsWith tests the beginning of the string.",
            signature = "boolean startsWith(String prefix)",
            example = """
boolean java = "Java book".startsWith("Java");
            """,
        )
        api(
            name = "String.trim",
            definition = "trim removes leading and trailing characters at or below U+0020. Prefer strip on Java 11 and later, which uses Unicode whitespace.",
            signature = "String trim()",
            example = """
String cleaned = "  Java  ".trim();
            """,
            note = "Older code uses trim. New code on a modern JDK can use strip.",
        )
        api(
            name = "String.strip",
            definition = "strip removes leading and trailing Unicode whitespace. It arrived in Java 11.",
            signature = "String strip()",
            example = """
String cleaned = "  Java  ".strip();
            """,
        )
        api(
            name = "String.split",
            definition = "split breaks the string around a regular expression and returns an array.",
            signature = "String[] split(String regex)",
            example = """
String[] parts = "Java,Kotlin".split(",");
            """,
        )
        api(
            name = "String.join",
            definition = "join concatenates pieces with a delimiter. It arrived in Java 8.",
            signature = "static String join(CharSequence delimiter, CharSequence... parts)",
            example = """
String line = String.join(" · ", "Java", "Kotlin");
            """,
        )
        api(
            name = "String.replace",
            definition = "replace substitutes every occurrence of a character or character sequence.",
            signature = "String replace(CharSequence target, CharSequence replacement)",
            example = """
String text = "Java".replace("Java", "Kotlin");
            """,
        )
        api(
            name = "String.format",
            definition = "format builds a string from a format pattern and arguments.",
            signature = "static String format(String pattern, Object... args)",
            example = """
String label = String.format("%s · %d min", "Types", 14);
            """,
        )
        api(
            name = "String.isEmpty",
            definition = "isEmpty is true when length is zero. It does not treat whitespace as empty.",
            signature = "boolean isEmpty()",
            example = """
boolean empty = "".isEmpty();
            """,
        )
        api(
            name = "String.equalsIgnoreCase",
            definition = "equalsIgnoreCase compares text without regard to case.",
            signature = "boolean equalsIgnoreCase(String other)",
            example = """
boolean same = "Java".equalsIgnoreCase("java");
            """,
        )
        api(
            name = "String.valueOf",
            definition = "valueOf converts a primitive or object to a string.",
            signature = "static String valueOf(int value)",
            example = """
String text = String.valueOf(14);
            """,
        )
        h("Builders and wrappers")
        api(
            name = "StringBuilder.append",
            definition = "append adds text to a mutable builder. Use StringBuilder in single-threaded code.",
            signature = "StringBuilder append(String text)",
            example = """
String text = new StringBuilder().append("Java").append(" book").toString();
            """,
        )
        api(
            name = "StringBuffer",
            definition = "StringBuffer is the synchronized older builder. Prefer StringBuilder unless several threads share the builder.",
            signature = "class StringBuffer",
            example = """
StringBuffer old = new StringBuffer("legacy");
            """,
        )
        api(
            name = "Integer.parseInt",
            definition = "parseInt reads an int from a string and throws NumberFormatException if the text is not an integer.",
            signature = "static int parseInt(String text)",
            example = """
int minutes = Integer.parseInt("12");
            """,
        )
        api(
            name = "Integer.valueOf",
            definition = "valueOf returns an Integer, using a cache for small values.",
            signature = "static Integer valueOf(int value)",
            example = """
Integer boxed = Integer.valueOf(12);
            """,
        )
        api(
            name = "Math.min",
            definition = "min returns the smaller of two numbers.",
            signature = "static int min(int a, int b)",
            example = """
int shorter = Math.min(8, 12);
            """,
        )
        api(
            name = "Math.abs",
            definition = "abs returns the absolute value.",
            signature = "static int abs(int value)",
            example = """
int distance = Math.abs(-4);
            """,
        )
        api(
            name = "Math.round",
            definition = "round returns the closest long to a double.",
            signature = "static long round(double value)",
            example = """
long whole = Math.round(9.6);
            """,
        )
        api(
            name = "Character.isDigit",
            definition = "isDigit is true when the character is a digit.",
            signature = "static boolean isDigit(char value)",
            example = """
boolean digit = Character.isDigit('7');
            """,
        )
    },
    lesson(
        id = "java-ref-collections",
        title = "Java reference: collections",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 18,
        summary = "Selected List, Map, Set, Deque, and Collections calls, plus older collection types.",
    ) {
        p("Program to List, Map, Set, or Deque. The calls below are the ones you will read and write most often. Older synchronized types are included because existing code still uses them.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("List")
        api(
            name = "List.add",
            definition = "add appends an element, or inserts it at an index in the two-argument form.",
            signature = "boolean add(E item)",
            example = """
titles.add("Streams");
            """,
        )
        api(
            name = "List.get",
            definition = "get returns the element at an index.",
            signature = "E get(int index)",
            example = """
String first = titles.get(0);
            """,
        )
        api(
            name = "List.set",
            definition = "set replaces the element at an index and returns the previous element.",
            signature = "E set(int index, E item)",
            example = """
titles.set(0, "Java");
            """,
        )
        api(
            name = "List.remove",
            definition = "remove deletes by index or by the first matching object.",
            signature = "E remove(int index)",
            example = """
titles.remove(0);
            """,
        )
        api(
            name = "List.size",
            definition = "size returns the number of elements.",
            signature = "int size()",
            example = """
int count = titles.size();
            """,
        )
        api(
            name = "List.contains",
            definition = "contains is true when equals finds the element.",
            signature = "boolean contains(Object item)",
            example = """
boolean has = titles.contains("Java");
            """,
        )
        api(
            name = "List.subList",
            definition = "subList returns a view of a range. Changes to the view write through to the original list.",
            signature = "List<E> subList(int from, int to)",
            example = """
List<String> firstTwo = titles.subList(0, 2);
            """,
        )
        api(
            name = "List.sort",
            definition = "sort orders the list with a comparator. It arrived in Java 8.",
            signature = "void sort(Comparator<? super E> order)",
            example = """
titles.sort(String::compareTo);
            """,
        )
        h("Map and Set")
        api(
            name = "Map.put",
            definition = "put stores a value for a key and returns the previous value, or null.",
            signature = "V put(K key, V value)",
            example = """
minutes.put("Types", 14);
            """,
        )
        api(
            name = "Map.get",
            definition = "get returns the value, or null if the key is absent.",
            signature = "V get(Object key)",
            example = """
Integer value = minutes.get("Types");
            """,
        )
        api(
            name = "Map.getOrDefault",
            definition = "getOrDefault returns the value, or the fallback if the key is absent.",
            signature = "V getOrDefault(Object key, V fallback)",
            example = """
int value = minutes.getOrDefault("Missing", 0);
            """,
        )
        api(
            name = "Map.containsKey",
            definition = "containsKey is true when the map has that key.",
            signature = "boolean containsKey(Object key)",
            example = """
boolean has = minutes.containsKey("Types");
            """,
        )
        api(
            name = "Map.putIfAbsent",
            definition = "putIfAbsent stores the value only when the key is absent.",
            signature = "V putIfAbsent(K key, V value)",
            example = """
minutes.putIfAbsent("Types", 10);
            """,
        )
        api(
            name = "Map.computeIfAbsent",
            definition = "computeIfAbsent stores a computed value when the key is absent, then returns the value.",
            signature = "V computeIfAbsent(K key, Function mapping)",
            example = """
minutes.computeIfAbsent("Flow", key -> 16);
            """,
        )
        api(
            name = "Map.keySet",
            definition = "keySet returns a view of the keys.",
            signature = "Set<K> keySet()",
            example = """
for (String key : minutes.keySet()) { System.out.println(key); }
            """,
        )
        api(
            name = "Set.add",
            definition = "add inserts the element if it is not already present.",
            signature = "boolean add(E item)",
            example = """
tracks.add("Android");
            """,
        )
        api(
            name = "Set.contains",
            definition = "contains is true when the set has the element.",
            signature = "boolean contains(Object item)",
            example = """
boolean has = tracks.contains("Java");
            """,
        )
        h("Iteration, deques, and older types")
        api(
            name = "Iterator",
            definition = "An Iterator walks a collection. hasNext says whether another element exists, and next returns it.",
            signature = "boolean hasNext()    E next()",
            example = """
Iterator<String> it = titles.iterator();
while (it.hasNext()) {
    System.out.println(it.next());
}
            """,
        )
        api(
            name = "Enumeration",
            definition = "Enumeration is the older cursor used by Vector and Hashtable. Prefer Iterator.",
            signature = "boolean hasMoreElements()    E nextElement()",
            example = """
Enumeration<String> old = legacy.elements();
            """,
        )
        api(
            name = "ArrayDeque",
            definition = "ArrayDeque is the usual stack and queue. push and pop treat one end as the top.",
            signature = "void push(E item)    E pop()",
            example = """
Deque<String> stack = new ArrayDeque<>();
stack.push("Java");
String top = stack.pop();
            """,
        )
        api(
            name = "Collections.sort",
            definition = "Collections.sort orders a list. List.sort is the newer call on the list itself.",
            signature = "static <T> void sort(List<T> list)",
            example = """
Collections.sort(titles);
            """,
        )
        api(
            name = "Collections.unmodifiableList",
            definition = "unmodifiableList returns a view that rejects changes.",
            signature = "static <T> List<T> unmodifiableList(List<? extends T> list)",
            example = """
List<String> frozen = Collections.unmodifiableList(titles);
            """,
        )
        api(
            name = "Vector",
            definition = "Vector is a synchronized growable array from early Java. Prefer ArrayList.",
            signature = "class Vector<E>",
            example = """
Vector<String> old = new Vector<>();
            """,
        )
        api(
            name = "Hashtable",
            definition = "Hashtable is a synchronized map that rejects null keys and values. Prefer HashMap, or ConcurrentHashMap across threads.",
            signature = "class Hashtable<K, V>",
            example = """
Hashtable<String, Integer> old = new Hashtable<>();
            """,
        )
        api(
            name = "Properties",
            definition = "Properties is a Hashtable of strings, often loaded from a .properties file.",
            signature = "String getProperty(String key)",
            example = """
Properties props = new Properties();
props.setProperty("theme", "dark");
            """,
        )
    },
    lesson(
        id = "java-ref-io-time",
        title = "Java reference: files, I/O, and time",
        track = Track.Java,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Selected file, stream, and date-time calls, including Date and SimpleDateFormat.",
    ) {
        p("New code should use Path, Files, and java.time. Older I/O and date classes remain in this catalog because a large amount of existing Java and Android code still uses them.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Files and streams")
        api(
            name = "Path.of",
            definition = "Path.of builds a path from name pieces. It arrived in Java 11. Paths.get is the older factory.",
            signature = "static Path of(String first, String... more)",
            example = """
Path notes = Path.of("notes", "today.txt");
            """,
        )
        api(
            name = "Files.readString",
            definition = "readString reads a whole file as text.",
            signature = "static String readString(Path path)",
            example = """
String text = Files.readString(Path.of("notes.txt"));
            """,
        )
        api(
            name = "Files.writeString",
            definition = "writeString writes text to a file, replacing the previous contents.",
            signature = "static Path writeString(Path path, CharSequence text)",
            example = """
Files.writeString(Path.of("notes.txt"), "read");
            """,
        )
        api(
            name = "Files.exists",
            definition = "exists is true when the path is present.",
            signature = "static boolean exists(Path path)",
            example = """
boolean present = Files.exists(Path.of("notes.txt"));
            """,
        )
        api(
            name = "Files.readAllLines",
            definition = "readAllLines reads every line into a list.",
            signature = "static List<String> readAllLines(Path path)",
            example = """
List<String> lines = Files.readAllLines(Path.of("notes.txt"));
            """,
        )
        api(
            name = "BufferedReader.readLine",
            definition = "readLine reads one line, or returns null at the end.",
            signature = "String readLine()",
            example = """
try (BufferedReader reader = Files.newBufferedReader(path)) {
    String line = reader.readLine();
}
            """,
        )
        api(
            name = "InputStream.read",
            definition = "read reads one byte, or a buffer in the array form, and returns -1 at the end.",
            signature = "int read()",
            example = """
int next = input.read();
            """,
        )
        api(
            name = "Scanner",
            definition = "Scanner parses tokens from input. It is common in beginner programs and older samples.",
            signature = "String nextLine()",
            example = """
Scanner scanner = new Scanner(System.in);
String line = scanner.nextLine();
            """,
        )
        h("Time")
        api(
            name = "LocalDate",
            definition = "LocalDate is a date without a time or zone.",
            signature = "static LocalDate now()",
            example = """
LocalDate today = LocalDate.now();
LocalDate next = today.plusDays(1);
            """,
        )
        api(
            name = "LocalDateTime",
            definition = "LocalDateTime is a date and time without a zone.",
            signature = "static LocalDateTime now()",
            example = """
LocalDateTime stamp = LocalDateTime.now();
            """,
        )
        api(
            name = "Instant",
            definition = "Instant is a point on the UTC timeline.",
            signature = "static Instant now()",
            example = """
Instant now = Instant.now();
            """,
        )
        api(
            name = "Duration",
            definition = "Duration is a time-based amount, such as minutes.",
            signature = "static Duration ofMinutes(long minutes)",
            example = """
Duration reading = Duration.ofMinutes(14);
            """,
        )
        api(
            name = "DateTimeFormatter",
            definition = "DateTimeFormatter formats and parses java.time values.",
            signature = "String format(TemporalAccessor value)",
            example = """
String text = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
            """,
        )
        api(
            name = "Date",
            definition = "java.util.Date is a mutable instant. Many methods are deprecated. Prefer Instant.",
            signature = "class Date",
            example = """
Date old = new Date();
Instant now = old.toInstant();
            """,
        )
        api(
            name = "SimpleDateFormat",
            definition = "SimpleDateFormat formats Date values and is not thread-safe. Prefer DateTimeFormatter.",
            signature = "String format(Date date)",
            example = """
String text = new SimpleDateFormat("yyyy-MM-dd").format(new Date());
            """,
        )
        api(
            name = "Calendar",
            definition = "Calendar does date arithmetic with zero-based months. Prefer LocalDate.",
            signature = "static Calendar getInstance()",
            example = """
Calendar old = Calendar.getInstance();
old.add(Calendar.DAY_OF_MONTH, 1);
            """,
        )
    },
    lesson(
        id = "java-ref-streams",
        title = "Java reference: Optional and streams",
        track = Track.Java,
        level = Level.Advanced,
        minutes = 14,
        summary = "Selected Optional and Stream calls used to express absence and pipelines.",
    ) {
        p("Optional models a missing return value. A stream describes a pipeline. Both are selected catalogs: the JDK has more collectors and stream shapes than a learner needs on the first pass.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Optional")
        api(
            name = "Optional.ofNullable",
            definition = "ofNullable wraps a value, or returns an empty Optional if the value is null.",
            signature = "static <T> Optional<T> ofNullable(T value)",
            example = """
Optional<String> title = Optional.ofNullable(input);
            """,
        )
        api(
            name = "Optional.isPresent",
            definition = "isPresent is true when a value is present. Prefer map, orElse, or ifPresent over a separate get.",
            signature = "boolean isPresent()",
            example = """
boolean present = title.isPresent();
            """,
        )
        api(
            name = "Optional.orElse",
            definition = "orElse returns the value, or the fallback if empty.",
            signature = "T orElse(T fallback)",
            example = """
String shown = title.orElse("untitled");
            """,
        )
        api(
            name = "Optional.ifPresent",
            definition = "ifPresent runs an action only when a value is present.",
            signature = "void ifPresent(Consumer<? super T> action)",
            example = """
title.ifPresent(System.out::println);
            """,
        )
        api(
            name = "Optional.map",
            definition = "map transforms the value if present, and stays empty otherwise.",
            signature = "<U> Optional<U> map(Function mapper)",
            example = """
Optional<Integer> length = title.map(String::length);
            """,
        )
        api(
            name = "Optional.orElseThrow",
            definition = "orElseThrow returns the value, or throws if empty.",
            signature = "T orElseThrow()",
            example = """
String required = title.orElseThrow();
            """,
        )
        h("Stream")
        api(
            name = "Stream.filter",
            definition = "filter keeps elements that match a predicate.",
            signature = "Stream<T> filter(Predicate<? super T> test)",
            example = """
titles.stream().filter(title -> title.length() > 4).toList();
            """,
        )
        api(
            name = "Stream.map",
            definition = "map transforms each element.",
            signature = "<R> Stream<R> map(Function mapper)",
            example = """
titles.stream().map(String::length).toList();
            """,
        )
        api(
            name = "Stream.sorted",
            definition = "sorted orders the stream.",
            signature = "Stream<T> sorted()",
            example = """
titles.stream().sorted().toList();
            """,
        )
        api(
            name = "Stream.distinct",
            definition = "distinct drops duplicate elements.",
            signature = "Stream<T> distinct()",
            example = """
titles.stream().distinct().toList();
            """,
        )
        api(
            name = "Stream.limit",
            definition = "limit keeps at most the given number of elements.",
            signature = "Stream<T> limit(long max)",
            example = """
titles.stream().limit(3).toList();
            """,
        )
        api(
            name = "Stream.count",
            definition = "count returns the number of elements.",
            signature = "long count()",
            example = """
long n = titles.stream().count();
            """,
        )
        api(
            name = "Stream.anyMatch",
            definition = "anyMatch is true when at least one element matches.",
            signature = "boolean anyMatch(Predicate test)",
            example = """
boolean longTitle = titles.stream().anyMatch(title -> title.length() > 10);
            """,
        )
        api(
            name = "Stream.findFirst",
            definition = "findFirst returns the first element as an Optional.",
            signature = "Optional<T> findFirst()",
            example = """
Optional<String> first = titles.stream().findFirst();
            """,
        )
        api(
            name = "Collectors.joining",
            definition = "joining concatenates stream text with a delimiter.",
            signature = "static Collector<CharSequence, ?, String> joining(CharSequence delimiter)",
            example = """
String line = titles.stream().collect(Collectors.joining(", "));
            """,
        )
        api(
            name = "Collectors.groupingBy",
            definition = "groupingBy builds a map from a key to the list of matching elements.",
            signature = "static <T, K> Collector<T, ?, Map<K, List<T>>> groupingBy(Function classifier)",
            example = """
Map<Integer, List<String>> byLength = titles.stream().collect(Collectors.groupingBy(String::length));
            """,
        )
    },
    lesson(
        id = "java-ref-concurrency",
        title = "Java reference: concurrency",
        track = Track.Java,
        level = Level.Advanced,
        minutes = 16,
        summary = "Selected thread, executor, future, and concurrent-collection calls, including older wait and notify.",
    ) {
        p("These calls are the concurrency vocabulary a learner meets in Java and in older Android background code. New Android Kotlin code usually uses coroutines, which still schedule work onto threads.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Threads")
        api(
            name = "Thread.start",
            definition = "start begins a new thread that runs the Runnable. Calling run directly stays on the current thread.",
            signature = "void start()",
            example = """
Thread worker = new Thread(() -> System.out.println("work"));
worker.start();
            """,
        )
        api(
            name = "Thread.sleep",
            definition = "sleep pauses the current thread for a number of milliseconds.",
            signature = "static void sleep(long millis)",
            example = """
Thread.sleep(100);
            """,
        )
        api(
            name = "Thread.join",
            definition = "join waits until the other thread finishes.",
            signature = "void join()",
            example = """
worker.join();
            """,
        )
        api(
            name = "Thread.interrupt",
            definition = "interrupt asks a thread to stop waiting. The thread must notice the interrupt.",
            signature = "void interrupt()",
            example = """
worker.interrupt();
            """,
        )
        api(
            name = "Runnable",
            definition = "Runnable is a task with no result. A lambda can stand in for it.",
            signature = "void run()",
            example = """
Runnable task = () -> System.out.println("task");
            """,
        )
        api(
            name = "Object.wait",
            definition = "wait releases the monitor and sleeps until notify, notifyAll, or an interrupt. It is the older coordination API.",
            signature = "void wait()",
            example = """
synchronized (lock) {
    while (!ready) lock.wait();
}
            """,
        )
        api(
            name = "Object.notifyAll",
            definition = "notifyAll wakes threads waiting on the same monitor.",
            signature = "void notifyAll()",
            example = """
synchronized (lock) {
    ready = true;
    lock.notifyAll();
}
            """,
        )
        h("Executors and concurrent types")
        api(
            name = "Executors.newFixedThreadPool",
            definition = "newFixedThreadPool creates an executor with a fixed number of threads.",
            signature = "static ExecutorService newFixedThreadPool(int threads)",
            example = """
ExecutorService pool = Executors.newFixedThreadPool(2);
            """,
        )
        api(
            name = "ExecutorService.submit",
            definition = "submit schedules a task and returns a Future.",
            signature = "<T> Future<T> submit(Callable<T> task)",
            example = """
Future<Integer> answer = pool.submit(() -> 40 + 2);
            """,
        )
        api(
            name = "Future.get",
            definition = "get waits for the result and returns it.",
            signature = "V get()",
            example = """
int value = answer.get();
            """,
        )
        api(
            name = "ExecutorService.shutdown",
            definition = "shutdown stops accepting new tasks and finishes the ones already submitted.",
            signature = "void shutdown()",
            example = """
pool.shutdown();
            """,
        )
        api(
            name = "CompletableFuture.supplyAsync",
            definition = "supplyAsync runs a supplier and completes the future with its result.",
            signature = "static <U> CompletableFuture<U> supplyAsync(Supplier<U> work)",
            example = """
CompletableFuture<String> title = CompletableFuture.supplyAsync(() -> "Java");
            """,
        )
        api(
            name = "CompletableFuture.thenApply",
            definition = "thenApply transforms the result when it arrives.",
            signature = "<U> CompletableFuture<U> thenApply(Function fn)",
            example = """
CompletableFuture<Integer> length = title.thenApply(String::length);
            """,
        )
        api(
            name = "CompletableFuture.exceptionally",
            definition = "exceptionally supplies a fallback when the future fails.",
            signature = "CompletableFuture<T> exceptionally(Function fallback)",
            example = """
title.exceptionally(error -> "untitled");
            """,
        )
        api(
            name = "AtomicInteger.incrementAndGet",
            definition = "incrementAndGet adds one and returns the new value, without a separate lock.",
            signature = "int incrementAndGet()",
            example = """
AtomicInteger count = new AtomicInteger();
int next = count.incrementAndGet();
            """,
        )
        api(
            name = "ConcurrentHashMap",
            definition = "ConcurrentHashMap is a map that many threads can read and update.",
            signature = "class ConcurrentHashMap<K, V>",
            example = """
Map<String, Integer> shared = new ConcurrentHashMap<>();
            """,
        )
        api(
            name = "CountDownLatch",
            definition = "CountDownLatch waits until a count reaches zero.",
            signature = "void await()    void countDown()",
            example = """
CountDownLatch done = new CountDownLatch(1);
done.countDown();
done.await();
            """,
        )
        api(
            name = "Executors.newVirtualThreadPerTaskExecutor",
            definition = "This factory, stable since Java 21, runs each task on a virtual thread. It suits blocking I/O.",
            signature = "static ExecutorService newVirtualThreadPerTaskExecutor()",
            example = """
try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
    pool.submit(() -> System.out.println("virtual"));
}
            """,
        )
    },
)
