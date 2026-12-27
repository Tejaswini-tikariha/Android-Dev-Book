package book.store

import book.model.Note

expect class ProgressStore() {
    fun loadCompleted(): Set<String>
    fun saveCompleted(ids: Set<String>)
    fun loadDarkTheme(): Boolean?
    fun saveDarkTheme(dark: Boolean)
    fun loadLastLesson(): String?
    fun saveLastLesson(id: String)
    fun loadNotes(): List<Note>
    fun saveNotes(notes: List<Note>)
}
