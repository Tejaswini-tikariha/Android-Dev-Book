package book.model

enum class Track(val label: String) {
    Path("The path"),
    Java("Java"),
    Kotlin("Kotlin"),
    Android("Android"),
    Compose("Jetpack Compose"),
    Multiplatform("CMP/KMP"),
    Di("Dependency injection"),
    Architecture("Architectures"),
}

enum class Level(val label: String, val order: Int) {
    Beginner("Beginner", 0),
    Intermediate("Intermediate", 1),
    Advanced("Advanced", 2),
}

sealed class Block {
    data class Heading(val text: String) : Block()
    data class Paragraph(val text: String) : Block()
    data class Bullets(val items: List<String>) : Block()
    data class Code(val language: String, val source: String) : Block()
    data class Callout(val title: String, val text: String) : Block()
    data class Api(
        val name: String,
        val definition: String,
        val signature: String,
        val example: String,
        val note: String? = null,
    ) : Block()
}

data class Lesson(
    val id: String,
    val title: String,
    val track: Track,
    val level: Level,
    val minutes: Int,
    val summary: String,
    val blocks: List<Block>,
)

data class Chapter(
    val id: String,
    val title: String,
    val track: Track,
    val lessons: List<Lesson>,
)

data class Book(
    val title: String,
    val subtitle: String,
    val authorLine: String,
    val chapters: List<Chapter>,
) {
    val lessons: List<Lesson> = chapters.flatMap { it.lessons }

    fun lesson(id: String): Lesson? = lessons.firstOrNull { it.id == id }

    fun chapterOf(lessonId: String): Chapter? =
        chapters.firstOrNull { chapter -> chapter.lessons.any { it.id == lessonId } }

    fun indexOf(lessonId: String): Int = lessons.indexOfFirst { it.id == lessonId }

    fun neighbors(lessonId: String): Pair<Lesson?, Lesson?> {
        val index = indexOf(lessonId)
        if (index < 0) return null to null
        return lessons.getOrNull(index - 1) to lessons.getOrNull(index + 1)
    }
}

fun Block.searchText(): String = when (this) {
    is Block.Heading -> text
    is Block.Paragraph -> text
    is Block.Bullets -> items.joinToString(" ")
    is Block.Code -> source
    is Block.Callout -> "$title $text"
    is Block.Api -> "$name $definition $signature $example ${note.orEmpty()}"
}

data class SearchHit(
    val lesson: Lesson,
    val snippet: String,
)

fun Book.search(query: String): List<SearchHit> {
    val needle = query.trim().lowercase()
    if (needle.length < 2) return emptyList()
    return lessons.mapNotNull { lesson ->
        val haystacks = buildList {
            add(lesson.title)
            add(lesson.summary)
            lesson.blocks.forEach { add(it.searchText()) }
        }
        val match = haystacks.firstOrNull { it.lowercase().contains(needle) } ?: return@mapNotNull null
        SearchHit(lesson, snippetAround(match, needle))
    }.sortedByDescending { hit ->
        val title = hit.lesson.title.lowercase()
        when {
            title == needle -> 3
            title.contains(needle) -> 2
            hit.lesson.summary.lowercase().contains(needle) -> 1
            else -> 0
        }
    }
}

private fun snippetAround(text: String, needle: String): String {
    val lower = text.lowercase()
    val at = lower.indexOf(needle).coerceAtLeast(0)
    val start = (at - 40).coerceAtLeast(0)
    val end = (at + needle.length + 80).coerceAtMost(text.length)
    val prefix = if (start > 0) "…" else ""
    val suffix = if (end < text.length) "…" else ""
    return prefix + text.substring(start, end).replace('\n', ' ') + suffix
}
