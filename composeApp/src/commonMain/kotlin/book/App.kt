package book

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import book.content.TheBook
import book.model.Note
import book.model.nextNoteId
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
    var lastLessonId by remember { mutableStateOf(store.loadLastLesson()) }
    var lessonId by remember { mutableStateOf<String?>(null) }
    var notes by remember { mutableStateOf(store.loadNotes()) }

    fun persistNotes(next: List<Note>) {
        notes = next
        store.saveNotes(next)
    }

    BookTheme(dark = resolvedDark) {
        Reader(
            book = TheBook,
            lessonId = lessonId,
            lastLessonId = lastLessonId,
            completed = completed,
            notes = notes,
            dark = resolvedDark,
            onOpenLesson = { id ->
                lessonId = id
                if (id != null) {
                    lastLessonId = id
                    store.saveLastLesson(id)
                }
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
            onAddNote = { text, lessonId ->
                val trimmed = text.trim()
                if (trimmed.isNotEmpty()) persistNotes(notes + Note(nextNoteId(notes), trimmed, lessonId))
            },
            onUpdateNote = { id, text ->
                val trimmed = text.trim()
                if (trimmed.isNotEmpty()) {
                    persistNotes(notes.map { note -> if (note.id == id) note.copy(text = trimmed) else note })
                }
            },
            onDeleteNote = { id ->
                persistNotes(notes.filterNot { it.id == id })
            },
        )
    }
}
