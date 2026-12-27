package book.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import book.content.interviewQuestions
import book.content.interviewQuestionsFor
import book.content.interviewShortAnswer
import book.content.lessonFrame
import kotlinx.coroutines.delay
import book.model.Block
import book.model.Book
import book.model.InterviewQuestion
import book.model.InterviewTopic
import book.model.Lesson
import book.model.Level
import book.model.Note
import book.model.search

private enum class Pane { Home, Contents, Search, Lesson, Notes, Interview }

@Composable
fun Reader(
    book: Book,
    lessonId: String?,
    lastLessonId: String?,
    completed: Set<String>,
    notes: List<Note>,
    dark: Boolean,
    onOpenLesson: (String?) -> Unit,
    onToggleComplete: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onAddNote: (String, String?) -> Unit,
    onUpdateNote: (String, String) -> Unit,
    onDeleteNote: (String) -> Unit,
) {
    val colors = LocalBookColors.current
    val reducedMotion = rememberReducedMotion()
    var pane by remember { mutableStateOf(Pane.Home) }
    var query by remember { mutableStateOf("") }
    var contentsOpen by remember { mutableStateOf(false) }
    var expandedChapterIds by remember { mutableStateOf(emptySet<String>()) }
    var interviewMenuOpen by remember { mutableStateOf(false) }
    var interviewTopic by remember { mutableStateOf<InterviewTopic?>(null) }
    var interviewFocusId by remember { mutableStateOf<String?>(null) }
    var interviewExpandedIds by remember { mutableStateOf(emptySet<String>()) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(lessonId) {
        if (lessonId != null) pane = Pane.Lesson
        val openId = lessonId?.let { book.chapterOf(it)?.id } ?: return@LaunchedEffect
        if (openId !in expandedChapterIds) expandedChapterIds = expandedChapterIds + openId
    }

    LaunchedEffect(pane, lessonId, interviewTopic) {
        if (pane != Pane.Search && pane != Pane.Notes) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    fun openHome() {
        pane = Pane.Home
        contentsOpen = false
        onOpenLesson(null)
    }

    fun openLesson(id: String) {
        pane = Pane.Lesson
        contentsOpen = false
        onOpenLesson(id)
    }

    fun openInterview(topic: InterviewTopic?, questionId: String? = null) {
        interviewMenuOpen = true
        interviewTopic = topic
        pane = Pane.Interview
        contentsOpen = false
        if (topic != null) {
            interviewFocusId = questionId
            interviewExpandedIds = if (questionId != null) setOf(questionId) else emptySet()
        } else {
            interviewFocusId = null
            interviewExpandedIds = emptySet()
        }
    }

    fun neighborLesson(delta: Int): String? {
        val current = lessonId ?: return null
        val index = book.indexOf(current)
        if (index < 0) return null
        return book.lessons.getOrNull(index + delta)?.id
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(colors.paper)
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val typing = pane == Pane.Search || pane == Pane.Notes
                when {
                    event.key == Key.Escape -> {
                        openHome()
                        true
                    }
                    event.key == Key.Slash && !typing -> {
                        pane = Pane.Search
                        contentsOpen = false
                        true
                    }
                    event.isCtrlPressed && event.key == Key.F -> {
                        pane = Pane.Search
                        contentsOpen = false
                        true
                    }
                    typing -> false
                    pane == Pane.Lesson && (event.key == Key.DirectionRight || event.key == Key.N) -> {
                        neighborLesson(1)?.let { openLesson(it) }
                        true
                    }
                    pane == Pane.Lesson && (event.key == Key.DirectionLeft || event.key == Key.P) -> {
                        neighborLesson(-1)?.let { openLesson(it) }
                        true
                    }
                    pane == Pane.Lesson && event.key == Key.M -> {
                        lessonId?.let(onToggleComplete)
                        true
                    }
                    else -> false
                }
            },
    ) {
        val wide = maxWidth >= 980.dp
        val compact = maxWidth < 720.dp
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                ContentsColumn(
                    book = book,
                    selectedId = lessonId,
                    completed = completed,
                    expandedChapterIds = expandedChapterIds,
                    onToggleChapter = { id ->
                        expandedChapterIds = if (id in expandedChapterIds) {
                            expandedChapterIds - id
                        } else {
                            expandedChapterIds + id
                        }
                    },
                    modifier = Modifier.width(320.dp).fillMaxHeight(),
                    onHome = { openHome() },
                    onNotes = {
                        pane = Pane.Notes
                        contentsOpen = false
                    },
                    notesSelected = pane == Pane.Notes,
                    interviewMenuOpen = interviewMenuOpen,
                    interviewTopic = if (pane == Pane.Interview) interviewTopic else null,
                    onToggleInterviewMenu = { interviewMenuOpen = !interviewMenuOpen },
                    onOpenInterview = { topic -> openInterview(topic) },
                    onOpen = { id -> openLesson(id) },
                    reducedMotion = reducedMotion,
                )
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                TopBar(
                    title = book.title,
                    dark = dark,
                    compact = compact,
                    showMenu = !wide,
                    onMenu = { contentsOpen = !contentsOpen },
                    onHome = { openHome() },
                    onContents = {
                        pane = Pane.Contents
                        contentsOpen = false
                    },
                    onSearch = {
                        pane = Pane.Search
                        contentsOpen = false
                    },
                    onNotes = {
                        pane = Pane.Notes
                        contentsOpen = false
                    },
                    onInterview = { openInterview(null) },
                    onToggleTheme = onToggleTheme,
                )
                if (!wide && contentsOpen) {
                    ContentsColumn(
                        book = book,
                        selectedId = lessonId,
                        completed = completed,
                        expandedChapterIds = expandedChapterIds,
                        onToggleChapter = { id ->
                            expandedChapterIds = if (id in expandedChapterIds) {
                                expandedChapterIds - id
                            } else {
                                expandedChapterIds + id
                            }
                        },
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        onHome = { openHome() },
                        onNotes = {
                            pane = Pane.Notes
                            contentsOpen = false
                        },
                        notesSelected = pane == Pane.Notes,
                        interviewMenuOpen = interviewMenuOpen,
                        interviewTopic = if (pane == Pane.Interview) interviewTopic else null,
                        onToggleInterviewMenu = { interviewMenuOpen = !interviewMenuOpen },
                        onOpenInterview = { topic -> openInterview(topic) },
                        onOpen = { id -> openLesson(id) },
                        reducedMotion = reducedMotion,
                    )
                } else {
                    val pageKey = when (pane) {
                        Pane.Lesson -> "lesson-${lessonId.orEmpty()}"
                        Pane.Interview -> "interview-${interviewTopic?.name.orEmpty()}"
                        else -> pane.name
                    }
                    Crossfade(
                        targetState = pageKey,
                        animationSpec = if (reducedMotion) snap() else tween(140),
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        label = "page",
                    ) {
                        when (pane) {
                            Pane.Home -> HomePane(
                                book = book,
                                completed = completed,
                                lastLessonId = lastLessonId,
                                onOpen = { id -> openLesson(id) },
                                onContents = { pane = Pane.Contents },
                                onInterview = { openInterview(null) },
                                onInterviewTopic = { topic -> openInterview(topic) },
                            )
                            Pane.Contents -> ContentsPane(
                                book = book,
                                completed = completed,
                                selectedId = lessonId ?: lastLessonId,
                                reducedMotion = reducedMotion,
                                onOpen = { id -> openLesson(id) },
                            )
                            Pane.Search -> SearchPane(
                                book = book,
                                query = query,
                                onQuery = { query = it },
                                onOpen = { id -> openLesson(id) },
                                onOpenInterview = { topic, questionId -> openInterview(topic, questionId) },
                            )
                            Pane.Notes -> NotesPane(
                                book = book,
                                notes = notes,
                                lessonId = lessonId ?: lastLessonId,
                                onAdd = onAddNote,
                                onUpdate = onUpdateNote,
                                onDelete = onDeleteNote,
                            )
                            Pane.Interview -> {
                                val topic = interviewTopic
                                if (topic == null) {
                                    InterviewHubPane(
                                        onOpenTopic = { openInterview(it) },
                                    )
                                } else {
                                    InterviewPane(
                                        topic = topic,
                                        questions = interviewQuestionsFor(topic),
                                        expandedIds = interviewExpandedIds,
                                        focusId = interviewFocusId,
                                        reducedMotion = reducedMotion,
                                        onExpandedIds = { interviewExpandedIds = it },
                                    )
                                }
                            }
                            Pane.Lesson -> {
                                val lesson = lessonId?.let { book.lesson(it) }
                                if (lesson == null) {
                                    HomePane(
                                        book = book,
                                        completed = completed,
                                        lastLessonId = lastLessonId,
                                        onOpen = { id -> openLesson(id) },
                                        onContents = { pane = Pane.Contents },
                                        onInterview = { openInterview(null) },
                                        onInterviewTopic = { openInterview(it) },
                                    )
                                } else {
                                    LessonPane(
                                        book = book,
                                        lesson = lesson,
                                        done = lesson.id in completed,
                                        onToggleComplete = { onToggleComplete(lesson.id) },
                                        onOpen = { id -> openLesson(id) },
                                        onNotes = { pane = Pane.Notes },
                                        onAddNote = onAddNote,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(
    title: String,
    dark: Boolean,
    compact: Boolean,
    showMenu: Boolean,
    onMenu: () -> Unit,
    onHome: () -> Unit,
    onContents: () -> Unit,
    onSearch: () -> Unit,
    onNotes: () -> Unit,
    onInterview: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Row(
        Modifier.fillMaxWidth().background(colors.paperRaised).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (showMenu) {
            BarButton("Menu", onMenu)
        }
        Text(
            title,
            modifier = Modifier.weight(1f).clickable(onClick = onHome).padding(vertical = 8.dp),
            style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink),
        )
        if (!compact) {
            BarButton("Contents", onContents)
        }
        BarButton(if (compact) "Prep" else "Interview", onInterview)
        BarButton("Search", onSearch)
        BarButton("Notes", onNotes)
        BarButton(if (dark) "Light" else "Dark", onToggleTheme)
    }
    HorizontalDivider(color = colors.rule)
}

@Composable
private fun BarButton(label: String, onClick: () -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .border(1.dp, colors.rule, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.ink),
        )
    }
}

@Composable
private fun ContentsColumn(
    book: Book,
    selectedId: String?,
    completed: Set<String>,
    modifier: Modifier,
    expandedChapterIds: Set<String>,
    onToggleChapter: (String) -> Unit,
    onHome: () -> Unit,
    onNotes: () -> Unit,
    notesSelected: Boolean,
    interviewMenuOpen: Boolean,
    interviewTopic: InterviewTopic?,
    onToggleInterviewMenu: () -> Unit,
    onOpenInterview: (InterviewTopic) -> Unit,
    onOpen: (String) -> Unit,
    reducedMotion: Boolean,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val done = book.lessons.count { it.id in completed }
    val listState = rememberLazyListState()
    val selectedBringIntoView = remember { BringIntoViewRequester() }

    LaunchedEffect(selectedId, expandedChapterIds, reducedMotion) {
        if (selectedId == null) return@LaunchedEffect
        val chapterId = book.chapterOf(selectedId)?.id ?: return@LaunchedEffect
        if (chapterId !in expandedChapterIds) return@LaunchedEffect
        val selectedIndex = contentsIndex(book, selectedId) ?: return@LaunchedEffect
        listState.scrollToItem(selectedIndex)
        if (!reducedMotion) delay(180)
        runCatching { selectedBringIntoView.bringIntoView() }
        if (!reducedMotion) delay(80)
        runCatching { selectedBringIntoView.bringIntoView() }
    }

    Column(modifier.background(colors.sidebar).padding(16.dp)) {
        Text(
            "CONTENTS",
            style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.4.sp, color = colors.accent),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            "$done of ${book.lessons.size} lessons read",
            style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
        )
        Spacer(Modifier.height(8.dp))
        ProgressBar(done, book.lessons.size)
        Spacer(Modifier.height(12.dp))
        SidebarLink("Front matter", selected = false, italic = true, onClick = onHome)
        SidebarLink("Notes", selected = notesSelected, italic = true, onClick = onNotes)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onToggleInterviewMenu)
                .defaultMinSize(minHeight = 40.dp)
                .padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (interviewMenuOpen) "▾" else "▸",
                modifier = Modifier.width(18.dp),
                style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = colors.accent),
            )
            Text(
                "Interview preparation",
                modifier = Modifier.weight(1f),
                style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.1.sp, color = colors.accent),
            )
        }
        AnimatedVisibility(
            visible = interviewMenuOpen,
            enter = if (reducedMotion) fadeIn(snap()) else fadeIn(tween(120)) + expandVertically(tween(120)),
            exit = if (reducedMotion) fadeOut(snap()) else fadeOut(tween(90)) + shrinkVertically(tween(90)),
        ) {
            Column {
                InterviewTopic.entries.forEach { topic ->
                    val count = interviewQuestionsFor(topic).size
                    SidebarLink(
                        label = "${topic.label}  ·  $count",
                        selected = interviewTopic == topic,
                        italic = false,
                        onClick = { onOpenInterview(topic) },
                    )
                }
            }
        }
        LazyColumn(Modifier.weight(1f), state = listState) {
            book.chapters.forEach { chapter ->
                val open = chapter.id in expandedChapterIds
                item(key = "ch-${chapter.id}") {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { onToggleChapter(chapter.id) }
                                .defaultMinSize(minHeight = 40.dp)
                                .padding(top = 8.dp, bottom = 6.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                if (open) "▾" else "▸",
                                modifier = Modifier.width(18.dp),
                                style = TextStyle(
                                    fontFamily = fonts.sans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.accent,
                                ),
                            )
                            Text(
                                chapter.title.uppercase(),
                                modifier = Modifier.weight(1f),
                                style = TextStyle(
                                    fontFamily = fonts.sans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    letterSpacing = 1.1.sp,
                                    color = colors.accent,
                                ),
                            )
                        }
                        AnimatedVisibility(
                            visible = open,
                            enter = if (reducedMotion) fadeIn(snap()) else fadeIn(tween(120)) + expandVertically(tween(120)),
                            exit = if (reducedMotion) fadeOut(snap()) else fadeOut(tween(90)) + shrinkVertically(tween(90)),
                        ) {
                            Column {
                                chapter.lessons.forEach { lesson ->
                                    val selected = lesson.id == selectedId
                                    val mark = if (lesson.id in completed) "✓  " else ""
                                    Text(
                                        mark + lesson.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .then(if (selected) Modifier.bringIntoViewRequester(selectedBringIntoView) else Modifier)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(if (selected) colors.selected else colors.sidebar)
                                            .clickable { onOpen(lesson.id) }
                                            .defaultMinSize(minHeight = 40.dp)
                                            .padding(horizontal = 8.dp, vertical = 8.dp),
                                        style = TextStyle(
                                            fontFamily = fonts.serif,
                                            fontSize = 14.sp,
                                            lineHeight = 20.sp,
                                            color = colors.ink,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                        ),
                                        softWrap = true,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SidebarLink(label: String, selected: Boolean, italic: Boolean, onClick: () -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Text(
        label,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) colors.selected else colors.sidebar)
            .clickable(onClick = onClick)
            .defaultMinSize(minHeight = 40.dp)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        style = TextStyle(
            fontFamily = fonts.serif,
            fontStyle = if (italic) FontStyle.Italic else FontStyle.Normal,
            fontSize = 15.sp,
            color = colors.ink,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        ),
    )
}

private fun contentsIndex(book: Book, selectedId: String?): Int? {
    if (selectedId == null) return null
    return book.chapters.indexOfFirst { chapter -> chapter.lessons.any { it.id == selectedId } }.takeIf { it >= 0 }
}

@Composable
private fun ProgressBar(done: Int, total: Int) {
    val colors = LocalBookColors.current
    val fraction = if (total == 0) 0f else done.toFloat() / total.toFloat()
    Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(colors.rule)) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(colors.accent))
    }
}

@Composable
private fun HomePane(
    book: Book,
    completed: Set<String>,
    lastLessonId: String?,
    onOpen: (String) -> Unit,
    onContents: () -> Unit,
    onInterview: () -> Unit,
    onInterviewTopic: (InterviewTopic) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val scroll = rememberScrollState()
    val resume = lastLessonId?.let { book.lesson(it) }
    val start = resume ?: book.lessons.firstOrNull()
    Column(
        Modifier.fillMaxSize().verticalScroll(scroll).padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxWidth()) {
            Text("A READER", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp, color = colors.accent))
            Spacer(Modifier.height(10.dp))
            Text(book.title, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 42.sp, lineHeight = 50.sp, color = colors.ink))
            Spacer(Modifier.height(8.dp))
            Text(book.subtitle, style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 20.sp, lineHeight = 30.sp, color = colors.inkMuted))
            Spacer(Modifier.height(8.dp))
            Text(book.authorLine, style = TextStyle(fontFamily = fonts.sans, fontSize = 14.sp, color = colors.inkMuted))
            Spacer(Modifier.height(18.dp))
            Text(
                "Read the lessons in order, or jump to a topic. The path runs from Java through Kotlin, Android, Jetpack Compose, CMP/KMP, dependency injection, and architecture. Interview preparation is here when you need a last review.",
                style = TextStyle(fontFamily = fonts.serif, fontSize = 18.sp, lineHeight = 30.sp, color = colors.ink),
            )
            Spacer(Modifier.height(20.dp))
            ProgressBar(book.lessons.count { it.id in completed }, book.lessons.size)
            Spacer(Modifier.height(8.dp))
            Text(
                "${book.lessons.count { it.id in completed }} of ${book.lessons.size} lessons marked read",
                style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
            )
            Spacer(Modifier.height(22.dp))
            Text("Start here", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = colors.ink))
            Spacer(Modifier.height(10.dp))
            if (start != null) {
                HomeAction(
                    title = if (resume != null) "Continue learning" else "Begin reading",
                    detail = if (resume != null) resume.title else start.title,
                    primary = true,
                    onClick = { onOpen(start.id) },
                )
            }
            Spacer(Modifier.height(10.dp))
            HomeAction(
                title = "Browse topics",
                detail = "${book.chapters.size} parts, from the first program to architecture",
                primary = false,
                onClick = onContents,
            )
            Spacer(Modifier.height(10.dp))
            HomeAction(
                title = "Interview prep",
                detail = "${interviewQuestions.size} questions across five topics",
                primary = false,
                onClick = onInterview,
            )
            Spacer(Modifier.height(28.dp))
            Text("How the path is arranged", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = colors.ink))
            Spacer(Modifier.height(8.dp))
            Level.entries.forEach { level ->
                val count = book.lessons.count { it.level == level }
                Text(
                    "${level.label}  ·  $count lessons",
                    style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.accent),
                    modifier = Modifier.padding(top = 10.dp),
                )
                Text(
                    levelBlurb(level),
                    style = TextStyle(fontFamily = fonts.serif, fontSize = 16.sp, lineHeight = 26.sp, color = colors.ink),
                )
            }
            Spacer(Modifier.height(24.dp))
            Text("Parts", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = colors.ink))
            book.chapters.forEach { chapter ->
                val first = chapter.lessons.firstOrNull() ?: return@forEach
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpen(first.id) }
                        .padding(vertical = 8.dp),
                ) {
                    Text(chapter.title, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink))
                    Text(
                        "${chapter.lessons.size} lessons  ·  ${chapter.lessons.first().level.label} to ${chapter.lessons.last().level.label}",
                        style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("Interview topics", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = colors.ink))
            InterviewTopic.entries.forEach { topic ->
                Spacer(Modifier.height(8.dp))
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onInterviewTopic(topic) }
                        .padding(vertical = 8.dp),
                ) {
                    Text(topic.label, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink))
                    Text(
                        "${interviewQuestionsFor(topic).size} questions",
                        style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
                    )
                }
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

