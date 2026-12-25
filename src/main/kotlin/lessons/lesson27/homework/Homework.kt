package lessons.lesson27.homework

//Задача 1
enum class TestStatus { PASSED, BROKEN, FAILED }

enum class PropertyType(val displayName: String) {
    APARTMENT("Квартира"),
    ROOM("Комната"),
    HOUSE("Дом"),
    STUDIO("Студия"),
    TOWNHOUSE("Таунхаус"),
}

// Данные NASA: https://nssdc.gsfc.nasa.gov/planetary/factsheet/
enum class Planet(val distanceFromSunAu: Double, val massKg: Double) {
    MERCURY(0.387, 3.30e23),
    VENUS(0.723, 4.87e24),
    EARTH(1.0, 5.97e24),
    MARS(1.52, 6.42e23),
    JUPITER(5.20, 1.898e27),
    SATURN(9.57, 5.68e26),
    URANUS(19.17, 8.68e25),
    NEPTUNE(30.18, 1.02e26),
}

//Задача 2
fun printPropertyTypes() {
    PropertyType.entries.sortedBy { it.name.length }.forEach { println(it.displayName) }
}

//Задача 3
fun runTest(test: () -> Unit): TestStatus {
    return try {
        test()
        TestStatus.PASSED
    } catch (_: AssertionError) {
        TestStatus.FAILED
    } catch (_: Exception) {
        TestStatus.BROKEN
    }
}

//Задача 4
fun findPlanet(predicate: (Planet) -> Boolean): Planet {
    return Planet.entries.first(predicate)
}

//Дополнительная задача 1
enum class Colors(val value: String) {
    RED_COLOR("\u001B[31m"),
    YELLOW_COLOR("\u001B[33m"),
    GREEN_COLOR("\u001B[32m"),
    RESET_COLOR("\u001B[0m"),
}

enum class TrafficLightSignal(val color: Colors, val duration: Long, val blinkTimes: Int? = null) {
    RED(Colors.RED_COLOR, 4_000),
    YELLOW(Colors.YELLOW_COLOR, 2_000),
    GREEN(Colors.GREEN_COLOR, 3_000, 4),
}

const val LIGHT_SYMBOL = "\u25CF"

fun showSignal(signal: TrafficLightSignal, altDuration: Long? = null) {
    print("\r${signal.color.value}$LIGHT_SYMBOL${Colors.RESET_COLOR.value}")
    System.out.flush()
    Thread.sleep(altDuration ?: signal.duration)
}

fun clear() {
    print("\r    \r")
    System.out.flush()
    Thread.sleep(300)
}

fun runTrafficLight() {
    while (true) {
        for (signal in TrafficLightSignal.entries) {
            showSignal(signal)
            clear()
            repeat(signal.blinkTimes ?: 0) {
                showSignal(signal, 300)
                clear()
            }
        }
    }
}

//Дополнительная задача 2
enum class CoffeeType(
    val cost: Double,
    val coffeeBase: String,
    val recommendedSugar: Int,
    val hasMilk: Boolean = false,
) {
    ESPRESSO(2.50, "Espresso", 0),
    LATTE(3.00, "Latte", 2, true),
    CAPPUCCINO(2.75, "Cappuccino", 1, true),
    AMERICANO(2.25, "Americano", 0),
    NESCAFE_CLASSIC(2.00, "Nescafe classic", 1);

    fun description(): String {
        val milk = if (hasMilk) "with milk" else "without milk"
        return "The $coffeeBase $milk costs \$$cost and is best with $recommendedSugar spoons of sugar."
    }
}

enum class CharacterTypes(val coffee: CoffeeType) {
    CTO(CoffeeType.ESPRESSO),
    UX_UI(CoffeeType.LATTE),
    CRM(CoffeeType.CAPPUCCINO),
    GAME_DEV(CoffeeType.LATTE),
    TEAM_LEAD(CoffeeType.ESPRESSO),
    BACKEND_DEV(CoffeeType.AMERICANO),
    PM(CoffeeType.CAPPUCCINO),
    SYSADMIN(CoffeeType.AMERICANO),
    QA(CoffeeType.NESCAFE_CLASSIC),
}

fun recommendCoffee(visitor: CharacterTypes): CoffeeType = visitor.coffee

fun main(args: Array<String>) {
    if (args.firstOrNull() == "--traffic-light") {
        runTrafficLight()
        return
    }

    printPropertyTypes()
    check(runTest {} == TestStatus.PASSED)
    check(runTest { throw AssertionError("Проверка не прошла") } == TestStatus.FAILED)
    check(runTest { error("Ошибка подготовки") } == TestStatus.BROKEN)
    check(findPlanet { it.distanceFromSunAu > 1.0 } == Planet.MARS)
    check(findPlanet { it.massKg > 1e27 } == Planet.JUPITER)
    check(runCatching { findPlanet { it.distanceFromSunAu > 100.0 } }
        .exceptionOrNull() is NoSuchElementException)
    check(recommendCoffee(CharacterTypes.QA) == CoffeeType.NESCAFE_CLASSIC)
    for (visitor in CharacterTypes.entries) {
        println("${visitor.name}: ${recommendCoffee(visitor).description()}")
    }
}
