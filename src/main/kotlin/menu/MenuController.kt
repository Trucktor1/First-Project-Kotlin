package menu

import data.Task
import data.Priority
import repository.TaskRepository
import utils.TableFormatter
import java.util.*

class MenuController {
    private val repository = TaskRepository()
    private val scanner = Scanner(System.`in`)

    fun start() {
        var running = true

        while (running) {
            printMainMenu()
            when (readIntInput("Выберите действие: ")) {
                1 -> createTask()
                2 -> showAllTasks()
                3 -> searchTasks()
                4 -> editTask()
                5 -> deleteTask()
                6 -> sortTasks()
                7 -> saveToFile()
                8 -> loadFromFile()
                9 -> markMultipleTasks()
                0 -> {
                    println("👋 До свидания!")
                    running = false
                }
                else -> println("Неверный выбор. Пожалуйста, выберите от 0 до 9.")
            }

            if (running) {
                println("\nНажмите Enter для продолжения...")
                scanner.nextLine()
            }
        }
    }

    private fun printMainMenu() {
        println("\n" + "=".repeat(50))
        println("МЕНЕДЖЕР ЗАДАЧ")
        println("=".repeat(50))
        println("1 — Создать задачу")
        println("2 — Показать все задачи")
        println("3 — Найти задачу")
        println("4 — Редактировать задачу")
        println("5 — Удалить задачу")
        println("6 — Сортировка")
        println("7 — Сохранить в файл")
        println("8 — Загрузить из файла")
        println("9 — Отметить несколько задач как выполненные")
        println("0 — Выход")
        println("-".repeat(50))
    }

    private fun createTask() {
        println("\nСОЗДАНИЕ НОВОЙ ЗАДАЧИ")
        println("-".repeat(30))

        print("Введите название задачи: ")
        val title = scanner.nextLine().trim()
        if (title.isEmpty()) {
            println("Название не может быть пустым")
            return
        }

        print("Введите описание задачи: ")
        val description = scanner.nextLine().trim()

        println("\nДоступные приоритеты:")
        println(Priority.getDisplayNames())
        val priorityLevel = readIntInput("Выберите приоритет (1-5): ", 1, 5)
        val priority = Priority.fromInt(priorityLevel) ?: Priority.MEDIUM

        val task = repository.createTask(title, description, priority)
        println("Задача успешно создана с ID: ${task.id}")
    }

    private fun showAllTasks() {
        println("\nВСЕ ЗАДАЧИ")
        val tasks = repository.getAllTasks()
        TableFormatter.printTasks(tasks)
    }

    private fun searchTasks() {
        println("\nПОИСК ЗАДАЧ")
        println("-".repeat(30))
        println("Критерии поиска (оставьте пустым, если не нужно):")

        print("Название (часть названия): ")
        val title = scanner.nextLine().trim().takeIf { it.isNotEmpty() }

        print("Приоритет (1-5, Enter для пропуска): ")
        val priorityInput = scanner.nextLine().trim()
        val priority = if (priorityInput.isNotEmpty()) {
            val level = priorityInput.toIntOrNull()
            if (level != null && level in 1..5) {
                Priority.fromInt(level)
            } else {
                println("Неверный приоритет, пропускаем критерий")
                null
            }
        } else null

        print("Статус выполнения (да/нет/Enter для пропуска): ")
        val doneInput = scanner.nextLine().trim().lowercase()
        val isDone = when (doneInput) {
            "да", "yes", "y", "1" -> true
            "нет", "no", "n", "0" -> false
            else -> null
        }

        val results = repository.searchTasks(title, priority, isDone)

        val criteria = buildString {
            append("Название: ${title ?: "любое"}")
            append(", Приоритет: ${priority?.displayName ?: "любой"}")
            append(", Выполнено: ${isDone?.let { if (it) "да" else "нет" } ?: "любой"}")
        }

        TableFormatter.printSearchResults(results, criteria)
    }

    private fun editTask() {
        println("\nРЕДАКТИРОВАНИЕ ЗАДАЧИ")

        val id = readIntInput("Введите ID задачи для редактирования: ")
        val task = repository.getTaskById(id)

        if (task == null) {
            println("Задача с ID $id не найдена")
            return
        }

        println("\nТекущие данные задачи:")
        println("Название: ${task.title}")
        println("Описание: ${task.description}")
        println("Приоритет: ${task.priority} (${task.priority.level})")
        println("Статус: ${if (task.isDone) "Выполнено" else "Не выполнено"}")
        println("-".repeat(30))
        println("Оставьте поле пустым, чтобы оставить текущее значение")

        print("Новое название [${task.title}]: ")
        val newTitle = scanner.nextLine().trim().takeIf { it.isNotEmpty() }

        print("Новое описание [${task.description}]: ")
        val newDescription = scanner.nextLine().trim().takeIf { it.isNotEmpty() }

        print("Новый приоритет (1-5) [${task.priority.level}]: ")
        val priorityInput = scanner.nextLine().trim()
        val newPriority = if (priorityInput.isNotEmpty()) {
            val level = priorityInput.toIntOrNull()
            if (level != null && level in 1..5) {
                Priority.fromInt(level)
            } else {
                println("Неверный приоритет, оставляем текущий")
                null
            }
        } else null

        print("Статус (да/нет) [${if (task.isDone) "да" else "нет"}]: ")
        val doneInput = scanner.nextLine().trim().lowercase()
        val newIsDone = when {
            doneInput.isEmpty() -> null
            doneInput in listOf("да", "yes", "y", "1") -> true
            doneInput in listOf("нет", "no", "n", "0") -> false
            else -> {
                println("Неверный статус, оставляем текущий")
                null
            }
        }

        val success = repository.updateTask(id, newTitle, newDescription, newPriority, newIsDone)

        if (success) {
            println("Задача успешно обновлена")
        } else {
            println("Ошибка при обновлении задачи")
        }
    }

