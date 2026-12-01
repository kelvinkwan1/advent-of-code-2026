plugins {
    kotlin("jvm") version "2.4.21"
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }

    register<JavaExec>("runDay") {
        group = "application"
        description = "Runs a specific Advent of Code day (e.g. ./gradlew -q runDay -Pday=1)"
        classpath = sourceSets.main.get().runtimeClasspath
        workingDir = projectDir
        val rawDay = providers.gradleProperty("day").orElse("01").get()
        val normalizedDay = if (rawDay.all { it.isDigit() }) rawDay.padStart(2, '0') else rawDay
        mainClass.set("Day${normalizedDay}Kt")
    }
}
