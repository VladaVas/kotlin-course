package lessons.lesson26.homework

import java.io.File
import java.nio.file.Files
import java.nio.file.LinkOption

fun main() {
    val workspace = Files.createTempDirectory("lesson26-").resolve("workspace").toFile()

    //Задача 1
    File(workspace, "task1/example.txt").apply {
        parentFile.mkdirs()
        writeText("Hello, Kotlin!")
        check(exists())
    }

    //Задача 2
    File(workspace, "task2/testDir").apply {
        mkdirs()
        check(isDirectory)
        println(absolutePath)
    }

    //Задача 3
    workspace.resolve("task3/structure").resolve("myDir").apply {
        resolve("subDir1").mkdirs()
        resolve("subDir2").mkdirs()
        check(resolve("subDir1").isDirectory && resolve("subDir2").isDirectory)
    }

    //Задача 4
    workspace.resolve("task4").apply {
        resolve("temp/nested/deeper").mkdirs()
        resolve("temp/first.txt").writeText("First")
        resolve("temp/nested/deeper/second.txt").writeText("Second")
        check(deleteRecursively())
        check(!exists())
    }

    //Задача 5
    workspace.resolve("task5/config/config.txt").apply {
        parentFile.mkdirs()
        writeText("language=Kotlin\nmode=development\nport=8080")
        useLines { lines -> lines.forEach { println(it.substringAfter('=')) } }
    }

    //Задача 6
    val entries = workspace.walkTopDown().drop(1).toList()
    entries.filter { it.isDirectory }.forEach { println(it.relativeTo(workspace)) }
    entries.filter { it.isFile }.forEach { println(it.relativeTo(workspace)) }

    //Задача 7
    workspace.resolve("task7/docs/readme.md").apply {
        parentFile.mkdirs()
        if (createNewFile()) {
            writeText("This is a README file.")
        }
        check(readText() == "This is a README file.")
        println(readText())
    }

    //Задача 8
    val data = workspace.resolve("task8/data")
    val backup = workspace.resolve("task8/backup")
    backup.mkdirs()
    val paths = listOf("1/4/prod/data14.mysql", "2/3/prod/data23.mysql", "5/2/prod/data52.mysql")
    for (path in paths) {
        data.resolve(path).apply {
            parentFile.mkdirs()
            writeText("-- ${nameWithoutExtension}")
        }
    }
    for (file in data.walkTopDown().filter { it.isFile }) {
        file.copyTo(backup.resolve(file.relativeTo(data)))
    }
    for (path in paths) {
        check(data.resolve(path).readText() == backup.resolve(path).readText())
    }

    //Задача 9. Шифровальщик
    val manager = EncryptionManager(FileProcessorImpl(), EncryptorImpl())
    for (folder in listOf("demo1", "demo2")) {
        val input = workspace.resolve("encrypt/$folder/input")
        val archive = workspace.resolve("encrypt/$folder/backup")
        for (path in listOf("first.txt", "nested/deeper/second.txt", "nested/keep.csv")) {
            input.resolve(path).apply {
                parentFile.mkdirs()
                writeText("Abc Xyz!")
            }
        }
        manager.encryptFilesInDirectory(input, archive, "txt")
        for (path in listOf("first.txt", "nested/deeper/second.txt")) {
            check(input.resolve("$path.enc").readText() == "Def Abc!")
            check(archive.resolve(path).readText() == "Abc Xyz!")
            check(!input.resolve(path).exists())
        }
        check(input.resolve("nested/keep.csv").readText() == "Abc Xyz!")
    }
    println("Все проверки пройдены. Файлы: $workspace")
}

//Задача 9. Шифровальщик
interface FileProcessor {
    fun findFilesByExtension(extension: String, directory: File): List<File>
    fun encryptFiles(files: List<File>, encryptor: Encryptor)
    fun moveToBackup(files: List<File>, backupDir: File, base: File)
}

interface Encryptor {
    fun encrypt(content: String): String
}

class FileProcessorImpl : FileProcessor {
    override fun findFilesByExtension(extension: String, directory: File): List<File> {
        require(directory.isDirectory)
        return directory.walkTopDown()
            .onEnter { !Files.isSymbolicLink(it.toPath()) }
            .filter { Files.isRegularFile(it.toPath(), LinkOption.NOFOLLOW_LINKS) }
            .filter { it.extension.equals(extension.removePrefix("."), ignoreCase = true) }
            .toList()
    }

    override fun encryptFiles(files: List<File>, encryptor: Encryptor) {
        for (file in files) {
            val result = encryptor.encrypt(file.readText())
            val target = file.resolveSibling("${file.name}.enc")
            Files.writeString(target.toPath(), result, java.nio.file.StandardOpenOption.CREATE_NEW,
                java.nio.file.StandardOpenOption.WRITE)
        }
    }

    override fun moveToBackup(files: List<File>, backupDir: File, base: File) {
        for (file in files) {
            val target = backupDir.resolve(file.relativeTo(base))
            Files.createDirectories(target.parentFile.toPath())
            Files.move(file.toPath(), target.toPath())
        }
    }
}

class EncryptorImpl : Encryptor {
    override fun encrypt(content: String): String = buildString {
        for (character in content) {
            append(when (character) {
                in 'a'..'z' -> 'a' + (character - 'a' + 3) % 26
                in 'A'..'Z' -> 'A' + (character - 'A' + 3) % 26
                else -> character
            })
        }
    }
}

class EncryptionManager(private val processor: FileProcessor, private val encryptor: Encryptor) {
    fun encryptFilesInDirectory(directory: File, backupDir: File, extension: String) {
        require(!backupDir.canonicalFile.toPath().startsWith(directory.canonicalFile.toPath())) {
            "Хранилище резервных копий должно быть за пределами исходной директории"
        }
        val files = processor.findFilesByExtension(extension, directory)
        processor.encryptFiles(files, encryptor)
        processor.moveToBackup(files, backupDir, directory)
    }
}
