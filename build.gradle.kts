plugins {
    kotlin("jvm") version "2.3.10"
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
<<<<<<< HEAD
    implementation("com.google.code.gson:gson:2.11.0")
    testImplementation(kotlin("test"))
=======
    testImplementation(kotlin("test-junit5"))
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.10.1")
>>>>>>> imported/30
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}