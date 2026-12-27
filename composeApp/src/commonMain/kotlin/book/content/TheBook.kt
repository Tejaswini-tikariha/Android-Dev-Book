package book.content

import book.model.Book
import book.model.Chapter
import book.model.Track

val TheBook: Book = Book(
    title = "Java, Kotlin, and Android",
    subtitle = "From a first program to architecture, written as a reader.",
    authorLine = "A learning book for Tejaswini Tikariha",
    chapters = listOf(
        Chapter("path", "The path", Track.Path, pathLessons()),
        Chapter("java", "Java", Track.Java, javaLessons()),
        Chapter("java-reference", "Java reference", Track.Java, javaReferenceLessons()),
        Chapter("kotlin", "Kotlin", Track.Kotlin, kotlinLessons()),
        Chapter("kotlin-reference", "Kotlin reference", Track.Kotlin, kotlinReferenceLessons()),
        Chapter("android", "Android", Track.Android, androidLessons()),
        Chapter("android-reference", "Android reference", Track.Android, androidReferenceLessons()),
        Chapter("compose", "Jetpack Compose", Track.Compose, composeLessons()),
        Chapter("multiplatform", "CMP/KMP", Track.Multiplatform, multiplatformLessons()),
        Chapter("di", "Dependency injection", Track.Di, practiceLessons().filter { it.track == Track.Di }),
        Chapter("architecture", "Architectures", Track.Architecture, practiceLessons().filter { it.track == Track.Architecture }),
    ),
)
