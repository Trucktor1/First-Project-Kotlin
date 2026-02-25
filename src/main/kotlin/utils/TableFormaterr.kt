package utils

import data.Task

object TableFormatter {
    private const val ID_WIDTH = 5
    private const val TITLE_WIDTH = 30
    private const val PRIORITY_WIDTH = 10
    private const val DONE_WIDTH = 8
    private const val DATE_WIDTH = 16

    fun printTasks(tasks: List<Task>) {
        if (tasks.isEmpty()) {
            println("📋 Список задач пуст")
            return
        }

        // Заголовок таблицы
        println("┌─────┬──────────────────────────────┬──────────┬────────┬──────────────────┐")
        println("│ ID  │ Название                      │ Приоритет│ Выполн │ Дата создания   │")
        println("├─────┼──────────────────────────────┼──────────┼────────┼──────────────────┤")

        // Строки с задачами
        tasks.forEach { task ->
            val idStr = task.id.toString().padEnd(ID_WIDTH - 1)
            val titleStr = task.title.take(TITLE_WIDTH - 2).padEnd(TITLE_WIDTH - 2)
            val priorityStr = "${task.priority.displayName} (${task.priority.level})".padEnd(PRIORITY_WIDTH - 2)
            val doneStr = task.getDoneStatus().padEnd(DONE_WIDTH - 2)
            val dateStr = task.getFormattedDate().padEnd(DATE_WIDTH - 2)

            println("│ $idStr│ $titleStr │ $priorityStr │ $doneStr │ $dateStr │")
        }

        println("└─────┴──────────────────────────────┴──────────┴────────┴──────────────────┘")
        println("Всего задач: ${tasks.size}")
    }

    fun printSearchResults(tasks: List<Task>, criteria: String) {
        println("\n🔍 Результаты поиска по критерию: $criteria")
        if (tasks.isEmpty()) {
            println("Задачи не найдены")
        } else {
            printTasks(tasks)
        }
    }
}