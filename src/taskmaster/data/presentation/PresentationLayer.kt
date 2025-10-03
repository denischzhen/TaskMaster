package taskmaster.data.presentation

import taskmaster.data.*
import taskmaster.data.business.*

// Форматирование вывода
fun formatTask(task: Task): String {
    val status = if (task.isCompleted) "✅ ВЫПОЛНЕНО" else "⏳ АКТИВНА"
    val overdue = if (!task.isCompleted && isDateInPast(task.dueDate)) " 🔥 ПРОСРОЧЕНА" else ""

    return """
        ┌─────────────────────────────────────────────────────
        │ ID: ${task.id} | Статус: $status$overdue
        │ Задача: ${task.title}
        │ Описание: ${task.description.ifBlank { "нет описания" }}
        │ Приоритет: ${task.priority}
        │ Категория: ${task.category}
        │ Дата выполнения: ${task.dueDate}
        │ Дата создания: ${task.createdAt}
        └─────────────────────────────────────────────────────
    """.trimIndent()
}

fun formatTaskList(taskList: List<Task>): String {
    return if (taskList.isEmpty()) {
        "📭 Задачи не найдены"
    } else {
        taskList.joinToString("\n\n") { formatTask(it) }
    }
}

fun displayStatistics() {
    val stats = getTaskStatistics()
    val priorityDist = getPriorityDistribution()
    val categoryDist = getCategoryDistribution()

    println("""
        📊 СТАТИСТИКА ЗАДАЧ
        ┌─────────────────────────────────────
        │ Всего задач: ${stats["total"]}
        │ Выполнено: ${stats["completed"]} (${"%.1f".format(stats["completionRate"])}%)
        │ Активных: ${stats["active"]}
        │ Просрочено: ${getOverdueCount()}
        │
        │ 📈 РАСПРЕДЕЛЕНИЕ ПО ПРИОРИТЕТАМ:
        ${priorityDist.entries.joinToString("\n") { "│   ${it.key}: ${it.value}" }}
        │
        │ 📂 РАСПРЕДЕЛЕНИЕ ПО КАТЕГОРИЯМ:
        ${categoryDist.entries.joinToString("\n") { "│   ${it.key}: ${it.value}" }}
        └─────────────────────────────────────
    """.trimIndent())
}

// Обработка ввода
fun readNonEmptyString(prompt: String): String {
    while (true) {
        print(prompt)
        val input = readLine()?.trim()
        if (!input.isNullOrBlank()) {
            return input
        }
        println("❌ Ошибка: поле не может быть пустым")
    }
}

fun selectFromList(options: List<String>, prompt: String): String {
    println(prompt)
    options.forEachIndexed { index, option ->
        println("${index + 1}. $option")
    }

    while (true) {
        print("Выберите вариант (1-${options.size}): ")
        val input = readLine()?.toIntOrNull()
        if (input != null && input in 1..options.size) {
            return options[input - 1]
        }
        println("❌ Ошибка: введите число от 1 до ${options.size}")
    }
}

fun readDate(prompt: String): String {
    while (true) {
        print(prompt)
        val input = readLine()?.trim()
        if (!input.isNullOrBlank() && isValidDate(input)) {
            return input
        }
        println("❌ Ошибка: введите дату в формате dd.MM.yyyy (например, 25.12.2024)")
    }
}

fun readInt(prompt: String): Int {
    while (true) {
        print(prompt)
        val input = readLine()?.toIntOrNull()
        if (input != null) {
            return input
        }
        println("❌ Ошибка: введите целое число")
    }
}

fun confirmAction(message: String): Boolean {
    print("$message (y/n): ")
    return readLine()?.trim()?.lowercase() == "y"
}

// Интерфейс пользователя
fun showMainMenu() {
    println("""
        
        🎯 TASKMASTER - СИСТЕМА УПРАВЛЕНИЯ ЗАДАЧАМИ
        ┌─────────────────────────────────────
        │ 1. 📋 Просмотреть все задачи
        │ 2. 📝 Добавить новую задачу
        │ 3. ✏️  Редактировать задачу
        │ 4. ✅ Отметить как выполненную
        │ 5. 🗑️  Удалить задачу
        │ 6. 🔍 Поиск задач
        │ 7. 📊 Статистика
        │ 0. 🚪 Выход
        └─────────────────────────────────────
    """.trimIndent())
}

fun addTaskFlow() {
    println("\n📝 ДОБАВЛЕНИЕ НОВОЙ ЗАДАЧИ")

    val title = readNonEmptyString("Название задачи: ")
    val description = readNonEmptyString("Описание (опционально): ")
    val priority = selectFromList(priorities, "\n🎯 ВЫБЕРИТЕ ПРИОРИТЕТ:")
    val category = selectFromList(categories, "\n📂 ВЫБЕРИТЕ КАТЕГОРИЮ:")
    val dueDate = readDate("Дата выполнения (dd.MM.yyyy): ")

    val task = createTask(title, description, priority, dueDate, category)
    println("\n✅ Задача успешно создана!")
    println(formatTask(task))
}

