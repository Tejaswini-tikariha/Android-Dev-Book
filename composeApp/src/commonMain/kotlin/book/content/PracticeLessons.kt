package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun practiceLessons(): List<Lesson> = listOf(
    lesson(
        id = "di-what",
        title = "What dependency injection is",
        track = Track.Di,
        level = Level.Advanced,
        minutes = 12,
        summary = "Supplying the objects a class needs, instead of letting the class construct them.",
    ) {
        p("A class has a dependency when it needs another object to do its work. A lesson screen needs a repository. The repository needs a database. Dependency injection means those objects are given to the class, usually through the constructor, rather than created inside it.")
        code("kotlin", """

class LessonRepository(private val dao: LessonDao) {
    fun lessons(): List<Lesson> = dao.all()
}""")
        p("Without injection, LessonRepository might open the database itself. That makes the repository hard to test, because a test cannot replace the database with a fake. With injection, the test passes a fake DAO.")
        h("Constructor versus field injection")
        api(
            name = "constructor injection",
            definition = "Constructor injection passes dependencies as constructor parameters. The object is usable as soon as it exists, and the dependencies are obvious in the signature.",
            signature = "class Name(private val dependency: Type)",
            example = """

class ReaderViewModel(
    private val repository: LessonRepository,
) : ViewModel()
            """,
        )
        api(
            name = "field injection",
            definition = "Field injection sets a property after construction, often with an annotation such as @Inject on a lateinit var. The object can exist before its dependencies are filled, which is why constructor injection is the better default.",
            signature = "@Inject lateinit var dependency: Type",
            example = """

class LessonFragment : Fragment() {
    @Inject lateinit var repository: LessonRepository
}
            """,
        )
        note("Android and constructors", "Activities and fragments are created by the system, so they cannot always take constructor parameters. That is one reason field injection appeared. Modern Android prefers constructor injection for view models and other classes you control, and a factory or Hilt for the classes the system creates.")
    },
    lesson(
        id = "di-manual",
        title = "Manual dependency injection",
        track = Track.Di,
        level = Level.Advanced,
        minutes = 10,
        summary = "Building the object graph by hand in an application container.",
    ) {
        p("Manual injection means you write the construction code yourself. An application class, or a small container, creates the database, then the repository, then the view model factory. For a small app this is clear and needs no extra library.")
        code("kotlin", """

class AppContainer(context: Context) {
    private val database = LessonDatabase.create(context)
    val repository = LessonRepository(database.lessonDao())
}

class ReaderViewModel(private val repository: LessonRepository) : ViewModel()""")
        p("The activity or a composable asks the container for the repository and passes it on. Tests build a container with fakes. The cost is boilerplate as the graph grows, and discipline so construction stays in one place.")
        note("When manual is enough", "A small app with a handful of screens can stay manual. If every new screen requires editing a large factory, a library starts to pay for itself.")
    },
    lesson(
        id = "di-hilt-koin",
        title = "Hilt and Koin",
        track = Track.Di,
        level = Level.Advanced,
        minutes = 14,
        summary = "Two common injection libraries, and how they differ in wiring and checking.",
    ) {
        p("Hilt and Koin both build objects for you. They differ in when mistakes are found and in how they fit Android.")
        api(
            name = "Hilt",
            definition = "Hilt is built on Dagger. You annotate constructors and modules, and Hilt generates the graph at compile time. A missing binding fails the build.",
            signature = "@HiltViewModel class Name @Inject constructor(...)",
            example = """

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val repository: LessonRepository,
) : ViewModel()
            """,
        )
        api(
            name = "Koin",
            definition = "Koin is a Kotlin DSL. You declare modules of factories and singles, and resolve them at runtime. Setup is lighter. A missing binding fails when the object is requested, unless you add checks.",
            signature = "single { LessonRepository(get()) }",
            example = """

val appModule = module {
    single { LessonRepository(get()) }
    viewModel { ReaderViewModel(get()) }
}
            """,
        )
        h("Which to pick")
        bullets("Small app, one or two developers: manual construction is often enough.", "Android app that wants compile-time checks and Jetpack integration: Hilt is the usual default.", "Kotlin Multiplatform app, or a team that wants a small DSL without code generation: Koin is a reasonable choice.", "Very large graph with strict boundaries: Hilt or Dagger, because the compiler sees the graph.")
        note("Do not mix casually", "Pick one injection style for an app. Mixing manual singletons, Koin, and Hilt makes it hard to see where an object comes from.")
    },
    lesson(
        id = "arch-mvc-mvp-mvvm",
        title = "MVC, MVP, and MVVM",
        track = Track.Architecture,
        level = Level.Advanced,
        minutes = 14,
        summary = "Three older presentation patterns, and what each one asks the screen to do.",
    ) {
        p("Architecture here means how you split UI, state, and data so a screen can change without rewriting storage. The names are older than Android, and Android gave each name a local accent.")
        api(
            name = "MVC",
            definition = "Model-View-Controller separates data, display, and input. On Android, an activity often became both view and controller, which is why MVC alone did not keep screens small.",
            signature = "View shows Model; Controller handles input",
            example = """

// Activity reads input, updates the model, and sets view text.
titleView.text = model.lesson.title
            """,
        )
        api(
            name = "MVP",
            definition = "Model-View-Presenter puts a presenter between the view and the model. The view is an interface the presenter calls. This made testing easier than fat activities, and it produced many small interfaces.",
            signature = "presenter.attach(view)    view.show(title)",
            example = """

interface LessonView {
    fun showTitle(title: String)
}

class LessonPresenter(private val view: LessonView) {
    fun open(lesson: Lesson) = view.showTitle(lesson.title)
}
            """,
        )
        api(
            name = "MVVM",
            definition = "Model-View-ViewModel exposes UI state from a view model. The view observes that state. In modern Android, the view model survives rotation and the Compose UI reads the state.",
            signature = "viewModel.state    view renders state",
            example = """

@Composable
fun LessonRoute(viewModel: LessonViewModel) {
    val state by viewModel.state.collectAsState()
    LessonScreen(state)
}
            """,
        )
        p("MVP asks the presenter to push values into the view. MVVM asks the view to pull or observe state. Observation fits Compose, because Compose already redraws from state.")
    },
    lesson(
        id = "arch-mvi-clean-udf",
        title = "MVI, Clean Architecture, and UDF",
        track = Track.Architecture,
        level = Level.Advanced,
        minutes = 16,
        summary = "Unidirectional data flow, intents, and layers that keep domain rules away from the UI.",
    ) {
        api(
            name = "UDF",
            definition = "Unidirectional data flow means state flows down to the UI, and events flow up. The UI does not edit shared state in place. Compose state hoisting is UDF at the scale of a widget.",
            signature = "state down, events up",
            example = """

LessonScreen(
    state = state,
    onMarkRead = { viewModel.markRead() },
)
            """,
        )
        api(
            name = "MVI",
            definition = "Model-View-Intent treats every user action as an intent. A reducer turns the current state and the intent into a new state. The screen renders that state and nothing else.",
            signature = "reduce(state, intent) -> state",
            example = """

sealed interface LessonIntent {
    data object MarkRead : LessonIntent
}

fun reduce(state: LessonState, intent: LessonIntent): LessonState =
    when (intent) {
        LessonIntent.MarkRead -> state.copy(read = true)
    }
            """,
        )
        api(
            name = "Clean Architecture",
            definition = "Clean Architecture puts domain rules in the center. Use cases depend on repository interfaces. Frameworks, including Android and the database, sit at the edge and implement those interfaces.",
            signature = "UI -> use case -> repository interface <- data",
            example = """

class MarkLessonRead(
    private val progress: ProgressRepository,
) {
    suspend operator fun invoke(id: String) {
        progress.markRead(id)
    }
}
            """,
        )
        p("MVI is a strict form of UDF for a screen. Clean Architecture is a rule for the whole app: the domain does not import Android. You can use both. You can also over-apply both, and end up with a use case class for a single assignment.")
    },
    lesson(
        id = "arch-choose",
        title = "Which architecture to choose",
        track = Track.Architecture,
        level = Level.Advanced,
        minutes = 12,
        summary = "A better default for a new Android app, and when another shape fits.",
    ) {
        p("For a new Android app written in Kotlin and Compose, the better default is MVVM with unidirectional data flow: a ViewModel holds screen state, the UI renders that state, and events go back to the ViewModel. Add a repository for data. Add use cases only when a rule is reused or complex enough to name.")
        h("When another choice fits")
        bullets("A tiny sample or a single settings screen can keep state in the composable. A full architecture would hide a small idea.", "A screen with many events and a strict history of states can use MVI. The reducer makes the transitions explicit.", "An existing MVP codebase should be migrated screen by screen, not rewritten in a weekend, unless the app is small.", "A large app with business rules that must run on Android and on a server or desktop benefits from Clean Architecture boundaries.", "MVC is useful as vocabulary. It is a weak default for Android because the activity tends to absorb the controller.")
        h("Injection and architecture together")
        p("Architecture says where code lives. Injection says how those pieces receive their dependencies. A ViewModel that takes a repository in its constructor is both. Hilt or manual construction can supply that repository. The default pair for a medium Android app is MVVM plus UDF, with Hilt or a manual container depending on size.")
        note("The path ends here", "You now have a map from the first Java program to the choices that shape an app. Return to any catalog when a name in a codebase is unfamiliar. Mark lessons read as you go, and use search when you meet the name again.")
    },
)
