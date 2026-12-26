package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun androidReferenceLessons(): List<Lesson> = listOf(
    lesson(
        id = "android-ref-components",
        title = "Android reference: activities and intents",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Selected Activity, Intent, and lifecycle calls, including startActivityForResult.",
    ) {
        p("The system creates activities and delivers intents. These calls are the ones a learner meets when reading an Android app, including the older result API.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Activity lifecycle")
        api(
            name = "onCreate",
            definition = "onCreate is called when the activity is created. Set the content here.",
            signature = "fun onCreate(savedInstanceState: Bundle?)",
            example = """
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
}
            """,
        )
        api(
            name = "onStart",
            definition = "onStart means the activity is visible.",
            signature = "fun onStart()",
            example = """
override fun onStart() { super.onStart() }
            """,
        )
        api(
            name = "onResume",
            definition = "onResume means the activity is in the foreground.",
            signature = "fun onResume()",
            example = """
override fun onResume() { super.onResume() }
            """,
        )
        api(
            name = "onPause",
            definition = "onPause means the activity is losing the foreground.",
            signature = "fun onPause()",
            example = """
override fun onPause() { super.onPause() }
            """,
        )
        api(
            name = "onStop",
            definition = "onStop means the activity is no longer visible.",
            signature = "fun onStop()",
            example = """
override fun onStop() { super.onStop() }
            """,
        )
        api(
            name = "onDestroy",
            definition = "onDestroy means the activity is being torn down.",
            signature = "fun onDestroy()",
            example = """
override fun onDestroy() { super.onDestroy() }
            """,
        )
        api(
            name = "onSaveInstanceState",
            definition = "onSaveInstanceState stores small state before the activity may be destroyed.",
            signature = "fun onSaveInstanceState(outState: Bundle)",
            example = """
override fun onSaveInstanceState(outState: Bundle) {
    super.onSaveInstanceState(outState)
    outState.putString("id", lessonId)
}
            """,
        )
        api(
            name = "finish",
            definition = "finish closes the activity.",
            signature = "fun finish()",
            example = """
finish()
            """,
        )
        h("Intents and results")
        api(
            name = "Intent",
            definition = "An explicit Intent names the component to start.",
            signature = "Intent(packageContext: Context, cls: Class<*>)",
            example = """
val intent = Intent(this, LessonActivity::class.java)
            """,
        )
        api(
            name = "putExtra",
            definition = "putExtra stores a value on an Intent.",
            signature = "fun putExtra(name: String, value: String?): Intent",
            example = """
intent.putExtra("id", lessonId)
            """,
        )
        api(
            name = "getStringExtra",
            definition = "getStringExtra reads a string extra, or returns null.",
            signature = "fun getStringExtra(name: String): String?",
            example = """
val id = intent.getStringExtra("id")
            """,
        )
        api(
            name = "startActivity",
            definition = "startActivity asks the system to start the activity named by the Intent.",
            signature = "fun startActivity(intent: Intent)",
            example = """
startActivity(intent)
            """,
        )
        api(
            name = "startActivityForResult",
            definition = "startActivityForResult started another activity and delivered a result to onActivityResult. It is deprecated.",
            signature = "fun startActivityForResult(intent: Intent, requestCode: Int)",
            example = """
startActivityForResult(intent, 1)
            """,
            note = "Use registerForActivityResult in new code.",
        )
        api(
            name = "registerForActivityResult",
            definition = "registerForActivityResult registers a launcher and receives the result in a callback.",
            signature = "fun <I, O> registerForActivityResult(contract: ActivityResultContract<I, O>, callback: ActivityResultCallback<O>): ActivityResultLauncher<I>",
            example = """
val picker = registerForActivityResult(ActivityResultContracts.GetContent()) { uri -> }
            """,
        )
        api(
            name = "Bundle.putString",
            definition = "putString stores a string in a Bundle, used for extras and saved state.",
            signature = "fun putString(key: String?, value: String?)",
            example = """
bundle.putString("id", lessonId)
            """,
        )
        api(
            name = "getIntent",
            definition = "getIntent returns the Intent that started the activity.",
            signature = "fun getIntent(): Intent",
            example = """
val id = intent.getStringExtra("id")
            """,
        )
    },
    lesson(
        id = "android-ref-views",
        title = "Android reference: Views and older widgets",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Selected View toolkit calls that existing Android code still uses.",
    ) {
        p("Compose is the UI toolkit for new screens. A large amount of existing Android code still uses Views, XML, and RecyclerView. This selected catalog defines the calls you will meet there.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Inflation and views")
        api(
            name = "setContentView",
            definition = "setContentView makes a layout resource the activity content.",
            signature = "fun setContentView(layoutResID: Int)",
            example = """
setContentView(R.layout.activity_main)
            """,
        )
        api(
            name = "findViewById",
            definition = "findViewById looks up a view by id.",
            signature = "fun <T : View> findViewById(id: Int): T",
            example = """
val title = findViewById<TextView>(R.id.title)
            """,
        )
        api(
            name = "TextView.setText",
            definition = "setText replaces the text shown by a TextView.",
            signature = "fun setText(text: CharSequence)",
            example = """
title.setText("Reader")
            """,
        )
        api(
            name = "View.setOnClickListener",
            definition = "setOnClickListener registers a click callback. A Kotlin lambda can stand in for the listener.",
            signature = "fun setOnClickListener(listener: View.OnClickListener?)",
            example = """
button.setOnClickListener { open() }
            """,
        )
        api(
            name = "View.setVisibility",
            definition = "setVisibility shows, hides, or removes a view. GONE removes it from layout.",
            signature = "fun setVisibility(visibility: Int)",
            example = """
title.visibility = View.GONE
            """,
        )
        api(
            name = "View.setEnabled",
            definition = "setEnabled turns interaction on or off.",
            signature = "fun setEnabled(enabled: Boolean)",
            example = """
button.isEnabled = false
            """,
        )
        api(
            name = "EditText.getText",
            definition = "getText returns the editable text currently in the field.",
            signature = "fun getText(): Editable",
            example = """
val query = input.text.toString()
            """,
        )
        api(
            name = "View Binding",
            definition = "View Binding generates properties for views that have ids.",
            signature = "ActivityMainBinding.inflate(LayoutInflater)",
            example = """
val binding = ActivityMainBinding.inflate(layoutInflater)
binding.title.text = "Reader"
            """,
        )
        h("Lists and older helpers")
        api(
            name = "RecyclerView",
            definition = "RecyclerView shows a scrolling list by recycling item views.",
            signature = "class RecyclerView",
            example = """
recycler.layoutManager = LinearLayoutManager(this)
            """,
        )
        api(
            name = "RecyclerView.Adapter",
            definition = "An adapter creates item views and binds data to them.",
            signature = "abstract class Adapter<VH : ViewHolder>",
            example = """
recycler.adapter = LessonAdapter(lessons)
            """,
        )
        api(
            name = "ListView",
            definition = "ListView is the older list widget. New View screens use RecyclerView.",
            signature = "class ListView",
            example = """
list.adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, titles)
            """,
        )
        api(
            name = "ArrayAdapter",
            definition = "ArrayAdapter binds a list of objects to a ListView or spinner.",
            signature = "class ArrayAdapter<T>",
            example = """
ArrayAdapter(this, android.R.layout.simple_list_item_1, titles)
            """,
        )
        api(
            name = "Handler",
            definition = "Handler posts work to a thread, often the main thread. Prefer coroutines in new Kotlin code.",
            signature = "fun post(action: Runnable): Boolean",
            example = """
Handler(Looper.getMainLooper()).post { title.text = "Reader" }
            """,
        )
        api(
            name = "runOnUiThread",
            definition = "runOnUiThread runs a block on the main thread.",
            signature = "fun runOnUiThread(action: Runnable)",
            example = """
runOnUiThread { title.text = "Reader" }
            """,
        )
        api(
            name = "AsyncTask",
            definition = "AsyncTask ran work off the main thread. It is deprecated.",
            signature = "class AsyncTask<Params, Progress, Result>",
            example = """
// Prefer viewModelScope.launch and withContext(Dispatchers.IO).
            """,
        )
        api(
            name = "Toast",
            definition = "Toast shows a brief message.",
            signature = "static Toast makeText(Context context, CharSequence text, int duration)",
            example = """
Toast.makeText(this, "Saved", Toast.LENGTH_SHORT).show()
            """,
        )
    },
    lesson(
        id = "android-ref-compose",
        title = "Android reference: Compose",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Selected Compose layout, state, and effect calls.",
    ) {
        p("These are the Compose calls a learner meets on a first real screen. The Compose library is larger than this selected catalog.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Layout and input")
        api(
            name = "Text",
            definition = "Text draws a string.",
            signature = "@Composable fun Text(text: String)",
            example = """
Text("Java")
            """,
        )
        api(
            name = "Button",
            definition = "Button is a Material button. onClick runs when it is pressed.",
            signature = "@Composable fun Button(onClick: () -> Unit, content: @Composable () -> Unit)",
            example = """
Button(onClick = { open() }) { Text("Open") }
            """,
        )
        api(
            name = "TextField",
            definition = "TextField is an editable text field.",
            signature = "@Composable fun TextField(value: String, onValueChange: (String) -> Unit)",
            example = """
TextField(value = query, onValueChange = { query = it })
            """,
        )
        api(
            name = "Column",
            definition = "Column places children vertically.",
            signature = "@Composable fun Column(content: @Composable ColumnScope.() -> Unit)",
            example = """
Column { Text("Java"); Text("Kotlin") }
            """,
        )
        api(
            name = "Row",
            definition = "Row places children horizontally.",
            signature = "@Composable fun Row(content: @Composable RowScope.() -> Unit)",
            example = """
Row { Text("Read"); Text("Search") }
            """,
        )
        api(
            name = "Box",
            definition = "Box stacks children.",
            signature = "@Composable fun Box(content: @Composable BoxScope.() -> Unit)",
            example = """
Box { Text("Title") }
            """,
        )
        api(
            name = "LazyColumn",
            definition = "LazyColumn composes only the visible items of a scrolling list.",
            signature = "@Composable fun LazyColumn(content: LazyListScope.() -> Unit)",
            example = """
LazyColumn { items(lessons) { Text(it.title) } }
            """,
        )
        api(
            name = "Modifier.padding",
            definition = "padding adds space around a composable.",
            signature = "fun Modifier.padding(all: Dp): Modifier",
            example = """
Text("Open", Modifier.padding(12.dp))
            """,
        )
        api(
            name = "Modifier.clickable",
            definition = "clickable makes a composable respond to clicks.",
            signature = "fun Modifier.clickable(onClick: () -> Unit): Modifier",
            example = """
Text("Open", Modifier.clickable { open() })
            """,
        )
        api(
            name = "Spacer",
            definition = "Spacer is empty space used between children.",
            signature = "@Composable fun Spacer(modifier: Modifier)",
            example = """
Spacer(Modifier.height(8.dp))
            """,
        )
        h("State and effects")
        api(
            name = "remember",
            definition = "remember keeps a value across recompositions.",
            signature = "@Composable fun <T> remember(calculation: () -> T): T",
            example = """
val lessons = remember { loadLessons() }
            """,
        )
        api(
            name = "mutableStateOf",
            definition = "mutableStateOf creates observable state. Reading it during composition subscribes to changes.",
            signature = "fun <T> mutableStateOf(value: T): MutableState<T>",
            example = """
var query by remember { mutableStateOf("") }
            """,
        )
        api(
            name = "rememberSaveable",
            definition = "rememberSaveable keeps state across activity recreation.",
            signature = "@Composable fun <T> rememberSaveable(init: () -> T): T",
            example = """
var query by rememberSaveable { mutableStateOf("") }
            """,
        )
        api(
            name = "LaunchedEffect",
            definition = "LaunchedEffect starts a coroutine when the composable enters composition, and restarts it when a key changes.",
            signature = "@Composable fun LaunchedEffect(key: Any?, block: suspend () -> Unit)",
            example = """
LaunchedEffect(lessonId) { load(lessonId) }
            """,
        )
        api(
            name = "DisposableEffect",
            definition = "DisposableEffect runs cleanup when the composable leaves composition.",
            signature = "@Composable fun DisposableEffect(key: Any?, effect: DisposableEffectScope.() -> DisposableEffectResult)",
            example = """
DisposableEffect(Unit) { onDispose { close() } }
            """,
        )
        api(
            name = "collectAsState",
            definition = "collectAsState collects a Flow into Compose state.",
            signature = "@Composable fun <T> Flow<T>.collectAsState(initial: T): State<T>",
            example = """
val lessons by viewModel.lessons.collectAsState(emptyList())
            """,
        )
        api(
            name = "derivedStateOf",
            definition = "derivedStateOf computes a value from other state and updates only when the result changes.",
            signature = "fun <T> derivedStateOf(calculation: () -> T): State<T>",
            example = """
val ready by remember { derivedStateOf { query.length >= 2 } }
            """,
        )
        api(
            name = "MaterialTheme",
            definition = "MaterialTheme supplies colors and typography to Material composables.",
            signature = "@Composable fun MaterialTheme(content: @Composable () -> Unit)",
            example = """
MaterialTheme { Text("Reader") }
            """,
        )
    },
    lesson(
        id = "android-ref-data",
        title = "Android reference: storage and networking",
        track = Track.Android,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Selected preference, database, file, and HTTP calls, including SharedPreferences.",
    ) {
        p("Choose storage by the shape of the data. This selected catalog includes the older SharedPreferences API because existing apps still use it, next to DataStore and Room.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Storage")
        api(
            name = "getSharedPreferences",
            definition = "getSharedPreferences opens a named preference file.",
            signature = "fun getSharedPreferences(name: String, mode: Int): SharedPreferences",
            example = """
val prefs = getSharedPreferences("reader", MODE_PRIVATE)
            """,
        )
        api(
            name = "SharedPreferences.getString",
            definition = "getString reads a string preference, or returns the fallback.",
            signature = "fun getString(key: String, defValue: String?): String?",
            example = """
val last = prefs.getString("last", null)
            """,
        )
        api(
            name = "SharedPreferences.Editor.apply",
            definition = "apply writes changes asynchronously. commit writes synchronously and returns success.",
            signature = "fun apply()",
            example = """
prefs.edit().putString("last", lessonId).apply()
            """,
        )
        api(
            name = "DataStore.data",
            definition = "data is a Flow of the current preferences.",
            signature = "val DataStore<Preferences>.data: Flow<Preferences>",
            example = """
val last = context.dataStore.data.map { it[key] }
            """,
        )
        api(
            name = "Room @Entity",
            definition = "Entity marks a class as a table.",
            signature = "@Entity",
            example = """
@Entity data class LessonEntity(@PrimaryKey val id: String)
            """,
        )
        api(
            name = "Room @Dao",
            definition = "Dao marks an interface of database queries.",
            signature = "@Dao",
            example = """
@Dao interface LessonDao { @Query("SELECT * FROM LessonEntity") fun all(): List<LessonEntity> }
            """,
        )
        api(
            name = "Room @Insert",
            definition = "Insert writes an entity.",
            signature = "@Insert",
            example = """
@Insert suspend fun insert(lesson: LessonEntity)
            """,
        )
        api(
            name = "filesDir",
            definition = "filesDir is the app-private files directory.",
            signature = "val Context.filesDir: File",
            example = """
val file = File(filesDir, "notes.txt")
            """,
        )
        api(
            name = "openFileOutput",
            definition = "openFileOutput opens a private file for writing.",
            signature = "fun openFileOutput(name: String, mode: Int): FileOutputStream",
            example = """
openFileOutput("notes.txt", MODE_PRIVATE).use { it.write("read".toByteArray()) }
            """,
        )
        h("Networking")
        api(
            name = "INTERNET permission",
            definition = "The manifest must declare INTERNET before the app can open network connections.",
            signature = "uses-permission",
            example = """
<uses-permission android:name="android.permission.INTERNET" />
            """,
        )
        api(
            name = "Retrofit @GET",
            definition = "GET declares an HTTP GET on a Retrofit interface.",
            signature = "@GET",
            example = """
@GET("lessons")
suspend fun lessons(): List<LessonDto>
            """,
        )
        api(
            name = "Retrofit @POST",
            definition = "POST declares an HTTP POST.",
            signature = "@POST",
            example = """
@POST("progress")
suspend fun save(@Body progress: ProgressDto)
            """,
        )
        api(
            name = "OkHttpClient",
            definition = "OkHttpClient executes HTTP calls. Retrofit uses it underneath.",
            signature = "class OkHttpClient",
            example = """
val client = OkHttpClient()
            """,
        )
        api(
            name = "Ktor HttpClient.get",
            definition = "get performs an HTTP GET and returns the response.",
            signature = "suspend fun HttpClient.get(urlString: String): HttpResponse",
            example = """
val body: String = client.get("https://example.com/lessons").body()
            """,
        )
        api(
            name = "HttpURLConnection",
            definition = "HttpURLConnection is the older JDK HTTP API, still seen in older Android code.",
            signature = "URLConnection URL.openConnection()",
            example = """
val connection = URL("https://example.com").openConnection() as HttpURLConnection
            """,
        )
    },
    lesson(
        id = "android-ref-work-test",
        title = "Android reference: background work and tests",
        track = Track.Android,
        level = Level.Advanced,
        minutes = 14,
        summary = "Selected WorkManager, service, coroutine-scope, and test calls.",
    ) {
        p("Background work and tests have both newer and older APIs. This selected catalog defines the names a learner meets, including Service and the older instrumentation style.")
        note("Selected catalog", "This page is a selected catalog of APIs a learner actually meets, including older forms that still appear in existing code. It is not a complete listing of the library.")
        h("Background work")
        api(
            name = "viewModelScope",
            definition = "viewModelScope is a coroutine scope cancelled when the ViewModel is cleared.",
            signature = "val ViewModel.viewModelScope: CoroutineScope",
            example = """
viewModelScope.launch { load() }
            """,
        )
        api(
            name = "lifecycleScope",
            definition = "lifecycleScope is cancelled when the lifecycle is destroyed.",
            signature = "val LifecycleOwner.lifecycleScope: LifecycleCoroutineScope",
            example = """
lifecycleScope.launch { load() }
            """,
        )
        api(
            name = "WorkManager.enqueue",
            definition = "enqueue schedules deferrable work that can survive process death.",
            signature = "fun enqueue(request: WorkRequest): Operation",
            example = """
WorkManager.getInstance(context).enqueue(request)
            """,
        )
        api(
            name = "CoroutineWorker.doWork",
            definition = "doWork is the suspend function WorkManager runs.",
            signature = "abstract suspend fun doWork(): Result",
            example = """
override suspend fun doWork(): Result = Result.success()
            """,
        )
        api(
            name = "startService",
            definition = "startService starts a service. Background starts are restricted on newer Android versions.",
            signature = "fun startService(service: Intent): ComponentName?",
            example = """
startService(Intent(this, SyncService::class.java))
            """,
        )
        api(
            name = "startForeground",
            definition = "startForeground promotes a service and requires a notification.",
            signature = "fun startForeground(id: Int, notification: Notification)",
            example = """
startForeground(1, notification)
            """,
        )
        api(
            name = "BroadcastReceiver",
            definition = "BroadcastReceiver receives a broadcast Intent.",
            signature = "abstract fun onReceive(context: Context, intent: Intent)",
            example = """
override fun onReceive(context: Context, intent: Intent) { }
            """,
        )
        api(
            name = "LiveData.observe",
            definition = "observe delivers LiveData values to a lifecycle owner. New code often uses StateFlow instead.",
            signature = "fun observe(owner: LifecycleOwner, observer: Observer<T>)",
            example = """
viewModel.lessons.observe(this) { show(it) }
            """,
        )
        h("Tests")
        api(
            name = "@Test",
            definition = "Test marks a JUnit test method.",
            signature = "@Test",
            example = """
@Test fun marksRead() { }
            """,
        )
        api(
            name = "assertEquals",
            definition = "assertEquals fails the test when the expected and actual values differ.",
            signature = "static void assertEquals(Object expected, Object actual)",
            example = """
assertEquals("Types", lesson.title)
            """,
        )
        api(
            name = "assertTrue",
            definition = "assertTrue fails the test when the condition is false.",
            signature = "static void assertTrue(boolean condition)",
            example = """
assertTrue(progress.isRead("java-types"))
            """,
        )
        api(
            name = "runTest",
            definition = "runTest runs a coroutine test.",
            signature = "fun runTest(block: suspend TestScope.() -> Unit)",
            example = """
runTest { assertEquals("Coroutines", loadTitle()) }
            """,
        )
        api(
            name = "createComposeRule",
            definition = "createComposeRule hosts composables in a test.",
            signature = "fun createComposeRule(): ComposeContentTestRule",
            example = """
composeTestRule.setContent { Text("Testing") }
            """,
        )
        api(
            name = "onNodeWithText",
            definition = "onNodeWithText finds a Compose node by its text.",
            signature = "fun onNodeWithText(text: String): SemanticsNodeInteraction",
            example = """
composeTestRule.onNodeWithText("Testing").assertIsDisplayed()
            """,
        )
        api(
            name = "Espresso.onView",
            definition = "onView finds a View in an instrumentation test. It is the older UI test API.",
            signature = "static ViewInteraction onView(Matcher<View> matcher)",
            example = """
onView(withId(R.id.title)).check(matches(isDisplayed()))
            """,
        )
    },
)
