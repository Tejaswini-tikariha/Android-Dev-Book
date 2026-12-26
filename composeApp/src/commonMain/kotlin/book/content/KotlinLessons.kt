package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun kotlinLessons(): List<Lesson> = listOf(
    lesson(
        id = "kotlin-from-java",
        title = "Kotlin beside Java",
        track = Track.Kotlin,
        level = Level.Beginner,
        minutes = 12,
        summary = "How a Kotlin file maps to the Java you already know, including main and printing.",
    ) {
        p("Kotlin compiles to JVM bytecode, the same destination as Java. A Kotlin file can call Java classes, and Java can call Kotlin. Android projects often contain both. Learning the mapping keeps the two languages from feeling like two worlds.")
        api(
            name = "fun main",
            definition = "Kotlin's entry point is a function named main. It may take an array of arguments, or take none.",
            signature = "fun main()",
            example = """

fun main() {
    println("Hello")
}
            """,
        )
        api(
            name = "println",
            definition = "println writes a line to standard output. It is a Kotlin standard-library function, not a method on System.",
            signature = "fun println(message: Any?)",
            example = """

println(2 + 2)
println("ready")
            """,
        )
        api(
            name = "val and var",
            definition = "val is a read-only variable, like a Java final local. var can be assigned again. Prefer val.",
            signature = "val name = value    var name = value",
            example = """

val title = "Kotlin"
var minutes = 10
minutes = 12
            """,
        )
        p("Kotlin often infers the type from the initializer. You can still write the type after the name: val title: String = \"Kotlin\". Semicolons are optional.")
        note("File and class", "A Kotlin file does not need a class that matches the file name. Top-level functions are compiled to a class whose name comes from the file, such as HelloKt for Hello.kt. That is how Java calls them.")
    },
    lesson(
        id = "kotlin-types-null",
        title = "Types and null safety",
        track = Track.Kotlin,
        level = Level.Beginner,
        minutes = 14,
        summary = "Kotlin types, nullable types, and the operators that handle absence.",
    ) {
        p("Kotlin uses the same JVM primitives under the hood, but the source language names them Int, Double, Boolean, Char, and String. The important change is null: a type without a question mark cannot hold null.")
        api(
            name = "nullable type",
            definition = "A question mark after a type means the value may be null. String cannot be null. String? can.",
            signature = "Type?",
            example = """

val title: String = "Kotlin"
val subtitle: String? = null
            """,
        )
        api(
            name = "?. safe call",
            definition = "A safe call runs the method only when the receiver is not null. The result is nullable.",
            signature = "value?.method()",
            example = """

val length: Int? = subtitle?.length
            """,
        )
        api(
            name = "?: elvis",
            definition = "The elvis operator returns the left side unless it is null, in which case it returns the right side.",
            signature = "value ?: fallback",
            example = """

val shown = subtitle ?: "untitled"
            """,
        )
        api(
            name = "!!",
            definition = "The not-null assertion throws NullPointerException if the value is null. Use it rarely, when you can prove the value is present and the type system cannot.",
            signature = "value!!",
            example = """

val length = subtitle!!.length
            """,
        )
        api(
            name = "?.let",
            definition = "let runs a block only for a non-null value, and the value is named it by default.",
            signature = "value?.let { ... }",
            example = """

subtitle?.let { text ->
    println(text.length)
}
            """,
        )
        note("Platform types", "A Java method that returns String is seen in Kotlin as a platform type, written String!. The compiler does not force a null check. Treat Java returns as possibly null unless the Java code is annotated.")
    },
    lesson(
        id = "kotlin-control",
        title = "Control flow in Kotlin",
        track = Track.Kotlin,
        level = Level.Beginner,
        minutes = 12,
        summary = "if and when as expressions, and the Kotlin loops.",
    ) {
        p("In Kotlin, if and when can produce a value. That removes many temporary variables. when replaces Java's switch and does not fall through.")
        api(
            name = "if expression",
            definition = "if can be used as an expression. Both branches are required when it is used as a value.",
            signature = "if (condition) a else b",
            example = """

val label = if (minutes < 10) "short" else "long"
            """,
        )
        api(
            name = "when",
            definition = "when chooses a branch. It can match values, ranges, or types. As an expression, it must be exhaustive.",
            signature = "when (value) { x -> ... else -> ... }",
            example = """

val label = when (level) {
    0 -> "beginner"
    1 -> "intermediate"
    else -> "advanced"
}
            """,
        )
        api(
            name = "for",
            definition = "for walks anything with an iterator. Ranges use .. and until.",
            signature = "for (item in items)",
            example = """

for (i in 0 until 3) {
    println(i)
}
for (title in titles) {
    println(title)
}
            """,
        )
        api(
            name = "while",
            definition = "while and do-while work as they do in Java.",
            signature = "while (condition) { ... }",
            example = """

var n = 3
while (n > 0) {
    println(n)
    n--
}
            """,
        )
    },
    lesson(
        id = "kotlin-functions",
        title = "Functions",
        track = Track.Kotlin,
        level = Level.Beginner,
        minutes = 12,
        summary = "Function declarations, default arguments, named arguments, and single-expression bodies.",
    ) {
        p("A Kotlin function is declared with fun. Parameters name the type after the name. The return type comes after the parameter list. Unit means no useful result, and it can be omitted.")
        api(
            name = "fun",
            definition = "fun declares a function. A single-expression function can use = instead of a block.",
            signature = "fun name(param: Type): ReturnType",
            example = """

fun minutesFor(pages: Int): Int {
    return pages * 2
}

fun isShort(minutes: Int) = minutes < 10
            """,
        )
        api(
            name = "default argument",
            definition = "A parameter may have a default. Callers can omit it.",
            signature = "fun name(param: Type = value)",
            example = """

fun label(title: String, minutes: Int = 10): String {
    return "${'$'}title · ${'$'}minutes min"
}

label("Functions")
            """,
        )
        api(
            name = "named argument",
            definition = "A caller may pass an argument by parameter name. This helps when several parameters have the same type.",
            signature = "name(param = value)",
            example = """

label(minutes = 8, title = "Functions")
            """,
        )
        api(
            name = "string template",
            definition = "A string template inserts a value with \$name or \${expression}.",
            signature = "\"\$name\"",
            example = """

val title = "Kotlin"
println("Reading ${'$'}title")
println("Length ${'$'}{title.length}")
            """,
        )
    },
    lesson(
        id = "kotlin-classes",
        title = "Classes, data classes, and objects",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Primary constructors, properties, data classes, and object declarations.",
    ) {
        p("A Kotlin class can declare its constructor in the header. Properties replace most Java fields and accessors. By default a Kotlin class is public and cannot be subclassed unless it is marked open.")
        api(
            name = "class",
            definition = "The primary constructor sits in the class header. val or var in that header declares a property.",
            signature = "class Name(val property: Type)",
            example = """

class Lesson(val title: String, var minutes: Int)

val lesson = Lesson("Classes", 16)
println(lesson.title)
            """,
        )
        api(
            name = "data class",
            definition = "A data class asks the compiler for equals, hashCode, toString, copy, and component functions. Use it for values.",
            signature = "data class Name(val field: Type)",
            example = """

data class LessonCard(val title: String, val minutes: Int)

val card = LessonCard("Data", 8)
val longer = card.copy(minutes = 12)
            """,
        )
        api(
            name = "object",
            definition = "An object declaration is a singleton. An object expression is an anonymous object.",
            signature = "object Name { ... }",
            example = """

object BookMeta {
    const val title = "Java, Kotlin, and Android"
}
            """,
        )
        api(
            name = "companion object",
            definition = "A companion object holds members that belong to the class rather than to one instance, similar to Java static members.",
            signature = "companion object { ... }",
            example = """

class Lesson(val title: String) {
    companion object {
        fun untitled() = Lesson("untitled")
    }
}
            """,
        )
        note("open and override", "Kotlin methods are closed by default. Mark a class or member open to allow overriding, and mark the override with override. Java subclasses are more permissive; interop respects both sides.")
    },
    lesson(
        id = "kotlin-collections",
        title = "Kotlin collections",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Read-only and mutable lists, sets, and maps, and the common operations.",
    ) {
        p("Kotlin separates the read-only collection interfaces from the mutable ones. List cannot add. MutableList can. The read-only view may still wrap a mutable list, so it is not a deep freeze.")
        api(
            name = "listOf",
            definition = "listOf builds a read-only list. mutableListOf builds a list you can change.",
            signature = "fun <T> listOf(vararg elements: T): List<T>",
            example = """

val titles = listOf("Types", "Null safety")
val editable = mutableListOf("Types")
editable.add("Functions")
            """,
        )
        api(
            name = "map and filter",
            definition = "map transforms each element. filter keeps matching elements. Both return a new list.",
            signature = "fun <T, R> Iterable<T>.map(transform: (T) -> R): List<R>",
            example = """

val lengths = titles.map { it.length }
val longer = titles.filter { it.length > 5 }
            """,
        )
        api(
            name = "mapOf",
            definition = "mapOf builds a read-only map from pairs. The infix function to creates a pair.",
            signature = "fun <K, V> mapOf(vararg pairs: Pair<K, V>): Map<K, V>",
            example = """

val minutes = mapOf("Types" to 14, "Functions" to 12)
val value = minutes["Types"] ?: 0
            """,
        )
        api(
            name = "setOf",
            definition = "setOf builds a read-only set of unique elements.",
            signature = "fun <T> setOf(vararg elements: T): Set<T>",
            example = """

val tracks = setOf("Java", "Kotlin", "Java")
println(tracks.size) // 2
            """,
        )
        note("Java collections", "Kotlin collections compile to Java collection interfaces. A Kotlin List is a java.util.List at runtime. Mutating it from Java can break the Kotlin assumption that the list is read-only.")
    },
    lesson(
        id = "kotlin-extensions-scope",
        title = "Extensions and scope functions",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Extension functions, and let, run, with, apply, and also.",
    ) {
        p("An extension function adds a call shape to an existing type without changing that type. Scope functions run a block in the context of a value. Both appear constantly in Kotlin Android code.")
        api(
            name = "extension function",
            definition = "An extension names the receiver type before the function name. Inside the body, this is the receiver.",
            signature = "fun Receiver.name(params): Result",
            example = """

fun String.minutesLabel(): String = "${'$'}this min"

println("12".minutesLabel())
            """,
        )
        api(
            name = "let",
            definition = "let passes the receiver as the argument, named it by default, and returns the block result. It is often used with a safe call.",
            signature = "fun <T, R> T.let(block: (T) -> R): R",
            example = """

val length = subtitle?.let { it.length } ?: 0
            """,
        )
        api(
            name = "apply",
            definition = "apply runs a block with the receiver as this, then returns the receiver. Use it to configure an object.",
            signature = "fun <T> T.apply(block: T.() -> Unit): T",
            example = """

val builder = StringBuilder().apply {
    append("Kotlin")
    append(" reader")
}
            """,
        )
        api(
            name = "also",
            definition = "also is like apply, but the receiver is it, and also returns the receiver. Use it for a side effect such as logging.",
            signature = "fun <T> T.also(block: (T) -> Unit): T",
            example = """

val titles = mutableListOf("Types").also { println(it) }
            """,
        )
        api(
            name = "run and with",
            definition = "run and with use this as the receiver and return the block result. with is a call that takes the receiver as an argument.",
            signature = "fun <T, R> T.run(block: T.() -> R): R",
            example = """

val summary = with(lesson) {
    "${'$'}title · ${'$'}minutes min"
}
            """,
        )
        note("Pick one", "Use apply or also when you want the original object back. Use let or run when you want the block result. Consistency matters more than using every scope function.")
    },
    lesson(
        id = "kotlin-null-errors",
        title = "Failure, equality, and generics in Kotlin",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 12,
        summary = "try as an expression, checked exceptions, equality, and generic classes.",
    ) {
        p("Kotlin does not have checked exceptions. A function may throw, and the compiler will not force the caller to catch it. try can be an expression.")
        api(
            name = "try expression",
            definition = "try returns the value of the successful block or of the catch block.",
            signature = "try { value } catch (e: Type) { fallback }",
            example = """

val minutes = try {
    text.toInt()
} catch (error: NumberFormatException) {
    0
}
            """,
        )
        api(
            name = "== and ===",
            definition = "== calls equals, with a null-safe implementation. === checks identity, the same object.",
            signature = "a == b    a === b",
            example = """

val a = "hi"
val b = "hi"
println(a == b)  // true
            """,
        )
        api(
            name = "generic class",
            definition = "Kotlin generics look like Java generics and are erased on the JVM in the same way, unless an inline function is marked reified.",
            signature = "class Box<T>(val value: T)",
            example = """

class Box<T>(val value: T)
val box = Box("Generics")
            """,
        )
        api(
            name = "reified",
            definition = "A reified type parameter on an inline function is available at runtime inside that function.",
            signature = "inline fun <reified T> name()",
            example = """

inline fun <reified T> isType(value: Any) = value is T
            """,
        )
    },
    lesson(
        id = "kotlin-coroutines",
        title = "Coroutines",
        track = Track.Kotlin,
        level = Level.Advanced,
        minutes = 18,
        summary = "Suspending functions, scopes, dispatchers, and structured concurrency.",
    ) {
        p("A coroutine is a computation that can suspend without blocking a thread. Android uses coroutines so a screen can wait for the network and still draw. Coroutines are a library, kotlinx.coroutines, not a change to the Kotlin language beyond the suspend keyword.")
        api(
            name = "suspend",
            definition = "A suspend function can pause and resume. It may be called from another suspend function or from a coroutine builder.",
            signature = "suspend fun name(): Result",
            example = """

suspend fun loadTitle(): String {
    delay(100)
    return "Coroutines"
}
            """,
        )
        api(
            name = "launch",
            definition = "launch starts a coroutine that does not return a value. It returns a Job you can cancel.",
            signature = "fun CoroutineScope.launch(block: suspend () -> Unit): Job",
            example = """

scope.launch {
    val title = loadTitle()
    println(title)
}
            """,
        )
        api(
            name = "async",
            definition = "async starts a coroutine that returns a Deferred. await waits for the value.",
            signature = "fun <T> CoroutineScope.async(block: suspend () -> T): Deferred<T>",
            example = """

val title = scope.async { loadTitle() }
println(title.await())
            """,
        )
        api(
            name = "withContext",
            definition = "withContext switches dispatcher for a block and returns its result. Use Dispatchers.IO for blocking disk or network calls, and Dispatchers.Main for UI work.",
            signature = "suspend fun <T> withContext(context: CoroutineContext, block: suspend () -> T): T",
            example = """

val text = withContext(Dispatchers.IO) {
    file.readText()
}
            """,
        )
        api(
            name = "coroutineScope",
            definition = "coroutineScope starts a child scope and waits for every child. If one child fails, the others are cancelled. This is structured concurrency.",
            signature = "suspend fun <R> coroutineScope(block: suspend CoroutineScope.() -> R): R",
            example = """

suspend fun loadBoth(): Pair<String, String> = coroutineScope {
    val left = async { loadTitle() }
    val right = async { loadTitle() }
    left.await() to right.await()
}
            """,
        )
        note("Android scopes", "In an Android app, prefer a scope that follows a lifecycle, such as viewModelScope, over GlobalScope. A coroutine that outlives its screen can update UI that is gone, or leak the screen.")
    },
    lesson(
        id = "kotlin-flow",
        title = "Flow",
        track = Track.Kotlin,
        level = Level.Advanced,
        minutes = 16,
        summary = "Cold streams of values, collecting, and the operators that transform them.",
    ) {
        p("A Flow emits a sequence of values over time. It is cold: the work starts when someone collects. That makes it a good fit for search queries, database observers, and UI state.")
        api(
            name = "flow",
            definition = "The flow builder describes emissions. emit sends one value to the collector.",
            signature = "fun <T> flow(block: suspend FlowCollector<T>.() -> Unit): Flow<T>",
            example = """

val ticks = flow {
    emit(1)
    emit(2)
}
            """,
        )
        api(
            name = "collect",
            definition = "collect is a suspend terminal operator. It receives each value.",
            signature = "suspend fun Flow<T>.collect(collector: (T) -> Unit)",
            example = """

ticks.collect { value ->
    println(value)
}
            """,
        )
        api(
            name = "map",
            definition = "Flow map transforms each emitted value. Like the builder, it is cold and lazy.",
            signature = "fun <T, R> Flow<T>.map(transform: suspend (T) -> R): Flow<R>",
            example = """

val labels = ticks.map { "tick ${'$'}it" }
            """,
        )
        api(
            name = "StateFlow",
            definition = "StateFlow is a hot flow that always has a current value. UI state in modern Android is often a StateFlow collected by Compose.",
            signature = "interface StateFlow<T> : Flow<T> { val value: T }",
            example = """

val minutes = MutableStateFlow(0)
minutes.value = 12
println(minutes.value)
            """,
        )
        note("Flow and streams", "A Java Stream is usually a one-shot pipeline over in-memory data. A Flow can emit later, suspend, and be cancelled with its coroutine. Do not treat them as the same tool.")
    },
    lesson(
        id = "kotlin-java-mapping",
        title = "How Kotlin maps to Java",
        track = Track.Kotlin,
        level = Level.Advanced,
        minutes = 14,
        summary = "Names, nullability, properties, and the annotations that make interop kinder.",
    ) {
        p("Interop is why Kotlin spread through Android. The mapping is predictable once you know the rules. When a name is awkward from Java, Kotlin can change the JVM name.")
        bullets("A Kotlin property title compiles to getTitle, and to setTitle if it is a var.", "A top-level function in Lessons.kt becomes a static method on LessonsKt.", "Unit becomes void when called from Java.", "Int becomes int. Int? becomes Integer.", "A default argument is not visible as a default from Java. @JvmOverloads generates overloads.")
        api(
            name = "@JvmStatic",
            definition = "JvmStatic makes a companion or object member a real static method for Java callers.",
            signature = "@JvmStatic",
            example = """

class Lesson {
    companion object {
        @JvmStatic
        fun untitled() = Lesson()
    }
}
            """,
        )
        api(
            name = "@JvmName",
            definition = "JvmName changes the name Java sees for a function or file class.",
            signature = "@JvmName(\"name\")",
            example = """

@file:JvmName("LessonTools")
fun label(title: String) = title
            """,
        )
        api(
            name = "@Throws",
            definition = "Throws declares a checked exception on the JVM signature so Java callers know to catch it.",
            signature = "@Throws(IOException::class)",
            example = """

@Throws(IOException::class)
fun load(path: String): String = File(path).readText()
            """,
        )
        note("SAM conversions", "A Kotlin lambda can be passed where Java expects a functional interface, such as Runnable or View.OnClickListener. That is why older Android APIs feel natural from Kotlin.")
    },
    lesson(
        id = "kotlin-catalog",
        title = "Kotlin construct catalog",
        track = Track.Kotlin,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Common Kotlin functions and constructs, each with a definition, signature, and example.",
    ) {
        p("This catalog covers everyday standard-library calls. It is representative, not the whole library. Pair it with the lessons on null safety, collections, and functions.")
        api(
            name = "toIntOrNull",
            definition = "toIntOrNull parses an Int, or returns null if the text is not a number.",
            signature = "fun String.toIntOrNull(): Int?",
            example = """
val minutes = "12".toIntOrNull() ?: 0
            """,
        )
        api(
            name = "repeat",
            definition = "repeat runs a block a fixed number of times.",
            signature = "fun repeat(times: Int, action: (Int) -> Unit)",
            example = """
repeat(3) { index -> println(index) }
            """,
        )
        api(
            name = "require",
            definition = "require throws IllegalArgumentException when the condition is false. Use it for caller mistakes.",
            signature = "fun require(value: Boolean)",
            example = """
require(minutes >= 0)
            """,
        )
        api(
            name = "check",
            definition = "check throws IllegalStateException when the condition is false. Use it for object state.",
            signature = "fun check(value: Boolean)",
            example = """
check(titles.isNotEmpty())
            """,
        )
        api(
            name = "buildString",
            definition = "buildString builds a string with a StringBuilder receiver.",
            signature = "fun buildString(builderAction: StringBuilder.() -> Unit): String",
            example = """
val text = buildString { append("Kotlin"); append(" book") }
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
            name = "groupBy",
            definition = "groupBy builds a map from a key to the list of items with that key.",
            signature = "fun <T, K> Iterable<T>.groupBy(keySelector: (T) -> K): Map<K, List<T>>",
            example = """
val byLength = titles.groupBy { it.length }
            """,
        )
        api(
            name = "lazy",
            definition = "lazy computes a value on first access and then remembers it.",
            signature = "fun <T> lazy(initializer: () -> T): Lazy<T>",
            example = """
val catalog by lazy { loadCatalog() }
            """,
        )
        api(
            name = "use",
            definition = "use runs a block on a Closeable and closes it afterward, like try-with-resources.",
            signature = "fun <T : Closeable?, R> T.use(block: (T) -> R): R",
            example = """
File("notes.txt").bufferedReader().use { it.readText() }
            """,
        )
        note("Coverage", "This page is a short index. The Kotlin reference chapters that follow are a selected catalog of strings, collections, scope functions, coroutines, Flow, and Java interop. They are not a complete listing of the standard library.")
    },
)
