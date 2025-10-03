package taskmaster.data.business

import taskmaster.data.*

// CRUD операции
fun createTask(title: String, description: String, priority: String, dueDate: String, category: String): Task {
    val task = Task(
        id = nextId++,
        title = title,
        description = description,
        priority = priority,
        dueDate = dueDate,
        isCompleted = false,
        category = category,
        createdAt = getCurrentDate()
    )
    tasks.add(task)
    return task
}

fun findTaskById(id: Int): Task? {
    return tasks.find { it.id == id }
}

fun updateTask(id: Int, updateFunction: (Task) -> Unit): Boolean {
    val task = findTaskById(id)
    return task?.let {
        if (!it.isCompleted) {
            updateFunction(it)
            true
        } else {
            false
        }
    } ?: false
}

fun deleteTask(id: Int): Boolean {
    val task = findTaskById(id)
    return task?.let {
        tasks.remove(it)
        true
    } ?: false
}

// Валидация данных
fun validateTitle(title: String): Boolean {
    return title.isNotBlank()
}

fun validatePriority(priority: String): Boolean {
    return priorities.contains(priority)
}

fun validateCategory(category: String): Boolean {
    return categories.contains(category)
}

// Поиск и фильтрация
fun searchTasks(query: String): List<Task> {
    val lowerQuery = query.lowercase()
    return tasks.filter {
        it.title.lowercase().contains(lowerQuery) ||
                it.description.lowercase().contains(lowerQuery)
    }
}

fun filterTasksByStatus(completed: Boolean? = null): List<Task> {
    return completed?.let { status ->
        tasks.filter { it.isCompleted == status }
    } ?: tasks
}

fun filterTasksByCategory(category: String): List<Task> {
    return tasks.filter { it.category == category }
}

fun filterTasksByPriority(priority: String): List<Task> {
    return tasks.filter { it.priority == priority }
}

fun getOverdueTasks(): List<Task> {
    return tasks.filter {
        !it.isCompleted && isDateInPast(it.dueDate)
    }
}

// Аналитика
fun getTaskStatistics(): Map<String, Any> {
    val total = tasks.size
    val completed = tasks.count { it.isCompleted }
    val active = total - completed
    val completionRate = if (total > 0) (completed.toDouble() / total * 100) else 0.0

    return mapOf(
        "total" to total,
        "completed" to completed,
        "active" to active,
        "completionRate" to completionRate
    )
}

fun getPriorityDistribution(): Map<String, Int> {
    return tasks.groupingBy { it.priority }
        .eachCount()
        .toSortedMap(compareBy { priorities.indexOf(it) })
}

fun getCategoryDistribution(): Map<String, Int> {
    return tasks.groupingBy { it.category }
        .eachCount()
        .toSortedMap()
}

fun getOverdueCount(): Int {
    return getOverdueTasks().size
}