package book

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import book.content.TheBook
import book.store.ProgressStore
import book.ui.BookTheme
import book.ui.Reader
import book.ui.rememberPreferredDark

@Composable
fun App() {
    val store = remember { ProgressStore() }
    var dark by remember { mutableStateOf(store.loadDarkTheme()) }
    val resolvedDark = rememberPreferredDark(dark)
    var completed by remember { mutableStateOf(store.loadCompleted()) }
    var lessonId by remember { mutableStateOf(store.loadLastLesson()) }

    BookTheme(dark = resolvedDark) {
        Reader(
            book = TheBook,
            lessonId = lessonId,
            completed = completed,
            dark = resolvedDark,
            onOpenLesson = { id ->
                lessonId = id
                if (id != null) store.saveLastLesson(id)
            },
            onToggleComplete = { id ->
                completed = if (id in completed) completed - id else completed + id
                store.saveCompleted(completed)
            },
            onToggleTheme = {
                val next = !resolvedDark
                dark = next
                store.saveDarkTheme(next)
            },
        )
    }
}
