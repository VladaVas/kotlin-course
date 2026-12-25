package lessons.lesson23.homework

import java.math.BigInteger

//Задача 1
fun averageOfEvenNumbers(numbers: List<Int>): Double {
    require(numbers.isNotEmpty()) { "Список не должен быть пустым" }
    // average() возвращает NaN, если чётных чисел нет.
    return numbers.filter { it % 2 == 0 }.average()
}

//Задача 1.1
val averageAnonymous = fun(numbers: List<Int>): Double = averageOfEvenNumbers(numbers)

//Задача 1.2
val averageTyped: (List<Int>) -> Double = { numbers -> averageOfEvenNumbers(numbers) }

//Задача 1.3
val averageInferred = { numbers: List<Int> -> averageOfEvenNumbers(numbers) }

//Задача 2
fun sumDigits(number: BigInteger): Long {
    require(number.signum() > 0) { "Число должно быть больше нуля" }
    return number.toString().sumOf { digit -> digit.digitToInt().toLong() }
}

//Задача 2.1
val sumDigitsAnonymous = fun(number: BigInteger): Long = sumDigits(number)

//Задача 2.2
val sumDigitsTyped: (BigInteger) -> Long = { number -> sumDigits(number) }

//Задача 2.3
val sumDigitsInferred = { number: BigInteger -> sumDigits(number) }

//Задача 3
fun List<Int>.findDuplicates(): Set<Int> {
    val seen = mutableSetOf<Int>()
    val duplicates = mutableSetOf<Int>()

    for (number in this) {
        if (!seen.add(number)) {
            duplicates.add(number)
        }
    }

    return duplicates
}

//Задача 3.1
val duplicatesAnonymous = fun List<Int>.(): Set<Int> = findDuplicates()

//Задача 3.2
val duplicatesTyped: List<Int>.() -> Set<Int> = { findDuplicates() }

fun main() {
    //Задача 1.4
    for (average in listOf(averageAnonymous, averageTyped, averageInferred)) {
        check(average(listOf(1, 2, 4, 7)) == 3.0)
        check(average(listOf(-2, 0, 3, 4, 4)) == 1.5)
        check(average(listOf(1, 3, 5)).isNaN())
        check(runCatching { average(emptyList()) }.exceptionOrNull() is IllegalArgumentException)
    }
    println("Задача 1: проверки пройдены")

    //Задача 2.4
    for (sum in listOf(sumDigitsAnonymous, sumDigitsTyped, sumDigitsInferred)) {
        check(sum(BigInteger("9")) == 9L)
        check(sum(BigInteger("1002")) == 3L)
        check(sum(BigInteger("123456789012345678901234567890")) == 135L)
        check(runCatching { sum(BigInteger.ZERO) }.exceptionOrNull() is IllegalArgumentException)
        check(runCatching { sum(BigInteger("-12")) }.exceptionOrNull() is IllegalArgumentException)
    }
    println("Задача 2: проверки пройдены")

    //Задача 3.3
    for (duplicates in listOf(duplicatesAnonymous, duplicatesTyped)) {
        check(duplicates(listOf(2, 1, 2, 3, 1, 2)) == setOf(1, 2))
        check(duplicates(listOf(-1, 0, -1, 0)) == setOf(-1, 0))
        check(duplicates(listOf(1, 2, 3)).isEmpty())
        check(duplicates(emptyList()).isEmpty())
    }
    println("Задача 3: проверки пройдены")
}
