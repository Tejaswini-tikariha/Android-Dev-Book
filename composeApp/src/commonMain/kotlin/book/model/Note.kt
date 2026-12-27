package book.model

data class Note(
    val id: String,
    val text: String,
)

fun nextNoteId(notes: List<Note>): String {
    val max = notes.mapNotNull { it.id.removePrefix("n").toLongOrNull() }.maxOrNull() ?: 0L
    return "n${max + 1}"
}

fun encodeNotes(notes: List<Note>): String = buildString {
    append("v1\n")
    notes.forEach { note ->
        append(note.id)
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
    if (readLine() != "v1") return emptyList()
    val notes = mutableListOf<Note>()
    while (index < raw.length) {
        val id = readLine() ?: break
        if (id.isBlank()) break
        val length = readLine()?.toIntOrNull() ?: break
        if (length < 0 || index + length > raw.length) break
        val text = raw.substring(index, index + length)
        index += length
        if (index < raw.length && raw[index] == '\n') index += 1
        notes += Note(id, text)
    }
    return notes
}
