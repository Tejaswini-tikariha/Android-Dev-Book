package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun pathLessons(): List<Lesson> = listOf(
    lesson(
        id = "path-how-to-read",
        title = "How to read this book",
        track = Track.Path,
        level = Level.Beginner,
        minutes = 8,
        summary = "What this reader is, how a lesson is laid out, and how progress, search, and themes work.",
    ) {
        p("This book is a single path through Java, Kotlin, and Android. It is written for someone who can use a computer and is willing to type the examples. You do not need a previous language. You do need patience with small programs before large apps.")
        h("What a lesson contains")
        p("A lesson opens with a short summary. The body explains the idea in ordinary sentences. When a construct or function matters, you will see a definition, a signature, and an example. The signature is the shape you type or call. The example is small enough to read in one glance.")
        bullets("Definition: what the construct is for, in one or two sentences.", "Signature: the declaration or call shape, including the important types.", "Example: a short program or snippet that uses it.", "Note: a warning, an older spelling, or a place the idea shows up later.")
        h("How to move through the reader")
        p("Home offers three next steps: continue the last lesson, browse topics, or start interview preparation. The contents list on a wide window is the table of contents. On a narrow window, Menu opens the same list. Search looks through lessons and interview questions. Marking a lesson read is stored on this machine so you can continue later. The Light and Dark buttons change the page colors; the words stay the same. Left and Right move between lessons. Interview preparation shows every question for a topic on one page. Open a question with its arrow to read the short answer, then the explanation and example.")
        code("text", """

Beginner     syntax, types, control flow, first screens
Intermediate objects, collections, null safety, Compose state
Advanced     concurrency, Flow, testing, injection, architecture""")
        note("Older APIs stay in the book", "Android and Java code in the wild still uses Date, AsyncTask, findViewById, and startActivityForResult. Each of those appears with a definition so you can read existing projects, and with the newer replacement so you know what to write today.")
        p("Read the path lessons when you want the map. Then start with A first Java program. Kotlin comes after Java on purpose: Kotlin runs on the same virtual machine, and many Android codebases still contain both languages. After each language chapter, a reference chapter groups the APIs a learner actually meets. Those pages say that they are a selected catalog, not every method in the library. After the Android chapters, Jetpack Compose goes deeper into the UI toolkit, and CMP/KMP explains shared Kotlin and Compose Multiplatform.")
    },
    lesson(
        id = "path-beginner",
        title = "The beginner path",
        track = Track.Path,
        level = Level.Beginner,
        minutes = 6,
        summary = "The order to read if you are starting from no Java, no Kotlin, and no Android.",
    ) {
        p("Beginner reading is about making small programs that you can explain. Do not skip to Android screens until you can write a method, a loop, and a class without looking up every line.")
        h("Java first")
        bullets("A first Java program, then syntax, types, operators, and strings.", "Control flow: if, switch, and the loops.", "Methods: parameters, return values, and overloading.")
        h("Then Kotlin, still without Android")
        bullets("How a Kotlin file maps to the Java you just learned.", "val and var, types, and null safety.", "Functions, including default arguments.")
        h("Then the first Android pages")
        bullets("What an Android project contains.", "Activities and the lifecycle.", "A first Compose screen, and the older View screen you will still meet.", "The Jetpack Compose beginner lessons: composition, layouts, and modifiers.", "The CMP/KMP beginner lessons: shared code, source sets, and targets.")
        note("A reasonable pace", "One or two lessons in a sitting is enough if you retype the examples. Reading without typing feels faster and teaches less.")
    },
    lesson(
        id = "path-intermediate",
        title = "The intermediate path",
        track = Track.Path,
        level = Level.Intermediate,
        minutes = 6,
        summary = "Objects, collections, errors, Compose state, navigation, and storage.",
    ) {
        p("Intermediate reading is where programs start to look like applications. Data has shape. Failure has a type. Screens remember what the user did.")
        bullets("Java and Kotlin classes, interfaces, and the collection types you will use every day.", "Exceptions in Java, and how Kotlin treats failure.", "Generics, so List and Map are not mysterious.", "Kotlin extensions and scope functions, which dominate Kotlin code style.", "Android Compose state, navigation, networking, and local storage.", "SharedPreferences and the older storage APIs, next to DataStore and Room.", "Jetpack Compose state, recomposition, lists, side effects, and theming.", "CMP/KMP expect/actual, shared dependencies, and a first multiplatform Compose screen.")
        p("When a lesson introduces a newer API, look for the older name in the same chapter. The goal is to write the newer form and still read the older form.")
    },
    lesson(
        id = "path-advanced",
        title = "The advanced path",
        track = Track.Path,
        level = Level.Advanced,
        minutes = 7,
        summary = "Concurrency, coroutines, Flow, testing, dependency injection, and architecture.",
    ) {
        p("Advanced reading is about programs that wait, fail, and grow. A screen that calls the network is no longer a straight line. A team that shares an app needs a place for each kind of code.")
        bullets("Java streams and the concurrency tools, including virtual threads and the older thread APIs.", "Kotlin coroutines and Flow, and how they relate to Java threads.", "Android background work: WorkManager, and the older Service and AsyncTask.", "Testing on the JVM and on a device.", "Jetpack Compose custom layout, stability, and UI tests.", "CMP/KMP platform entry points, resources, and how Compose Multiplatform differs from Android-only Compose.", "Dependency injection: manual construction, Hilt, and Koin.", "Architectures: MVC, MVP, MVVM, MVI, Clean Architecture, and unidirectional data flow.")
        note("A default, then exceptions", "The architecture chapter recommends a default for a new Android app and says when another shape fits better. The injection chapter does the same for app size. Defaults are starting points, not laws.")
    },
)
