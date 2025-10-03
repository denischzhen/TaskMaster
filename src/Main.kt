import taskmaster.data.*
import taskmaster.data.business.*
import taskmaster.data.presentation.*

// Главная функция приложения
fun main() {
    println("🚀 Добро пожаловать в TaskMaster!")

    var running = true
    while (running) {
        showMainMenu()
        print("\nВыберите действие: ")

        when (readLine()?.trim()) {
            "1" -> viewTasksFlow()
            "2" -> addTaskFlow()
            "3" -> editTaskFlow()
            "4" -> completeTaskFlow()
            "5" -> deleteTaskFlow()
            "6" -> searchTasksFlow()
            "7" -> displayStatistics()
            "0" -> {
                println("\n👋 До свидания!")
                running = false
            }
            else -> println("❌ Неверный выбор. Попробуйте снова.")
        }

        if (running) {
            println("\nНажмите Enter для продолжения...")
            readLine()
        }
    }
}