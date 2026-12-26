package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun androidLessons(): List<Lesson> = listOf(
    lesson(
        id = "android-project",
        title = "Android project structure",
        track = Track.Android,
        level = Level.Beginner,
        minutes = 14,
        summary = "Modules, Gradle, the manifest, resources, and where source lives.",
    ) {
        p("An Android app is a Gradle project. The application module produces the APK or app bundle. Source, resources, and the manifest each have a home. Knowing the folders is how you stop feeling lost in a new repository.")
        bullets("app/src/main/java or kotlin: activities, view models, and other code.", "app/src/main/res: layouts, strings, drawables, and themes.", "app/src/main/AndroidManifest.xml: the components the system may start.", "app/build.gradle.kts: SDK levels, dependencies, and build types.", "settings.gradle.kts: which modules belong to the project.")
        api(
            name = "applicationId",
            definition = "applicationId is the unique package name of the installed app. It can differ from the Kotlin package of the source.",
            signature = "applicationId = \"com.example.reader\"",
            example = """

android {
    defaultConfig {
        applicationId = "com.example.reader"
        minSdk = 24
        targetSdk = 35
    }
}
            """,
        )
        api(
            name = "minSdk and targetSdk",
            definition = "minSdk is the oldest Android version the app supports. targetSdk is the version whose behavior changes the app opts into. compileSdk is the SDK you compile against.",
            signature = "minSdk = 24",
            example = """

compileSdk = 35
minSdk = 24
targetSdk = 35
            """,
        )
        note("This reader", "The learning app you are using is a Compose Multiplatform project. It shares the Compose UI ideas with Android, and it can run on desktop and the web without the Android SDK. The Android lessons still teach the platform APIs you need for a phone app.")
    },
    lesson(
        id = "android-activity",
        title = "Activities and the lifecycle",
        track = Track.Android,
        level = Level.Beginner,
        minutes = 16,
        summary = "What an Activity is, how the system starts it, and the lifecycle callbacks.",
    ) {
        p("An Activity is one entry point with a user interface. The system, not your main function, creates it. The activity moves through a lifecycle as the user opens, leaves, and returns to the screen.")
        api(
            name = "Activity",
            definition = "Activity is the platform class for a screen. A Kotlin activity usually extends ComponentActivity or AppCompatActivity.",
            signature = "class MainActivity : ComponentActivity()",
            example = """

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ReaderApp() }
    }
}
            """,
        )
        api(
            name = "onCreate",
            definition = "onCreate is called when the activity is created. Set the content here. savedInstanceState holds state saved before a previous destruction, or null.",
            signature = "fun onCreate(savedInstanceState: Bundle?)",
            example = """

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
}
            """,
        )
        api(
            name = "onStart / onResume",
            definition = "onStart means the activity is visible. onResume means it is in the foreground and interacting with the user.",
            signature = "fun onStart()    fun onResume()",
            example = """

override fun onResume() {
    super.onResume()
}
            """,
        )
        api(
            name = "onPause / onStop / onDestroy",
            definition = "onPause means the activity is losing the foreground. onStop means it is no longer visible. onDestroy means it is being torn down, either because the user left or because the system reclaimed it.",
            signature = "fun onDestroy()",
            example = """

override fun onStop() {
    super.onStop()
}
            """,
        )
        note("Configuration change", "A rotation can destroy and recreate the activity. State that must survive belongs in a ViewModel or in saved state, not only in a local variable of the activity.")
    },
    lesson(
        id = "android-views-legacy",
        title = "Views, XML, and findViewById",
        track = Track.Android,
        level = Level.Beginner,
        minutes = 14,
        summary = "The older UI toolkit: layouts, inflation, and view binding.",
    ) {
        p("Before Compose, Android screens were trees of View objects, usually declared in XML. Many production apps still use this toolkit. You should be able to read it even if you write Compose.")
        api(
            name = "setContentView",
            definition = "setContentView inflates a layout resource and makes it the activity's content.",
            signature = "fun setContentView(layoutResID: Int)",
            example = """

setContentView(R.layout.activity_main)
            """,
        )
        api(
            name = "findViewById",
            definition = "findViewById looks up a view by the id declared in XML. It returns null if the id is missing, which is why Kotlin code often used a cast and later view binding.",
            signature = "fun <T : View> findViewById(id: Int): T",
            example = """

val title = findViewById<TextView>(R.id.title)
title.text = "Reader"
            """,
        )
        api(
            name = "View Binding",
            definition = "View Binding generates a class for each layout, with properties for views that have ids. It replaces most findViewById calls.",
            signature = "ActivityMainBinding.inflate(layoutInflater)",
            example = """

val binding = ActivityMainBinding.inflate(layoutInflater)
setContentView(binding.root)
binding.title.text = "Reader"
            """,
        )
        api(
            name = "RecyclerView",
            definition = "RecyclerView shows a scrolling list by recycling item views. An adapter binds data to those views. Compose LazyColumn is the newer list.",
            signature = "class RecyclerView",
            example = """

recycler.adapter = LessonAdapter(lessons)
recycler.layoutManager = LinearLayoutManager(this)
            """,
        )
        note("ListView", "ListView is the older list widget. New View-based screens use RecyclerView. You will still see ListView in old samples and maintenance work.")
    },
    lesson(
        id = "android-compose",
        title = "Compose UI",
        track = Track.Android,
        level = Level.Beginner,
        minutes = 16,
        summary = "Composable functions, layout, modifiers, and how Compose differs from Views.",
    ) {
        p("Jetpack Compose describes UI with functions. A composable function emits UI. When state changes, Compose recomposes the functions that read that state. You do not reach into a widget and call setText.")
        api(
            name = "@Composable",
            definition = "The Composable annotation marks a function that can emit UI. Composable functions are usually named with a capital letter.",
            signature = "@Composable fun Name()",
            example = """

@Composable
fun LessonTitle(title: String) {
    Text(text = title)
}
            """,
        )
        api(
            name = "setContent",
            definition = "setContent on a ComponentActivity sets the Compose content of the activity.",
            signature = "fun setContent(content: @Composable () -> Unit)",
            example = """

setContent {
    MaterialTheme {
        LessonTitle("Compose")
    }
}
            """,
        )
        api(
            name = "Column and Row",
            definition = "Column places children vertically. Row places them horizontally. Box stacks them.",
            signature = "@Composable fun Column(content: @Composable ColumnScope.() -> Unit)",
            example = """

Column {
    Text("Java")
    Text("Kotlin")
}
            """,
        )
        api(
            name = "Modifier",
            definition = "A Modifier decorates a composable with size, padding, clicks, and drawing. Order matters.",
            signature = "Modifier.padding(16.dp).clickable { }",
            example = """

Text(
    text = "Open",
    modifier = Modifier.padding(12.dp).clickable { open() },
)
            """,
        )
        note("This reader is Compose", "The contents list, the lesson page, and the theme toggle in this app are composable functions. The same model is what an Android Compose screen uses.")
    },
    lesson(
        id = "android-state",
        title = "State in Compose",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 14,
        summary = "remember, mutableStateOf, state hoisting, and ViewModel.",
    ) {
        p("Compose redraws from state. If a value should survive recomposition, remember it. If it should survive rotation, hoist it into a ViewModel or saved state.")
        api(
            name = "mutableStateOf",
            definition = "mutableStateOf creates an observable holder. Reading value during composition subscribes the composable to changes.",
            signature = "fun <T> mutableStateOf(value: T): MutableState<T>",
            example = """

var query by remember { mutableStateOf("") }
            """,
        )
        api(
            name = "remember",
            definition = "remember keeps a value across recompositions of the same composable. It does not survive process death or, by itself, a configuration change.",
            signature = "fun <T> remember(calculation: () -> T): T",
            example = """

val lessons = remember { loadLessons() }
            """,
        )
        api(
            name = "state hoisting",
            definition = "Hoisting means a composable receives the value and a callback, and the caller owns the state. That makes the composable reusable and easier to test.",
            signature = "fun Screen(value: String, onValueChange: (String) -> Unit)",
            example = """

@Composable
fun SearchField(query: String, onQuery: (String) -> Unit) {
    TextField(value = query, onValueChange = onQuery)
}
            """,
        )
        api(
            name = "ViewModel",
            definition = "A ViewModel holds UI state and survives configuration changes. viewModelScope cancels its coroutines when the ViewModel is cleared.",
            signature = "class ReaderViewModel : ViewModel()",
            example = """

class ReaderViewModel : ViewModel() {
    var lessonId by mutableStateOf<String?>(null)
        private set
}
            """,
        )
    },
    lesson(
        id = "android-navigation",
        title = "Navigation",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Moving between screens with Navigation Compose, and the older Intent and Fragment APIs.",
    ) {
        p("Navigation is the path from one screen to another, including the back stack. A small app can swap state. A larger app names destinations.")
        api(
            name = "NavHost",
            definition = "NavHost in Navigation Compose shows the destination that matches the current back stack entry.",
            signature = "NavHost(navController, startDestination)",
            example = """

NavHost(navController, startDestination = "contents") {
    composable("contents") { ContentsScreen() }
    composable("lesson/{id}") { entry ->
        LessonScreen(entry.arguments?.getString("id"))
    }
}
            """,
        )
        api(
            name = "navigate",
            definition = "navigate pushes a destination. popBackStack returns to the previous one.",
            signature = "fun NavController.navigate(route: String)",
            example = """

navController.navigate("lesson/java-types")
            """,
        )
        api(
            name = "Intent",
            definition = "An Intent is the older message that starts an activity or describes an action. Explicit intents name the component. Implicit intents name an action.",
            signature = "Intent(context, Target::class.java)",
            example = """

val intent = Intent(this, LessonActivity::class.java)
intent.putExtra("id", "java-types")
startActivity(intent)
            """,
        )
        api(
            name = "startActivityForResult",
            definition = "startActivityForResult asked another activity for a result. It is deprecated. The Activity Result API registers a launcher and receives the result in a callback.",
            signature = "registerForActivityResult(contract) { result -> }",
            example = """

val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
    if (uri != null) open(uri)
}
picker.launch("text/*")
            """,
        )
        note("Fragments", "A Fragment is a reusable portion of UI hosted by an activity. Navigation Component can navigate fragments as well as composables. New screens are often composables inside a single activity.")
    },
    lesson(
        id = "android-networking",
        title = "Networking",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Calling an HTTP API off the main thread, with Retrofit, Ktor, and the older HttpURLConnection.",
    ) {
        p("Android forbids network calls on the main thread. A modern screen launches a coroutine, calls the API on a background dispatcher, and then updates state. The INTERNET permission must be declared in the manifest.")
        api(
            name = "INTERNET permission",
            definition = "The app must declare android.permission.INTERNET before it can open network connections.",
            signature = "<uses-permission android:name=\"android.permission.INTERNET\" />",
            example = """

<uses-permission android:name="android.permission.INTERNET" />
            """,
        )
        api(
            name = "Retrofit",
            definition = "Retrofit turns an HTTP API into a Kotlin or Java interface. A suspend function can return the parsed body.",
            signature = "interface Api { @GET suspend fun lessons(): List<LessonDto> }",
            example = """

interface BookApi {
    @GET("lessons")
    suspend fun lessons(): List<LessonDto>
}
            """,
        )
        api(
            name = "Ktor client",
            definition = "Ktor is a Kotlin HTTP client used on Android and in multiplatform projects.",
            signature = "suspend fun HttpClient.get(urlString: String): HttpResponse",
            example = """

val client = HttpClient()
val body: String = client.get("https://example.com/lessons").body()
            """,
        )
        api(
            name = "HttpURLConnection",
            definition = "HttpURLConnection is the older JDK HTTP API. It is verbose and easy to block the wrong thread with. You will still meet it in older code.",
            signature = "URL.openConnection(): URLConnection",
            example = """

val connection = URL("https://example.com").openConnection() as HttpURLConnection
connection.inputStream.bufferedReader().use { it.readText() }
            """,
        )
        note("Show failure", "A network call can fail. The UI needs a loading state, a success state, and an error state. Do not leave the screen blank when the call throws.")
    },
    lesson(
        id = "android-storage",
        title = "Storage",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Preferences, files, Room, DataStore, and the older SharedPreferences API.",
    ) {
        p("Choose storage by the shape of the data. A few settings are not a database. A catalog of lessons is not a preference. Files are for documents the user owns or for caches you can rebuild.")
        api(
            name = "SharedPreferences",
            definition = "SharedPreferences stores small key-value pairs. It is the older API. Reads can block, and writes are asynchronous with apply or synchronous with commit.",
            signature = "fun getSharedPreferences(name: String, mode: Int): SharedPreferences",
            example = """

val prefs = getSharedPreferences("reader", MODE_PRIVATE)
prefs.edit().putString("last", "java-types").apply()
val last = prefs.getString("last", null)
            """,
        )
        api(
            name = "DataStore",
            definition = "DataStore is the newer preference store. It exposes Flow and uses coroutines, so it does not block the main thread the way a careless SharedPreferences read can.",
            signature = "val Context.dataStore: DataStore<Preferences>",
            example = """

val last: Flow<String?> = context.dataStore.data.map { prefs ->
    prefs[stringPreferencesKey("last")]
}
            """,
        )
        api(
            name = "Room",
            definition = "Room is a SQLite library. An entity is a table, a DAO describes queries, and the database class ties them together. Queries that return Flow update the UI when the table changes.",
            signature = "@Dao interface LessonDao { @Query fun all(): Flow<List<LessonEntity>> }",
            example = """

@Entity
data class LessonEntity(
    @PrimaryKey val id: String,
    val title: String,
)

@Dao
interface LessonDao {
    @Query("SELECT * FROM LessonEntity")
    fun all(): Flow<List<LessonEntity>>
}
            """,
        )
        api(
            name = "internal files",
            definition = "openFileOutput and filesDir store private files for the app. They disappear when the app is uninstalled.",
            signature = "fun openFileOutput(name: String, mode: Int): FileOutputStream",
            example = """

openFileOutput("notes.txt", MODE_PRIVATE).use { out ->
    out.write("read".toByteArray())
}
            """,
        )
        note("This reader", "The desktop build stores completed lessons in a properties file in the home folder. The web build uses browser local storage. An Android build of a reader would more naturally use DataStore.")
    },
    lesson(
        id = "android-background",
        title = "Background work",
        track = Track.Android,
        level = Level.Advanced,
        minutes = 14,
        summary = "WorkManager, coroutines, and the older Service and AsyncTask APIs.",
    ) {
        p("Background work is work that should continue under rules the system understands: network available, device charging, or simply not on the main thread. Pick the tool by how long the work must live.")
        api(
            name = "coroutine on a screen",
            definition = "Work that belongs to a visible screen, such as loading a lesson, belongs in a lifecycle-aware coroutine scope. It should stop when the screen is gone.",
            signature = "viewModelScope.launch { }",
            example = """

viewModelScope.launch {
    val lesson = repository.load(id)
    state.value = lesson
}
            """,
        )
        api(
            name = "WorkManager",
            definition = "WorkManager schedules deferrable work that should survive process death, such as sync. It is the usual choice for persistent background jobs.",
            signature = "WorkManager.getInstance(context).enqueue(request)",
            example = """

val request = OneTimeWorkRequestBuilder<SyncWorker>().build()
WorkManager.getInstance(context).enqueue(request)
            """,
        )
        api(
            name = "Service",
            definition = "A Service is a component without UI. A started service runs until it stops. A foreground service shows a notification and is for work the user is aware of, such as playback.",
            signature = "class SyncService : Service()",
            example = """

class SyncService : Service() {
    override fun onBind(intent: Intent?) = null
}
            """,
        )
        api(
            name = "AsyncTask",
            definition = "AsyncTask ran work off the main thread and posted the result back. It is deprecated and leaks easily. Replace it with coroutines or an executor.",
            signature = "class Task : AsyncTask<Params, Progress, Result>()",
            example = """

// Older code you may still read:
// AsyncTask was cancelled poorly and held the Activity.
// Prefer viewModelScope.launch and withContext(Dispatchers.IO).
            """,
        )
        note("BroadcastReceiver and Loader", "BroadcastReceiver receives system events. Loader was an older API for loading data across configuration changes and is deprecated. New code uses ViewModel plus coroutines or Flow.")
    },
    lesson(
        id = "android-testing",
        title = "Testing",
        track = Track.Android,
        level = Level.Advanced,
        minutes = 14,
        summary = "Unit tests on the JVM, Compose UI tests, and the older instrumentation style.",
    ) {
        p("A unit test checks a function or a view model on the JVM, without a device. An instrumentation test runs on a device or emulator and can touch Android APIs. Compose has its own test rules for finding nodes and performing clicks.")
        api(
            name = "JUnit test",
            definition = "A JUnit test is a method marked @Test. Assertions state the expected result.",
            signature = "@Test fun name()",
            example = """

class ProgressTest {
    @Test
    fun marksLessonRead() {
        val progress = Progress()
        progress.mark("java-types")
        assertTrue(progress.isRead("java-types"))
    }
}
            """,
        )
        api(
            name = "Compose test rule",
            definition = "createComposeRule hosts composables in a test. onNodeWithText finds UI, and performClick acts on it.",
            signature = "composeTestRule.onNodeWithText(text)",
            example = """

composeTestRule.setContent {
    LessonTitle("Testing")
}
composeTestRule.onNodeWithText("Testing").assertIsDisplayed()
            """,
        )
        api(
            name = "runTest",
            definition = "runTest runs a coroutine test and skips delay. Use it for view models and Flow.",
            signature = "fun runTest(block: suspend TestScope.() -> Unit)",
            example = """

@Test
fun loadsTitle() = runTest {
    val title = loadTitle()
    assertEquals("Coroutines", title)
}
            """,
        )
        note("What to test first", "Test the rules of progress, search, and mapping before you test pixels. UI tests are valuable for navigation, and they are slower. A reader like this one should at least keep lesson ids stable so tests and saved progress agree.")
    },
    lesson(
        id = "android-catalog",
        title = "Android API catalog",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Newer and older Android APIs, each with a definition, signature, and example.",
    ) {
        p("This catalog is a reading aid for common Android names. It is representative of the APIs the lessons discuss, not the whole SDK.")
        api(
            name = "Context",
            definition = "Context is the handle to application resources, files, and system services.",
            signature = "abstract class Context",
            example = """
val name = context.getString(R.string.app_name)
            """,
        )
        api(
            name = "Bundle",
            definition = "A Bundle stores typed values, often for saved state or intent extras.",
            signature = "fun putString(key: String, value: String?)",
            example = """
bundle.putString("id", lessonId)
            """,
        )
        api(
            name = "Toast",
            definition = "Toast shows a brief message. Prefer a snackbar or inline text for errors the user must act on.",
            signature = "Toast.makeText(context, text, duration)",
            example = """
Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            """,
        )
        api(
            name = "Log",
            definition = "Log writes diagnostic lines. Use a tag and avoid logging private data.",
            signature = "Log.d(tag, message)",
            example = """
Log.d("Reader", "opened lesson")
            """,
        )
        api(
            name = "LazyColumn",
            definition = "LazyColumn is the Compose scrolling list. It composes only visible items.",
            signature = "@Composable fun LazyColumn(content: LazyListScope.() -> Unit)",
            example = """
LazyColumn { items(lessons) { lesson -> Text(lesson.title) } }
            """,
        )
        api(
            name = "collectAsState",
            definition = "collectAsState collects a Flow into Compose state so the UI recomposes when a new value arrives.",
            signature = "@Composable fun <T> Flow<T>.collectAsState(initial: T): State<T>",
            example = """
val lessons by viewModel.lessons.collectAsState(emptyList())
            """,
        )
        api(
            name = "rememberSaveable",
            definition = "rememberSaveable keeps state across recreation, using the saved instance state mechanism.",
            signature = "@Composable fun <T> rememberSaveable(init: () -> T): T",
            example = """
var query by rememberSaveable { mutableStateOf("") }
            """,
        )
        api(
            name = "AppCompatActivity",
            definition = "AppCompatActivity is the older compatibility activity used with the View toolkit and support libraries.",
            signature = "class MainActivity : AppCompatActivity()",
            example = """
class MainActivity : AppCompatActivity()
            """,
        )
        api(
            name = "FragmentTransaction",
            definition = "A fragment transaction adds, replaces, or removes fragments. Navigation Component wraps most of these calls today.",
            signature = "beginTransaction().replace(id, fragment)",
            example = """
supportFragmentManager.beginTransaction().replace(R.id.container, LessonFragment()).commit()
            """,
        )
        note("Coverage", "This page is a short index. The Android reference chapters that follow are a selected catalog of activities, Views, Compose, storage, networking, background work, and tests, including older APIs. They are not a complete listing of the SDK.")
    },
)