@Composable
private fun HomeAction(title: String, detail: String, primary: Boolean, onClick: () -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (primary) colors.accent else colors.paperRaised)
            .border(1.dp, if (primary) colors.accent else colors.rule, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(
            title,
            style = TextStyle(
                fontFamily = fonts.sans,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = if (primary) colors.paperRaised else colors.ink,
            ),
        )
        Spacer(Modifier.height(4.dp))
        Text(
            detail,
            style = TextStyle(
                fontFamily = fonts.serif,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = if (primary) colors.paperRaised else colors.inkMuted,
            ),
        )
    }
}

private fun levelBlurb(level: Level): String = when (level) {
    Level.Beginner -> "Syntax, types, control flow, methods, the first Android screen, and the first Compose and multiplatform pages. Read these before anything else."
    Level.Intermediate -> "Objects, collections, null safety, Compose state, navigation, storage, and the everyday APIs of an app."
    Level.Advanced -> "Streams, concurrency, coroutines, Flow, Compose testing, shared multiplatform code, background work, injection, and architecture choices."
}

@Composable
private fun ContentsPane(
    book: Book,
    completed: Set<String>,
    selectedId: String?,
    reducedMotion: Boolean,
    onOpen: (String) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val listState = rememberLazyListState()
    LaunchedEffect(selectedId, reducedMotion) {
        val index = contentsPaneIndex(book, selectedId) ?: return@LaunchedEffect
        if (reducedMotion) listState.scrollToItem(index) else listState.animateScrollToItem(index)
    }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp), state = listState) {
        item {
            Column(Modifier.widthIn(max = 760.dp)) {
                Text("Table of contents", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 34.sp, color = colors.ink))
                Spacer(Modifier.height(6.dp))
                Text(
                    "Beginner lessons come first inside each part. Jump anywhere; the path lessons say what to read next.",
                    style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 16.sp, color = colors.inkMuted),
                )
                Spacer(Modifier.height(16.dp))
            }
        }
        book.chapters.forEach { chapter ->
            item(key = "toc-${chapter.id}") {
                Text(
                    chapter.title,
                    modifier = Modifier.padding(top = 18.dp, bottom = 6.dp).widthIn(max = 760.dp),
                    style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp, color = colors.accent),
                )
            }
            items(chapter.lessons, key = { "toc-${it.id}" }) { lesson ->
                val selected = lesson.id == selectedId
                Row(
                    Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(if (selected) colors.selected else colors.paper)
                        .clickable { onOpen(lesson.id) }
                        .defaultMinSize(minHeight = 48.dp)
                        .padding(vertical = 10.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            (if (lesson.id in completed) "✓  " else "") + lesson.title,
                            style = TextStyle(
                                fontFamily = fonts.serif,
                                fontSize = 18.sp,
                                color = colors.ink,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                            ),
                        )
                        Text(lesson.summary, style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 14.sp, color = colors.inkMuted))
                    }
                    Text(
                        "${lesson.level.label} · ${lesson.minutes} min",
                        style = TextStyle(fontFamily = fonts.sans, fontSize = 12.sp, color = colors.inkMuted),
                    )
                }
                HorizontalDivider(color = colors.rule)
            }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
}

