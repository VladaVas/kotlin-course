package lessons.lesson24.homework

class Person(val name: String, val age: Int) {
    var email: String = ""
}

class Employee(val name: String, val age: Int, val position: String) {
    var email: String = ""
    var department: String = "General"
}

//Задача 1
fun timeTracker(action: () -> Unit): Long {
    val start = System.currentTimeMillis()
    action()
    val end = System.currentTimeMillis()
    return end - start
}

//Задача 3
fun printPerson(person: Person) {
    with(person) {
        println(
            """
            Данные человека
              Имя: $name
              Возраст: $age
              Почта: $email
            """.trimIndent()
        )
    }
}

//Задача 6
fun Person?.toEmployee(position: String): Employee? {
    return this?.let { person ->
        Employee(person.name, person.age, position).apply {
            email = person.email
        }
    }
}

fun main() {
    //Задача 1
    val numbers = List(100_000) { (0..10_000).random() }
    val elapsedMillis = timeTracker {
        numbers.sorted()
    }
    println("Сортировка заняла $elapsedMillis мс")

    //Задача 2
    val employee = Employee("Анна", 28, "Разработчик").apply {
        email = "anna@example.com"
        department = "Разработка"
    }
    println("${employee.name}: ${employee.email}, отдел ${employee.department}")

    //Задача 3
    val person = Person("Иван", 30).also {
        it.email = "ivan@example.com"
        printPerson(it)
    }

    //Задача 4
    val employeeFromWith = with(person) {
        val personEmail = email
        Employee(name, age, "Аналитик").apply {
            email = personEmail
        }
    }
    println("with: ${employeeFromWith.name}, ${employeeFromWith.position}, ${employeeFromWith.email}")

    //Задача 5
    val employeeFromRun = person.run {
        val personEmail = email
        Employee(name, age, "Тестировщик").apply {
            email = personEmail
        }
    }
    println("run: ${employeeFromRun.name}, ${employeeFromRun.position}, ${employeeFromRun.email}")

    //Задача 6
    val employeeFromLet = person.toEmployee("Инженер")
    val missingPerson: Person? = null
    println("let: ${employeeFromLet?.name}, ${employeeFromLet?.position}, ${employeeFromLet?.email}")
    println("let для отсутствующего Person: ${missingPerson.toEmployee("Инженер")}")
}