fun viewTasksFlow() {
    println("\n📋 СПИСОК ВСЕХ ЗАДАЧ")

    if (tasks.isEmpty()) {
        println("📭 Задачи отсутствуют")
        return
    }

    val filteredTasks = when (selectFromList(listOf("Все задачи", "Только активные", "Только выполненные"), "\n🔍 ФИЛЬТР ПО СТАТУСУ:")) {
        "Только активные" -> filterTasksByStatus(false)
        "Только выполненные" -> filterTasksByStatus(true)
        else -> tasks
    }

    println("\n${formatTaskList(filteredTasks)}")
}

fun editTaskFlow() {
    println("\n✏️ РЕДАКТИРОВАНИЕ ЗАДАЧИ")

    if (tasks.isEmpty()) {
        println("📭 Задачи отсутствуют")
        return
    }

    val taskId = readInt("Введите ID задачи для редактирования: ")
    val task = findTaskById(taskId)

    if (task == null) {
        println("❌ Задача с ID $taskId не найдена")
        return
    }

    if (task.isCompleted) {
        println("❌ Невозможно редактировать выполненную задачу")
        return
    }

    println("Текущие данные задачи:")
    println(formatTask(task))

    val success = updateTask(taskId) { taskToUpdate ->
        println("\nВведите новые данные (оставьте пустым для сохранения текущего значения):")

        print("Новое название [${taskToUpdate.title}]: ")
        val newTitle = readLine()?.trim()
        if (!newTitle.isNullOrBlank()) {
            taskToUpdate.title = newTitle
        }

        print("Новое описание [${taskToUpdate.description}]: ")
        val newDescription = readLine()?.trim()
        if (newDescription != null) {
            taskToUpdate.description = newDescription
        }

        if (confirmAction("Изменить приоритет?")) {
            taskToUpdate.priority = selectFromList(priorities, "Выберите новый приоритет:")
        }

        if (confirmAction("Изменить категорию?")) {
            taskToUpdate.category = selectFromList(categories, "Выберите новую категорию:")
        }

        if (confirmAction("Изменить дату выполнения?")) {
            taskToUpdate.dueDate = readDate("Новая дата выполнения (dd.MM.yyyy): ")
        }
    }

    if (success) {
        println("\n✅ Задача успешно обновлена!")
        println(formatTask(findTaskById(taskId)!!))
    }
}

fun completeTaskFlow() {
    println("\n✅ ОТМЕТКА О ВЫПОЛНЕНИИ")

    if (tasks.isEmpty()) {
        println("📭 Задачи отсутствуют")
        return
    }

    val taskId = readInt("Введите ID задачи для отметки о выполнении: ")
    val task = findTaskById(taskId)

    if (task == null) {
        println("❌ Задача с ID $taskId не найдена")
        return
    }

    if (task.isCompleted) {
        println("ℹ️ Задача уже выполнена")
        return
    }

    if (confirmAction("Отметить задачу '${task.title}' как выполненную?")) {
        task.isCompleted = true
        println("✅ Задача успешно отмечена как выполненная!")
    }
}

fun deleteTaskFlow() {
    println("\n🗑️ УДАЛЕНИЕ ЗАДАЧИ")

    if (tasks.isEmpty()) {
        println("📭 Задачи отсутствуют")
        return
    }

    val taskId = readInt("Введите ID задачи для удаления: ")
    val task = findTaskById(taskId)

    if (task == null) {
        println("❌ Задача с ID $taskId не найдена")
        return
    }

    println("Задача для удаления:")
    println(formatTask(task))

    if (confirmAction("Вы уверены, что хотите удалить эту задачу?")) {
        if (deleteTask(taskId)) {
            println("✅ Задача успешно удалена!")
        } else {
            println("❌ Ошибка при удалении задачи")
        }
    }
}

fun searchTasksFlow() {
    println("\n🔍 ПОИСК ЗАДАЧ")

    if (tasks.isEmpty()) {
        println("📭 Задачи отсутствуют")
        return
    }

    when (selectFromList(listOf("Поиск по тексту", "Фильтр по категории", "Фильтр по приоритету", "Просроченные задачи"), "ВЫБЕРИТЕ ТИП ПОИСКА:")) {
        "Поиск по тексту" -> {
            val query = readNonEmptyString("Введите текст для поиска: ")
            val results = searchTasks(query)
            println("\n🔍 РЕЗУЛЬТАТЫ ПОИСКА:")
            println(formatTaskList(results))
        }
        "Фильтр по категории" -> {
            val category = selectFromList(categories, "ВЫБЕРИТЕ КАТЕГОРИЮ:")
            val results = filterTasksByCategory(category)
            println("\n📂 ЗАДАЧИ В КАТЕГОРИИ '$category':")
            println(formatTaskList(results))
        }
        "Фильтр по приоритету" -> {
            val priority = selectFromList(priorities, "ВЫБЕРИТЕ ПРИОРИТЕТ:")
            val results = filterTasksByPriority(priority)
            println("\n🎯 ЗАДАЧИ С ПРИОРИТЕТОМ '$priority':")
            println(formatTaskList(results))
        }
        "Просроченные задачи" -> {
            val results = getOverdueTasks()
            println("\n🔥 ПРОСРОЧЕННЫЕ ЗАДАЧИ:")
            println(formatTaskList(results))

            if (results.isNotEmpty() && confirmAction("Хотите отметить некоторые из них как выполненные?")) {
                results.forEach { task ->
                    if (confirmAction("Отметить '${task.title}' как выполненную?")) {
                        task.isCompleted = true
                        println("✅ Задача отмечена как выполненная")
                    }
                }
            }
        }
    }
}