private fun contentsPaneIndex(book: Book, selectedId: String?): Int? {
    if (selectedId == null) return null
    var index = 1
    book.chapters.forEach { chapter ->
        index += 1
        chapter.lessons.forEach { lesson ->
            if (lesson.id == selectedId) return index
            index += 1
        }
    }
    return null
}

@Composable
private fun InterviewHubPane(onOpenTopic: (InterviewTopic) -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 24.dp),
    ) {
        Column(Modifier.widthIn(max = 760.dp)) {
            Text(
                "Interview preparation",
                style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, color = colors.accent),
            )
            Spacer(Modifier.height(8.dp))
            Text("Last-minute review", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = colors.ink))
            Spacer(Modifier.height(8.dp))
            Text(
                "Pick a topic. Every question is on the page. Open one with the arrow when you want the answer.",
                style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 16.sp, lineHeight = 24.sp, color = colors.inkMuted),
            )
            Spacer(Modifier.height(18.dp))
            InterviewTopic.entries.forEach { topic ->
                HomeAction(
                    title = topic.label,
                    detail = "${interviewQuestionsFor(topic).size} questions",
                    primary = false,
                    onClick = { onOpenTopic(topic) },
                )
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun InterviewPane(
    topic: InterviewTopic,
    questions: List<InterviewQuestion>,
    expandedIds: Set<String>,
    focusId: String?,
    reducedMotion: Boolean,
    onExpandedIds: (Set<String>) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val listState = remember(topic) { LazyListState() }

    LaunchedEffect(topic, focusId, questions) {
        val target = focusId?.let { id -> questions.indexOfFirst { it.id == id } }?.takeIf { it >= 0 } ?: return@LaunchedEffect
        if (reducedMotion) listState.scrollToItem(target + 1) else listState.animateScrollToItem(target + 1)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp),
        state = listState,
    ) {
        item(key = "interview-header") {
            Column(Modifier.widthIn(max = 760.dp).padding(bottom = 12.dp)) {
                Text(
                    "Interview preparation",
                    style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.2.sp, color = colors.accent),
                )
                Spacer(Modifier.height(8.dp))
                Text(topic.label, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = colors.ink))
                Spacer(Modifier.height(6.dp))
                Text(
                    "${questions.size} questions. Open any question with its arrow.",
                    style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 16.sp, color = colors.inkMuted),
                )
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BarButton("Expand all") { onExpandedIds(questions.map { it.id }.toSet()) }
                    BarButton("Collapse all") { onExpandedIds(emptySet()) }
                }
            }
        }
        itemsIndexed(questions, key = { _, question -> question.id }) { questionIndex, question ->
            val open = question.id in expandedIds
            Column(
                Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (open) colors.selected else colors.paper)
                        .clickable {
                            onExpandedIds(if (open) expandedIds - question.id else expandedIds + question.id)
                        }
                        .defaultMinSize(minHeight = 52.dp)
                        .padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        if (open) "▴" else "▾",
                        modifier = Modifier.width(28.dp).padding(top = 2.dp),
                        style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.accent),
                    )
                    Text(
                        "${questionIndex + 1}.  ${question.question}",
                        modifier = Modifier.weight(1f),
                        style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 26.sp, color = colors.ink),
                    )
                }
                AnimatedVisibility(
                    visible = open,
                    enter = if (reducedMotion) fadeIn(snap()) else fadeIn(tween(140)) + expandVertically(tween(140)),
                    exit = if (reducedMotion) fadeOut(snap()) else fadeOut(tween(90)) + shrinkVertically(tween(90)),
                ) {
                    Column(
                        Modifier
                            .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(colors.paperRaised)
                            .border(1.dp, colors.rule, RoundedCornerShape(8.dp))
                            .padding(16.dp),
                    ) {
                        InterviewAnswerBody(question)
                    }
                }
                HorizontalDivider(color = colors.rule)
            }
        }
        item { Spacer(Modifier.height(32.dp)) }
    }
}

