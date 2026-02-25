plugins {
    kotlin("jvm") version "1.9.0"
}

group = "com.taskmanager"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.15.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.15.2")
    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}

kotlin {
    jvmToolchain(17)
}

// Простой запуск через gradle
tasks.register<JavaExec>("run") {
    group = "application"
    description = "Run the application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("MainKt")
}

// Создание JAR файла
tasks.jar {
    manifest {
        attributes["Main-Class"] = "MainKt"
    }

    // Включаем зависимости в JAR
    from({
        configurations.runtimeClasspath.get().filter { it.name.endsWith("jar") }.map { zipTree(it) }
    })

    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}