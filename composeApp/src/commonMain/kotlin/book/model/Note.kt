package book.model

data class Note(
    val id: String,
    val text: String,
    val lessonId: String? = null,
)

fun nextNoteId(notes: List<Note>): String {
    val max = notes.mapNotNull { it.id.removePrefix("n").toLongOrNull() }.maxOrNull() ?: 0L
    return "n${max + 1}"
}

fun encodeNotes(notes: List<Note>): String = buildString {
    append("v2\n")
    notes.forEach { note ->
        append(note.id)
        append('\n')
        append(note.lessonId ?: "-")
        append('\n')
        append(note.text.length)
        append('\n')
        append(note.text)
        append('\n')
    }
}

fun decodeNotes(raw: String): List<Note> {
    if (raw.isBlank()) return emptyList()
    var index = 0
    fun readLine(): String? {
        if (index >= raw.length) return null
        val newline = raw.indexOf('\n', index)
        val line = if (newline < 0) raw.substring(index) else raw.substring(index, newline)
        index = if (newline < 0) raw.length else newline + 1
        return line
    }
    return when (readLine()) {
        "v1" -> decodeNoteBodies(readLine = { readLine() }, read = { length ->
            if (length < 0 || index + length > raw.length) null
            else {
                val text = raw.substring(index, index + length)
                index += length
                if (index < raw.length && raw[index] == '\n') index += 1
                text
            }
        }, withLesson = false)
        "v2" -> decodeNoteBodies(readLine = { readLine() }, read = { length ->
            if (length < 0 || index + length > raw.length) null
            else {
                val text = raw.substring(index, index + length)
                index += length
                if (index < raw.length && raw[index] == '\n') index += 1
                text
            }
        }, withLesson = true)
        else -> emptyList()
    }
}

private fun decodeNoteBodies(
    readLine: () -> String?,
    read: (Int) -> String?,
    withLesson: Boolean,
): List<Note> {
    val notes = mutableListOf<Note>()
    while (true) {
        val id = readLine() ?: break
        if (id.isBlank()) break
        val lessonId = if (withLesson) {
            val rawLesson = readLine() ?: break
            rawLesson.takeIf { it.isNotBlank() && it != "-" }
        } else {
            null
        }
        val length = readLine()?.toIntOrNull() ?: break
        val text = read(length) ?: break
        notes += Note(id, text, lessonId)
    }
    return notes
}