@Composable
private fun NotesPane(
    book: Book,
    notes: List<Note>,
    lessonId: String?,
    onAdd: (String, String?) -> Unit,
    onUpdate: (String, String) -> Unit,
    onDelete: (String) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    var draft by remember { mutableStateOf("") }
    var editingId by remember { mutableStateOf<String?>(null) }
    var editingText by remember { mutableStateOf("") }
    var emptyAttempt by remember { mutableStateOf(false) }
    val lessonTitle = lessonId?.let { book.lesson(it)?.title }

    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text("Notes", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = colors.ink))
        Spacer(Modifier.height(8.dp))
        Text(
            "One place for keypoints from any lesson. These notes stay on this machine and come back when you reopen the reader.",
            style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 16.sp, lineHeight = 24.sp, color = colors.inkMuted),
        )
        if (lessonTitle != null) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Current lesson: $lessonTitle",
                style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.accent),
            )
        }
        Spacer(Modifier.height(16.dp))
        NoteField(
            value = draft,
            onValue = {
                draft = it
                emptyAttempt = false
            },
            placeholder = "Write a note or keypoint",
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (lessonId != null) {
                PrimaryButton("Save for this lesson") {
                    if (draft.trim().isEmpty()) {
                        emptyAttempt = true
                    } else {
                        onAdd(draft, lessonId)
                        draft = ""
                        emptyAttempt = false
                    }
                }
            }
            BarButton("Add shared note") {
                if (draft.trim().isEmpty()) {
                    emptyAttempt = true
                } else {
                    onAdd(draft, null)
                    draft = ""
                    emptyAttempt = false
                }
            }
        }
        if (emptyAttempt) {
            Spacer(Modifier.height(8.dp))
            Text("Write a note before adding it.", style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.accent))
        }
        Spacer(Modifier.height(18.dp))
        if (notes.isEmpty()) {
            Text(
                "No notes yet.",
                style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
            )
        } else {
            LazyColumn(Modifier.weight(1f).widthIn(max = 720.dp)) {
                items(notes, key = { it.id }) { note ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                        if (editingId == note.id) {
                            NoteField(
                                value = editingText,
                                onValue = { editingText = it },
                                placeholder = "Edit this note",
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BarButton("Save") {
                                    onUpdate(note.id, editingText)
                                    editingId = null
                                    editingText = ""
                                }
                                BarButton("Cancel") {
                                    editingId = null
                                    editingText = ""
                                }
                            }
                        } else {
                            val attached = note.lessonId?.let { book.lesson(it)?.title }
                            if (attached != null) {
                                Text(
                                    attached,
                                    style = TextStyle(fontFamily = fonts.sans, fontSize = 12.sp, color = colors.accent),
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Text(
                                note.text,
                                style = TextStyle(fontFamily = fonts.serif, fontSize = 18.sp, lineHeight = 28.sp, color = colors.ink),
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                BarButton("Edit") {
                                    editingId = note.id
                                    editingText = note.text
                                }
                                BarButton("Delete") { onDelete(note.id) }
                            }
                        }
                    }
                    HorizontalDivider(color = colors.rule)
                }
            }
        }
    }
}

