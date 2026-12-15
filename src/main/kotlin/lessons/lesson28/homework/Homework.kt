package lessons.lesson28.homework

import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.Temporal
import java.util.Locale

private val lastBoomerDate = LocalDate.of(1964, 12, 31)
private val firstBoomerDate = LocalDate.of(1946, 1, 1)
private val firstZoomerDate = LocalDate.of(1997, 1, 1)
private val lastZoomerDate = LocalDate.of(2012, 12, 31)

//Задача 4
fun printCustom(value: Temporal) {
    println(formatCustom(value))
}

fun printIso(value: Temporal) {
    println(formatIso(value))
}

private fun formatCustom(value: Temporal): String = when (value) {
    is Instant -> formatCustom(value.atOffset(ZoneOffset.UTC))
    is ZonedDateTime -> value.custom("dd.MM.uuuu HH:mm:ss XXX '['VV']'")
    is OffsetDateTime -> value.custom("dd.MM.uuuu HH:mm:ss XXX")
    is LocalDateTime -> value.custom("dd.MM.uuuu HH:mm:ss")
    is LocalDate -> value.custom("dd.MM.uuuu")
    is OffsetTime -> value.custom("HH:mm:ss XXX")
    is LocalTime -> value.custom("HH:mm:ss")
    is YearMonth -> value.custom("MM.uuuu")
    is Year -> value.custom("uuuu")
    else -> value.toString()
}

private fun Temporal.custom(pattern: String): String =
    DateTimeFormatter.ofPattern(pattern, Locale.ROOT).format(this)

private fun formatIso(value: Temporal): String {
    val formatter = when (value) {
        is Instant -> DateTimeFormatter.ISO_INSTANT
        is ZonedDateTime -> DateTimeFormatter.ISO_ZONED_DATE_TIME
        is OffsetDateTime -> DateTimeFormatter.ISO_OFFSET_DATE_TIME
        is LocalDateTime -> DateTimeFormatter.ISO_LOCAL_DATE_TIME
        is LocalDate -> DateTimeFormatter.ISO_LOCAL_DATE
        is OffsetTime -> DateTimeFormatter.ISO_OFFSET_TIME
        is LocalTime -> DateTimeFormatter.ISO_LOCAL_TIME
        else -> return value.toString()
    }
    return formatter.format(value)
}

//Задача 6
fun LocalDate.identifyGeneration() {
    println(when (this) {
        in firstBoomerDate..lastBoomerDate -> "Бумер"
        in firstZoomerDate..lastZoomerDate -> "Зумер"
        else -> "Не определено"
    })
}

fun main(args: Array<String>) {
    //Задача 1
    val timestamp = Instant.now()
    println(timestamp)

    //Задача 2
    // Дату рождения можно передать аргументом в формате yyyy-MM-dd.
    val birthday = args.firstOrNull()?.let { LocalDate.parse(it) }
        ?: LocalDate.of(2000, 5, 20)

    //Задача 3
    val today = LocalDate.now()
    require(!birthday.isAfter(today)) { "Дата рождения не может быть в будущем" }
    println(Period.between(birthday, today).years)

    //Задача 5
    val date = LocalDate.of(2024, 2, 25)
    val time = LocalTime.of(14, 30, 45)
    val dateTime = date.atTime(time)
    val offset = ZoneOffset.ofHours(3)
    val examples = listOf(
        date, time, dateTime, time.atOffset(offset), dateTime.atOffset(offset),
        dateTime.atZone(ZoneId.of("Europe/Moscow")),
        Instant.parse("2024-02-25T11:30:45Z"), YearMonth.from(date), Year.from(date),
    )
    for (value in examples) {
        printCustom(value)
        printIso(value)
    }
    check(formatCustom(time) == "14:30:45")
    check(formatIso(time.atOffset(offset)) == "14:30:45+03:00")

    //Задача 6
    firstBoomerDate.identifyGeneration()
    lastZoomerDate.identifyGeneration()
    LocalDate.of(1980, 1, 1).identifyGeneration()

    //Задача 7
    val ordinaryYear = LocalDate.of(2023, 2, 25)
    val leapYear = LocalDate.of(2024, 2, 25)
    val monthDay = DateTimeFormatter.ofPattern("MM-dd", Locale.ROOT)

    //Задача 8
    val first = ordinaryYear.plusDays(10).format(monthDay)
    println(first)
    check(first == "03-07")

    //Задача 9
    val second = leapYear.plusDays(10).format(monthDay)
    println(second)
    check(second == "03-06")
    println("В високосном году есть 29 февраля, поэтому результат на день раньше.")
}
