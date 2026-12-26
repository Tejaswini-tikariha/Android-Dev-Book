package book.content

import book.model.Block
import book.model.Lesson
import book.model.Level
import book.model.Track

internal class LessonBuilder {
    private val blocks = mutableListOf<Block>()

    fun h(text: String) {
        blocks += Block.Heading(text)
    }

    fun p(text: String) {
        blocks += Block.Paragraph(text.trimIndent().replace('\n', ' ').replace(Regex(" +"), " ").trim())
    }

    fun bullets(vararg items: String) {
        blocks += Block.Bullets(items.toList())
    }

    fun code(language: String, source: String) {
        blocks += Block.Code(language, source.trimIndent())
    }

    fun note(title: String, text: String) {
        blocks += Block.Callout(title, text.trimIndent().replace('\n', ' ').replace(Regex(" +"), " ").trim())
    }

    fun api(
        name: String,
        definition: String,
        signature: String,
        example: String,
        note: String? = null,
    ) {
        blocks += Block.Api(
            name = name,
            definition = definition.trim(),
            signature = signature.trim(),
            example = example.trimIndent(),
            note = note?.trim(),
        )
    }

    fun build(): List<Block> = blocks.toList()
}

internal fun lesson(
    id: String,
    title: String,
    track: Track,
    level: Level,
    minutes: Int,
    summary: String,
    body: LessonBuilder.() -> Unit,
): Lesson = Lesson(
    id = id,
    title = title,
    track = track,
    level = level,
    minutes = minutes,
    summary = summary,
    blocks = LessonBuilder().apply(body).build(),
)