@Composable
private fun NoteField(value: String, onValue: (String) -> Unit, placeholder: String) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    BasicTextField(
        value = value,
        onValueChange = onValue,
        cursorBrush = SolidColor(colors.accent),
        textStyle = TextStyle(fontFamily = fonts.sans, fontSize = 16.sp, lineHeight = 24.sp, color = colors.ink),
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .heightIn(min = 88.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.paperRaised)
            .border(1.dp, colors.rule, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text(placeholder, style = TextStyle(fontFamily = fonts.sans, fontSize = 16.sp, color = colors.inkMuted))
            }
            inner()
        },
    )
}

@Composable
private fun SearchPane(
    book: Book,
    query: String,
    onQuery: (String) -> Unit,
    onOpen: (String) -> Unit,
    onOpenInterview: (InterviewTopic, String) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val hits = remember(query, book) { book.search(query) }
    val interviewHits = remember(query) { searchInterview(query) }
    Column(Modifier.fillMaxSize().padding(28.dp)) {
        Text("Search the book", style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = colors.ink))
        Spacer(Modifier.height(12.dp))
        BasicTextField(
            value = query,
            onValueChange = onQuery,
            singleLine = true,
            cursorBrush = SolidColor(colors.accent),
            textStyle = TextStyle(fontFamily = fonts.sans, fontSize = 16.sp, color = colors.ink),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.paperRaised)
                .border(1.dp, colors.rule, RoundedCornerShape(8.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp),
            decorationBox = { inner ->
                if (query.isEmpty()) {
                    Text("Try coroutine, Compose, Hilt, or HashMap", style = TextStyle(fontFamily = fonts.sans, fontSize = 16.sp, color = colors.inkMuted))
                }
                inner()
            },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (query.trim().length < 2) {
                "Type at least two characters."
            } else {
                "${hits.size} lessons  ·  ${interviewHits.size} interview questions"
            },
            style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            if (hits.isNotEmpty()) {
                item {
                    Text("Lessons", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent), modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
                }
            }
            items(hits, key = { it.lesson.id }) { hit ->
                Column(
                    Modifier.fillMaxWidth().clickable { onOpen(hit.lesson.id) }.defaultMinSize(minHeight = 48.dp).padding(vertical = 10.dp),
                ) {
                    Text(hit.lesson.title, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink))
                    Text(
                        "${hit.lesson.track.label} · ${hit.lesson.level.label}",
                        style = TextStyle(fontFamily = fonts.sans, fontSize = 12.sp, color = colors.accent),
                    )
                    Text(hit.snippet, style = TextStyle(fontFamily = fonts.serif, fontSize = 15.sp, lineHeight = 22.sp, color = colors.inkMuted))
                }
                HorizontalDivider(color = colors.rule)
            }
            if (interviewHits.isNotEmpty()) {
                item {
                    Text("Interview questions", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent), modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
                }
            }
            items(interviewHits, key = { it.id }) { question ->
                Column(
                    Modifier.fillMaxWidth().clickable { onOpenInterview(question.topic, question.id) }.defaultMinSize(minHeight = 48.dp).padding(vertical = 10.dp),
                ) {
                    Text(question.question, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink))
                    Text(
                        question.topic.label,
                        style = TextStyle(fontFamily = fonts.sans, fontSize = 12.sp, color = colors.accent),
                    )
                }
                HorizontalDivider(color = colors.rule)
            }
        }
    }
}

