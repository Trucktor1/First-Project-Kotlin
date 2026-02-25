package data

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

enum class Priority(val level: Int, val displayName: String) {
    LOWEST(1, "Низший"),
    LOW(2, "Низкий"),
    MEDIUM(3, "Средний"),
    HIGH(4, "Высокий"),
    HIGHEST(5, "Наивысший");

    companion object {
        fun fromInt(value: Int): Priority? {
            return entries.find { it.level == value }
        }

        fun getDisplayNames(): String {
            return entries.joinToString(", ") { "${it.level} - ${it.displayName}" }
        }
    }
}

data class Task(
    val id: Int,
    var title: String,
    var description: String,
    var priority: Priority,
    var isDone: Boolean = false,
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    fun getFormattedDate(): String {
        return createdAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
    }

    fun getPriorityLevel(): Int = priority.level

    fun getDoneStatus(): String = if (isDone) "Да" else "Нет"
}