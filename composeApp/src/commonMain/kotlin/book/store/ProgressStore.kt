package book.store

expect class ProgressStore() {
    fun loadCompleted(): Set<String>
    fun saveCompleted(ids: Set<String>)
    fun loadDarkTheme(): Boolean?
    fun saveDarkTheme(dark: Boolean)
    fun loadLastLesson(): String?
    fun saveLastLesson(id: String)
}
