package com.example.biblioteca.data

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val description: String,
    val colorHex: String // To represent its theme color dynamically in Compose
)

object BookRepository {
    val books = listOf(
        Book(
            id = "clean-code",
            title = "Clean Code",
            author = "Robert C. Martin",
            category = "Programación",
            description = "Guía práctica para escribir código limpio, legible y mantenible. Un clásico imprescindible para desarrolladores.",
            colorHex = "#2196F3" // Blue
        ),
        Book(
            id = "kotlin-android",
            title = "Kotlin para Android",
            author = "Antonio Leiva",
            category = "Móvil",
            description = "Aprende a desarrollar aplicaciones Android con Kotlin de forma rápida y práctica, adaptándote a los estándares modernos.",
            colorHex = "#4CAF50" // Green
        ),
        Book(
            id = "software-architecture",
            title = "Arquitectura de Software",
            author = "Robert C. Martin",
            category = "Ingeniería",
            description = "Conceptos fundamentales para diseñar sistemas robustos, escalables y mantenibles en el tiempo con principios sólidos.",
            colorHex = "#FF9800" // Orange
        ),
        Book(
            id = "jetpack-compose",
            title = "Jetpack Compose",
            author = "Google Developers",
            category = "Diseño de Interfaz",
            description = "Crea interfaces de usuario nativas modernas para Android utilizando un framework completamente declarativo de última generación.",
            colorHex = "#00BCD4" // Cyan
        )
    )

    fun getBookById(id: String): Book? {
        return books.find { it.id == id }
    }
}