private fun searchInterview(query: String): List<InterviewQuestion> {
    val needle = query.trim().lowercase()
    if (needle.length < 2) return emptyList()
    return interviewQuestions.filter { question ->
        question.question.lowercase().contains(needle) ||
            question.answer.lowercase().contains(needle) ||
            question.shortAnswer().lowercase().contains(needle) ||
            question.topic.label.lowercase().contains(needle)
    }
}

@Composable
private fun LessonPane(
    book: Book,
    lesson: Lesson,
    done: Boolean,
    onToggleComplete: () -> Unit,
    onOpen: (String) -> Unit,
    onNotes: () -> Unit,
    onAddNote: (String, String?) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val listState = rememberLazyListState()
    val (prev, next) = book.neighbors(lesson.id)
    val chapter = book.chapterOf(lesson.id)
    val frame = lessonFrame(lesson.id)
    var lessonNote by remember(lesson.id) { mutableStateOf("") }

    LaunchedEffect(lesson.id) {
        listState.scrollToItem(0)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Column(Modifier.widthIn(max = 740.dp).fillMaxWidth().padding(horizontal = 28.dp, vertical = 28.dp)) {
                Text(
                    "${chapter?.title ?: lesson.track.label}  ·  ${lesson.level.label}  ·  ${lesson.minutes} min",
                    style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 0.8.sp, color = colors.accent),
                )
                Spacer(Modifier.height(8.dp))
                Text(lesson.title, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, color = colors.ink))
                Spacer(Modifier.height(14.dp))
                LessonNote(
                    label = "Why this matters",
                    text = frame.why,
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (done) {
                        Text("Read", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent))
                        BarButton("Mark unread", onToggleComplete)
                    } else {
                        PrimaryButton("Mark this lesson read", onToggleComplete)
                    }
                    BarButton("Notes", onNotes)
                }
                Spacer(Modifier.height(18.dp))
                HorizontalDivider(color = colors.rule)
                Spacer(Modifier.height(8.dp))
            }
        }
        items(lesson.blocks.size) { index ->
            Box(Modifier.widthIn(max = 740.dp).fillMaxWidth().padding(horizontal = 28.dp)) {
                BlockView(lesson.blocks[index])
            }
        }
        item {
            Column(Modifier.widthIn(max = 740.dp).fillMaxWidth().padding(horizontal = 28.dp, vertical = 20.dp)) {
                LessonNote(
                    label = "Takeaway",
                    text = frame.takeaway,
                )
                Spacer(Modifier.height(16.dp))
                Text("Note for this lesson", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent))
                Spacer(Modifier.height(8.dp))
                NoteField(
                    value = lessonNote,
                    onValue = { lessonNote = it },
                    placeholder = "Save a keypoint against this lesson",
                )
                Spacer(Modifier.height(8.dp))
                PrimaryButton("Save lesson note") {
                    if (lessonNote.trim().isNotEmpty()) {
                        onAddNote(lessonNote, lesson.id)
                        lessonNote = ""
                    }
                }
                Spacer(Modifier.height(16.dp))
                if (done) {
                    BarButton("Mark unread", onToggleComplete)
                } else {
                    PrimaryButton("Mark this lesson read", onToggleComplete)
                }
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (prev != null) {
                        BarButton("Previous") { onOpen(prev.id) }
                    } else {
                        Spacer(Modifier.width(1.dp))
                    }
                    if (next != null) {
                        BarButton("Next: ${next.title}") { onOpen(next.id) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Keyboard: Left and Right move between lessons. M marks this lesson.",
                    style = TextStyle(fontFamily = fonts.sans, fontSize = 12.sp, color = colors.inkMuted),
                )
                Spacer(Modifier.height(36.dp))
            }
        }
    }
}

