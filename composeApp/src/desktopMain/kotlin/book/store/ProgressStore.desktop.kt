package book.store

import book.model.Note
import book.model.decodeNotes
import book.model.encodeNotes
import java.io.File
import java.util.Properties

actual class ProgressStore actual constructor() {
    private val file = File(System.getProperty("user.home"), ".java-kotlin-android-book.properties")
    private val notesFile = File(System.getProperty("user.home"), ".java-kotlin-android-book-notes.txt")

    actual fun loadCompleted(): Set<String> =
        read().getProperty("completed").orEmpty()
            .split(',')
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()

    actual fun saveCompleted(ids: Set<String>) {
        write { setProperty("completed", ids.sorted().joinToString(",")) }
    }

    actual fun loadDarkTheme(): Boolean? = when (read().getProperty("dark")) {
        "true" -> true
        "false" -> false
        else -> null
    }

    actual fun saveDarkTheme(dark: Boolean) {
        write { setProperty("dark", dark.toString()) }
    }

    actual fun loadLastLesson(): String? = read().getProperty("last")?.takeIf { it.isNotBlank() }

    actual fun saveLastLesson(id: String) {
        write { setProperty("last", id) }
    }

    actual fun loadNotes(): List<Note> {
        if (!notesFile.exists()) return emptyList()
        return decodeNotes(notesFile.readText(Charsets.UTF_8))
    }

    actual fun saveNotes(notes: List<Note>) {
        notesFile.writeText(encodeNotes(notes), Charsets.UTF_8)
    }

    private fun read(): Properties {
        val props = Properties()
        if (file.exists()) {
            file.inputStream().use { props.load(it) }
        }
        return props
    }

    private fun write(block: Properties.() -> Unit) {
        val props = read()
        props.block()
        file.outputStream().use { props.store(it, "Java, Kotlin, and Android reader") }
    }
}
