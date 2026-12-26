package book.store

actual class ProgressStore actual constructor() {
    actual fun loadCompleted(): Set<String> =
        read("completed").split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()

    actual fun saveCompleted(ids: Set<String>) {
        write("completed", ids.sorted().joinToString(","))
    }

    actual fun loadDarkTheme(): Boolean? = when (read("dark")) {
        "true" -> true
        "false" -> false
        else -> null
    }

    actual fun saveDarkTheme(dark: Boolean) {
        write("dark", dark.toString())
    }

    actual fun loadLastLesson(): String? = read("last").takeIf { it.isNotBlank() }

    actual fun saveLastLesson(id: String) {
        write("last", id)
    }

    private fun read(key: String): String = storageGet(key).orEmpty()

    private fun write(key: String, value: String) {
        storageSet(key, value)
    }
}

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun storageGet(key: String): String? =
    js("window.localStorage.getItem(key)")

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun storageSet(key: String, value: String) {
    js("window.localStorage.setItem(key, value)")
}