    private fun deleteTask() {
        println("\nУДАЛЕНИЕ ЗАДАЧИ")

        val id = readIntInput("Введите ID задачи для удаления: ")
        val task = repository.getTaskById(id)

        if (task == null) {
            println("Задача с ID $id не найдена")
            return
        }

        println("\nЗадача для удаления:")
        println("ID: ${task.id}")
        println("Название: ${task.title}")
        println("Приоритет: ${task.priority.displayName}")

        print("\nВы уверены, что хотите удалить эту задачу? (y/n): ")
        val confirm = scanner.nextLine().trim().lowercase()

        if (confirm in listOf("y", "yes", "да", "д")) {
            val deleted = repository.deleteTask(id)
            if (deleted) {
                println("Задача успешно удалена")
            } else {
                println("Ошибка при удалении задачи")
            }
        } else {
            println("Удаление отменено")
        }
    }

    private fun sortTasks() {
        println("\nСОРТИРОВКА ЗАДАЧ")
        println("Выберите поле для сортировки:")
        println("1 — По дате создания")
        println("2 — По приоритету")
        println("3 — По названию")

        val sortChoice = readIntInput("Ваш выбор (1-3): ", 1, 3)

        print("Порядок сортировки (1 - по возрастанию, 2 - по убыванию): ")
        val orderChoice = readIntInput("Ваш выбор (1-2): ", 1, 2)
        val ascending = orderChoice == 1

        val sortBy = when (sortChoice) {
            1 -> TaskRepository.SortBy.DATE
            2 -> TaskRepository.SortBy.PRIORITY
            3 -> TaskRepository.SortBy.TITLE
            else -> TaskRepository.SortBy.DATE
        }

        val sortedTasks = repository.sortTasks(sortBy, ascending)

        val orderText = if (ascending) "возрастанию" else "убыванию"
        println("\nЗадачи, отсортированные по ${getSortFieldName(sortBy)} ($orderText):")
        TableFormatter.printTasks(sortedTasks)
    }

    private fun getSortFieldName(sortBy: TaskRepository.SortBy): String {
        return when (sortBy) {
            TaskRepository.SortBy.DATE -> "дате создания"
            TaskRepository.SortBy.PRIORITY -> "приоритету"
            TaskRepository.SortBy.TITLE -> "названию"
        }
    }

    private fun saveToFile() {
        println("\nСОХРАНЕНИЕ В ФАЙЛ")
        print("Введите имя файла (по умолчанию tasks.json): ")
        val filename = scanner.nextLine().trim().takeIf { it.isNotEmpty() } ?: "tasks.json"

        repository.saveToFile(filename)
    }

    private fun loadFromFile() {
        println("\nЗАГРУЗКА ИЗ ФАЙЛА")
        print("Введите имя файла (по умолчанию tasks.json): ")
        val filename = scanner.nextLine().trim().takeIf { it.isNotEmpty() } ?: "tasks.json"

        repository.loadFromFile(filename)
    }

    private fun markMultipleTasks() {
        println("\nОТМЕТИТЬ НЕСКОЛЬКО ЗАДАЧ КАК ВЫПОЛНЕННЫЕ")

        val tasks = repository.getAllTasks()
        val notDoneTasks = tasks.filter { !it.isDone }

        if (notDoneTasks.isEmpty()) {
            println("Все задачи уже выполнены!")
            return
        }

        println("\nНевыполненные задачи:")
        TableFormatter.printTasks(notDoneTasks)

        println("\nВведите ID задач через запятую (например: 1,3,5):")
        val input = scanner.nextLine().trim()

        val ids = input.split(",")
            .map { it.trim() }
            .mapNotNull { it.toIntOrNull() }
            .filter { id -> tasks.any { it.id == id && !it.isDone } }

        if (ids.isEmpty()) {
            println("Не указаны корректные ID задач")
            return
        }

        val markedCount = repository.markTasksAsDone(ids)
        println("Отмечено как выполненные: $markedCount задач")
    }

    private fun readIntInput(prompt: String, min: Int? = null, max: Int? = null): Int {
        while (true) {
            print(prompt)
            val input = scanner.nextLine().trim()

            try {
                val value = input.toInt()

                if (min != null && value < min) {
                    println("Значение должно быть не меньше $min")
                    continue
                }

                if (max != null && value > max) {
                    println("Значение должно быть не больше $max")
                    continue
                }

                return value
            } catch (e: NumberFormatException) {
                println("Пожалуйста, введите целое число")
            }
        }
    }
}