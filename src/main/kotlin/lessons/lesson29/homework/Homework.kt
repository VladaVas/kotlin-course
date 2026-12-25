package lessons.lesson29.homework

import com.google.gson.GsonBuilder
import java.io.File

//Задача 1
enum class CharacterTypes {
    CTO,
    UX_UI,
    CRM,
    FRONTEND_DEV,
    TEAM_LEAD,
    BACKEND_DEV,
    PM,
    SYSADMIN,
    QA,
}

data class Employee(
    val name: String,
    val isEmployed: Boolean,
    val birthDate: String,
    val position: CharacterTypes,
    val subordinates: List<Employee> = emptyList(),
)

//Задача 2
fun createTeam(): Employee {
    val frontendTeam = listOf(
        Employee("Анна", true, "1998-04-12", CharacterTypes.FRONTEND_DEV),
        Employee("Олег", true, "1996-08-20", CharacterTypes.UX_UI),
    )
    val backendTeam = listOf(
        Employee("Иван", true, "1995-06-15", CharacterTypes.BACKEND_DEV),
        Employee("Мария", true, "1999-11-03", CharacterTypes.QA),
    )
    val frontendLead = Employee("Елена", true, "1990-03-10", CharacterTypes.TEAM_LEAD, frontendTeam)
    val backendLead = Employee("Дмитрий", true, "1989-07-22", CharacterTypes.TEAM_LEAD, backendTeam)
    val pm = Employee("Алексей", true, "1992-09-05", CharacterTypes.PM, listOf(frontendLead, backendLead))
    val crm = Employee("Ольга", true, "1994-02-18", CharacterTypes.CRM)
    return Employee("Сергей", true, "1985-01-25", CharacterTypes.CTO, listOf(pm, crm))
}

private val gson = GsonBuilder().setPrettyPrinting().create()

//Задача 3
fun saveEmployee(cto: Employee, file: File = File("employees.json")) {
    val json = gson.toJson(cto)
    file.writeText(json)
}

//Задача 4
fun readEmployee(file: File = File("employees.json")): Employee {
    val json = file.readText()
    val employee = gson.fromJson(json, Employee::class.java)
    println(employee)
    return employee
}

//Задача 5
fun flattenEmployees(employee: Employee): List<Employee> {
    val result = mutableListOf(employee.copy(subordinates = emptyList()))
    for (subordinate in employee.subordinates) {
        result.addAll(flattenEmployees(subordinate))
    }
    return result
}

fun printEmployeesByPosition(file: File = File("employees.json")) {
    val cto = gson.fromJson(file.readText(), Employee::class.java)
    val groups = flattenEmployees(cto).groupBy { it.position }
    for ((position, employees) in groups) {
        println("$position: ${employees.joinToString(", ") { it.name }}")
    }
}

fun main() {
    //Задача 2
    val cto = createTeam()

    //Задача 3
    saveEmployee(cto)

    //Задача 4
    val restored = readEmployee()
    check(restored == cto)

    //Задача 5
    printEmployeesByPosition()
    val employees = flattenEmployees(restored)
    check(employees.size == 9)
    check(employees.all { it.subordinates.isEmpty() })
    check(employees.count { it.position == CharacterTypes.TEAM_LEAD } == 2)
}
