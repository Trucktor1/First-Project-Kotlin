package repository

import data.Priority
import data.Task
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class TaskRepository {
    private val tasks = mutableListOf<Task>()
    private var nextId = 1
    private val errorLogFile = File("error.log")

    private val mapper = jacksonObjectMapper().apply {
        registerModule(JavaTimeModule())
        disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
    }

    init {
        addTestTasks()
    }

    private fun addTestTasks() {
        try {
            tasks.add(Task(
                id = nextId++,
                title = "Купить хлеб",
                description = "Купить свежий хлеб в пекарне",
                priority = Priority.MEDIUM,
                isDone = false,
                createdAt = LocalDateTime.now().minusDays(2)
            ))

            tasks.add(Task(
                id = nextId++,
                title = "Выучить Kotlin",
                description = "Закончить курс по Kotlin",
                priority = Priority.HIGHEST,
                isDone = false,
                createdAt = LocalDateTime.now().minusDays(1)
            ))

            tasks.add(Task(
                id = nextId++,
                title = "Сделать проект",
                description = "Завершить разработку приложения",
                priority = Priority.HIGH,
                isDone = true,
                createdAt = LocalDateTime.now().minusHours(5)
            ))
        } catch (e: Exception) {
            logError("Ошибка при создании тестовых задач", e)
        }
    }

    private fun logError(message: String, e: Exception? = null) {
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        val errorMessage = "$timestamp - $message${if (e != null) ": ${e.message}" else ""}\n"

        try {
            errorLogFile.appendText(errorMessage)
        } catch (ex: Exception) {
            println("Ошибка при записи в лог-файл: ${ex.message}")
        }
    }

    fun getAllTasks(): List<Task> = tasks.toList()

    fun getTaskById(id: Int): Task? = tasks.find { it.id == id }

    fun createTask(title: String, description: String, priority: Priority): Task {
        val task = Task(
            id = nextId++,
            title = title,
            description = description,
            priority = priority,
            isDone = false
        )
        tasks.add(task)
        return task
    }

    fun updateTask(
        id: Int,
        title: String? = null,
        description: String? = null,
        priority: Priority? = null,
        isDone: Boolean? = null
    ): Boolean {
        val task = tasks.find { it.id == id } ?: return false

        title?.let { task.title = it }
        description?.let { task.description = it }
        priority?.let { task.priority = it }
        isDone?.let { task.isDone = it }

        return true
    }

    fun deleteTask(id: Int): Boolean = tasks.removeIf { it.id == id }

    fun deleteTasks(ids: List<Int>): Int {
        val initialSize = tasks.size
        tasks.removeAll { it.id in ids }
        return initialSize - tasks.size
    }

    fun searchTasks(
        title: String? = null,
        priority: Priority? = null,
        isDone: Boolean? = null
    ): List<Task> {
        return tasks.filter { task ->
            var matches = true

            if (title != null && !task.title.contains(title, ignoreCase = true)) {
                matches = false
            }

            if (priority != null && task.priority != priority) {
                matches = false
            }

            if (isDone != null && task.isDone != isDone) {
                matches = false
            }

            matches
        }
    }

    fun sortTasks(by: SortBy, ascending: Boolean = true): List<Task> {
        return when (by) {
            SortBy.DATE -> if (ascending) tasks.sortedBy { it.createdAt } else tasks.sortedByDescending { it.createdAt }
            SortBy.PRIORITY -> if (ascending) tasks.sortedBy { it.priority.level } else tasks.sortedByDescending { it.priority.level }
            SortBy.TITLE -> if (ascending) tasks.sortedBy { it.title } else tasks.sortedByDescending { it.title }
        }
    }

    fun saveToFile(filename: String): Boolean {
        return try {
            val file = File(filename)
            mapper.writeValue(file, tasks)
            println("✅ Задачи успешно сохранены в файл: $filename")
            true
        } catch (e: Exception) {
            logError("Ошибка при сохранении в файл", e)
            println("Ошибка при сохранении в файл: ${e.message}")
            false
        }
    }

    fun loadFromFile(filename: String): Boolean {
        return try {
            val file = File(filename)
            if (!file.exists()) {
                println("Файл не найден: $filename")
                return false
            }

            val loadedTasks: List<Task> = mapper.readValue(file)

            tasks.clear()
            tasks.addAll(loadedTasks)

            nextId = (tasks.maxOfOrNull { it.id } ?: 0) + 1

            println("✅ Задачи успешно загружены из файла: $filename")
            true
        } catch (e: Exception) {
            logError("Ошибка при загрузке из файла", e)
            println("Ошибка при загрузке из файла: ${e.message}")
            false
        }
    }

    fun markTasksAsDone(ids: List<Int>): Int {
        var count = 0
        tasks.filter { it.id in ids && !it.isDone }.forEach {
            it.isDone = true
            count++
        }
        return count
    }

    fun getTaskCount(): Int = tasks.size

    enum class SortBy {
        DATE, PRIORITY, TITLE
    }
}