@Composable
private fun LessonNote(label: String, text: String) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(colors.accentSoft)
            .padding(14.dp),
    ) {
        Text(label, style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent))
        Spacer(Modifier.height(4.dp))
        Text(text, style = TextStyle(fontFamily = fonts.serif, fontSize = 16.sp, lineHeight = 26.sp, color = colors.ink))
    }
}

@Composable
private fun InterviewAnswerBody(question: InterviewQuestion) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val short = question.shortAnswer()
    Column {
        Text("Short answer", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent))
        Spacer(Modifier.height(4.dp))
        Text(short, style = TextStyle(fontFamily = fonts.serif, fontSize = 17.sp, lineHeight = 26.sp, color = colors.ink))
        Spacer(Modifier.height(12.dp))
        Text("Explanation", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent))
        Spacer(Modifier.height(4.dp))
        Text(question.answer, style = TextStyle(fontFamily = fonts.serif, fontSize = 16.sp, lineHeight = 26.sp, color = colors.ink))
        CodeBlock(question.exampleLanguage, question.example)
    }
}

private fun InterviewQuestion.shortAnswer(): String =
    interviewShortAnswer(id, firstSentence(answer))

private fun firstSentence(text: String): String {
    val body = text.trim()
    var index = 0
    while (index < body.length) {
        val ch = body[index]
        val atEnd = index == body.lastIndex || body[index + 1].isWhitespace()
        val operator = ch == '?' && index + 1 < body.length && body[index + 1] in ".:["
        if ((ch == '.' || ch == '?' || ch == '!') && atEnd && !operator) {
            return body.substring(0, index + 1)
        }
        index += 1
    }
    return body
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 40.dp)
            .background(colors.accent, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.paperRaised),
        )
    }
}

