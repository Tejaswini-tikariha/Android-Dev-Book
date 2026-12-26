package book.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import book.model.Block
import book.model.Book
import book.model.Lesson
import book.model.Level
import book.model.search

private enum class Pane { Home, Contents, Search, Lesson }

@Composable
fun Reader(
    book: Book,
    lessonId: String?,
    completed: Set<String>,
    dark: Boolean,
    onOpenLesson: (String?) -> Unit,
    onToggleComplete: (String) -> Unit,
    onToggleTheme: () -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    var pane by remember { mutableStateOf(if (lessonId == null) Pane.Home else Pane.Lesson) }
    var query by remember { mutableStateOf("") }
    var contentsOpen by remember { mutableStateOf(false) }

    LaunchedEffect(lessonId) {
        if (lessonId != null) pane = Pane.Lesson
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(colors.paper)) {
        val wide = maxWidth >= 980.dp
        Row(Modifier.fillMaxSize()) {
            if (wide) {
                ContentsColumn(
                    book = book,
                    selectedId = lessonId,
                    completed = completed,
                    dark = dark,
                    modifier = Modifier.width(320.dp).fillMaxHeight(),
                    onHome = {
                        pane = Pane.Home
                        onOpenLesson(null)
                    },
                    onSearch = { pane = Pane.Search },
                    onToggleTheme = onToggleTheme,
                    onOpen = { id ->
                        pane = Pane.Lesson
                        onOpenLesson(id)
                    },
                )
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                TopBar(
                    title = book.title,
                    dark = dark,
                    showMenu = !wide,
                    onMenu = { contentsOpen = !contentsOpen },
                    onHome = {
                        pane = Pane.Home
                        contentsOpen = false
                        onOpenLesson(null)
                    },
                    onContents = {
                        pane = Pane.Contents
                        contentsOpen = false
                    },
                    onSearch = {
                        pane = Pane.Search
                        contentsOpen = false
                    },
                    onToggleTheme = onToggleTheme,
                )
                if (!wide && contentsOpen) {
                    ContentsColumn(
                        book = book,
                        selectedId = lessonId,
                        completed = completed,
                        dark = dark,
                        modifier = Modifier.fillMaxWidth().height(360.dp),
                        onHome = {
                            pane = Pane.Home
                            contentsOpen = false
                            onOpenLesson(null)
                        },
                        onSearch = {
                            pane = Pane.Search
                            contentsOpen = false
                        },
                        onToggleTheme = onToggleTheme,
                        onOpen = { id ->
                            pane = Pane.Lesson
                            contentsOpen = false
                            onOpenLesson(id)
                        },
                    )
                }
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (pane) {
                        Pane.Home -> HomePane(
                            book = book,
                            completed = completed,
                            lastLessonId = lessonId,
                            onOpen = { id ->
                                pane = Pane.Lesson
                                onOpenLesson(id)
                            },
                            onContents = { pane = Pane.Contents },
                        )
                        Pane.Contents -> ContentsPane(
                            book = book,
                            completed = completed,
                            onOpen = { id ->
                                pane = Pane.Lesson
                                onOpenLesson(id)
                            },
                        )
                        Pane.Search -> SearchPane(
                            book = book,
                            query = query,
                            onQuery = { query = it },
                            onOpen = { id ->
                                pane = Pane.Lesson
                                onOpenLesson(id)
                            },
                        )
                        Pane.Lesson -> {
                            val lesson = lessonId?.let { book.lesson(it) }
                            if (lesson == null) {
                                HomePane(book, completed, null, {
                                    pane = Pane.Lesson
                                    onOpenLesson(it)
                                }, { pane = Pane.Contents })
                            } else {
                                LessonPane(
                                    book = book,
                                    lesson = lesson,
                                    done = lesson.id in completed,
                                    onToggleComplete = { onToggleComplete(lesson.id) },
                                    onOpen = { id -> onOpenLesson(id) },
                                )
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
    showMenu: Boolean,
    onMenu: () -> Unit,
    onHome: () -> Unit,
    onContents: () -> Unit,
    onSearch: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Row(
        Modifier.fillMaxWidth().background(colors.paperRaised).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (showMenu) {
            BarButton("Menu", onMenu)
        }
        Text(
            title,
            modifier = Modifier.weight(1f).clickable(onClick = onHome),
            style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink),
        )
        BarButton("Contents", onContents)
        BarButton("Search", onSearch)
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
            .border(1.dp, colors.rule, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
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
    dark: Boolean,
    onHome: () -> Unit,
    onSearch: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val done = book.lessons.count { it.id in completed }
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
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 6.dp)) {
            BarButton("Search", onSearch)
            BarButton(if (dark) "Light" else "Dark", onToggleTheme)
        }
        Text(
            "Front matter",
            modifier = Modifier.fillMaxWidth().clickable(onClick = onHome).padding(vertical = 6.dp),
            style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 15.sp, color = colors.ink),
        )
        LazyColumn(Modifier.weight(1f)) {
            book.chapters.forEach { chapter ->
                item(key = "ch-${chapter.id}") {
                    Text(
                        chapter.title.uppercase(),
                        modifier = Modifier.padding(top = 14.dp, bottom = 4.dp),
                        style = TextStyle(fontFamily = fonts.sans, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.1.sp, color = colors.accent),
                    )
                }
                items(chapter.lessons, key = { it.id }) { lesson ->
                    val selected = lesson.id == selectedId
                    val mark = if (lesson.id in completed) "✓  " else ""
                    Text(
                        mark + lesson.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (selected) colors.selected else colors.sidebar)
                            .clickable { onOpen(lesson.id) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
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
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val scroll = rememberScrollState()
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
                "This book is written to be read in order, from the first Java page through Kotlin, Android, dependency injection, and architecture. Each lesson defines the idea, shows the shape of the code, and gives a small example you can type. Older APIs stay in the text because real codebases still contain them.",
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
            val resume = lastLessonId?.let { book.lesson(it) } ?: book.lessons.firstOrNull()
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (resume != null) {
                    PrimaryButton(if (lastLessonId != null) "Continue: ${resume.title}" else "Begin reading") { onOpen(resume.id) }
                }
                BarButton("Open contents", onContents)
            }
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
                Spacer(Modifier.height(12.dp))
                Text(chapter.title, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink))
                Text(
                    "${chapter.lessons.size} lessons  ·  ${chapter.lessons.first().level.label} to ${chapter.lessons.last().level.label}",
                    style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
                )
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}

private fun levelBlurb(level: Level): String = when (level) {
    Level.Beginner -> "Syntax, types, control flow, methods, and the first Android screen. Read these before anything else."
    Level.Intermediate -> "Objects, collections, null safety, Compose state, storage, and the everyday APIs of an app."
    Level.Advanced -> "Streams, concurrency, coroutines, Flow, background work, testing, injection, and architecture choices."
}

@Composable
private fun ContentsPane(book: Book, completed: Set<String>, onOpen: (String) -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 24.dp)) {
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
                Row(
                    Modifier.widthIn(max = 760.dp).fillMaxWidth().clickable { onOpen(lesson.id) }.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            (if (lesson.id in completed) "✓  " else "") + lesson.title,
                            style = TextStyle(fontFamily = fonts.serif, fontSize = 18.sp, color = colors.ink),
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

@Composable
private fun SearchPane(book: Book, query: String, onQuery: (String) -> Unit, onOpen: (String) -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val hits = remember(query, book) { book.search(query) }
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
                    Text("Try coroutine, Hilt, Activity, or HashMap", style = TextStyle(fontFamily = fonts.sans, fontSize = 16.sp, color = colors.inkMuted))
                }
                inner()
            },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (query.trim().length < 2) "Type at least two characters." else "${hits.size} lessons",
            style = TextStyle(fontFamily = fonts.sans, fontSize = 13.sp, color = colors.inkMuted),
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn {
            items(hits, key = { it.lesson.id }) { hit ->
                Column(Modifier.fillMaxWidth().clickable { onOpen(hit.lesson.id) }.padding(vertical = 10.dp)) {
                    Text(hit.lesson.title, style = TextStyle(fontFamily = fonts.serif, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = colors.ink))
                    Text(
                        "${hit.lesson.track.label} · ${hit.lesson.level.label}",
                        style = TextStyle(fontFamily = fonts.sans, fontSize = 12.sp, color = colors.accent),
                    )
                    Text(hit.snippet, style = TextStyle(fontFamily = fonts.serif, fontSize = 15.sp, lineHeight = 22.sp, color = colors.inkMuted))
                }
                HorizontalDivider(color = colors.rule)
            }
        }
    }
}

@Composable
private fun LessonPane(
    book: Book,
    lesson: Lesson,
    done: Boolean,
    onToggleComplete: () -> Unit,
    onOpen: (String) -> Unit,
) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    val listState = rememberLazyListState()
    val (prev, next) = book.neighbors(lesson.id)
    val chapter = book.chapterOf(lesson.id)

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
                Spacer(Modifier.height(8.dp))
                Text(lesson.summary, style = TextStyle(fontFamily = fonts.serif, fontStyle = FontStyle.Italic, fontSize = 18.sp, lineHeight = 28.sp, color = colors.inkMuted))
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
                HorizontalDivider(color = colors.rule)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(if (done) "Marked as read" else "Mark this lesson read", onToggleComplete)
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
                Spacer(Modifier.height(36.dp))
            }
        }
    }
}

@Composable
private fun PrimaryButton(label: String, onClick: () -> Unit) {
    val colors = LocalBookColors.current
    val fonts = LocalBookFonts.current
    Box(
        modifier = Modifier
            .background(colors.accent, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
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
