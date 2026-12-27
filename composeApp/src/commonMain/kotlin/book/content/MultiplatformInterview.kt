package book.content

import book.model.InterviewQuestion
import book.model.InterviewTopic

internal fun multiplatformInterviewQuestions(): List<InterviewQuestion> = listOf(
    q(
        "kmp-what",
        InterviewTopic.Multiplatform,
        "What is Kotlin Multiplatform?",
        """
        Kotlin Multiplatform compiles Kotlin for more than one target. Shared code is written once. Each target still produces its own output: JVM bytecode, an Android artifact, a native binary, or JavaScript and Wasm. The platforms share logic. They are not required to share a UI.

        I use it when the same rules should run on Android, iOS, desktop, or the web: models, search, validation, and clients. I keep platform entry points and platform APIs on the platform.

        KMP is not a single binary that runs everywhere. It is one codebase that the compiler builds for each declared target.
        """,
        "kotlin",
        """
        kotlin {
            jvm("desktop")
            androidTarget()
            iosArm64()
        }
        """,
    ),
    q(
        "kmp-vs-cross",
        InterviewTopic.Multiplatform,
        "How is KMP different from rewriting the app in one UI framework?",
        """
        Some cross-platform tools own the whole UI and hide the platform. KMP lets me choose. I can share only the domain and the data layer, and keep SwiftUI on iOS and Compose on Android. Or I can share Compose UI with Compose Multiplatform.

        That choice matters in an interview. A team with strong native UI skills can share less. A team that wants one UI can share more. KMP does not force either path.

        The cost of sharing UI is that every platform host and every platform API still needs an edge. The cost of sharing only logic is that the UI is written twice.
        """,
        "text",
        """
        Shared logic, native UI:  commonMain rules + SwiftUI + Android Compose
        Shared UI:              commonMain Compose Multiplatform screens
        """,
    ),
    q(
        "kmp-what-to-share",
        InterviewTopic.Multiplatform,
        "What belongs in shared code?",
        """
        Shared code should be code that does not need a platform API. Models, validation, search, mapping, and many network clients fit. A lesson filter is a good shared function.

        I do not put an Android Context, a UIView, or a browser document in common code. Those types pin the code to one platform.

        If a shared feature needs storage, I define a small interface or an expect function. The platform implements it. The rule stays shared. The file API stays local.
        """,
        "kotlin",
        """
        fun matching(lessons: List<Lesson>, query: String): List<Lesson> =
            lessons.filter { it.title.contains(query, ignoreCase = true) }
        """,
    ),
    q(
        "kmp-what-stays-platform",
        InterviewTopic.Multiplatform,
        "What should stay platform-specific?",
        """
        Anything that talks to a platform SDK stays on the platform: notifications, permissions, the camera, widgets, store billing, and the window or activity that starts the app. The shared code can ask for the result. It should not import the SDK.

        UI can go either way. Native UI stays platform-specific. Compose Multiplatform UI can be shared, with platform entry points.

        I also keep secrets and signing on the platform build. Shared code should not assume one store's packaging.
        """,
        "kotlin",
        """
        // androidMain
        actual fun openSettings() {
            context.startActivity(Intent(Settings.ACTION_SETTINGS))
        }
        """,
    ),
    q(
        "kmp-sourceset",
        InterviewTopic.Multiplatform,
        "What is a source set?",
        """
        A source set is a set of Kotlin files that compile for a chosen group of targets. commonMain compiles for every target in the module. desktopMain compiles for the desktop target. A test source set, such as commonTest, holds tests.

        Source sets form a graph. A platform source set can see commonMain. commonMain cannot see desktopMain. That rule is what keeps shared code honest.

        The folder is usually src/<sourceSetName>/kotlin. Adding a target creates the matching source sets.
        """,
        "text",
        """
        src/commonMain/kotlin
        src/commonTest/kotlin
        src/desktopMain/kotlin
        src/wasmJsMain/kotlin
        """,
    ),
    q(
        "kmp-commonmain",
        InterviewTopic.Multiplatform,
        "What can commonMain depend on?",
        """
        commonMain can depend on the Kotlin standard library for multiplatform, and on libraries that publish artifacts for every target I compile. Coroutines core, serialization, and Ktor client are common examples, when the chosen version supports those targets.

        It cannot depend on an Android-only or JVM-only library. If I add that dependency to commonMain, another target fails to resolve it.

        Platform libraries belong in the platform source set. common code then calls an expect declaration or an interface.
        """,
        "kotlin",
        """
        commonMain.dependencies {
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.9.0")
        }
        """,
    ),
    q(
        "kmp-intermediate",
        InterviewTopic.Multiplatform,
        "What is an intermediate source set?",
        """
        An intermediate source set groups targets that share APIs. iosMain can hold code that both iosArm64 and the iOS simulator target compile. appleMain can group iOS and macOS when the API is shared.

        Without an intermediate set, I would copy the same actual into every Apple target. With it, the leaf source sets depend on the shared Apple code.

        The default hierarchy template creates the usual groups. I add a custom group only when the default does not match the project.
        """,
        "kotlin",
        """
        kotlin {
            iosArm64()
            iosSimulatorArm64()
            // iosMain is the shared Apple mobile source set
        }
        """,
    ),
    q(
        "kmp-target",
        InterviewTopic.Multiplatform,
        "What is a Kotlin target?",
        """
        A target is a platform the module compiles for. jvm produces JVM bytecode. androidTarget produces Android output. iosArm64 produces a Kotlin/Native binary for devices. wasmJs produces web output.

        Declaring the target is what makes the compiler include the matching source sets. A folder alone does not create a target.

        I declare only the targets the product ships. Each target adds compile time and requires its actuals and dependencies to exist.
        """,
        "kotlin",
        """
        kotlin {
            jvm("desktop")
            wasmJs()
        }
        """,
    ),
    q(
        "kmp-android-jvm",
        InterviewTopic.Multiplatform,
        "How do an Android target and a JVM target differ?",
        """
        Both can run Kotlin, but they are not the same target. A jvm target uses the JVM standard library and desktop or server APIs. androidTarget uses the Android Gradle plugin, the Android SDK, and Android variants.

        Shared common code can compile to both. A file that imports android.content.Context belongs in androidMain, not in a desktop jvm source set.

        This reader uses a jvm target named desktop and a wasmJs target. It does not need the Android SDK to run the desktop app.
        """,
        "kotlin",
        """
        kotlin {
            jvm("desktop")
            // androidTarget() would also need the Android plugin
        }
        """,
    ),
    q(
        "kmp-native",
        InterviewTopic.Multiplatform,
        "What is Kotlin/Native in a multiplatform project?",
        """
        Kotlin/Native compiles Kotlin to a native binary, without a JVM. iOS, macOS, Linux, and Windows native targets use it. The output can be a framework that an Xcode app links.

        Native code cannot use JVM-only libraries. It also has its own interop with C and Objective-C. Coroutines run, with a dispatcher model that fits the platform.

        Apple targets are compiled on a Mac. I can still write the shared Kotlin on another machine and build the non-Apple targets there.
        """,
        "kotlin",
        """
        kotlin {
            iosArm64 {
                binaries.framework {
                    baseName = "Shared"
                }
            }
        }
        """,
    ),
    q(
        "kmp-wasm",
        InterviewTopic.Multiplatform,
        "What is a wasmJs target?",
        """
        wasmJs compiles Kotlin to WebAssembly for the browser. A Compose Multiplatform web app uses that target, or the older js target, to draw the UI on a page. The shared composables can be the same ones the desktop app uses.

        Browser APIs are not JVM APIs. File storage, for example, uses local storage or another web API in wasmJsMain.

        This reader's web build is a wasmJs executable. The desktop build is a separate jvm target.
        """,
        "kotlin",
        """
        wasmJs {
            browser()
            binaries.executable()
        }
        """,
    ),
    q(
        "kmp-expect-actual",
        InterviewTopic.Multiplatform,
        "What are expect and actual?",
        """
        expect declares an API in common code without an implementation. actual provides that API in a platform source set. Common code calls the expect name. The compiler requires a matching actual for every target.

        I use this for a platform primitive: the current time, a platform name, or a store. The expect surface stays small.

        actual must match the expected signature. If I add a parameter to expect, every actual must change.
        """,
        "kotlin",
        """
        // commonMain
        expect fun platformName(): String

        // desktopMain
        actual fun platformName(): String = "Desktop"
        """,
    ),
    q(
        "kmp-expect-vs-interface",
        InterviewTopic.Multiplatform,
        "When do you use expect/actual instead of an interface?",
        """
        expect/actual is a compile-time binding. Each target has exactly one implementation, and common code can call it as a function or construct the class. It is a good fit for a small platform primitive.

        An interface is a runtime binding. The host or a DI graph supplies the implementation. Tests can pass a fake without compiling a separate actual. I prefer that for a repository or a store with several implementations.

        Both can coexist. The desktop host can construct the real store and pass it into shared UI.
        """,
        "kotlin",
        """
        interface ProgressStore {
            fun loadCompleted(): Set<String>
        }

        class MemoryStore : ProgressStore {
            override fun loadCompleted() = emptySet<String>()
        }
        """,
    ),
    q(
        "kmp-actual-rules",
        InterviewTopic.Multiplatform,
        "What rules must an actual declaration follow?",
        """
        The actual declaration must match the expect declaration: the same kind of declaration, the same name, and a compatible signature. An expect class needs an actual class with the expected members. Default arguments stay on the expect side.

        Every target that compiles the expect declaration needs an actual. If iosMain and desktopMain both compile commonMain, both need the implementation, or an intermediate source set provides one they share.

        I keep actuals thin. The actual calls the platform API and returns a common type.
        """,
        "kotlin",
        """
        expect class Clock {
            fun now(): Long
        }

        actual class Clock {
            actual fun now(): Long = System.currentTimeMillis()
        }
        """,
    ),
    q(
        "kmp-hierarchy",
        InterviewTopic.Multiplatform,
        "What is the default hierarchy template?",
        """
        The default hierarchy template creates the usual source-set groups from the targets I declare. If I declare iOS targets, it creates iosMain. If I declare several native targets, it creates nativeMain. I do not have to wire every dependsOn by hand.

        I still declare the targets and the dependencies. The template only builds the graph.

        I turn it off or customize it when the project has an unusual grouping. Most apps can leave the default on.
        """,
        "kotlin",
        """
        kotlin {
            jvm("desktop")
            iosArm64()
            // the template creates the matching source sets
        }
        """,
    ),
    q(
        "kmp-dependency-scope",
        InterviewTopic.Multiplatform,
        "Where should a platform-only dependency be declared?",
        """
        A dependency that only one platform can use belongs in that platform's source set. compose.desktop.currentOs belongs in desktopMain. An AndroidX library belongs in androidMain.

        If I put it in commonMain, targets that cannot use it fail. The error often looks like a missing variant.

        Shared libraries stay in commonMain, and I check that the library supports every target in the module.
        """,
        "kotlin",
        """
        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
        """,
    ),
    q(
        "kmp-gradle-module",
        InterviewTopic.Multiplatform,
        "How is a multiplatform module declared in Gradle?",
        """
        The module applies the Kotlin Multiplatform plugin. The kotlin block declares targets. The sourceSets block declares dependencies. settings.gradle.kts includes the module.

        An Android target also needs the Android plugin and an android block. A Compose Multiplatform module also applies the Compose plugins.

        I read the plugins first when a project fails to compile. A missing Compose compiler plugin is a common cause of composable errors.
        """,
        "kotlin",
        """
        plugins {
            kotlin("multiplatform")
        }

        kotlin {
            jvm("desktop")
        }
        """,
    ),
    q(
        "kmp-library-vs-app",
        InterviewTopic.Multiplatform,
        "How does a KMP library differ from a KMP app?",
        """
        A library publishes artifacts that another project depends on. It declares the targets consumers need, and it should keep a stable public API in common code. An app produces runnable binaries: a desktop distribution, a web bundle, an Android app, or an iOS framework for a host app.

        An app can use a library. The library should not assume one app's entry point.

        For a library, I am careful about expect APIs. Every consumer target must be able to resolve the actuals.
        """,
        "text",
        """
        Library:  publish shared artifacts for jvm, android, ios
        App:      run desktop, wasmJs, or package Android
        """,
    ),
    q(
        "kmp-ios-ui",
        InterviewTopic.Multiplatform,
        "How can KMP share logic with a native iOS UI?",
        """
        The shared module exposes a framework. Swift calls the Kotlin API. The iOS UI stays in SwiftUI or UIKit. Models and use cases live in commonMain. iOS actuals cover Keychain, files, and other Apple APIs.

        I keep the exported API friendly to Swift: clear names, and types that map well. Flow needs a wrapper or a helper, because Swift does not consume Flow the way Kotlin does.

        This is the path when the product wants a native iOS look and still wants one set of rules.
        """,
        "kotlin",
        """
        // commonMain
        class LessonStore {
            fun title(id: String): String = "Lesson ${'$'}id"
        }
        // Swift: LessonStore().title(id: "compose-state")
        """,
    ),
    q(
        "kmp-cinterop",
        InterviewTopic.Multiplatform,
        "What is cinterop?",
        """
        cinterop is the Kotlin/Native tool that reads a C library and generates Kotlin bindings. I use it when shared or native code must call a C API that has no Kotlin library.

        Objective-C and Swift interop is related: Kotlin/Native can call Objective-C APIs, and Swift can call the Kotlin framework.

        I keep cinterop in the native source sets. Common code should see a Kotlin interface, not the C pointer types.
        """,
        "text",
        """
        native source set -> cinterop bindings -> C library
        commonMain sees a Kotlin API, not the C types
        """,
    ),
    q(
        "kmp-coroutines-native",
        InterviewTopic.Multiplatform,
        "How do coroutines work on Kotlin/Native?",
        """
        kotlinx.coroutines supports Native. I can write suspend functions in commonMain and run them on each target. The old frozen-state rules are gone in the current memory model. Objects can be shared across threads if the code is synchronized correctly.

        Dispatchers still differ. Main is tied to the platform main thread or queue. I do not assume Dispatchers.IO exists on every Native target the way it does on the JVM.

        I keep coroutine APIs in common code and let the host start the scope.
        """,
        "kotlin",
        """
        suspend fun loadTitle(id: String): String =
            withContext(Dispatchers.Default) { "Lesson ${'$'}id" }
        """,
    ),
    q(
        "kmp-ktor",
        InterviewTopic.Multiplatform,
        "How do you share networking in KMP?",
        """
        Ktor client is the usual multiplatform HTTP client. I create the client in common code and add a platform engine in each target: OkHttp or CIO on JVM and Android, Darwin on iOS, and a JS or Wasm engine on the web.

        The request and the JSON mapping stay shared. Serialization turns the body into a data class.

        I still handle platform limits. A browser engine must obey CORS. A mobile app must handle offline errors. Those policies can live in shared code as results, not as platform dialogs.
        """,
        "kotlin",
        """
        val client = HttpClient()
        val lessons: List<Lesson> = client.get("https://example.com/lessons").body()
        """,
    ),
    q(
        "kmp-serialization",
        InterviewTopic.Multiplatform,
        "How do you share serialization?",
        """
        kotlinx.serialization is multiplatform. I mark a data class @Serializable and use Json in commonMain. The same parser can run on Android, desktop, iOS, and the web.

        I keep the serialized model stable. A renamed field needs a SerialName or a migration, because saved files and network payloads still use the old name.

        Platform storage then only writes and reads the string or bytes. The format stays shared.
        """,
        "kotlin",
        """
        @Serializable
        data class Lesson(val id: String, val title: String)

        val lesson = Json.decodeFromString<Lesson>(payload)
        """,
    ),
    q(
        "cmp-what",
        InterviewTopic.Multiplatform,
        "What is Compose Multiplatform?",
        """
        Compose Multiplatform is Jetpack Compose brought to more platforms. I write composables, state, modifiers, and lazy lists in common code. The runtime can draw on Android, desktop, iOS, and the web.

        It sits on Kotlin Multiplatform. KMP compiles the module. CMP is the UI toolkit. I can use KMP without CMP.

        The Android target of CMP is Jetpack Compose. The other targets use the same programming model with a different host.
        """,
        "kotlin",
        """
        @Composable
        fun LessonTitle(title: String) {
            Text(title)
        }
        """,
    ),
    q(
        "cmp-vs-kmp",
        InterviewTopic.Multiplatform,
        "How does Compose Multiplatform relate to Kotlin Multiplatform?",
        """
        Kotlin Multiplatform is the project model: targets, source sets, and shared Kotlin. Compose Multiplatform is a UI library and plugin that uses that model. A CMP app is a KMP project that depends on Compose.

        I can share a KMP module with no Compose at all. I cannot run Compose Multiplatform without a Kotlin target to compile it.

        In a Gradle file, the Multiplatform plugin and the Compose plugin both appear. One without the other is an incomplete CMP setup.
        """,
        "kotlin",
        """
        plugins {
            kotlin("multiplatform")
            id("org.jetbrains.compose")
            id("org.jetbrains.kotlin.plugin.compose")
        }
        """,
    ),
    q(
        "cmp-vs-android-compose",
        InterviewTopic.Multiplatform,
        "How does Compose Multiplatform differ from Android-only Compose?",
        """
        The composable model is the same: @Composable, remember, Modifier, Column, and LazyColumn. The difference is the host and the allowed APIs. Android-only Compose can call Android APIs from the UI module: LocalContext, AndroidView, resource ids, and the activity.

        Common CMP code cannot call those APIs, because desktop and web do not have them. I pass data in, and I put platform calls in platform source sets.

        If the product is Android-only, Jetpack Compose is enough. CMP is for sharing the UI with another target.
        """,
        "kotlin",
        """
        // Common CMP screen: no Context
        @Composable
        fun SearchField(query: String, onQuery: (String) -> Unit) {
            TextField(value = query, onValueChange = onQuery)
        }
        """,
    ),
    q(
        "cmp-common-apis",
        InterviewTopic.Multiplatform,
        "Which Compose APIs can live in common code?",
        """
        Common code can use the Compose runtime, foundation layouts, Material composables, state, effects, and resources that the multiplatform libraries provide. Text, Button, LazyColumn, LaunchedEffect, and MaterialTheme are the everyday set.

        Common code cannot use AndroidView, LocalContext, or an Android permission API. It also cannot assume a mouse, a touch screen, or a back button without a shared abstraction.

        I write the screen against common APIs, then add platform affordances at the host.
        """,
        "kotlin",
        """
        @Composable
        fun LessonList(lessons: List<Lesson>) {
            LazyColumn {
                items(lessons, key = { it.id }) { Text(it.title) }
            }
        }
        """,
    ),
    q(
        "cmp-android-host",
        InterviewTopic.Multiplatform,
        "How does an Android app host Compose Multiplatform UI?",
        """
        The Android entry is the same as Jetpack Compose. An activity calls setContent and invokes the shared App composable. The shared UI lives in commonMain. Android actuals and the activity stay in androidMain.

        I still handle the Android lifecycle. Saving state, permissions, and the back dispatcher are host concerns. The shared screen receives the state it needs.

        If the module also has a desktop target, App should not take an Activity in its signature.
        """,
        "kotlin",
        """
        class MainActivity : ComponentActivity() {
            override fun onCreate(savedInstanceState: Bundle?) {
                super.onCreate(savedInstanceState)
                setContent { App() }
            }
        }
        """,
    ),
    q(
        "cmp-desktop-host",
        InterviewTopic.Multiplatform,
        "How does a desktop Compose app start?",
        """
        Desktop Compose starts from main. application opens the toolkit. Window creates a window and sets the content to the shared App composable. Closing the window exits the application.

        This reader does exactly that. The window title and size are desktop concerns. The lessons, search, and notes UI are shared composables.

        Desktop also has keyboard and mouse input. The same focus and click modifiers work, and I test the shortcuts on the desktop host.
        """,
        "kotlin",
        """
        fun main() = application {
            Window(onCloseRequest = ::exitApplication, title = "Java, Kotlin, and Android") {
                App()
            }
        }
        """,
    ),
    q(
        "cmp-web-host",
        InterviewTopic.Multiplatform,
        "How does Compose Multiplatform run on the web?",
        """
        The web target compiles the shared UI to JavaScript or Wasm. The entry point attaches the composition to the page, often on a canvas. The shared App composable can be the same function the desktop window uses.

        Browser limits still apply. There is no local home-folder file API. Storage uses the browser. Navigation and the address bar are host concerns if the product needs deep links.

        I do not put document or window calls in commonMain. Those stay in the web source set.
        """,
        "kotlin",
        """
        fun main() {
            ComposeViewport(document.body!!) {
                App()
            }
        }
        """,
    ),
    q(
        "cmp-ios-host",
        InterviewTopic.Multiplatform,
        "How does iOS host Compose Multiplatform?",
        """
        iOS uses a UIKit host. ComposeUIViewController wraps the shared composable, and the iOS app presents that controller. The shared App function can stay in commonMain.

        Touch, safe areas, and the iOS back gesture are host details. I check that scrolling and text fields behave on a device, not only on desktop.

        Apple compilation needs a Mac. The shared code can still be reviewed and tested on other targets first.
        """,
        "kotlin",
        """
        fun MainViewController() = ComposeUIViewController { App() }
        """,
    ),
    q(
        "cmp-resources",
        InterviewTopic.Multiplatform,
        "How do Compose Multiplatform resources work?",
        """
        Shared resources live in a common resource folder. The build generates accessors. A composable reads a string or a drawable from common code without an Android R class.

        That replaces the Android-only habit of stringResource(R.string.title) in shared UI. Android resources can still exist in an Android app module. Shared screens should use the multiplatform resources.

        I keep user-facing text in resources when it must be translated. A prototype can start with literals, but a shipped app should not.
        """,
        "kotlin",
        """
        @Composable
        fun Title() {
            Text(stringResource(Res.string.app_name))
        }
        """,
    ),
    q(
        "cmp-platform-composable",
        InterviewTopic.Multiplatform,
        "Can a composable be expect/actual?",
        """
        Yes. I can declare an expect composable in commonMain and provide an actual composable on each platform. That is useful for a control that must use a platform view, such as a map or a video surface.

        I keep the expect signature free of platform types. The actual can use AndroidView or a desktop interop API inside the platform source set.

        If the control can be drawn with common Compose, I do that instead. expect composables are for the cases common UI cannot cover.
        """,
        "kotlin",
        """
        // commonMain
        @Composable
        expect fun PlatformMap(modifier: Modifier = Modifier)

        // androidMain
        @Composable
        actual fun PlatformMap(modifier: Modifier) {
            AndroidView(factory = { MapView(it) }, modifier = modifier)
        }
        """,
    ),
    q(
        "cmp-view-interop",
        InterviewTopic.Multiplatform,
        "Can common Compose Multiplatform code use AndroidView?",
        """
        No. AndroidView is an Android API. It needs a Context and a View. Desktop and web cannot compile it. A shared screen that calls AndroidView is no longer shared.

        If only Android needs the view, the interop belongs in androidMain, often behind an expect composable. If every platform needs a similar control, each platform actual provides its own host.

        During an Android migration I can use AndroidView freely, because that module is Android-only.
        """,
        "kotlin",
        """
        // androidMain only
        AndroidView(factory = { context -> TextView(context) })
        """,
    ),
    q(
        "cmp-navigation",
        InterviewTopic.Multiplatform,
        "How does navigation work in a Compose Multiplatform app?",
        """
        The same ideas apply: a back stack, destinations, and arguments. I can keep a simple pane state, as this reader does, or use a multiplatform navigation library. The Android-only navigation artifact is not the one I put in commonMain.

        Desktop has no system Back button in the phone sense. I provide an on-screen back action and keyboard support. The web host may also sync the route with the address bar.

        I keep destination ids stable, because saved state and tests depend on them.
        """,
        "kotlin",
        """
        var lessonId by remember { mutableStateOf<String?>(null) }
        if (lessonId == null) Contents(onOpen = { lessonId = it })
        else LessonPage(lessonId!!, onBack = { lessonId = null })
        """,
    ),
    q(
        "cmp-theming",
        InterviewTopic.Multiplatform,
        "How does theming work across Compose Multiplatform targets?",
        """
        MaterialTheme and composition locals work in common code. I define the palette once and provide it at the root. Each platform then shows the same colors and type.

        Fonts must be available on each target. A shared font resource is more reliable than assuming a platform font name. Dark theme can follow a user toggle, as this reader does, or the system setting when the host reports it.

        I do not read Android theme XML from common code.
        """,
        "kotlin",
        """
        MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
            App()
        }
        """,
    ),
    q(
        "cmp-dependencies",
        InterviewTopic.Multiplatform,
        "What is the difference between compose.desktop and common Compose dependencies?",
        """
        Common Compose dependencies, such as compose.runtime and compose.material3, go in commonMain. They are the UI APIs shared by every target. compose.desktop.currentOs is the desktop runtime for the current operating system. It belongs in desktopMain.

        The web target has its own host dependency. Android uses the Android Compose artifacts or the multiplatform ones, depending on the project setup.

        Mixing a desktop-only artifact into commonMain breaks the other targets.
        """,
        "kotlin",
        """
        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.material3)
        }
        desktopMain.dependencies {
            implementation(compose.desktop.currentOs)
        }
        """,
    ),
    q(
        "cmp-this-reader",
        InterviewTopic.Multiplatform,
        "How can this reader run without the Android SDK?",
        """
        The project is a Compose Multiplatform app with a desktop JVM target and a wasmJs target. The UI is shared Compose. The desktop entry opens a window. The web entry draws in the browser. Neither path needs an Android activity or the Android SDK.

        Storage is platform-specific. Desktop writes files in the home folder. The web build uses local storage. The lesson code calls the shared store API.

        The book still teaches Android, because the subject includes phone apps. The reader itself is a multiplatform Compose program.
        """,
        "kotlin",
        """
        kotlin {
            jvm("desktop")
            wasmJs()
        }
        """,
    ),
    q(
        "kmp-shared-viewmodel",
        InterviewTopic.Multiplatform,
        "How do you structure a shared screen state holder?",
        """
        Android's ViewModel is not available on every target. In shared code I use a plain state holder class with a coroutine scope, or a multiplatform ViewModel library. The holder exposes state and functions. The composable collects the state.

        The host owns the lifetime. Desktop can keep the holder while the window is open. Android can tie it to a ViewModel. The shared class should not know which host it is.

        I inject the repositories. Tests then pass fakes.
        """,
        "kotlin",
        """
        class SearchModel(private val lessons: List<Lesson>) {
            var query by mutableStateOf("")
                private set
            fun onQuery(value: String) { query = value }
            fun results() = matching(lessons, query)
        }
        """,
    ),
    q(
        "kmp-commontest",
        InterviewTopic.Multiplatform,
        "How do you test common code?",
        """
        Tests for shared rules go in commonTest. I use kotlin.test, which runs on the targets I execute. A search function, a parser, and a progress rule belong there.

        I fake platform boundaries. A memory store replaces the file store. The test does not need a device or a browser.

        I run the tests on at least one target in CI, and on each important target when platform differences can appear.
        """,
        "kotlin",
        """
        class SearchTest {
            @Test
            fun findsTitle() {
                val hits = matching(listOf(Lesson("kmp-what", "What Kotlin Multiplatform is")), "Multiplatform")
                assertEquals(1, hits.size)
            }
        }
        """,
    ),
    q(
        "kmp-platform-test",
        InterviewTopic.Multiplatform,
        "How do you test a platform actual?",
        """
        A platform actual is tested in that platform's test source set. A desktop file store is tested on the JVM. An Android store is tested on Android. The common rule that uses the store is already tested with a fake.

        I do not copy the common rule test into every platform. I test the adapter: does this actual save and load the same values?

        UI tests can run on desktop Compose and on Android. Other hosts have their own runners.
        """,
        "kotlin",
        """
        @Test
        fun desktopStoreRoundTrip() {
            val store = DesktopProgressStore(tempFile)
            store.saveCompleted(setOf("kmp-what"))
            assertEquals(setOf("kmp-what"), store.loadCompleted())
        }
        """,
    ),
    q(
        "cmp-ui-limits",
        InterviewTopic.Multiplatform,
        "What problems appear when sharing Compose UI across platforms?",
        """
        Input differs: touch, mouse, and keyboard. Window size differs. Back navigation differs. Fonts, text selection, and scrolling can feel different. A layout that fits a phone can look sparse on a desktop window, and the reverse is also true.

        Platform APIs are the other problem. A share sheet, a permission dialog, and a file picker need a host implementation.

        I design for the smallest set of assumptions, then add platform layout choices with BoxWithConstraints or a host flag. I test on each shipped target.
        """,
        "kotlin",
        """
        BoxWithConstraints {
            if (maxWidth >= 980.dp) WideReader() else NarrowReader()
        }
        """,
    ),
    q(
        "kmp-permissions",
        InterviewTopic.Multiplatform,
        "How do you handle permissions in a shared UI?",
        """
        Permission APIs are platform APIs. The shared screen can show the button and the explanation. The host requests the permission and returns the result. Common code should see a boolean or a small status, not the Android permission API.

        Desktop and web may not have the same permission model. A camera permission on Android is not the same as a browser prompt. The shared status should describe the capability, not one platform's constant.

        I keep the request in the platform source set or in the host activity.
        """,
        "kotlin",
        """
        interface PermissionHost {
            suspend fun requestCamera(): Boolean
        }
        """,
    ),
    q(
        "kmp-dependency-direction",
        InterviewTopic.Multiplatform,
        "Why can commonMain not depend on androidMain?",
        """
        commonMain is compiled for every target. androidMain exists only for Android. If common code imported an Android class, the desktop and iOS compilations would fail, or they would be lying about being shared.

        Dependencies point toward common code. Platform source sets see commonMain. Tests see the source set they test. The reverse is not allowed.

        When common code needs a platform service, it depends on an expect declaration or an interface that commonMain owns.
        """,
        "text",
        """
        androidMain  ->  commonMain
        desktopMain  ->  commonMain
        commonMain   ->  no platform source set
        """,
    ),
    q(
        "kmp-debug",
        InterviewTopic.Multiplatform,
        "How do you debug a multiplatform project?",
        """
        I first find which target failed. A commonMain compile error is a shared API or dependency problem. A desktop-only error is usually a desktop actual or a JVM library. I compile the failing target, not every target, when I am iterating.

        For runtime bugs, I run the host that shows the bug. Desktop logs are easy. A Native or web bug may not reproduce on the JVM.

        I keep a common test for the shared rule, so a fix is not only a host workaround.
        """,
        "text",
        """
        ./gradlew :composeApp:compileKotlinDesktop
        ./gradlew :composeApp:desktopTest
        """,
    ),
    q(
        "kmp-publish",
        InterviewTopic.Multiplatform,
        "What does publishing a KMP library involve?",
        """
        Publishing produces an artifact for each target, plus metadata that tells Gradle which variant to use. A consumer on Android should resolve the Android variant. A consumer on the JVM should resolve the JVM variant.

        The public API should be common where possible. A platform-only API belongs in a platform artifact or a clearly named source set.

        Version alignment matters. A library built with one Compose or Kotlin version can fail in a consumer that uses another.
        """,
        "text",
        """
        shared library
          -> jvm artifact
          -> android artifact
          -> ios artifact
          -> Gradle metadata
        """,
    ),
    q(
        "cmp-saveable",
        InterviewTopic.Multiplatform,
        "Does rememberSaveable work the same on every Compose Multiplatform target?",
        """
        The API exists in common Compose, but the host decides what survival means. On Android, saved state is tied to the activity or fragment recreation. On desktop, a window close usually ends the process, so saveable state is not a substitute for writing a file. On the web, a refresh is closer to process death unless the host stores the value.

        I use rememberSaveable for small UI state that should survive a recreation the host supports. I use a store for progress and notes that must survive a restart.

        This reader writes progress and notes through a platform store for that reason.
        """,
        "kotlin",
        """
        var query by rememberSaveable { mutableStateOf("") }
        // Durable progress still goes through ProgressStore.
        """,
    ),
    q(
        "kmp-coroutines-dispatcher",
        InterviewTopic.Multiplatform,
        "Which dispatchers are safe to use in common code?",
        """
        Dispatchers.Default and Dispatchers.Main are the usual common choices. Default is for CPU work. Main is for UI. Dispatchers.IO is available on the JVM and Android, and I do not rely on it in common code unless the library guarantees it for every target.

        For blocking file or network work on a target that has IO, I can switch in the actual implementation. The common suspend function can stay on Default or on the caller.

        The host must have a Main dispatcher. A desktop Compose app and an Android app provide one. A plain unit test may need a test dispatcher.
        """,
        "kotlin",
        """
        suspend fun load(): Lesson = withContext(Dispatchers.Default) {
            repository.read()
        }
        """,
    ),
    q(
        "cmp-desktop-vs-android-ui",
        InterviewTopic.Multiplatform,
        "What UI details change between desktop and Android Compose?",
        """
        Desktop windows resize freely, so a wide layout can show a contents column beside the lesson. A phone is narrow, so the same app may hide that column behind a menu. Hover, right click, and keyboard shortcuts matter more on desktop. Touch targets and the system Back button matter more on Android.

        Scrollbars, text selection, and window focus also differ. I use the same composables and adjust layout from the available width.

        This reader switches to a narrow contents menu below a width threshold for that reason.
        """,
        "kotlin",
        """
        val wide = maxWidth >= 980.dp
        if (wide) ContentsColumn() else MenuButton()
        """,
    ),
    q(
        "kmp-expect-class",
        InterviewTopic.Multiplatform,
        "What can be declared with expect?",
        """
        I can expect a function, a property, a class, an object, an interface, and an annotation. The actual must be the same kind of declaration. An expect class can have members that are also marked, or members with a common body if the class is set up for that.

        I keep expected classes small. A large expected class with many platform members becomes hard to implement on every target.

        For a service with behavior I want to fake, I still prefer an interface in common code.
        """,
        "kotlin",
        """
        expect object Platform {
            val name: String
        }

        actual object Platform {
            actual val name: String = "Desktop"
        }
        """,
    ),
    q(
        "cmp-material",
        InterviewTopic.Multiplatform,
        "Can Compose Multiplatform use Material 3?",
        """
        Yes. Material 3 composables such as Button, TextField, and Scaffold are available to common Compose Multiplatform code. I add the Material 3 dependency to commonMain and wrap the app in MaterialTheme.

        The look is shared. Platform chrome is not. An Android status bar and a desktop window title are host details.

        This reader uses Material 3 pieces such as HorizontalDivider, and it also uses its own book colors and fonts.
        """,
        "kotlin",
        """
        MaterialTheme {
            Button(onClick = onOpen) {
                Text("Open lesson")
            }
        }
        """,
    ),
)
