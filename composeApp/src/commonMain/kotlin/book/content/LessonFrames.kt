package book.content

data class LessonFrame(
    val why: String,
    val takeaway: String,
)

fun lessonFrame(id: String): LessonFrame = lessonFrames[id]
    ?: LessonFrame(
        why = "This page is here so the next lessons in the same part have a firm place to stand.",
        takeaway = "Leave this page able to name the idea and point to where the book uses it next.",
    )

private val lessonFrames: Map<String, LessonFrame> = mapOf(
    "path-how-to-read" to LessonFrame(
        why = "A reader who knows how a lesson, search, notes, and progress work spends the rest of the book on the language, not on the tool.",
        takeaway = "Use Home to continue, browse, or start interview prep, then read one lesson and type its example before moving on.",
    ),
    "path-beginner" to LessonFrame(
        why = "Skipping ahead to screens before methods, loops, and classes makes every later Android page harder than it needs to be.",
        takeaway = "Finish the beginner Java, Kotlin, Android, Compose, and multiplatform pages before treating the later parts as a shortcut.",
    ),
    "path-intermediate" to LessonFrame(
        why = "Apps start to look real only after data has a type, failure has a shape, and a screen can remember what the user did.",
        takeaway = "When a newer API appears, keep the older name beside it so you can write the new form and still read existing code.",
    ),
    "path-advanced" to LessonFrame(
        why = "Waiting, failing, and growing are the problems that threads, Flow, tests, injection, and architecture are meant to hold.",
        takeaway = "Treat the architecture and injection defaults as starting points, then change them only when the app gives you a reason.",
    ),
    "java-first-program" to LessonFrame(
        why = "Every later Java page assumes you can point to source, bytecode, the JVM, and the main entry the runtime calls.",
        takeaway = "A public class lives in a matching file, javac writes bytecode, and java starts at main.",
    ),
    "java-syntax" to LessonFrame(
        why = "Names, braces, and comments are the grammar you will reuse in every Java example that follows.",
        takeaway = "A statement ends with a semicolon, a block uses braces, and a name starts with a letter, dollar, or underscore.",
    ),
    "java-types" to LessonFrame(
        why = "Java checks types before the program runs, so a wrong assignment fails at compile time rather than in a user's hands.",
        takeaway = "Pick the type for the value you mean, and remember that a primitive holds the value itself.",
    ),
    "java-operators" to LessonFrame(
        why = "Most bugs in a first program are a wrong operator, a string built the hard way, or a conversion that dropped a fraction.",
        takeaway = "Use parentheses when the order is not obvious, and convert with a named cast or a parse method.",
    ),
    "java-control" to LessonFrame(
        why = "A program that cannot branch or repeat can only run one straight line of work.",
        takeaway = "if chooses, switch matches, and a loop repeats until its condition or its items run out.",
    ),
    "java-methods" to LessonFrame(
        why = "A method is how you name a piece of work, give it inputs, and get a result back without copying the lines.",
        takeaway = "The signature is the name plus the parameter types; overloading reuses the name with a different list.",
    ),
    "java-oop" to LessonFrame(
        why = "Android and later Java pages talk about objects constantly, so class, field, constructor, and instance have to be ordinary words.",
        takeaway = "A class is the blueprint, an object is one constructed value, and a constructor sets that value up.",
    ),
    "java-inheritance" to LessonFrame(
        why = "Shared behavior and replaceable types are how Java APIs, including Android, let you plug your class into their code.",
        takeaway = "Extend when the new type is a kind of the old one; implement an interface when you are promising a capability.",
    ),
    "java-collections" to LessonFrame(
        why = "Almost every real program holds more than one value, and the collection type decides order, uniqueness, and lookup.",
        takeaway = "List keeps order, Set keeps uniqueness, and Map finds a value by key.",
    ),
    "java-exceptions" to LessonFrame(
        why = "Failure is part of Java's contract, and a caller needs to know whether a problem is declared or unchecked.",
        takeaway = "Catch what you can handle, and do not swallow an exception just to keep compiling.",
    ),
    "java-generics" to LessonFrame(
        why = "Without generics, a list of names is only a list of objects, and every read needs a cast.",
        takeaway = "The type argument is the promise: List<String> can give you a String without a cast.",
    ),
    "java-streams" to LessonFrame(
        why = "Streams let you describe a transformation of a collection without writing the loop by hand.",
        takeaway = "A stream is lazy until a terminal operation such as collect, and it does not change the source.",
    ),
    "java-concurrency" to LessonFrame(
        why = "A program that waits on a network or a disk cannot stay on one thread and still feel alive.",
        takeaway = "A thread runs work; shared mutable state needs a lock, a concurrent type, or a design that shares nothing.",
    ),
    "java-modern" to LessonFrame(
        why = "Current JDKs added records, var, text blocks, and switch expressions that you will meet in new code.",
        takeaway = "Use the modern form when the project allows it, and still recognize the older spelling.",
    ),
    "java-older-apis" to LessonFrame(
        why = "Codebases you inherit still contain Date, Vector, and raw threads, even when a newer type exists.",
        takeaway = "Read the old API so you can maintain it, and prefer the replacement when you write something new.",
    ),
    "java-catalog" to LessonFrame(
        why = "This catalog gathers the Java constructs the lessons already used, so you can look one up without rereading the chapter.",
        takeaway = "Treat the catalog as a selected index, then open the lesson if you need the longer explanation.",
    ),
    "java-ref-text" to LessonFrame(
        why = "String, number, and conversion calls show up in almost every example, and the signature is easy to forget.",
        takeaway = "Check whether a method returns a new string or changes the receiver before you use the result.",
    ),
    "java-ref-collections" to LessonFrame(
        why = "List, Set, and Map methods are the everyday Java API, and a wrong overload silently does the wrong lookup.",
        takeaway = "Know whether the call mutates the collection or returns a view or a copy.",
    ),
    "java-ref-io-time" to LessonFrame(
        why = "Files, streams, and dates fail in ways a compiler cannot see, so the resource and the time type both matter.",
        takeaway = "Close I/O with try-with-resources, and prefer java.time over the older Date types.",
    ),
    "java-ref-streams" to LessonFrame(
        why = "Optional and Stream methods are dense, and a missing terminal operation makes a pipeline look like it ran.",
        takeaway = "Optional holds a possible value; a Stream describes work that happens only at the terminal call.",
    ),
    "java-ref-concurrency" to LessonFrame(
        why = "Executor, Future, and concurrent collections are the Java tools that keep waiting work off the caller.",
        takeaway = "Submit work to an executor, and read a Future only when you are ready to wait for the result.",
    ),
    "kotlin-from-java" to LessonFrame(
        why = "Kotlin sits on the same virtual machine as Java, so the first Kotlin page should show what changed and what did not.",
        takeaway = "A Kotlin file does not need a class for main, and the compiler still produces JVM bytecode.",
    ),
    "kotlin-types-null" to LessonFrame(
        why = "Null is the failure Java hides in every reference, and Kotlin makes that absence part of the type.",
        takeaway = "A type without ? cannot hold null; a type with ? must be checked or handled before use.",
    ),
    "kotlin-control" to LessonFrame(
        why = "Kotlin's if and when return values, which changes how you write a branch that used to be only a statement.",
        takeaway = "Use when for a multi-way choice, and remember that if can produce the value you assign.",
    ),
    "kotlin-functions" to LessonFrame(
        why = "Default arguments and named arguments remove a pile of Java overloads you would otherwise write.",
        takeaway = "A Kotlin function can have defaults, and a caller may name the arguments it actually passes.",
    ),
    "kotlin-classes" to LessonFrame(
        why = "Data classes, constructors, and objects are how Kotlin models the values an app passes around.",
        takeaway = "A data class gives equality and copy; an object is a single instance; a constructor can be primary.",
    ),
    "kotlin-collections" to LessonFrame(
        why = "Kotlin separates read-only collection types from mutable ones, which Java's List does not do in the type.",
        takeaway = "List is read-only in the type; MutableList is the one you add to.",
    ),
    "kotlin-extensions-scope" to LessonFrame(
        why = "Extensions and scope functions are the style most Kotlin code uses, including Android and Compose samples.",
        takeaway = "An extension adds a call without changing the class; let, run, apply, also, and with each bind this or it differently.",
    ),
    "kotlin-null-errors" to LessonFrame(
        why = "Equality, generics, and failure handling in Kotlin are close to Java and different in the places that cause bugs.",
        takeaway = "== calls equals, === checks identity, and a failed require or check throws rather than returning a flag.",
    ),
    "kotlin-coroutines" to LessonFrame(
        why = "Suspending work is how Kotlin waits without blocking the thread that paints the screen.",
        takeaway = "A suspend function can pause, a coroutine needs a scope, and launch and async start work differently.",
    ),
    "kotlin-flow" to LessonFrame(
        why = "A single result is not enough when values keep arriving, which is what Flow is for.",
        takeaway = "Flow is cold until collected, and operators such as map sit between the producer and the collector.",
    ),
    "kotlin-java-mapping" to LessonFrame(
        why = "Android and library code still cross the Java boundary, and the generated names are not always obvious.",
        takeaway = "Kotlin properties become getters, and a Java caller sees the JVM names the compiler emits.",
    ),
    "kotlin-catalog" to LessonFrame(
        why = "This catalog is the short index of Kotlin constructs the chapter already taught.",
        takeaway = "Use it to recall a construct, then return to the lesson if the rule is still unclear.",
    ),
    "kotlin-ref-text" to LessonFrame(
        why = "String checks and text helpers are the Kotlin calls you will type before any Android screen.",
        takeaway = "Prefer the Kotlin text helpers, and remember that a blank string and a null string are different cases.",
    ),
    "kotlin-ref-collections" to LessonFrame(
        why = "map, filter, and the collection builders are the everyday Kotlin API after the language chapter.",
        takeaway = "Most collection operators return a new collection and leave the original unchanged.",
    ),
    "kotlin-ref-scope" to LessonFrame(
        why = "Scope functions and Result show up in code that wants a short chain instead of nested ifs.",
        takeaway = "Pick the scope function for whether you need the receiver, the result, or both.",
    ),
    "kotlin-ref-coroutines" to LessonFrame(
        why = "Coroutine and Flow builders have signatures that are easy to mix up when you are reading a sample.",
        takeaway = "Match the builder to the job: launch for fire-and-forget, async for a result, flow for many values.",
    ),
    "kotlin-ref-interop" to LessonFrame(
        why = "Java libraries still enter Kotlin through platform types, annotations, and generated accessors.",
        takeaway = "Treat a Java value as possibly null until the Kotlin type says otherwise.",
    ),
    "android-project" to LessonFrame(
        why = "An Android app is a project of manifests, Gradle files, and source sets, not only a main method.",
        takeaway = "The manifest names the components, and Gradle builds the APK or bundle the device installs.",
    ),
    "android-activity" to LessonFrame(
        why = "An Activity is the screen the system starts, pauses, and destroys, so its lifecycle is the first Android contract.",
        takeaway = "Put setup in onCreate, and do not assume the Activity stays alive when the user leaves.",
    ),
    "android-views-legacy" to LessonFrame(
        why = "Many shipped apps still inflate XML and call findViewById, even when new screens use Compose.",
        takeaway = "A View hierarchy is built from XML or code, and findViewById looks up a widget by id.",
    ),
    "android-compose" to LessonFrame(
        why = "New Android UI is usually Compose, and this page is the first screen written as composable functions.",
        takeaway = "A composable describes UI for the current state, and setContent hosts that tree in the Activity.",
    ),
    "android-state" to LessonFrame(
        why = "A Compose screen that does not hold state cannot respond when the user types or taps.",
        takeaway = "remember keeps a value across recomposition, and a state change asks Compose to draw again.",
    ),
    "android-navigation" to LessonFrame(
        why = "An app with more than one screen needs a rule for how the user moves and how Back behaves.",
        takeaway = "Navigation names destinations and arguments, and the back stack records where Back should return.",
    ),
    "android-networking" to LessonFrame(
        why = "Most apps fetch data, and that work must leave the main thread and survive a rotating screen.",
        takeaway = "Call the network off the main thread, and put the result where the UI can observe it.",
    ),
    "android-storage" to LessonFrame(
        why = "A process can die, so anything the user expects to keep needs a store beyond memory.",
        takeaway = "Use DataStore or a database for app data, and do not treat a file path as a private secret.",
    ),
    "android-background" to LessonFrame(
        why = "Work that must finish after the screen closes cannot live only inside an Activity callback.",
        takeaway = "WorkManager is the usual choice for deferrable work; a Service is for ongoing work the user can notice.",
    ),
    "android-testing" to LessonFrame(
        why = "A screen that only works when you tap it by hand will break the next time the lifecycle changes.",
        takeaway = "Unit tests check logic on the JVM; instrumented tests check the app on a device or emulator.",
    ),
    "android-catalog" to LessonFrame(
        why = "This catalog points at the Android APIs the chapter named, without pretending to list the whole SDK.",
        takeaway = "Use the catalog to find the API, then read the lesson or the reference page for the call shape.",
    ),
    "android-ref-components" to LessonFrame(
        why = "Activity, Intent, and the other components are the Android calls that start work and carry extras.",
        takeaway = "An explicit Intent names the component; extras carry the small values that travel with it.",
    ),
    "android-ref-views" to LessonFrame(
        why = "Older widgets still appear in maintenance work, and their listeners are easy to attach to the wrong view.",
        takeaway = "Find the view, set its content, and attach the listener that matches the widget.",
    ),
    "android-ref-compose" to LessonFrame(
        why = "Compose reference calls are the ones a first Android Compose screen actually needs.",
        takeaway = "A composable takes state and callbacks; it does not reach out and pull a View by id.",
    ),
    "android-ref-data" to LessonFrame(
        why = "Storage and network APIs fail, return late, and need a clear place for the result.",
        takeaway = "Keep I/O off the main thread, and surface success and failure as state the UI can show.",
    ),
    "android-ref-work-test" to LessonFrame(
        why = "Background work and tests have APIs that look small and fail if the constraints or the test rule are wrong.",
        takeaway = "Give WorkManager the constraints the work needs, and give a UI test a rule that owns the activity.",
    ),
    "compose-what" to LessonFrame(
        why = "Compose replaces the older View tree with functions that redraw from state, which changes how you think about UI.",
        takeaway = "You describe the UI for the current state; Compose decides what to redraw.",
    ),
    "compose-first" to LessonFrame(
        why = "The first composable is the smallest complete Compose program, including the annotation and the preview.",
        takeaway = "Mark the function with @Composable, call it from setContent, and keep it free of hidden side effects.",
    ),
    "compose-composition" to LessonFrame(
        why = "Composition is the step that turns composable calls into the tree Compose later measures and draws.",
        takeaway = "Calling a composable records UI; it is not the same as inflating a View once and keeping it.",
    ),
    "compose-layouts" to LessonFrame(
        why = "Column, Row, and Box are how a Compose screen places children before any custom layout exists.",
        takeaway = "Column stacks vertically, Row stacks horizontally, and Box layers children in the same space.",
    ),
    "compose-modifiers" to LessonFrame(
        why = "Size, padding, click, and background are Modifier calls, and their order changes the result.",
        takeaway = "Read a Modifier chain from the outside in, because padding before background is not the same as after.",
    ),
    "compose-state" to LessonFrame(
        why = "Without remember and mutableStateOf, a composable forgets the value as soon as it runs again.",
        takeaway = "Store UI state in a remembered mutable state, and let a change trigger recomposition.",
    ),
    "compose-recomposition" to LessonFrame(
        why = "Recomposition is why a Compose screen updates, and unnecessary recomposition is why it can feel slow.",
        takeaway = "A composable reruns when the state it reads changes; keep that read close to the UI that needs it.",
    ),
    "compose-lists" to LessonFrame(
        why = "A long list cannot compose every row at once, which is why LazyColumn exists.",
        takeaway = "LazyColumn composes visible items, and a stable key keeps a row's state with the right item.",
    ),
    "compose-navigation" to LessonFrame(
        why = "Compose screens still need destinations, arguments, and a back stack.",
        takeaway = "NavHost shows the current destination, and navigate plus popBackStack move the stack.",
    ),
    "compose-effects" to LessonFrame(
        why = "Some work, such as a one-shot load, must not run on every recomposition.",
        takeaway = "LaunchedEffect runs when its keys change; DisposableEffect also cleans up when it leaves.",
    ),
    "compose-theming" to LessonFrame(
        why = "Color, type, and shape should come from a theme so a screen does not hard-code every value.",
        takeaway = "MaterialTheme holds the current colors and type, and a composable reads them from that theme.",
    ),
    "compose-advanced" to LessonFrame(
        why = "Custom layout, stability, and performance matter once a screen is more than a static column.",
        takeaway = "Stable parameters help skipping; a custom layout measures children with the constraints it was given.",
    ),
    "compose-testing" to LessonFrame(
        why = "A Compose screen needs a test that finds nodes and clicks them without a person watching the emulator.",
        takeaway = "Use the Compose test rule, find a node by text or tag, and assert or click through that node.",
    ),
    "kmp-what" to LessonFrame(
        why = "Kotlin Multiplatform shares Kotlin code across platforms without pretending every UI toolkit is the same.",
        takeaway = "Share the logic that is not platform-specific, and keep the platform entry points outside that shared code.",
    ),
    "kmp-shared" to LessonFrame(
        why = "The split between shared code and platform code is the decision every KMP module lives with.",
        takeaway = "If the code needs an Android or iOS API, it stays on that platform or goes behind expect/actual.",
    ),
    "kmp-sourcesets" to LessonFrame(
        why = "Source sets decide which code compiles for which target, and a wrong set hides a missing actual.",
        takeaway = "commonMain is shared; each platform source set holds the code only that target can compile.",
    ),
    "kmp-targets" to LessonFrame(
        why = "A KMP project is a set of targets, and each target produces its own artifact.",
        takeaway = "Declare only the targets you ship, because every target adds compile and test work.",
    ),
    "kmp-expect-actual" to LessonFrame(
        why = "expect/actual is how shared code calls a platform detail without importing that platform's SDK.",
        takeaway = "common code sees the expect declaration; each platform supplies a matching actual.",
    ),
    "kmp-gradle" to LessonFrame(
        why = "Dependencies in KMP are scoped to a source set, so a library in the wrong set will not resolve.",
        takeaway = "Put a shared dependency in commonMain, and a platform dependency in that platform's source set.",
    ),
    "cmp-what" to LessonFrame(
        why = "Compose Multiplatform takes the Compose UI model beyond Android so one UI can run on more than one host.",
        takeaway = "CMP is Compose UI for several platforms; KMP is the shared Kotlin underneath it.",
    ),
    "cmp-vs-android" to LessonFrame(
        why = "Android Compose and Compose Multiplatform share ideas, but the host, resources, and some APIs differ.",
        takeaway = "Write common Compose where you can, and keep Android-only APIs out of the shared UI.",
    ),
    "cmp-entry" to LessonFrame(
        why = "Each platform starts a CMP app differently: an Activity, a desktop Window, or a web viewport.",
        takeaway = "The shared App composable stays the same; only the platform entry that calls it changes.",
    ),
    "cmp-resources" to LessonFrame(
        why = "Fonts, strings, and files have to be reachable from shared Compose, not only from Android resources.",
        takeaway = "Use the multiplatform resources API for assets the shared UI needs on every target.",
    ),
    "kmp-testing" to LessonFrame(
        why = "Shared code can be tested once in commonTest, while platform behavior still needs a platform test.",
        takeaway = "Put platform-free tests in commonTest, and test actual implementations on the platform that owns them.",
    ),
    "di-what" to LessonFrame(
        why = "A class that constructs its own dependencies is hard to test and hard to replace.",
        takeaway = "Pass dependencies in, so the caller decides which implementation the class receives.",
    ),
    "di-manual" to LessonFrame(
        why = "Manual injection is the pattern underneath Hilt and Koin, and a small app can stop there.",
        takeaway = "Build the graph at the edge of the app, and hand each class the objects it needs.",
    ),
    "di-hilt-koin" to LessonFrame(
        why = "Hilt and Koin automate the graph once manual wiring becomes the larger part of startup.",
        takeaway = "Hilt generates Android wiring at compile time; Koin resolves a declared graph at runtime.",
    ),
    "arch-mvc-mvp-mvvm" to LessonFrame(
        why = "MVC, MVP, and MVVM are the names teams use when they argue about where UI state should live.",
        takeaway = "MVVM keeps UI state in a ViewModel the screen observes; the Activity or composable stays thin.",
    ),
    "arch-mvi-clean-udf" to LessonFrame(
        why = "MVI, Clean Architecture, and unidirectional data flow try to make state changes easier to follow.",
        takeaway = "Events go in, a single state comes out, and the UI renders that state.",
    ),
    "arch-choose" to LessonFrame(
        why = "The last architecture page is a choice, not a law, because team size and app size change the cost.",
        takeaway = "Start with a simple ViewModel and unidirectional state, and add layers only when the app needs them.",
    ),
)
