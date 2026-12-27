package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun composeLessons(): List<Lesson> = listOf(
    lesson(
        id = "compose-what",
        title = "What Jetpack Compose is",
        track = Track.Compose,
        level = Level.Beginner,
        minutes = 12,
        summary = "Declarative UI, composable functions, and how Compose differs from the View toolkit.",
    ) {
        p("Jetpack Compose is Android's modern UI toolkit. You describe what the screen should look like for the current state. When the state changes, Compose calls those descriptions again and updates only what needs to change. You do not find a widget and call setText.")
        h("Declarative, not imperative")
        p("In the View system, a screen is a tree of objects. Code inflates that tree, then mutates it. In Compose, a screen is a tree of function calls. The function reads state and emits UI. The same input should produce the same UI.")
        bullets("A composable function is marked @Composable.", "Composable functions are usually named with a capital letter, like a UI widget.", "Compose can sit in one activity through setContent.", "Existing View screens can host Compose, and Compose can host a View.")
        api(
            name = "@Composable",
            definition = "The Composable annotation tells the compiler that this function emits UI and may be called only from another composable, or from a Compose entry point.",
            signature = "@Composable fun LessonTitle(title: String)",
            example = """

@Composable
fun LessonTitle(title: String) {
    Text(text = title)
}
            """,
        )
        api(
            name = "setContent",
            definition = "setContent on a ComponentActivity makes a composable the activity's content. It replaces setContentView for a Compose-only screen.",
            signature = "fun ComponentActivity.setContent(content: @Composable () -> Unit)",
            example = """

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LessonTitle("Compose") }
    }
}
            """,
        )
        note("Android chapter first", "The Android lessons already show a first Compose screen. This chapter stays with Compose itself: composition, state, layout, and tests. Platform pieces such as the activity lifecycle still belong to Android.")
    },
    lesson(
        id = "compose-first",
        title = "A first composable",
        track = Track.Compose,
        level = Level.Beginner,
        minutes = 12,
        summary = "Text, Button, a column of content, and a preview.",
    ) {
        p("A first screen is a few composables stacked together. Text draws a string. Button is a clickable control. Column places children from top to bottom. You pass data in, and you pass events out.")
        api(
            name = "Text",
            definition = "Text draws a string. Style, color, and max lines are optional. The text can come from a parameter or from state.",
            signature = "@Composable fun Text(text: String, modifier: Modifier = Modifier)",
            example = """

Text(text = "Java, Kotlin, and Android")
            """,
        )
        api(
            name = "Button",
            definition = "Button is a Material control. onClick runs when the user activates it. The content lambda is usually a Text.",
            signature = "@Composable fun Button(onClick: () -> Unit, content: @Composable RowScope.() -> Unit)",
            example = """

Button(onClick = { opened = true }) {
    Text("Open lesson")
}
            """,
        )
        api(
            name = "@Preview",
            definition = "Preview asks Android Studio to render a composable without running the app. A preview function takes no required arguments.",
            signature = "@Preview @Composable fun LessonTitlePreview()",
            example = """

@Preview
@Composable
fun LessonTitlePreview() {
    LessonTitle("Compose")
}
            """,
        )
        code("kotlin", """

@Composable
fun WelcomeCard(name: String, onOpen: () -> Unit) {
    Column {
        Text("Hello, ${'$'}name")
        Button(onClick = onOpen) { Text("Continue") }
    }
}
        """)
        note("Preview is not a test", "A preview is a design aid. It does not assert that a click opens the right lesson. Tests come later in this chapter.")
    },
    lesson(
        id = "compose-composition",
        title = "Composition",
        track = Track.Compose,
        level = Level.Beginner,
        minutes = 14,
        summary = "What composition is, when a composable enters and leaves, and why call order matters.",
    ) {
        p("Composition is the act of running composable functions and recording the UI they emit. The first composition builds the tree. Later compositions update it. A composable that is no longer called leaves the composition.")
        h("Call order is identity")
        p("Compose remembers values by the place a composable is called, not by a widget id you assign. If an if branch stops calling a child, that child's remembered state is forgotten. That is why a composable should be predictable: the same state should take the same branches.")
        api(
            name = "composition",
            definition = "Composition is one pass that executes composables and produces the current UI tree. Recomposition is a later pass for the parts whose inputs or state changed.",
            signature = "setContent { Screen() }",
            example = """

setContent {
    ReaderApp() // first composition of the screen
}
            """,
        )
        api(
            name = "leaving the composition",
            definition = "When a composable is no longer called, Compose disposes its remembered values and runs the onDispose of its effects.",
            signature = "if (show) Detail()",
            example = """

if (showDetail) {
    LessonDetail(id) // leaves composition when showDetail becomes false
}
            """,
        )
        p("The Compose compiler changes composable functions so they can skip work and so they can be restarted. You write ordinary Kotlin. The compiler adds the bookkeeping.")
        note("Do not call composables from a click", "A click handler is not a composition. Change state in the handler. Let composition read that state and decide what to show.")
    },
    lesson(
        id = "compose-layouts",
        title = "Layouts: Column, Row, and Box",
        track = Track.Compose,
        level = Level.Beginner,
        minutes = 14,
        summary = "How Compose measures children, and how Column, Row, and Box place them.",
    ) {
        p("A layout composable measures its children and places them. Column stacks vertically. Row stacks horizontally. Box stacks in depth, which is how you overlay a badge on an icon. Arrangement controls the main axis. Alignment controls the cross axis.")
        api(
            name = "Column",
            definition = "Column places children from top to bottom. verticalArrangement spaces them. horizontalAlignment lines them up.",
            signature = "@Composable fun Column(verticalArrangement: Arrangement.Vertical, horizontalAlignment: Alignment.Horizontal, content: @Composable ColumnScope.() -> Unit)",
            example = """

Column(
    verticalArrangement = Arrangement.spacedBy(8.dp),
    horizontalAlignment = Alignment.Start,
) {
    Text("Java")
    Text("Kotlin")
}
            """,
        )
        api(
            name = "Row",
            definition = "Row places children from start to end. Modifier.weight shares leftover width among children.",
            signature = "@Composable fun Row(content: @Composable RowScope.() -> Unit)",
            example = """

Row {
    Text("Title", modifier = Modifier.weight(1f))
    Text("12 min")
}
            """,
        )
        api(
            name = "Box",
            definition = "Box stacks children. contentAlignment places a child. Later children draw on top of earlier ones.",
            signature = "@Composable fun Box(contentAlignment: Alignment, content: @Composable BoxScope.() -> Unit)",
            example = """

Box(contentAlignment = Alignment.Center) {
    Text("Loading")
}
            """,
        )
        p("Constraints flow down: the parent tells the child the minimum and maximum size. The child chooses a size. The parent then places it. A child cannot be larger than the maximum unless a modifier such as requiredSize overrides that, and even then the parent still decides placement.")
        note("Spacer", "Spacer is an empty layout with a size. Use it when a gap is clearer as its own element. Arrangement.spacedBy is usually simpler for a regular gap.")
    },
    lesson(
        id = "compose-modifiers",
        title = "Modifiers",
        track = Track.Compose,
        level = Level.Beginner,
        minutes = 14,
        summary = "The modifier chain, why order matters, and the modifiers you use every day.",
    ) {
        p("A Modifier decorates a composable. It can set size, padding, background, clicks, scrolling, and drawing. The chain is a list. Each element wraps the ones after it, so order changes the result.")
        api(
            name = "Modifier",
            definition = "Modifier is the start of a chain. Most composables take a modifier parameter with a default of Modifier.",
            signature = "Modifier.padding(16.dp).fillMaxWidth()",
            example = """

Text(
    text = "Open",
    modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp)
        .clickable { open() },
)
            """,
        )
        api(
            name = "padding then clickable",
            definition = "padding after clickable makes the padding part of the click target. padding before clickable leaves the padding outside the click.",
            signature = "Modifier.clickable { }.padding(12.dp)",
            example = """

// The padded area is clickable:
Modifier.clickable { open() }.padding(12.dp)

// Only the text bounds are clickable:
Modifier.padding(12.dp).clickable { open() }
            """,
        )
        api(
            name = "size modifiers",
            definition = "fillMaxWidth takes the incoming maximum width. width sets an exact width. wrapContentWidth uses the child's own width.",
            signature = "Modifier.fillMaxWidth().height(48.dp)",
            example = """

Box(Modifier.fillMaxWidth().height(48.dp))
            """,
        )
        bullets("Modifier.background draws behind the content.", "Modifier.clip cuts drawing and clicks to a shape.", "Modifier.verticalScroll makes a column scroll. Prefer LazyColumn for a long list.", "Pass modifier as the first optional parameter so callers can decorate your composable.")
        note("Units", "dp is a density-independent pixel for layout. sp is the same idea for text, and it also follows the user's font scale. Do not mix raw pixels into a Compose layout unless you are drawing.")
    },
    lesson(
        id = "compose-state",
        title = "State and remember",
        track = Track.Compose,
        level = Level.Intermediate,
        minutes = 16,
        summary = "mutableStateOf, remember, rememberSaveable, and state hoisting.",
    ) {
        p("Compose redraws from state. A value that should survive recomposition is remembered. A value that should survive a configuration change is saved or held above the composition. A reusable composable receives the value and a callback, and the caller owns the state.")
        api(
            name = "mutableStateOf",
            definition = "mutableStateOf creates an observable holder. Reading value during composition subscribes that composable to later writes.",
            signature = "fun <T> mutableStateOf(value: T): MutableState<T>",
            example = """

var query by remember { mutableStateOf("") }
            """,
        )
        api(
            name = "remember",
            definition = "remember stores a value in the composition. The calculation runs the first time that call site enters, and the stored value is returned on later recompositions.",
            signature = "@Composable fun <T> remember(calculation: () -> T): T",
            example = """

val lessons = remember { loadLessons() }
            """,
        )
        api(
            name = "rememberSaveable",
            definition = "rememberSaveable also writes the value into saved instance state, so it can come back after the activity is recreated.",
            signature = "@Composable fun <T> rememberSaveable(init: () -> T): T",
            example = """

var query by rememberSaveable { mutableStateOf("") }
            """,
        )
        api(
            name = "state hoisting",
            definition = "A hoisted composable does not own the state. It displays value and reports changes through onValueChange.",
            signature = "@Composable fun SearchField(query: String, onQuery: (String) -> Unit)",
            example = """

@Composable
fun SearchField(query: String, onQuery: (String) -> Unit) {
    TextField(value = query, onValueChange = onQuery)
}
            """,
        )
        p("remember without a key lasts while that call site stays in the composition. remember(id) recalculates when id changes. That is how a detail pane reloads when the selected lesson changes.")
        note("Do not write state during composition", "Composition may run more than once. Writing state while composing can cause another recomposition, or a loop. Write state from events and effects.")
    },
    lesson(
        id = "compose-recomposition",
        title = "Recomposition",
        track = Track.Compose,
        level = Level.Intermediate,
        minutes = 14,
        summary = "What triggers recomposition, what skipping means, and how to keep a screen cheap.",
    ) {
        p("Recomposition is a later composition of the parts that need an update. A write to a MutableState schedules recomposition of the composables that read that state. Compose can skip a composable whose inputs have not changed.")
        api(
            name = "read and recompose",
            definition = "A composable that reads a state object is subscribed to it. A composable that does not read the state is not redrawn when that state changes.",
            signature = "val count by remember { mutableStateOf(0) }",
            example = """

@Composable
fun Counter() {
    var count by remember { mutableStateOf(0) }
    Text("Count: ${'$'}count") // this read is the subscription
    Button(onClick = { count++ }) { Text("Add") }
}
            """,
        )
        api(
            name = "skipping",
            definition = "If a composable is restartable and its parameters are equal to the last call, Compose can skip running it again. Unstable parameters make skipping harder.",
            signature = "@Composable fun LessonRow(title: String)",
            example = """

@Composable
fun LessonRow(title: String) {
    Text(title) // String is stable; an unchanged title can skip
}
            """,
        )
        p("derivedStateOf computes a value from other state and notifies readers only when the result changes. snapshotFlow turns Compose state into a Flow when you need operators such as debounce.")
        bullets("Read state as close as possible to the UI that needs it.", "Do not pass a new lambda or a new list on every parent recomposition if the child could otherwise skip.", "Use a stable key in a lazy list so an item keeps its identity.", "Measure before you rewrite a screen for performance. Most screens are cheap.")
        note("Recomposition is not a full redraw of the window", "Compose updates the composition, then lays out and draws what changed. A fast recomposition is normal. A recomposition that does heavy work, such as sorting a large list, is the problem.")
    },
    lesson(
        id = "compose-lists",
        title = "Lists with LazyColumn",
        track = Track.Compose,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Lazy lists, keys, item content, and when a scrolling Column is enough.",
    ) {
        p("A short screen can use Column with verticalScroll. A long list should use LazyColumn. A lazy list composes the items that are on screen, plus a small window around them. Items that leave the screen leave the composition.")
        api(
            name = "LazyColumn",
            definition = "LazyColumn is a vertically scrolling list that composes items on demand.",
            signature = "@Composable fun LazyColumn(content: LazyListScope.() -> Unit)",
            example = """

LazyColumn {
    items(lessons, key = { it.id }) { lesson ->
        Text(lesson.title)
    }
}
            """,
        )
        api(
            name = "items and key",
            definition = "items emits one row per element. key gives the row a stable identity so state and animations follow the item when the list changes.",
            signature = "fun <T> LazyListScope.items(items: List<T>, key: (T) -> Any, itemContent: @Composable (T) -> Unit)",
            example = """

items(lessons, key = { it.id }) { lesson ->
    LessonRow(lesson)
}
            """,
        )
        api(
            name = "LazyListState",
            definition = "rememberLazyListState holds the scroll position. scrollToItem and animateScrollToItem move the list from a coroutine.",
            signature = "fun rememberLazyListState(): LazyListState",
            example = """

val listState = rememberLazyListState()
LazyColumn(state = listState) { /* items */ }
            """,
        )
        p("LazyRow is the horizontal form. stickyHeader pins a header while its section scrolls. Nested scrolling needs care: a lazy list inside another lazy list in the same direction has no bounded height.")
        note("Do not use index as a key", "If the list inserts an item at the top, every index changes. A key from the data, such as a lesson id, keeps the right row attached to the right item.")
    },
    lesson(
        id = "compose-navigation",
        title = "Navigation in Compose",
        track = Track.Compose,
        level = Level.Intermediate,
        minutes = 16,
        summary = "NavController, NavHost, destinations, arguments, and the back stack.",
    ) {
        p("A small app can swap screens with state. A larger app names destinations and keeps a back stack. Navigation Compose shows the destination that matches the top of that stack.")
        api(
            name = "NavController",
            definition = "NavController owns the back stack. navigate pushes a destination. popBackStack returns to the previous one.",
            signature = "fun NavController.navigate(route: String)",
            example = """

val nav = rememberNavController()
nav.navigate("lesson/compose-state")
            """,
        )
        api(
            name = "NavHost",
            definition = "NavHost displays the composable for the current destination. startDestination is the first route.",
            signature = "NavHost(navController, startDestination)",
            example = """

NavHost(navController = nav, startDestination = "home") {
    composable("home") { HomeScreen(onOpen = { id -> nav.navigate("lesson/${'$'}id") }) }
    composable("lesson/{id}") { entry ->
        LessonScreen(entry.arguments?.getString("id"))
    }
}
            """,
        )
        api(
            name = "popBackStack",
            definition = "popBackStack removes the current destination. The system Back button does the same when the stack has more than one entry.",
            signature = "fun NavController.popBackStack(): Boolean",
            example = """

Button(onClick = { nav.popBackStack() }) { Text("Back") }
            """,
        )
        p("Routes are strings in the classic API. Newer Navigation APIs can use typed routes. Either way, keep the destination in charge of reading its arguments, and keep the screen itself free of the controller when you can pass a callback.")
        note("One controller", "Create the NavController once, near the top of the Compose tree. Passing it deep into every child makes previews and tests harder. Pass the actions the child needs: onOpen, onBack.")
    },
    lesson(
        id = "compose-effects",
        title = "Side effects",
        track = Track.Compose,
        level = Level.Intermediate,
        minutes = 16,
        summary = "LaunchedEffect, DisposableEffect, SideEffect, and rememberCoroutineScope.",
    ) {
        p("A composable should describe UI. Work that talks to the outside world belongs in an effect. An effect runs after a successful composition, and it can be cancelled or cleaned up when its keys change or when it leaves the composition.")
        api(
            name = "LaunchedEffect",
            definition = "LaunchedEffect starts a coroutine when it enters the composition. When a key changes, the coroutine is cancelled and started again. When it leaves, the coroutine is cancelled.",
            signature = "@Composable fun LaunchedEffect(key1: Any?, block: suspend CoroutineScope.() -> Unit)",
            example = """

LaunchedEffect(lessonId) {
    detail = repository.load(lessonId)
}
            """,
        )
        api(
            name = "DisposableEffect",
            definition = "DisposableEffect registers something that must be removed. onDispose runs when the effect leaves or restarts.",
            signature = "@Composable fun DisposableEffect(key1: Any?, effect: DisposableEffectScope.() -> DisposableEffectResult)",
            example = """

DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event -> /* ... */ }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
}
            """,
        )
        api(
            name = "rememberCoroutineScope",
            definition = "rememberCoroutineScope returns a scope tied to the composition. Use it to launch work from a click, not from composition itself.",
            signature = "@Composable fun rememberCoroutineScope(): CoroutineScope",
            example = """

val scope = rememberCoroutineScope()
Button(onClick = { scope.launch { listState.animateScrollToItem(0) } }) {
    Text("Top")
}
            """,
        )
        api(
            name = "SideEffect",
            definition = "SideEffect runs after every successful composition. Use it to publish Compose state to a non-Compose object.",
            signature = "@Composable fun SideEffect(effect: () -> Unit)",
            example = """

SideEffect {
    analytics.setScreen(currentScreen)
}
            """,
        )
        note("rememberUpdatedState", "If a long-lived effect must see the latest callback without restarting, wrap the callback in rememberUpdatedState and read that value inside the effect.")
    },
    lesson(
        id = "compose-theming",
        title = "Theming",
        track = Track.Compose,
        level = Level.Intermediate,
        minutes = 14,
        summary = "MaterialTheme, color schemes, typography, and CompositionLocal.",
    ) {
        p("A theme gives the app one set of colors, type, and shapes. MaterialTheme is the usual wrapper. Child composables read MaterialTheme.colorScheme and MaterialTheme.typography instead of hard-coding every color.")
        api(
            name = "MaterialTheme",
            definition = "MaterialTheme provides a color scheme, typography, and shapes to the composition under it.",
            signature = "@Composable fun MaterialTheme(colorScheme: ColorScheme, content: @Composable () -> Unit)",
            example = """

MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
    ReaderApp()
}
            """,
        )
        api(
            name = "colorScheme",
            definition = "colorScheme holds roles such as primary, background, and onBackground. A composable should use the role, not a raw hex value, so a theme change can recolor the screen.",
            signature = "MaterialTheme.colorScheme.primary",
            example = """

Text(
    text = "Contents",
    color = MaterialTheme.colorScheme.primary,
)
            """,
        )
        api(
            name = "CompositionLocal",
            definition = "CompositionLocal passes a value down the tree without adding a parameter to every function. Theme values are composition locals. Read them close to the UI that needs them.",
            signature = "val LocalBookColors = compositionLocalOf { lightColors }",
            example = """

val colors = LocalBookColors.current
Text("Lesson", color = colors.ink)
            """,
        )
        p("This reader uses its own colors and fonts rather than only Material roles. The idea is the same: one place owns the palette, and the pages read it. A dark theme swaps the palette. The lesson text stays the same.")
        note("Do not hide required data in a local", "A CompositionLocal is for a value that many descendants need, such as a theme. A lesson id that one screen needs should stay a parameter.")
    },
    lesson(
        id = "compose-advanced",
        title = "Custom layout, stability, and performance",
        track = Track.Compose,
        level = Level.Advanced,
        minutes = 16,
        summary = "Layout and SubcomposeLayout, stable types, and the habits that keep recomposition cheap.",
    ) {
        p("Most screens use Column, Row, Box, and the lazy lists. A custom layout is for a measurement rule those layouts cannot express. Stability is the other advanced topic: Compose skips more work when it can trust that parameters did not change.")
        api(
            name = "Layout",
            definition = "Layout measures children with the incoming constraints and places them. You return a layout result with the size and a placement block.",
            signature = "@Composable fun Layout(content: @Composable () -> Unit, measurePolicy: MeasurePolicy)",
            example = """

Layout(content = content) { measurables, constraints ->
    val placeables = measurables.map { it.measure(constraints) }
    layout(constraints.maxWidth, placeables.maxOf { it.height }) {
        var y = 0
        placeables.forEach { placeable ->
            placeable.placeRelative(0, y)
            y += placeable.height
        }
    }
}
            """,
        )
        api(
            name = "derivedStateOf",
            definition = "derivedStateOf caches a calculation from other state and updates readers only when the calculated result changes.",
            signature = "fun <T> derivedStateOf(calculation: () -> T): State<T>",
            example = """

val showTop by remember {
    derivedStateOf { listState.firstVisibleItemIndex > 0 }
}
            """,
        )
        api(
            name = "@Immutable and @Stable",
            definition = "Immutable means the public data never changes. Stable means the type notifies Compose when it changes, or its public values do not change. Stable parameters help skipping.",
            signature = "@Immutable data class LessonUi(val title: String)",
            example = """

@Immutable
data class LessonUi(val id: String, val title: String)
            """,
        )
        bullets("Keep expensive work out of composition. Sort and filter in a remembered calculation or in the view model.", "Pass immutable UI models into list rows.", "Use keys in lazy lists.", "Do not create a new modifier chain from unstable inputs unless you need to.")
        note("SubcomposeLayout", "SubcomposeLayout composes children during measurement. Lazy lists use that idea. Write one only when a normal Layout cannot know its children until measurement.")
    },
    lesson(
        id = "compose-testing",
        title = "Testing Compose UI",
        track = Track.Compose,
        level = Level.Advanced,
        minutes = 16,
        summary = "Compose test rules, finders, actions, and what to test in the UI versus the view model.",
    ) {
        p("A Compose UI test hosts composables, finds nodes in the semantics tree, and performs actions. It is slower than a unit test, so use it for behavior the user can see: a click opens a lesson, an empty search shows a message. Keep rules of progress and search in ordinary unit tests.")
        api(
            name = "createComposeRule",
            definition = "createComposeRule hosts a composition for the test. setContent starts that composition.",
            signature = "val composeTestRule = createComposeRule()",
            example = """

@get:Rule
val composeTestRule = createComposeRule()
            """,
        )
        api(
            name = "onNodeWithText",
            definition = "onNodeWithText finds a node whose text matches. assertIsDisplayed checks that the user can see it.",
            signature = "fun onNodeWithText(text: String): SemanticsNodeInteraction",
            example = """

composeTestRule.setContent { LessonTitle("Testing") }
composeTestRule.onNodeWithText("Testing").assertIsDisplayed()
            """,
        )
        api(
            name = "performClick",
            definition = "performClick activates a clickable node. After the click, assert the new UI.",
            signature = "fun SemanticsNodeInteraction.performClick(): SemanticsNodeInteraction",
            example = """

composeTestRule.onNodeWithText("Open").performClick()
composeTestRule.onNodeWithText("Compose").assertIsDisplayed()
            """,
        )
        api(
            name = "testTag",
            definition = "Modifier.testTag labels a node for tests when text is not unique or is not visible.",
            signature = "Modifier.testTag(tag: String)",
            example = """

Text("Open", modifier = Modifier.testTag("open-lesson"))
composeTestRule.onNodeWithTag("open-lesson").performClick()
            """,
        )
        p("Compose waits for idle before an assertion, so a recomposition caused by the click is usually finished. For animation or a delayed effect, use the test clock or waitUntil.")
        note("Semantics", "The semantics tree is what accessibility services and tests share. A good content description helps both. Do not add a test tag as a substitute for a name the user needs.")
    },
)
