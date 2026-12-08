package lessons.higherorderfunctions.homework

//Задача 1
fun reportStatus(success: Boolean, report: (String) -> Unit): Int {
    report(if (success) "Операция выполнена" else "Ошибка операции")
    return if (success) 0 else 1
}

//Задача 2
fun Int.buildLabels(builder: Int.(String) -> List<String>): List<String> {
    return builder("Элемент")
}

//Задача 3
fun <T, R> T.transform(action: T.() -> R): R = action()

//Задача 4
fun rememberText(text: String): () -> String = { text }

//Задача 5
fun <T> T.asMessageHandler(): (String) -> T {
    val value = this
    return { message ->
        println(message)
        value
    }
}

//Задача 6
object Colors {
    const val RESET = "\u001B[0m"
    const val RED = "\u001B[31m"
    const val GREEN = "\u001B[32m"
    const val YELLOW = "\u001B[33m"
    const val BLUE = "\u001B[34m"
    const val PURPLE = "\u001B[35m"
    const val CYAN = "\u001B[36m"
    const val WHITE = "\u001B[37m"
}

fun String.colorize(color: String): String = "$color$this${Colors.RESET}"

fun String.colorizeWords(colorWord: (String) -> String) {
    val words = split(' ').filter { it.isNotEmpty() }
    println(words.joinToString(" ", transform = colorWord))
}

fun colorByWordProperties(word: String): String {
    val color = when {
        word.firstOrNull()?.isUpperCase() == true -> Colors.RED
        word.length < 3 -> Colors.GREEN
        word.length > 6 -> Colors.YELLOW
        word.length % 2 == 0 -> Colors.BLUE
        else -> Colors.PURPLE
    }
    return word.colorize(color)
}

fun cyclicWordColorizer(colors: List<String>): (String) -> String {
    require(colors.isNotEmpty())
    var index = 0

    return { word ->
        val coloredWord = word.colorize(colors[index])
        index++
        if (index == colors.size) {
            index = 0
        }
        coloredWord
    }
}

fun alternatingWordColorizer(colors: List<String>): (String) -> String {
    require(colors.isNotEmpty())
    if (colors.size == 1) {
        return { word -> word.colorize(colors[0]) }
    }

    var index = 0
    val increment: () -> Unit = { index++ }
    val decrement: () -> Unit = { index-- }
    var moveIndex = increment

    return { word ->
        val coloredWord = word.colorize(colors[index])
        if (index == colors.lastIndex) {
            moveIndex = decrement
        } else if (index == 0) {
            moveIndex = increment
        }
        moveIndex()
        coloredWord
    }
}

fun main() {
    check(reportStatus(true, ::println) == 0)
    check(reportStatus(false, ::println) == 1)
    check(2.buildLabels { prefix -> List(this) { index -> "$prefix ${index + 1}" } } ==
        listOf("Элемент 1", "Элемент 2"))
    check("Kotlin".transform { length } == 6)
    check(rememberText("Привет")() == "Привет")
    check(42.asMessageHandler()("Получили сообщение") == 42)

    val colors = listOf(Colors.CYAN, Colors.YELLOW, Colors.WHITE)
    val words = List(7) { "слово" }
    check(words.map(cyclicWordColorizer(colors)) ==
        listOf(0, 1, 2, 0, 1, 2, 0).map { "слово".colorize(colors[it]) })
    check(words.map(alternatingWordColorizer(colors)) ==
        listOf(0, 1, 2, 1, 0, 1, 2).map { "слово".colorize(colors[it]) })
    check(words.map(alternatingWordColorizer(listOf(Colors.RED))).all { it == "слово".colorize(Colors.RED) })
    check(listOf("Код", "он", "функция", "цикл", "слово").map(::colorByWordProperties) ==
        listOf("Код".colorize(Colors.RED), "он".colorize(Colors.GREEN), "функция".colorize(Colors.YELLOW),
            "цикл".colorize(Colors.BLUE), "слово".colorize(Colors.PURPLE)))

    val text = "Функции высшего порядка помогают передавать действия и менять правила обработки слов"
    text.colorizeWords(::colorByWordProperties)
    text.colorizeWords(cyclicWordColorizer(colors))
    text.colorizeWords(alternatingWordColorizer(colors))
}
