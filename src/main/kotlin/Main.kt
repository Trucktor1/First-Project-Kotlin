import menu.MenuController

fun main() {
    println("""
        ╔══════════════════════════════════════════╗
        ║     ДОБРО ПОЖАЛОВАТЬ В МЕНЕДЖЕР ЗАДАЧ    ║
        ╚══════════════════════════════════════════╝
    """.trimIndent())

    val menuController = MenuController()
    menuController.start()
}