@Composable
private fun BlockView(block: Block) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    when (block) {
        is Block.Heading -> Text(
            block.text,
            modifier = Modifier.padding(top = 18.dp, bottom = 6.dp),
            style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, color = colors.ink),
        )
        is Block.Paragraph -> Text(
            block.text,
            modifier = Modifier.padding(vertical = 6.dp),
            style = TextStyle(fontFamily = fonts.serif, fontSize = 18.sp, lineHeight = 30.sp, color = colors.ink),
        )
        is Block.Bullets -> Column(Modifier.padding(vertical = 6.dp)) {
            block.items.forEach { item ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    Text("•  ", style = TextStyle(fontFamily = fonts.serif, fontSize = 18.sp, color = colors.accent))
                    Text(item, style = TextStyle(fontFamily = fonts.serif, fontSize = 18.sp, lineHeight = 28.sp, color = colors.ink))
                }
            }
        }
        is Block.Code -> CodeBlock(block.language, block.source)
        is Block.Callout -> Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.accentSoft)
                .padding(14.dp),
        ) {
            Text(block.title, style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.accent))
            Spacer(Modifier.height(4.dp))
            Text(block.text, style = TextStyle(fontFamily = fonts.serif, fontSize = 16.sp, lineHeight = 26.sp, color = colors.ink))
        }
        is Block.Api -> Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .border(1.dp, colors.rule, RoundedCornerShape(8.dp))
                .padding(14.dp),
        ) {
            Text(block.name, style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = colors.ink))
            Spacer(Modifier.height(4.dp))
            Text(block.definition, style = TextStyle(fontFamily = fonts.serif, fontSize = 16.sp, lineHeight = 26.sp, color = colors.ink))
            Spacer(Modifier.height(8.dp))
            Text("Signature", style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.8.sp, color = colors.inkMuted))
            Text(block.signature, style = TextStyle(fontFamily = fonts.mono, fontSize = 13.sp, lineHeight = 20.sp, color = colors.ink))
            Spacer(Modifier.height(8.dp))
            CodeBlock("example", block.example)
            if (block.note != null) {
                Spacer(Modifier.height(6.dp))
                Text(block.note, style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 14.sp, color = colors.inkMuted))
            }
        }
    }
}

@Composable
private fun CodeBlock(language: String, source: String) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(colors.codeBg)
            .padding(12.dp),
    ) {
        Text(language.uppercase(), style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.8.sp, color = colors.accent))
        Spacer(Modifier.height(6.dp))
        Text(
            source,
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            style = TextStyle(fontFamily = fonts.mono, fontSize = 13.sp, lineHeight = 20.sp, color = colors.codeInk),
        )
    }
}
