package book.model

enum class InterviewTopic(val label: String) {
    Java("Java"),
    Kotlin("Kotlin"),
    Android("Android development"),
    Compose("Jetpack Compose"),
    Multiplatform("CMP/KMP"),
}

data class InterviewQuestion(
    val id: String,
    val topic: InterviewTopic,
    val question: String,
    val answer: String,
    val exampleLanguage: String,
    val example: String,
)
