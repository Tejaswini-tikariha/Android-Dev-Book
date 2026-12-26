package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun kotlinReferenceLessons(): List<Lesson> = listOf(
    lesson(
        id = "kotlin-ref-text",
        title = "Kotlin reference: text and checks",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Selected string, conversion, and precondition calls from the Kotlin standard library.",
    ) {
        p("Kotlin strings are Java strings at runtime, with extra functions. These are the calls a learner meets while reading Kotlin and while mapping it back to Java.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Strings")
        api(
            name = "String.length",
            definition = "length is the number of UTF-16 code units.",
            signature = "val String.length: Int",
            example = """
val n = "Kotlin".length
            """,
        )
        api(
            name = "String.substring",
            definition = "substring returns part of the string. The end index is exclusive.",
            signature = "fun String.substring(startIndex: Int, endIndex: Int): String",
            example = """
val part = "Reader".substring(0, 4)
            """,
        )
        api(
            name = "String.split",
            definition = "split breaks the string on delimiters and returns a list.",
            signature = "fun CharSequence.split(vararg delimiters: String): List<String>",
            example = """
val parts = "Java,Kotlin".split(",")
            """,
        )
        api(
            name = "String.trim",
            definition = "trim removes leading and trailing whitespace.",
            signature = "fun String.trim(): String",
            example = """
val cleaned = "  Kotlin  ".trim()
            """,
        )
        api(
            name = "String.lowercase",
            definition = "lowercase returns a lowercased copy. toLowerCase is the older name.",
            signature = "fun String.lowercase(): String",
            example = """
val lower = "Kotlin".lowercase()
            """,
        )
        api(
            name = "String.replace",
            definition = "replace substitutes occurrences of text or a regular expression.",
            signature = "fun String.replace(oldValue: String, newValue: String): String",
            example = """
val text = "Java".replace("Java", "Kotlin")
            """,
        )
        api(
            name = "String.startsWith",
            definition = "startsWith tests the beginning of the string.",
            signature = "fun String.startsWith(prefix: String): Boolean",
            example = """
val yes = "Kotlin book".startsWith("Kotlin")
            """,
        )
        api(
            name = "String.contains",
            definition = "contains is true when the text includes the given string.",
            signature = "operator fun CharSequence.contains(other: CharSequence): Boolean",
            example = """
val yes = "Kotlin".contains("lin")
            """,
        )
        api(
            name = "String.isBlank",
            definition = "isBlank is true when the string is empty or only whitespace.",
            signature = "fun CharSequence.isBlank(): Boolean",
            example = """
val empty = "  ".isBlank()
            """,
        )
        api(
            name = "String.lines",
            definition = "lines splits the string into a list of lines.",
            signature = "fun CharSequence.lines(): List<String>",
            example = """
val lines = "one" + "\n" + "two"
val split = lines.lines()
            """,
        )
        h("Conversion and checks")
        api(
            name = "toInt",
            definition = "toInt parses an Int and throws if the text is not an integer.",
            signature = "fun String.toInt(): Int",
            example = """
val minutes = "12".toInt()
            """,
        )
        api(
            name = "toIntOrNull",
            definition = "toIntOrNull parses an Int, or returns null if the text is not a number.",
            signature = "fun String.toIntOrNull(): Int?",
            example = """
val minutes = text.toIntOrNull() ?: 0
            """,
        )
        api(
            name = "toDoubleOrNull",
            definition = "toDoubleOrNull parses a Double, or returns null.",
            signature = "fun String.toDoubleOrNull(): Double?",
            example = """
val price = text.toDoubleOrNull()
            """,
        )
        api(
            name = "require",
            definition = "require throws IllegalArgumentException when the condition is false.",
            signature = "fun require(value: Boolean)",
            example = """
require(minutes >= 0)
            """,
        )
        api(
            name = "check",
            definition = "check throws IllegalStateException when the condition is false.",
            signature = "fun check(value: Boolean)",
            example = """
check(titles.isNotEmpty())
            """,
        )
        api(
            name = "error",
            definition = "error throws IllegalStateException with a message.",
            signature = "fun error(message: Any): Nothing",
            example = """
error("missing lesson")
            """,
        )
        api(
            name = "TODO",
            definition = "TODO throws NotImplementedError. Use it for unfinished code, not for production paths.",
            signature = "fun TODO(reason: String): Nothing",
            example = """
TODO("load the catalog")
            """,
        )
        api(
            name = "println",
            definition = "println writes a line to standard output.",
            signature = "fun println(message: Any?)",
            example = """
println("ready")
            """,
        )
        api(
            name = "readln",
            definition = "readln reads a line from standard input.",
            signature = "fun readln(): String",
            example = """
val line = readln()
            """,
        )
        api(
            name = "buildString",
            definition = "buildString builds a string with a StringBuilder receiver.",
            signature = "fun buildString(builderAction: StringBuilder.() -> Unit): String",
            example = """
val text = buildString { append("Kotlin") }
            """,
        )
    },
    lesson(
        id = "kotlin-ref-collections",
        title = "Kotlin reference: collections",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Selected list, map, and set operations a learner meets in Kotlin code.",
    ) {
        p("Read-only collections return new collections from these operations. Mutable collections also have add, remove, and clear. This is a selected catalog of the standard library.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Lists")
        api(
            name = "listOf",
            definition = "listOf builds a read-only list.",
            signature = "fun <T> listOf(vararg elements: T): List<T>",
            example = """
val titles = listOf("Types", "Flow")
            """,
        )
        api(
            name = "mutableListOf",
            definition = "mutableListOf builds a list that can add and remove elements.",
            signature = "fun <T> mutableListOf(vararg elements: T): MutableList<T>",
            example = """
val titles = mutableListOf("Types")
titles.add("Flow")
            """,
        )
        api(
            name = "List.get",
            definition = "get returns the element at an index. Indexing with [] is the same call.",
            signature = "operator fun <T> List<T>.get(index: Int): T",
            example = """
val first = titles[0]
            """,
        )
        api(
            name = "first",
            definition = "first returns the first element, or throws if the list is empty.",
            signature = "fun <T> List<T>.first(): T",
            example = """
val first = titles.first()
            """,
        )
        api(
            name = "firstOrNull",
            definition = "firstOrNull returns the first matching element, or null.",
            signature = "fun <T> Iterable<T>.firstOrNull(predicate: (T) -> Boolean): T?",
            example = """
val short = titles.firstOrNull { it.length < 6 }
            """,
        )
        api(
            name = "map",
            definition = "map transforms each element and returns a new list.",
            signature = "fun <T, R> Iterable<T>.map(transform: (T) -> R): List<R>",
            example = """
val lengths = titles.map { it.length }
            """,
        )
        api(
            name = "filter",
            definition = "filter keeps matching elements.",
            signature = "fun <T> Iterable<T>.filter(predicate: (T) -> Boolean): List<T>",
            example = """
val longer = titles.filter { it.length > 5 }
            """,
        )
        api(
            name = "sortedBy",
            definition = "sortedBy returns a list ordered by a key.",
            signature = "fun <T, R : Comparable<R>> Iterable<T>.sortedBy(selector: (T) -> R): List<T>",
            example = """
val ordered = titles.sortedBy { it.length }
            """,
        )
        api(
            name = "distinct",
            definition = "distinct returns unique elements, keeping first occurrence order.",
            signature = "fun <T> Iterable<T>.distinct(): List<T>",
            example = """
val unique = titles.distinct()
            """,
        )
        api(
            name = "any",
            definition = "any is true when at least one element matches.",
            signature = "fun <T> Iterable<T>.any(predicate: (T) -> Boolean): Boolean",
            example = """
val longTitle = titles.any { it.length > 10 }
            """,
        )
        api(
            name = "groupBy",
            definition = "groupBy builds a map from a key to the matching elements.",
            signature = "fun <T, K> Iterable<T>.groupBy(keySelector: (T) -> K): Map<K, List<T>>",
            example = """
val byLength = titles.groupBy { it.length }
            """,
        )
        api(
            name = "associateBy",
            definition = "associateBy builds a map from a key to one element.",
            signature = "fun <T, K> Iterable<T>.associateBy(keySelector: (T) -> K): Map<K, T>",
            example = """
val byTitle = lessons.associateBy { it.title }
            """,
        )
        h("Maps, sets, and sequences")
        api(
            name = "mapOf",
            definition = "mapOf builds a read-only map. to creates a pair.",
            signature = "fun <K, V> mapOf(vararg pairs: Pair<K, V>): Map<K, V>",
            example = """
val minutes = mapOf("Types" to 14)
            """,
        )
        api(
            name = "Map.get",
            definition = "get returns the value, or null if the key is absent.",
            signature = "operator fun <K, V> Map<K, V>.get(key: K): V?",
            example = """
val value = minutes["Types"] ?: 0
            """,
        )
        api(
            name = "Map.containsKey",
            definition = "containsKey is true when the key is present.",
            signature = "fun <K> Map<K, *>.containsKey(key: K): Boolean",
            example = """
val has = minutes.containsKey("Types")
            """,
        )
        api(
            name = "mapValues",
            definition = "mapValues transforms each value and returns a new map.",
            signature = "fun <K, V, R> Map<K, V>.mapValues(transform: (Map.Entry<K, V>) -> R): Map<K, R>",
            example = """
val labels = minutes.mapValues { entry -> entry.value.toString() }
            """,
        )
        api(
            name = "setOf",
            definition = "setOf builds a read-only set.",
            signature = "fun <T> setOf(vararg elements: T): Set<T>",
            example = """
val tracks = setOf("Java", "Kotlin")
            """,
        )
        api(
            name = "plus",
            definition = "plus returns a new collection with the extra elements.",
            signature = "operator fun <T> Collection<T>.plus(element: T): List<T>",
            example = """
val more = titles + "Android"
            """,
        )
        api(
            name = "asSequence",
            definition = "asSequence makes collection operations lazy, like a stream pipeline.",
            signature = "fun <T> Iterable<T>.asSequence(): Sequence<T>",
            example = """
val firstLong = titles.asSequence().filter { it.length > 5 }.first()
            """,
        )
        api(
            name = "buildList",
            definition = "buildList builds a read-only list inside a mutable builder block.",
            signature = "fun <E> buildList(builderAction: MutableList<E>.() -> Unit): List<E>",
            example = """
val titles = buildList { add("Types"); add("Flow") }
            """,
        )
    },
    lesson(
        id = "kotlin-ref-scope",
        title = "Kotlin reference: scope functions and results",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 12,
        summary = "let, run, with, apply, also, takeIf, lazy, and runCatching.",
    ) {
        p("Scope functions differ in whether the receiver is this or it, and whether the call returns the receiver or the block result. This page is the selected set used in ordinary Kotlin.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Scope functions")
        api(
            name = "let",
            definition = "let passes the receiver as it and returns the block result. It is often used after a safe call.",
            signature = "fun <T, R> T.let(block: (T) -> R): R",
            example = """
val length = subtitle?.let { it.length } ?: 0
            """,
        )
        api(
            name = "run",
            definition = "run uses this as the receiver and returns the block result.",
            signature = "fun <T, R> T.run(block: T.() -> R): R",
            example = """
val label = lesson.run { title }
            """,
        )
        api(
            name = "with",
            definition = "with takes the receiver as an argument, uses this, and returns the block result.",
            signature = "fun <T, R> with(receiver: T, block: T.() -> R): R",
            example = """
val label = with(lesson) { title }
            """,
        )
        api(
            name = "apply",
            definition = "apply uses this and returns the receiver. Use it to configure an object.",
            signature = "fun <T> T.apply(block: T.() -> Unit): T",
            example = """
val text = StringBuilder().apply { append("Kotlin") }
            """,
        )
        api(
            name = "also",
            definition = "also passes the receiver as it and returns the receiver. Use it for a side effect.",
            signature = "fun <T> T.also(block: (T) -> Unit): T",
            example = """
val titles = mutableListOf("Types").also { println(it) }
            """,
        )
        api(
            name = "takeIf",
            definition = "takeIf returns the receiver when the predicate is true, otherwise null.",
            signature = "fun <T> T.takeIf(predicate: (T) -> Boolean): T?",
            example = """
val short = title.takeIf { it.length < 8 }
            """,
        )
        api(
            name = "takeUnless",
            definition = "takeUnless returns the receiver when the predicate is false, otherwise null.",
            signature = "fun <T> T.takeUnless(predicate: (T) -> Boolean): T?",
            example = """
val named = title.takeUnless { it.isBlank() }
            """,
        )
        api(
            name = "lazy",
            definition = "lazy computes a value on first access and remembers it.",
            signature = "fun <T> lazy(initializer: () -> T): Lazy<T>",
            example = """
val catalog by lazy { loadCatalog() }
            """,
        )
        h("Results and resources")
        api(
            name = "runCatching",
            definition = "runCatching runs a block and returns a Result that is either success or failure.",
            signature = "fun <R> runCatching(block: () -> R): Result<R>",
            example = """
val minutes = runCatching { text.toInt() }.getOrDefault(0)
            """,
        )
        api(
            name = "Result.getOrNull",
            definition = "getOrNull returns the value, or null if the Result is a failure.",
            signature = "fun <T> Result<T>.getOrNull(): T?",
            example = """
val value = result.getOrNull()
            """,
        )
        api(
            name = "use",
            definition = "use runs a block on a Closeable and closes it afterward.",
            signature = "fun <T : Closeable?, R> T.use(block: (T) -> R): R",
            example = """
File("notes.txt").bufferedReader().use { it.readText() }
            """,
        )
        api(
            name = "File.readText",
            definition = "readText reads a whole file as a string.",
            signature = "fun File.readText(): String",
            example = """
val text = File("notes.txt").readText()
            """,
        )
        api(
            name = "File.writeText",
            definition = "writeText writes text to a file.",
            signature = "fun File.writeText(text: String)",
            example = """
File("notes.txt").writeText("read")
            """,
        )
    },
    lesson(
        id = "kotlin-ref-coroutines",
        title = "Kotlin reference: coroutines and Flow",
        track = Track.Kotlin,
        level = Level.Advanced,
        minutes = 16,
        summary = "Selected coroutine builders, dispatchers, and Flow operators.",
    ) {
        p("These are the coroutine and Flow calls a learner meets in Android Kotlin. The kotlinx.coroutines library is larger than this page; this is a selected catalog.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Coroutines")
        api(
            name = "delay",
            definition = "delay suspends the coroutine for a time without blocking the thread.",
            signature = "suspend fun delay(timeMillis: Long)",
            example = """
delay(100)
            """,
        )
        api(
            name = "launch",
            definition = "launch starts a coroutine that returns a Job.",
            signature = "fun CoroutineScope.launch(block: suspend CoroutineScope.() -> Unit): Job",
            example = """
val job = scope.launch { loadTitle() }
            """,
        )
        api(
            name = "async",
            definition = "async starts a coroutine that returns a Deferred.",
            signature = "fun <T> CoroutineScope.async(block: suspend CoroutineScope.() -> T): Deferred<T>",
            example = """
val title = scope.async { loadTitle() }
            """,
        )
        api(
            name = "await",
            definition = "await waits for a Deferred and returns its value.",
            signature = "suspend fun <T> Deferred<T>.await(): T",
            example = """
val value = title.await()
            """,
        )
        api(
            name = "Job.cancel",
            definition = "cancel asks the coroutine to stop at the next suspension point.",
            signature = "fun Job.cancel()",
            example = """
job.cancel()
            """,
        )
        api(
            name = "withContext",
            definition = "withContext runs a block on another dispatcher and returns its result.",
            signature = "suspend fun <T> withContext(context: CoroutineContext, block: suspend () -> T): T",
            example = """
val text = withContext(Dispatchers.IO) { file.readText() }
            """,
        )
        api(
            name = "Dispatchers.IO",
            definition = "Dispatchers.IO is the dispatcher for blocking disk and network work.",
            signature = "val Dispatchers.IO: CoroutineDispatcher",
            example = """
withContext(Dispatchers.IO) { load() }
            """,
        )
        api(
            name = "Dispatchers.Main",
            definition = "Dispatchers.Main is the UI dispatcher on Android.",
            signature = "val Dispatchers.Main: MainCoroutineDispatcher",
            example = """
withContext(Dispatchers.Main) { show(title) }
            """,
        )
        api(
            name = "withTimeout",
            definition = "withTimeout cancels the block if it runs longer than the given time.",
            signature = "suspend fun <T> withTimeout(timeMillis: Long, block: suspend () -> T): T",
            example = """
val title = withTimeout(1_000) { loadTitle() }
            """,
        )
        api(
            name = "coroutineScope",
            definition = "coroutineScope waits for child coroutines and cancels them if one fails.",
            signature = "suspend fun <R> coroutineScope(block: suspend CoroutineScope.() -> R): R",
            example = """
coroutineScope {
    launch { loadTitle() }
}
            """,
        )
        api(
            name = "supervisorScope",
            definition = "supervisorScope lets one child fail without cancelling its siblings.",
            signature = "suspend fun <R> supervisorScope(block: suspend CoroutineScope.() -> R): R",
            example = """
supervisorScope {
    launch { loadTitle() }
}
            """,
        )
        h("Flow")
        api(
            name = "flow",
            definition = "flow builds a cold stream. emit sends one value.",
            signature = "fun <T> flow(block: suspend FlowCollector<T>.() -> Unit): Flow<T>",
            example = """
val ticks = flow { emit(1) }
            """,
        )
        api(
            name = "flowOf",
            definition = "flowOf builds a flow that emits the given values.",
            signature = "fun <T> flowOf(vararg elements: T): Flow<T>",
            example = """
val ticks = flowOf(1, 2, 3)
            """,
        )
        api(
            name = "collect",
            definition = "collect receives each emitted value.",
            signature = "suspend fun <T> Flow<T>.collect(action: suspend (T) -> Unit)",
            example = """
ticks.collect { value -> println(value) }
            """,
        )
        api(
            name = "Flow.map",
            definition = "map transforms each emitted value.",
            signature = "fun <T, R> Flow<T>.map(transform: suspend (T) -> R): Flow<R>",
            example = """
val labels = ticks.map { "tick" }
            """,
        )
        api(
            name = "Flow.filter",
            definition = "filter keeps matching values.",
            signature = "fun <T> Flow<T>.filter(predicate: suspend (T) -> Boolean): Flow<T>",
            example = """
val even = ticks.filter { it % 2 == 0 }
            """,
        )
        api(
            name = "Flow.catch",
            definition = "catch handles an exception from upstream and can emit a fallback.",
            signature = "fun <T> Flow<T>.catch(action: suspend FlowCollector<T>.(Throwable) -> Unit): Flow<T>",
            example = """
ticks.catch { emit(-1) }
            """,
        )
        api(
            name = "flowOn",
            definition = "flowOn changes the dispatcher of upstream work.",
            signature = "fun <T> Flow<T>.flowOn(context: CoroutineContext): Flow<T>",
            example = """
ticks.flowOn(Dispatchers.IO)
            """,
        )
        api(
            name = "MutableStateFlow",
            definition = "MutableStateFlow is a hot holder with a current value.",
            signature = "class MutableStateFlow<T>(value: T)",
            example = """
val minutes = MutableStateFlow(0)
minutes.value = 12
            """,
        )
        api(
            name = "asStateFlow",
            definition = "asStateFlow exposes a read-only StateFlow.",
            signature = "fun <T> MutableStateFlow<T>.asStateFlow(): StateFlow<T>",
            example = """
val state: StateFlow<Int> = minutes.asStateFlow()
            """,
        )
    },
    lesson(
        id = "kotlin-ref-interop",
        title = "Kotlin reference: Java interop",
        track = Track.Kotlin,
        level = Level.Advanced,
        minutes = 12,
        summary = "Annotations and rules that control the names Java sees.",
    ) {
        p("Kotlin and Java call each other on the JVM. These annotations change the bytecode names so Java callers see familiar shapes. This is a selected catalog of the interop annotations.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Names and overloads")
        api(
            name = "@JvmStatic",
            definition = "JvmStatic makes a companion or object member a real static method for Java.",
            signature = "@JvmStatic",
            example = """
companion object {
    @JvmStatic fun untitled() = Lesson("untitled")
}
            """,
        )
        api(
            name = "@JvmField",
            definition = "JvmField exposes a property as a field, with no getter.",
            signature = "@JvmField",
            example = """
@JvmField val title = "Kotlin"
            """,
        )
        api(
            name = "@JvmName",
            definition = "JvmName changes the name Java sees.",
            signature = "@JvmName(\"name\")",
            example = """
@file:JvmName("LessonTools")
            """,
        )
        api(
            name = "@JvmOverloads",
            definition = "JvmOverloads generates Java overloads for default arguments.",
            signature = "@JvmOverloads",
            example = """
@JvmOverloads
fun label(title: String, minutes: Int = 10) = title
            """,
        )
        api(
            name = "@Throws",
            definition = "Throws declares a checked exception on the JVM signature.",
            signature = "@Throws(IOException::class)",
            example = """
@Throws(IOException::class)
fun load(): String = File("notes.txt").readText()
            """,
        )
        api(
            name = "@JvmSuppressWildcards",
            definition = "JvmSuppressWildcards removes wildcards that Kotlin otherwise adds for Java callers.",
            signature = "@JvmSuppressWildcards",
            example = """
fun all(): List<@JvmSuppressWildcards Lesson> = lessons
            """,
        )
        h("Types Java and Kotlin share")
        api(
            name = "platform type",
            definition = "A Java type with unknown nullness appears in Kotlin as a platform type, written with an exclamation mark.",
            signature = "String!",
            example = """
val title: String = javaTitle ?: "untitled"
            """,
        )
        api(
            name = "Unit",
            definition = "Unit means no useful result. Java sees a Unit-returning function as void.",
            signature = "Unit",
            example = """
fun show() { println("ready") }
            """,
        )
        api(
            name = "SAM conversion",
            definition = "A Kotlin lambda can be passed where Java expects a single-method interface.",
            signature = "(args) -> result",
            example = """
button.setOnClickListener { open() }
            """,
        )
        api(
            name = "Int and Integer",
            definition = "Int maps to the Java primitive int. Int? maps to Integer.",
            signature = "Int    Int?",
            example = """
val minutes: Int = 12
val maybe: Int? = null
            """,
        )
    },
)
