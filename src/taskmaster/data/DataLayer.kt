package taskmaster.data

// Структуры данных
data class Task(
    val id: Int,
    var title: String,
    var description: String,
    var priority: String,
    var dueDate: String,
    var isCompleted: Boolean,
    var category: String,
    val createdAt: String
)

// Глобальные коллекции
val tasks = mutableListOf<Task>()
var nextId = 1

// Справочники данных
val priorities = listOf("Низкий 🔵", "Средний 🟡", "Высокий 🟠", "Срочный 🔴")
val categories = mutableListOf("Работа", "Личное", "Учеба", "Здоровье", "Финансы")

// Вспомогательные функции
fun getCurrentDate(): String {
    val formatter = java.text.SimpleDateFormat("dd.MM.yyyy")
    return formatter.format(java.util.Date())
}

fun isValidDate(date: String): Boolean {
    return try {
        val formatter = java.text.SimpleDateFormat("dd.MM.yyyy")
        formatter.isLenient = false
        formatter.parse(date)
        true
    } catch (e: Exception) {
        false
    }
}

fun isDateInPast(date: String): Boolean {
    val formatter = java.text.SimpleDateFormat("dd.MM.yyyy")
    val taskDate = formatter.parse(date)
    val currentDate = formatter.parse(getCurrentDate())
    return taskDate.before(currentDate)
}