package book.content

import book.model.InterviewQuestion
import book.model.InterviewTopic

internal fun composeInterviewQuestions(): List<InterviewQuestion> = listOf(
    q(
        "compose-declarative",
        InterviewTopic.Compose,
        "What does it mean that Compose is declarative?",
        """
        A declarative UI describes what the screen should show for the current state. I do not find a widget and mutate it. I write a composable that reads state and emits Text, Button, and layouts. When the state changes, Compose runs that description again and updates the tree.

        The View system is imperative. Code inflates views, then calls setters. That works, and many apps still use it, but the screen and the data can drift apart. Compose keeps one source of truth: if the state says the query is empty, the field shows empty.

        In an interview I also say what I still do imperatively. A click handler updates state. An effect talks to a repository. Composition itself stays a description.
        """,
        "kotlin",
        """
        @Composable
        fun Greeting(name: String) {
            Text("Hello, ${'$'}name") // the UI is a function of name
        }
        """,
    ),
    q(
        "compose-vs-views",
        InterviewTopic.Compose,
        "How does Compose differ from the View toolkit?",
        """
        Views are objects. A screen is a tree of View instances, usually inflated from XML, and later mutated. Compose is a tree of function calls. There is no XML layout for a Compose-only screen, and I do not call findViewById.

        Measurement still happens. Compose layouts receive constraints, choose sizes, and place children, much as views do. The difference is who owns the update. In Compose, a state write schedules recomposition. In Views, my code must remember to update every affected widget.

        I can mix them. ComposeView hosts Compose inside a View screen. AndroidView hosts a View inside Compose. I do that during a migration, not as the default for a new screen.
        """,
        "kotlin",
        """
        // Views: mutate
        titleView.text = lesson.title

        // Compose: describe
        @Composable
        fun Title(lesson: Lesson) {
            Text(lesson.title)
        }
        """,
    ),
    q(
        "compose-annotation",
        InterviewTopic.Compose,
        "What does the @Composable annotation do?",
        """
        @Composable marks a function that can emit UI. The Compose compiler rewrites it so the runtime can start, skip, and remember work for that call. A composable may call other composables. A normal function may not call a composable, except from a Compose entry such as setContent.

        The annotation is also a contract. A composable should be safe to run more than once. It should not write state, start a network call, or register a listener during composition. Those actions belong in events and effects.

        Composable functions are usually named with a capital letter because they stand for UI, like LessonTitle, not like a getter.
        """,
        "kotlin",
        """
        @Composable
        fun LessonTitle(title: String) {
            Text(title)
        }

        // setContent { LessonTitle("Compose") }
        """,
    ),
    q(
        "compose-composition",
        InterviewTopic.Compose,
        "What is composition in Compose?",
        """
        Composition is the process of running composables and recording the UI they produce. The first composition builds the tree. Later compositions, called recompositions, update the parts that need it. Composition is not the same as drawing. After composition, Compose lays out and draws.

        I think of composition as a description that can be restarted. Compose may run a composable again because state changed, or skip it because nothing it depends on changed. That is why composition must be free of side effects.

        When a composable is no longer called, it leaves the composition. Remembered values for that call site are forgotten, and effects are disposed.
        """,
        "kotlin",
        """
        setContent {
            MaterialTheme {
                ReaderApp() // first composition starts here
            }
        }
        """,
    ),
    q(
        "compose-positional",
        InterviewTopic.Compose,
        "How does Compose know which composable is which across recompositions?",
        """
        Compose identifies a composable by its position in the call tree, not by a view id. This is positional memoization. The same call site, on the same path through the code, is the same identity.

        That is why remember works without a key: the call site is the key. It is also why an if branch matters. If a branch stops calling a child, that child's state is discarded. If I insert a composable above another, the positions can shift unless I give the list a stable key.

        In a lazy list I pass key = { it.id } so identity follows the data when items move.
        """,
        "kotlin",
        """
        if (showDetail) {
            LessonDetail(id) // state lives only while this call stays in the composition
        }
        """,
    ),
    q(
        "compose-recomposition-trigger",
        InterviewTopic.Compose,
        "What triggers recomposition?",
        """
        Recomposition is scheduled when a state object that composition read is written. mutableStateOf is the usual holder. A composable that reads state.value, or a delegated var, is subscribed. A composable that never read that state is not recomposed because of it.

        A parent recomposition can also recompose a child, unless the child can be skipped. Skipping happens when the child is restartable and its parameters compare equal to the previous call.

        I do not call a composable from a click to refresh the screen. I change state. Composition reads the new state.
        """,
        "kotlin",
        """
        var count by remember { mutableStateOf(0) }
        Text("Count: ${'$'}count")
        Button(onClick = { count++ }) { Text("Add") }
        """,
    ),
    q(
        "compose-skipping",
        InterviewTopic.Compose,
        "What does it mean for a composable to skip?",
        """
        Skipping means Compose decides it does not need to run the composable again. The previous result is still valid. Skipping is possible when the function is restartable and the inputs are equal to last time.

        Equality depends on stability. A String or an Int is stable. A class Compose cannot trust may be treated as unstable, and then the composable runs even if the data looks the same. A new lambda or a new list allocated on every parent recomposition can also defeat skipping.

        Skipping is an optimization. I write correct UI first. I look at stability when a screen recomposes too often.
        """,
        "kotlin",
        """
        @Composable
        fun LessonRow(title: String) {
            Text(title) // unchanged title can skip
        }
        """,
    ),
    q(
        "compose-side-effect-free",
        InterviewTopic.Compose,
        "Why should a composable be free of side effects?",
        """
        Composition can run more than once for the same state, and it can run on a frame schedule I do not control. If a composable starts a network call or writes a file while composing, that work can run twice, or run when the UI did not mean to commit it.

        The rule is: composition describes UI. Events and effects do the work. A Button click updates state. LaunchedEffect loads data when a key appears.

        I also avoid writing snapshot state during composition, because that write can schedule another recomposition and loop.
        """,
        "kotlin",
        """
        @Composable
        fun LessonScreen(id: String, repository: Repository) {
            var lesson by remember { mutableStateOf<Lesson?>(null) }
            LaunchedEffect(id) { lesson = repository.load(id) } // not during composition
            lesson?.let { Text(it.title) }
        }
        """,
    ),
    q(
        "compose-remember",
        InterviewTopic.Compose,
        "What is remember for, and what does it not survive?",
        """
        remember stores a value in the composition at that call site. The calculation runs when the call site enters. Later recompositions return the stored value. Without remember, a local val is recreated every time the composable runs.

        remember does not survive the call site leaving the composition. It does not survive process death. By itself it does not survive an activity recreation. For that I use rememberSaveable, a ViewModel, or another owner above the composition.

        remember(id) is the keyed form. When id changes, the calculation runs again.
        """,
        "kotlin",
        """
        val lessons = remember { loadLessons() }
        val detail = remember(lessonId) { loadLesson(lessonId) }
        """,
    ),
    q(
        "compose-remember-saveable",
        InterviewTopic.Compose,
        "How does rememberSaveable differ from remember?",
        """
        rememberSaveable stores the value in the composition and also in saved instance state. After the activity is destroyed and recreated, the value can come back. remember alone starts over.

        The value must be saveable: a primitive, a String, or a type with a Saver. A large list of lessons does not belong there. Saved state is for small UI state, such as a query or a selected tab.

        On Android, rememberSaveable uses the activity or fragment saved state. In Compose Multiplatform the host provides the saveable registry. Process death is a separate case: saved state can restore it, a ViewModel by itself does not.
        """,
        "kotlin",
        """
        var query by rememberSaveable { mutableStateOf("") }
        TextField(value = query, onValueChange = { query = it })
        """,
    ),
    q(
        "compose-mutablestate",
        InterviewTopic.Compose,
        "How does mutableStateOf cause the UI to update?",
        """
        mutableStateOf creates a snapshot state holder. When composition reads value, the runtime records that this composable depends on that holder. When I write value, Compose schedules recomposition of the readers.

        The by delegate is sugar: var query by remember { mutableStateOf("") } reads and writes value. I still need remember, or the holder is new on every recomposition and the old text is lost.

        A plain var is not observable. Changing it does not schedule recomposition, and the next recomposition may reset it.
        """,
        "kotlin",
        """
        var query by remember { mutableStateOf("") }
        TextField(value = query, onValueChange = { query = it })
        Text("Searching ${'$'}query")
        """,
    ),
    q(
        "compose-hoisting",
        InterviewTopic.Compose,
        "What is state hoisting, and why do it?",
        """
        State hoisting means the composable does not own the state. It receives the value and a callback. The caller holds the state and decides what a change means. SearchField(query, onQuery) is the usual shape.

        Hoisting makes the composable reusable and previewable. It also makes tests easier: I pass a query and assert that onQuery was called. The owner can be a parent composable, a ViewModel, or a state holder class.

        I hoist far enough that every composable that needs the value can see it, and no farther. Hoisting everything to the activity makes the tree noisy.
        """,
        "kotlin",
        """
        @Composable
        fun SearchField(query: String, onQuery: (String) -> Unit) {
            TextField(value = query, onValueChange = onQuery)
        }
        """,
    ),
    q(
        "compose-unidirectional",
        InterviewTopic.Compose,
        "What is unidirectional data flow in a Compose screen?",
        """
        State flows down. Events flow up. The screen receives the current UI state and draws it. When the user types or clicks, the screen calls a callback. The owner updates the state, and the screen recomposes.

        That loop is easy to reason about. The composable does not reach into a repository and also keep a second copy of the query. There is one owner.

        A ViewModel often holds that owner state. The composable collects it and sends events such as onQueryChange. I still keep purely visual state, such as a pressed animation, inside the composable.
        """,
        "kotlin",
        """
        @Composable
        fun SearchScreen(state: SearchState, onQuery: (String) -> Unit) {
            SearchField(state.query, onQuery)
            state.results.forEach { Text(it.title) }
        }
        """,
    ),
    q(
        "compose-column-row-box",
        InterviewTopic.Compose,
        "How do Column, Row, and Box differ?",
        """
        Column places children vertically. Row places them horizontally. Box stacks them, so a later child draws on top of an earlier one. I pick the layout from the direction of the content, not from habit.

        Arrangement spaces children on the main axis. Alignment lines them up on the cross axis. In a Row, Modifier.weight shares leftover width. In a Column, weight shares leftover height.

        A Box is also the usual root for an overlay, such as a loading label centered on the content.
        """,
        "kotlin",
        """
        Row {
            Text("Title", modifier = Modifier.weight(1f))
            Text("12 min")
        }
        """,
    ),
    q(
        "compose-constraints",
        InterviewTopic.Compose,
        "How do constraints work in Compose layout?",
        """
        Layout is a single pass downward and upward. The parent passes constraints: a minimum and maximum width and height. The child measures itself within those constraints and reports a size. The parent then places the child.

        A child cannot choose a size outside the constraints unless a modifier such as requiredSize asks for it, and even then the parent still places the child. This is why a fillMaxWidth child needs a parent that has a bounded width.

        I mention this when a layout crashes or looks unbounded. A lazy list inside another scrolling column in the same direction is the usual example: the inner list is given infinite height.
        """,
        "kotlin",
        """
        Box(Modifier.fillMaxWidth().height(48.dp)) {
            Text("Bounded parent")
        }
        """,
    ),
    q(
        "compose-modifier-order",
        InterviewTopic.Compose,
        "Why does Modifier order matter?",
        """
        A modifier chain is nested. The first modifier wraps the ones after it. padding then background pads first, so the background does not include the padding. background then padding paints first, then insets the content.

        Clickable has the same issue. clickable then padding makes the padding part of the hit target. padding then clickable leaves the padding outside the click.

        I read the chain from the outside in, and I put the caller's modifier first in my own composable so the caller can decorate the whole control.
        """,
        "kotlin",
        """
        Modifier
            .clickable { open() }
            .padding(12.dp) // padding is inside the click target
        """,
    ),
    q(
        "compose-modifier-parameter",
        InterviewTopic.Compose,
        "Why should a composable accept a Modifier parameter?",
        """
        A Modifier parameter lets the caller place, pad, and size the composable without the composable knowing about the parent. The convention is modifier: Modifier = Modifier, usually as the first optional parameter.

        Inside, I apply that modifier to the root of what I emit. If I ignore it, the caller cannot put my row in a list with fillMaxWidth or a test tag.

        I do not apply the same modifier to two children. The chain is consumed by the first layout that uses it.
        """,
        "kotlin",
        """
        @Composable
        fun LessonRow(title: String, modifier: Modifier = Modifier) {
            Text(title, modifier = modifier.padding(8.dp))
        }
        """,
    ),
    q(
        "compose-dp-sp",
        InterviewTopic.Compose,
        "What is the difference between dp, sp, and px?",
        """
        px is a physical pixel. dp is a density-independent pixel used for layout, so a 16.dp padding looks similar on different screens. sp is used for text. It follows density and also the user's font scale.

        I write layout in dp and text in sp. I do not hard-code pixels in a composable. If I draw on a Canvas, I convert when I need pixels.

        A large font scale can make a fixed-height row clip text. I let text wrap, or I size the row from the content.
        """,
        "kotlin",
        """
        Text(
            text = "Lesson",
            fontSize = 16.sp,
            modifier = Modifier.padding(16.dp),
        )
        """,
    ),
    q(
        "compose-lazycolumn",
        InterviewTopic.Compose,
        "How does LazyColumn differ from Column with verticalScroll?",
        """
        Column composes every child, then scrolls the result. That is fine for a short form. LazyColumn composes the items near the viewport. Items that scroll away leave the composition, and their remembered state is lost unless it is hoisted or keyed and saved.

        LazyColumn needs a bounded height. It is a scrolling container itself, so I do not put it inside another vertical scroll of unbounded height.

        LazyRow is the horizontal list. For a grid I use LazyVerticalGrid.
        """,
        "kotlin",
        """
        LazyColumn {
            items(lessons, key = { it.id }) { lesson ->
                Text(lesson.title)
            }
        }
        """,
    ),
    q(
        "compose-list-keys",
        InterviewTopic.Compose,
        "Why do lazy list items need keys?",
        """
        Without a key, Compose identifies an item by its index. If I insert a lesson at the top, every index changes, and item state can jump to the wrong row. A key from the data, such as the lesson id, keeps identity with the item.

        Keys also help animations and scroll position. When the list updates, Compose can move the existing item instead of treating it as a new one.

        The key must be unique and stable. The index is neither, once the list can change.
        """,
        "kotlin",
        """
        items(lessons, key = { lesson -> lesson.id }) { lesson ->
            LessonRow(lesson)
        }
        """,
    ),
    q(
        "compose-lazyliststate",
        InterviewTopic.Compose,
        "What is LazyListState for?",
        """
        LazyListState holds the scroll position: the first visible index and offset. rememberLazyListState keeps that state. I can read firstVisibleItemIndex to show a scroll-to-top button, and I can call animateScrollToItem from a coroutine.

        The state belongs to the list. I hoist it when a parent needs to scroll the list. I do not create a new state on every recomposition.

        derivedStateOf is useful here. showButton can depend on firstVisibleItemIndex without recomposing on every pixel of scroll if I only care about the boolean result.
        """,
        "kotlin",
        """
        val listState = rememberLazyListState()
        LazyColumn(state = listState) { items(lessons) { Text(it.title) } }
        """,
    ),
    q(
        "compose-navhost",
        InterviewTopic.Compose,
        "How do NavHost and NavController work?",
        """
        NavController owns the back stack of destinations. NavHost observes the controller and shows the composable for the current destination. navigate pushes a route. popBackStack removes the top entry. The system Back button does the same when there is a previous destination.

        I create the controller once with rememberNavController, near the top of the tree. Screens receive callbacks such as onOpenLesson instead of the controller itself when I can.

        startDestination is the first route. If that route is missing from the graph, navigation fails at runtime.
        """,
        "kotlin",
        """
        val nav = rememberNavController()
        NavHost(navController = nav, startDestination = "home") {
            composable("home") { HomeScreen(onOpen = { nav.navigate("lesson") }) }
            composable("lesson") { LessonScreen(onBack = { nav.popBackStack() }) }
        }
        """,
    ),
    q(
        "compose-nav-args",
        InterviewTopic.Compose,
        "How do you pass an argument to a Compose destination?",
        """
        In the string-route API, the route declares a placeholder, such as lesson/{id}. navigate fills it: lesson/compose-state. The destination reads the argument from the back stack entry.

        I treat arguments as small identifiers, not as whole objects. The destination loads the lesson by id. That survives process death better than stuffing a parcelable into the route.

        Typed navigation is the newer style. The idea is the same: the route names the destination, and the screen receives the id.
        """,
        "kotlin",
        """
        composable("lesson/{id}") { entry ->
            val id = entry.arguments?.getString("id")
            LessonScreen(id)
        }
        nav.navigate("lesson/compose-state")
        """,
    ),
    q(
        "compose-nav-state",
        InterviewTopic.Compose,
        "When is local screen state enough, and when do you need Navigation Compose?",
        """
        If the app is one screen with a detail pane, a selected id in state is enough. Back can clear that id. Navigation Compose is worth it when there are several destinations, a real back stack, deep links, or arguments.

        A common mistake is to use both: a nav controller and also a boolean that shows another screen. Then Back does not match what the user sees.

        This reader uses pane state rather than a nav graph, because the contents list is the main way to move. A phone app with many flows usually wants the nav graph.
        """,
        "kotlin",
        """
        var lessonId by rememberSaveable { mutableStateOf<String?>(null) }
        if (lessonId == null) Home(onOpen = { lessonId = it })
        else Lesson(lessonId!!, onBack = { lessonId = null })
        """,
    ),
    q(
        "compose-launchedeffect",
        InterviewTopic.Compose,
        "When do you use LaunchedEffect?",
        """
        LaunchedEffect starts a coroutine after composition. I use it for work that should run because the composable is on screen: load a lesson when id is shown, collect a Flow, or scroll after layout.

        The keys control restart. LaunchedEffect(id) cancels the old coroutine and starts a new one when id changes. LaunchedEffect(Unit) runs once while the call site stays in the composition. When the effect leaves, the coroutine is cancelled.

        I do not use LaunchedEffect for a click. A click can happen many times. rememberCoroutineScope launches that work from the handler.
        """,
        "kotlin",
        """
        LaunchedEffect(lessonId) {
            lesson = repository.load(lessonId)
        }
        """,
    ),
    q(
        "compose-disposableeffect",
        InterviewTopic.Compose,
        "When do you use DisposableEffect?",
        """
        DisposableEffect is for a registration that must be undone. I add a listener, an observer, or a callback, and onDispose removes it. When a key changes, Compose disposes the old effect and starts a new one.

        If I forget onDispose, the listener outlives the screen. That is a leak, and the callback can touch a composition that is gone.

        LaunchedEffect is the better tool when the work is a coroutine. DisposableEffect is the better tool when the API is add and remove.
        """,
        "kotlin",
        """
        DisposableEffect(owner) {
            val observer = LifecycleEventObserver { _, _ -> }
            owner.lifecycle.addObserver(observer)
            onDispose { owner.lifecycle.removeObserver(observer) }
        }
        """,
    ),
    q(
        "compose-sideeffect",
        InterviewTopic.Compose,
        "What is SideEffect, and how is it different from LaunchedEffect?",
        """
        SideEffect runs after every successful composition. It is not a coroutine. I use it to publish the latest Compose state to an object that is not snapshot-aware, such as an analytics screen name.

        LaunchedEffect runs when it enters or when a key changes, and it can suspend. It does not run after every recomposition unless a key changed.

        I keep SideEffect small. It should not start long work.
        """,
        "kotlin",
        """
        SideEffect {
            analytics.setScreen(currentRoute)
        }
        """,
    ),
    q(
        "compose-coroutinescope",
        InterviewTopic.Compose,
        "What is rememberCoroutineScope for?",
        """
        rememberCoroutineScope returns a scope that is cancelled when the composable leaves the composition. I use it to launch work from an event, such as a click that animates a scroll. Composition itself must not launch that work.

        The scope is not a replacement for viewModelScope. Work that must survive the composable leaving, such as saving a note, belongs in a longer-lived owner.

        If the screen leaves, the animation coroutine is cancelled. That is usually what I want for UI work.
        """,
        "kotlin",
        """
        val scope = rememberCoroutineScope()
        val listState = rememberLazyListState()
        Button(onClick = { scope.launch { listState.animateScrollToItem(0) } }) {
            Text("Top")
        }
        """,
    ),
    q(
        "compose-updatedstate",
        InterviewTopic.Compose,
        "What is rememberUpdatedState for?",
        """
        A long-lived effect captures the values from the composition that started it. If a callback parameter changes, the effect may still call the old callback. rememberUpdatedState stores the latest value, and the effect reads that holder.

        I use it when I do not want to restart the effect. Restarting would cancel a timer or a connection just because the lambda identity changed.

        The effect keys stay stable. The updated state is read inside the coroutine or the callback.
        """,
        "kotlin",
        """
        val latestOnTimeout by rememberUpdatedState(onTimeout)
        LaunchedEffect(Unit) {
            delay(1_000)
            latestOnTimeout()
        }
        """,
    ),
    q(
        "compose-derivedstate",
        InterviewTopic.Compose,
        "What is derivedStateOf?",
        """
        derivedStateOf calculates a value from other state and notifies readers only when the result changes. A scroll position changes often. Whether the first visible index is greater than zero changes rarely. A button that depends on that boolean should not recompose on every pixel.

        I wrap the derivation in remember, so the derived state object itself is stable.

        If the calculation is cheap and the result changes whenever the input changes, I can just compute it during composition. derivedStateOf is for a result that changes less often than its inputs.
        """,
        "kotlin",
        """
        val showTop by remember {
            derivedStateOf { listState.firstVisibleItemIndex > 0 }
        }
        """,
    ),
    q(
        "compose-snapshotflow",
        InterviewTopic.Compose,
        "What is snapshotFlow?",
        """
        snapshotFlow turns Compose state reads into a Flow. Inside the block I read snapshot state. When those reads change, the Flow emits. I collect it in a LaunchedEffect.

        I use it when I want Flow operators on UI state, such as debounce on a query, without moving that state out of Compose.

        The block should only read snapshot state. It is not a place to do unrelated work.
        """,
        "kotlin",
        """
        LaunchedEffect(Unit) {
            snapshotFlow { query }
                .debounce(300)
                .collect { search(it) }
        }
        """,
    ),
    q(
        "compose-materialtheme",
        InterviewTopic.Compose,
        "What does MaterialTheme provide?",
        """
        MaterialTheme puts a color scheme, typography, and shapes into the composition. Child composables read MaterialTheme.colorScheme.primary or MaterialTheme.typography.bodyLarge instead of hard-coding values. A dark scheme can replace the light scheme at the root.

        I wrap the app once. A nested MaterialTheme can override a part of the tree, such as a contrasting bar.

        This reader also uses its own color and font locals. The principle is the same: one owner for the palette, and pages that read roles rather than raw colors.
        """,
        "kotlin",
        """
        MaterialTheme(colorScheme = darkColorScheme()) {
            Text("Lesson", color = MaterialTheme.colorScheme.onBackground)
        }
        """,
    ),
    q(
        "compose-compositionlocal",
        InterviewTopic.Compose,
        "What is a CompositionLocal?",
        """
        A CompositionLocal passes a value down the tree without threading a parameter through every composable. Theme colors are the usual case. A provider sets the value. A descendant reads current.

        I use it for values many children need and that are truly ambient. I do not use it for a lesson id that one screen needs. A hidden dependency is harder to preview and test.

        compositionLocalOf notifies readers when the value changes. staticCompositionLocalOf is cheaper when the value almost never changes, because a change recomposes the whole provided content.
        """,
        "kotlin",
        """
        val LocalBookColors = staticCompositionLocalOf { lightColors }

        @Composable
        fun Title(text: String) {
            Text(text, color = LocalBookColors.current.ink)
        }
        """,
    ),
    q(
        "compose-collectasstate",
        InterviewTopic.Compose,
        "How do you collect a Flow in Compose?",
        """
        collectAsState collects a Flow and exposes the latest value as Compose state. The composable recomposes when a new value arrives. I pass an initial value, because the Flow may not have emitted yet.

        On Android, collectAsStateWithLifecycle stops collection when the lifecycle is below the chosen state, usually STARTED. That avoids work while the screen is in the background.

        I collect in the composable that needs the value, or I collect once in a state holder and pass the state down.
        """,
        "kotlin",
        """
        val lessons by viewModel.lessons.collectAsState(initial = emptyList())
        LazyColumn { items(lessons) { Text(it.title) } }
        """,
    ),
    q(
        "compose-viewmodel",
        InterviewTopic.Compose,
        "How should a Compose screen use a ViewModel?",
        """
        The ViewModel holds UI state and survives a configuration change. The composable reads that state and sends events. On Android I get the ViewModel with viewModel() or hiltViewModel(). Coroutines that load data run in viewModelScope.

        The composable should not keep a second copy of the same state unless it is purely visual. After rotation, remember is gone and the ViewModel is still there.

        In Compose Multiplatform, the Android ViewModel is not available on every target. A shared state holder can play the same role, with a platform owner for lifetime.
        """,
        "kotlin",
        """
        @Composable
        fun LessonRoute(viewModel: LessonViewModel = viewModel()) {
            val title by viewModel.title.collectAsState()
            Text(title)
        }
        """,
    ),
    q(
        "compose-stability",
        InterviewTopic.Compose,
        "What do stability, @Stable, and @Immutable mean?",
        """
        Compose can skip a composable when its parameters are equal to the previous call. Stability is the promise that makes that comparison useful. An immutable type does not change after construction. A stable type either does not change in a way Compose cares about, or it notifies Compose when it does.

        String, Int, and a data class of those values are usually inferred as stable. A class with a var, or a List that is really a mutable list, may be unstable. Then the child recomposes even if I think nothing changed.

        I mark a UI model @Immutable when I can keep that promise. I do not add the annotation to silence a warning if the class is actually mutable.
        """,
        "kotlin",
        """
        @Immutable
        data class LessonUi(val id: String, val title: String)
        """,
    ),
    q(
        "compose-custom-layout",
        InterviewTopic.Compose,
        "When do you write a custom Layout?",
        """
        I write a custom Layout when Column, Row, Box, and the lazy lists cannot express the measurement. A flow row that wraps, or a layout that places a child at a fraction of the parent, is a candidate.

        The measure policy receives measurables and constraints. I measure each child, choose the layout size, and place the children. I must place every child I measured.

        I try the standard layouts first. A custom layout is harder to maintain, and many designs fit a Row with weights.
        """,
        "kotlin",
        """
        Layout(content = { Text("A"); Text("B") }) { measurables, constraints ->
            val placeables = measurables.map { it.measure(constraints) }
            layout(constraints.maxWidth, placeables.sumOf { it.height }) {
                var y = 0
                placeables.forEach { it.placeRelative(0, y); y += it.height }
            }
        }
        """,
    ),
    q(
        "compose-subcompose",
        InterviewTopic.Compose,
        "What is SubcomposeLayout?",
        """
        A normal Layout measures children that are already composed. SubcomposeLayout can compose children during measurement. That is useful when the number or the content of children depends on the constraints, or on the size of another child.

        Lazy lists use subcomposition: they compose items as they are needed. BoxWithConstraints is a simpler public API when I only need the incoming constraints during composition.

        Subcomposition is more expensive than ordinary composition. I use it when measurement really needs to decide what to compose.
        """,
        "kotlin",
        """
        BoxWithConstraints {
            if (maxWidth > 600.dp) WideReader() else NarrowReader()
        }
        """,
    ),
    q(
        "compose-intrinsic",
        InterviewTopic.Compose,
        "What are intrinsic measurements?",
        """
        An intrinsic measurement asks a child how large it would like to be, without placing it yet. IntrinsicSize.Min and IntrinsicSize.Max let a parent size itself from its children, such as making a Row as tall as its tallest text and then stretching a divider to that height.

        Intrinsics can measure children more than once, so they are more expensive than a normal pass. I use them for a specific layout problem, not as a default.

        Many cases that look like they need intrinsics can be solved with a custom layout or with weight.
        """,
        "kotlin",
        """
        Row(Modifier.height(IntrinsicSize.Min)) {
            Text("A long lesson title", modifier = Modifier.weight(1f))
            Divider(Modifier.fillMaxHeight().width(1.dp))
            Text("12 min")
        }
        """,
    ),
    q(
        "compose-interop-view",
        InterviewTopic.Compose,
        "How does Compose interoperate with Views?",
        """
        AndroidView creates a View and places it in the Compose tree. I use it for a map, a WebView, or an older widget that has no Compose version. The factory runs once. The update block runs when Compose wants the view to match new state.

        ComposeView does the reverse: a View screen sets a ComposeView and calls setContent. That is the usual migration path for one screen at a time.

        I keep the interop at the edge. A whole screen of AndroidView calls is still a View screen.
        """,
        "kotlin",
        """
        AndroidView(
            factory = { context -> TextView(context) },
            update = { view -> view.text = title },
        )
        """,
    ),
    q(
        "compose-test-rule",
        InterviewTopic.Compose,
        "How do you write a Compose UI test?",
        """
        I add a Compose test rule, call setContent with the composable, find a node, and assert or act. createComposeRule is the usual rule for a unit-style UI test. createAndroidComposeRule also gives me the activity.

        The test talks to the semantics tree, not to pixels. onNodeWithText finds a label. performClick clicks it. assertIsDisplayed checks the result.

        I keep these tests for user-visible behavior. A search ranking rule belongs in a unit test.
        """,
        "kotlin",
        """
        composeTestRule.setContent { LessonTitle("Testing") }
        composeTestRule.onNodeWithText("Testing").assertIsDisplayed()
        """,
    ),
    q(
        "compose-semantics",
        InterviewTopic.Compose,
        "What is the semantics tree?",
        """
        The semantics tree is a parallel tree that describes the UI for accessibility and for tests. A Text exposes its string. A Button exposes a click action. TalkBack reads this tree. Compose tests find nodes in it.

        I improve semantics with a content description on an icon, and with a role when the default is wrong. A test tag is for the test, not a replacement for a name the user needs.

        If a test cannot find a node, I check whether the node merged its children or whether the text is split across nodes.
        """,
        "kotlin",
        """
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
        )
        """,
    ),
    q(
        "compose-test-tag",
        InterviewTopic.Compose,
        "When do you use a test tag?",
        """
        I use Modifier.testTag when the node has no unique text, or when the text is not the stable way to find it. A loading indicator or a repeated Open label is a candidate. The test then calls onNodeWithTag.

        I prefer text and content description when they already identify the node, because those also help accessibility. A tag is an extra label.

        Tags should be stable. I do not build a tag from a changing index if the test can use an id.
        """,
        "kotlin",
        """
        Button(
            onClick = onOpen,
            modifier = Modifier.testTag("open-lesson"),
        ) { Text("Open") }
        """,
    ),
    q(
        "compose-preview",
        InterviewTopic.Compose,
        "What is a Compose preview, and what is it not?",
        """
        A preview renders a composable in Android Studio without installing the app. I write a small composable with @Preview, often with a fake state. I can add a dark theme or a font scale to see another case.

        A preview is not a test. It does not assert that a click navigates. It is also not a substitute for running the app, because some APIs and resources behave differently in the preview host.

        A previewable composable is usually a hoisted one. If the screen needs a real ViewModel and a database, I preview the stateless content instead.
        """,
        "kotlin",
        """
        @Preview
        @Composable
        fun LessonRowPreview() {
            LessonRow(title = "State and remember")
        }
        """,
    ),
    q(
        "compose-configuration",
        InterviewTopic.Compose,
        "What happens to Compose state on a configuration change?",
        """
        On Android, a rotation recreates the activity. The composition starts again. remember values are lost. rememberSaveable can restore small values from saved state. A ViewModel survives the recreation and can hold the screen state.

        I do not store an Activity or a View in the ViewModel. I keep data and UI state. The new composition reads that state and draws the screen.

        Process death is stricter. The ViewModel is gone. Saved state and persistent storage are what can come back.
        """,
        "kotlin",
        """
        var query by rememberSaveable { mutableStateOf("") }
        // After rotation, query can be restored from saved state.
        """,
    ),
    q(
        "compose-focus",
        InterviewTopic.Compose,
        "How do focus and keyboard input work in Compose?",
        """
        Focus decides which composable receives key events. A TextField requests focus when the user taps it. I can request focus from code with a FocusRequester, usually from a LaunchedEffect after the field is in the composition.

        Keyboard actions, such as ImeAction.Search, let the field report Done or Search. I handle that in keyboardActions.

        On desktop, the same focus model applies, and hardware keys matter more. I still move focus through FocusRequester rather than by reaching into a platform view.
        """,
        "kotlin",
        """
        val focus = remember { FocusRequester() }
        TextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.focusRequester(focus),
        )
        LaunchedEffect(Unit) { focus.requestFocus() }
        """,
    ),
    q(
        "compose-animation",
        InterviewTopic.Compose,
        "How do you animate a value in Compose?",
        """
        animate*AsState animates toward a target. When the target changes, the value moves over time, and composition reads the current value. AnimatedVisibility shows and hides content with a transition. updateTransition coordinates several values.

        I keep animation state in the composition. I do not start an animator that writes to a View.

        For a list item change, a stable key helps the animation follow the item. Without a key, the animation can attach to the wrong row.
        """,
        "kotlin",
        """
        val alpha by animateFloatAsState(if (visible) 1f else 0f)
        Text("Saved", modifier = Modifier.alpha(alpha))
        """,
    ),
    q(
        "compose-phase",
        InterviewTopic.Compose,
        "What are the composition, layout, and drawing phases?",
        """
        Compose updates the UI in phases. Composition runs composables and builds the tree. Layout measures and places. Drawing paints. A state read in composition can skip layout if only the drawing changed, depending on what was read.

        I use this when I optimize. Reading scroll state in composition can recompose often. Reading it in a layout or draw modifier can update only that later phase.

        Most screens do not need this. I mention the phases so I do not treat every recomposition as a full redraw, and so I know why a draw-only change can be cheap.
        """,
        "kotlin",
        """
        Box(
            Modifier.drawBehind {
                drawRect(color) // drawing phase
            },
        )
        """,
    ),
    q(
        "compose-scaffold",
        InterviewTopic.Compose,
        "What is a Scaffold for?",
        """
        Scaffold is a Material layout for the common screen structure: top bar, bottom bar, snackbar, and floating action button. It measures those slots and gives the content padding so the content is not hidden behind the bars.

        The content lambda receives PaddingValues. I apply that padding to the content. If I ignore it, the first list item can sit under the top bar.

        I do not have to use Scaffold. This reader uses a custom row and column. Scaffold is useful when I want the Material structure.
        """,
        "kotlin",
        """
        Scaffold(topBar = { TopAppBar(title = { Text("Lessons") }) }) { padding ->
            LazyColumn(Modifier.padding(padding)) {
                items(lessons) { Text(it.title) }
            }
        }
        """,
    ),
    q(
        "compose-textfield",
        InterviewTopic.Compose,
        "How does a Compose text field stay in sync with state?",
        """
        TextField is a controlled input. I pass value and onValueChange. The field shows value. When the user types, it calls onValueChange with the new text. I write that text into state, and recomposition passes it back.

        If I ignore onValueChange, the field cannot update. If I keep a separate local copy and also a parent copy, the two can diverge.

        BasicTextField is the unstyled version. This reader uses it for search and notes, with its own colors.
        """,
        "kotlin",
        """
        var query by remember { mutableStateOf("") }
        TextField(
            value = query,
            onValueChange = { query = it },
        )
        """,
    ),
    q(
        "compose-performance",
        InterviewTopic.Compose,
        "How do you investigate unnecessary recomposition?",
        """
        I first confirm there is a real problem: dropped frames, or a composable that does heavy work. Then I look at what state is read, and how high in the tree it is read. A scroll offset read at the root can recompose the whole screen.

        I move the read closer to the UI that needs it. I use derivedStateOf when only a boolean matters. I give list items stable keys and stable parameters. I avoid allocating a new list in composition without remember.

        The layout inspector and recomposition counts help. I do not add stability annotations as a first step.
        """,
        "kotlin",
        """
        @Composable
        fun Screen(state: ScreenState) {
            Header(state.title) // title changes rarely
            LessonList(state.lessons)
        }
        """,
    ),
)
