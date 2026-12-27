package book.content

import book.model.Lesson
import book.model.Level
import book.model.Track

internal fun multiplatformLessons(): List<Lesson> = listOf(
    lesson(
        id = "kmp-what",
        title = "What Kotlin Multiplatform is",
        track = Track.Multiplatform,
        level = Level.Beginner,
        minutes = 12,
        summary = "Shared Kotlin, platform targets, and what KMP is not.",
    ) {
        p("Kotlin Multiplatform, often called KMP, compiles Kotlin for more than one platform. You write shared code once. Each target still produces its own binary: a JVM jar, an Android library, a native framework, or a JavaScript or Wasm bundle. The platforms are not forced to share a UI.")
        h("What you share")
        p("Business rules, models, and many clients can live in shared code. A progress rule, a search function, and a lesson model are good candidates. A camera API, a widget, and a store listing are not. KMP lets you share the first group and keep the second group on the platform.")
        bullets("One language and one toolchain for the shared module.", "Each platform keeps its own entry point.", "Shared code cannot call an Android class unless that code is in an Android source set.", "Compose Multiplatform is optional. You can share logic and keep a native UI.")
        api(
            name = "Kotlin Multiplatform plugin",
            definition = "The Kotlin Multiplatform Gradle plugin declares targets and source sets. Without a target, there is nowhere to compile the shared code.",
            signature = "plugins { kotlin(\"multiplatform\") }",
            example = """

kotlin {
    jvm("desktop")
    androidTarget()
}
            """,
        )
        note("This reader", "The app you are reading is a Compose Multiplatform project. It shares the Compose UI between desktop and the web. The lessons still teach Android as its own platform.")
    },
    lesson(
        id = "kmp-shared",
        title = "Shared code and platform code",
        track = Track.Multiplatform,
        level = Level.Beginner,
        minutes = 12,
        summary = "What belongs in common code, and how a platform supplies the rest.",
    ) {
        p("Shared code is code that does not need a platform API. A function that marks a lesson read can be shared. A function that writes a file in the user's home folder cannot, because the file API differs. The shared function can still ask for storage through an interface.")
        api(
            name = "shared model",
            definition = "A data class in commonMain is compiled for every target. Keep it free of Android, UIKit, and browser types.",
            signature = "data class Lesson(val id: String, val title: String)",
            example = """

data class Lesson(val id: String, val title: String)

fun matching(lessons: List<Lesson>, query: String): List<Lesson> =
    lessons.filter { it.title.contains(query, ignoreCase = true) }
            """,
        )
        api(
            name = "platform boundary",
            definition = "An interface in common code names the capability. Each platform provides the implementation.",
            signature = "interface ProgressStore { fun load(): Set<String> }",
            example = """

interface ProgressStore {
    fun loadCompleted(): Set<String>
    fun saveCompleted(ids: Set<String>)
}
            """,
        )
        p("Two styles cross the boundary. expect/actual declares a name in common code and implements it in each platform source set. An interface plus injection keeps common code free of expect and lets tests pass a fake. Both are normal. Use expect/actual for a small platform primitive. Use an interface when the implementation is a service you want to replace.")
        note("Do not leak platform types", "If a common function returns android.content.Context, it is no longer common. Convert at the edge, and keep the shared model in ordinary Kotlin types.")
    },
    lesson(
        id = "kmp-sourcesets",
        title = "Source sets",
        track = Track.Multiplatform,
        level = Level.Beginner,
        minutes = 14,
        summary = "commonMain, platform source sets, tests, and the rule that common code cannot see a platform source set.",
    ) {
        p("A source set is a folder of Kotlin that compiles for a chosen set of targets. commonMain compiles for every target in the module. androidMain compiles only for Android. desktopMain compiles only for the desktop JVM target. The default folders live under src.")
        bullets("src/commonMain/kotlin: shared code.", "src/commonTest/kotlin: tests that run on each tested target.", "src/androidMain/kotlin: Android implementations.", "src/desktopMain/kotlin: desktop implementations.", "src/wasmJsMain/kotlin: web implementations.")
        api(
            name = "commonMain",
            definition = "commonMain is the shared production source set. Its dependencies must also be multiplatform, unless a dependency is declared only for a platform source set.",
            signature = "sourceSets { commonMain.dependencies { } }",
            example = """

kotlin {
    sourceSets {
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
        }
    }
}
            """,
        )
        api(
            name = "platform source set",
            definition = "A platform source set can depend on commonMain and on platform libraries. commonMain cannot depend on a platform source set.",
            signature = "val desktopMain by getting",
            example = """

val desktopMain by getting {
    dependencies {
        implementation(compose.desktop.currentOs)
    }
}
            """,
        )
        p("Intermediate source sets, such as iosMain, group targets that share an API. iosArm64Main and iosSimulatorArm64Main can both see iosMain. That avoids copying the same Apple implementation twice.")
        note("Seeing the folders", "In a new project, some source sets appear only after you declare the matching target. Adding wasmJs creates wasmJsMain. The folder name follows the source set name.")
    },
    lesson(
        id = "kmp-targets",
        title = "Targets",
        track = Track.Multiplatform,
        level = Level.Beginner,
        minutes = 14,
        summary = "JVM, Android, Native, JS, and Wasm targets, and what a target produces.",
    ) {
        p("A target is a platform you compile for. Declaring a target tells the compiler which standard library and which output to use. One module can have several targets. Each target compiles the source sets that belong to it.")
        api(
            name = "jvm",
            definition = "A jvm target compiles to JVM bytecode. Desktop Compose apps often use a jvm target named desktop.",
            signature = "jvm(\"desktop\")",
            example = """

kotlin {
    jvm("desktop")
}
            """,
        )
        api(
            name = "androidTarget",
            definition = "androidTarget compiles shared and Android source for an Android library or application, together with the Android Gradle plugin.",
            signature = "androidTarget()",
            example = """

kotlin {
    androidTarget()
}
            """,
        )
        api(
            name = "native and web targets",
            definition = "iosArm64 and the other Apple targets produce Kotlin/Native binaries. js and wasmJs produce browser or Node output.",
            signature = "iosArm64()    wasmJs()",
            example = """

kotlin {
    iosArm64()
    iosSimulatorArm64()
    wasmJs()
}
            """,
        )
        p("You do not need every target on day one. A reader that runs on desktop and the web can declare those two. Adding iOS later means adding the Apple targets and the source sets that implement iOS actuals.")
        note("Host limits", "Kotlin/Native Apple targets are compiled on a Mac. A Windows machine can still write the shared code and build the desktop and web targets.")
    },
    lesson(
        id = "kmp-expect-actual",
        title = "expect and actual",
        track = Track.Multiplatform,
        level = Level.Intermediate,
        minutes = 16,
        summary = "Declaring a platform requirement in common code and fulfilling it in each target.",
    ) {
        p("expect is a promise. Common code says that a function, property, or class exists. actual is the fulfillment. Each platform source set provides the real declaration. The compiler checks that every target has an actual that matches.")
        api(
            name = "expect",
            definition = "An expect declaration has no body. It names the API that common code may call.",
            signature = "expect fun currentTimeMillis(): Long",
            example = """

// commonMain
expect fun platformName(): String
            """,
        )
        api(
            name = "actual",
            definition = "An actual declaration implements the expect declaration for one platform. The signature must match.",
            signature = "actual fun currentTimeMillis(): Long",
            example = """

// desktopMain
actual fun platformName(): String = "Desktop"

// wasmJsMain
actual fun platformName(): String = "Web"
            """,
        )
        p("This reader uses that pattern for storage. Common code declares the store. Desktop writes a file in the home folder. The web build uses browser local storage. The lesson pages do not know which file API ran.")
        bullets("Use expect/actual for a small primitive: clock, file path, device name.", "Keep the expect surface small.", "An actual class must match the expected members.", "If several platforms can share one implementation, put that actual in an intermediate source set.")
        note("expect is not a plugin system", "You cannot add a new platform at runtime. Every target you compile must already have the actual. For a replaceable service in tests, an interface is easier.")
    },
    lesson(
        id = "kmp-gradle",
        title = "Gradle, dependencies, and the shared module",
        track = Track.Multiplatform,
        level = Level.Intermediate,
        minutes = 14,
        summary = "How a multiplatform module is declared, and where a dependency is allowed to live.",
    ) {
        p("The shared module is a Gradle module with the Multiplatform plugin. settings.gradle.kts includes it. The module's build file declares targets, source sets, and dependencies. A library used from commonMain must publish a multiplatform variant.")
        api(
            name = "include",
            definition = "settings.gradle.kts lists the modules. A typical app has a shared module and a platform app module, or one multiplatform app module.",
            signature = "include(\":composeApp\")",
            example = """

rootProject.name = "Android-Dev-Book"
include(":composeApp")
            """,
        )
        api(
            name = "common dependency",
            definition = "A dependency in commonMain is visible to shared code and to every platform source set. It must support the targets you compile.",
            signature = "commonMain.dependencies { implementation(compose.runtime) }",
            example = """

commonMain.dependencies {
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.material3)
}
            """,
        )
        p("A JVM-only library belongs in desktopMain or jvmMain. An Android-only library belongs in androidMain. If you put an Android library in commonMain, the desktop and web compilations fail, or the dependency cannot be resolved.")
        note("Version catalogs", "libs.versions.toml can hold the Kotlin, Compose, and library versions. The module then uses aliases. The catalog does not change the source-set rule.")
    },
    lesson(
        id = "cmp-what",
        title = "What Compose Multiplatform is",
        track = Track.Multiplatform,
        level = Level.Intermediate,
        minutes = 14,
        summary = "Compose UI shared across platforms, and how it sits on Kotlin Multiplatform.",
    ) {
        p("Compose Multiplatform, often called CMP, is Jetpack Compose adapted to run on more than Android. The programming model is the same: composable functions, state, modifiers, and lazy lists. The runtime can draw on desktop, iOS, and the web as well as Android.")
        api(
            name = "shared composable",
            definition = "A composable in commonMain can be shown by every Compose Multiplatform target, as long as it uses common Compose APIs.",
            signature = "@Composable fun LessonTitle(title: String)",
            example = """

@Composable
fun LessonTitle(title: String) {
    Text(title)
}
            """,
        )
        api(
            name = "Compose Multiplatform plugin",
            definition = "The Compose Multiplatform plugin and the Compose compiler plugin enable composables and the compose dependencies.",
            signature = "plugins { id(\"org.jetbrains.compose\") }",
            example = """

plugins {
    kotlin("multiplatform")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}
            """,
        )
        p("CMP does not replace Kotlin Multiplatform. KMP is the compilation and source-set model. CMP is a UI toolkit that uses that model. You can use KMP without CMP. A CMP app is a KMP project that also depends on Compose.")
        note("Same ideas, different host", "Column, remember, and LazyColumn mean the same thing on desktop as on Android. The window, the file picker, and the back gesture are host details.")
    },
    lesson(
        id = "cmp-vs-android",
        title = "Compose Multiplatform and Android Compose",
        track = Track.Multiplatform,
        level = Level.Advanced,
        minutes = 16,
        summary = "What stays the same, which APIs are Android-only, and how to keep a shared screen portable.",
    ) {
        p("Android Compose is Jetpack Compose running in an Android app. Compose Multiplatform includes that Android target and adds other targets. A composable written against androidx.compose and org.jetbrains.compose common APIs can move. A composable that calls LocalContext, AndroidView, or a resource id cannot move unchanged.")
        bullets("State, modifiers, layout, and Material composables are shared ideas.", "Activity, Fragment, ViewModel from AndroidX, and XML resources are Android platform APIs.", "rememberSaveable exists, but the saved-state host differs by platform.", "Navigation libraries exist for multiplatform, and they are not the Android-only artifact.", "Previews and Android Studio tooling are strongest on Android and desktop.")
        api(
            name = "Android-only interop",
            definition = "AndroidView embeds a View in Compose. It is available on Android, not in common desktop or web code.",
            signature = "@Composable fun AndroidView(factory: (Context) -> View)",
            example = """

// Android source set only:
AndroidView(factory = { context -> TextView(context) })
            """,
        )
        api(
            name = "common UI",
            definition = "A shared screen should take state and callbacks, and it should avoid platform types in its signature.",
            signature = "@Composable fun SearchField(query: String, onQuery: (String) -> Unit)",
            example = """

@Composable
fun SearchField(query: String, onQuery: (String) -> Unit) {
    TextField(value = query, onValueChange = onQuery)
}
            """,
        )
        p("The practical split is: shared Compose for the screens, platform source sets for the window, storage, and any API that only one host has. If a product is Android-only, Jetpack Compose is enough. CMP is the choice when the same UI should also run on desktop, iOS, or the web.")
        note("Package names", "Jetpack Compose APIs live in androidx.compose. Compose Multiplatform uses those APIs where it can, and JetBrains artifacts for the multiplatform targets. Follow the project's dependency block rather than mixing random versions.")
    },
    lesson(
        id = "cmp-entry",
        title = "Entry points on each platform",
        track = Track.Multiplatform,
        level = Level.Advanced,
        minutes = 16,
        summary = "How Android, desktop, web, and iOS start a Compose Multiplatform UI.",
    ) {
        p("Shared composables do not start themselves. Each host has an entry point. That entry point creates the window or the activity, then calls the shared App composable.")
        api(
            name = "Android entry",
            definition = "An Android activity calls setContent, the same way a Jetpack Compose app does.",
            signature = "setContent { App() }",
            example = """

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { App() }
    }
}
            """,
        )
        api(
            name = "desktop entry",
            definition = "A desktop Compose app starts a Window from main. This reader does that.",
            signature = "fun main() = application { Window(onCloseRequest) { App() } }",
            example = """

fun main() = application {
    Window(onCloseRequest = ::exitApplication, title = "Java, Kotlin, and Android") {
        App()
    }
}
            """,
        )
        api(
            name = "web entry",
            definition = "A wasmJs or js Compose app attaches the composition to the page, often through a canvas.",
            signature = "ComposeViewport(document.body!!) { App() }",
            example = """

fun main() {
    ComposeViewport(document.body!!) {
        App()
    }
}
            """,
        )
        p("iOS uses a ComposeUIViewController and a UIKit host. The shared App composable can still be the same function. The host code stays in the iOS source set.")
        note("Keep App common", "If App lives in commonMain, every host can call it. Platform stores and window size can be passed in, or provided through expect declarations.")
    },
    lesson(
        id = "cmp-resources",
        title = "Resources and platform APIs",
        track = Track.Multiplatform,
        level = Level.Advanced,
        minutes = 14,
        summary = "Shared strings, images, and fonts, and how a screen asks the platform for a file or a URL.",
    ) {
        p("Android apps read strings and drawables from res. A multiplatform Compose project can use Compose resources, which live in a common resource folder and generate accessors. Platform APIs that are not resources still need expect/actual or a host callback.")
        api(
            name = "Compose resources",
            definition = "A string or drawable in the shared resource folder can be read from common code through a generated resource accessor.",
            signature = "stringResource(Res.string.app_name)",
            example = """

@Composable
fun Title() {
    Text(stringResource(Res.string.app_name))
}
            """,
        )
        api(
            name = "platform file access",
            definition = "Reading a file is not the same on every host. Common code should call a shared store, not java.io.File or a browser API.",
            signature = "interface NoteStore { fun load(): List<Note> }",
            example = """

interface NoteStore {
    fun loadNotes(): List<Note>
}
            """,
        )
        p("Fonts, images, and strings are good shared resources. Opening a camera, requesting a notification permission, or showing a system share sheet is a platform action. The shared screen can show the button. The host performs the action.")
        note("This reader", "The desktop store writes progress and notes under the user's home folder. The web store uses local storage. The lesson UI does not branch on the operating system.")
    },
    lesson(
        id = "kmp-testing",
        title = "Testing shared and platform code",
        track = Track.Multiplatform,
        level = Level.Advanced,
        minutes = 14,
        summary = "commonTest, platform tests, and what to fake at the boundary.",
    ) {
        p("A test in commonTest runs on the targets you execute. A search function or a progress rule should be tested there, with ordinary assertions. A desktop file store should be tested on desktop. Do not require a device to test a pure function.")
        api(
            name = "commonTest",
            definition = "commonTest holds tests for shared code. kotlin.test provides Test and assertions that work on each target.",
            signature = "class SearchTest { @Test fun findsTitle() }",
            example = """

class SearchTest {
    @Test
    fun findsTitle() {
        val hits = matching(listOf(Lesson("compose-state", "State")), "state")
        assertEquals(1, hits.size)
    }
}
            """,
        )
        api(
            name = "fake store",
            definition = "A fake ProgressStore lets a shared test run without the file system or the browser.",
            signature = "class MemoryStore : ProgressStore",
            example = """

class MemoryStore : ProgressStore {
    private var ids = emptySet<String>()
    override fun loadCompleted() = ids
    override fun saveCompleted(ids: Set<String>) { this.ids = ids }
}
            """,
        )
        p("Compose UI tests can run on desktop and Android. A web or iOS UI test has its own host. Start with shared logic tests. Add a UI test for the path a user must be able to complete.")
        note("One rule, one test", "If Android and desktop must save progress the same way, test the rule in commonTest and test each store on its platform. Do not copy the rule test into every source set.")
    },
)
