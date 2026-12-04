plugins {
    kotlin("jvm") version "2.4.21"
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0")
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

    register("newDay") {
        group = "application"
        description = "Scaffolds a barebones DayXX.kt and gitignored input files (e.g. ./gradlew newDay -Pday=2)"
        val srcDir = layout.projectDirectory.dir("src").asFile
        val dayProp = providers.gradleProperty("day")

        doLast {
            val dayNum = dayProp.orNull?.let { raw ->
                raw.toIntOrNull()?.takeIf { it in 1..25 }
                    ?: throw GradleException("Invalid day '$raw'. Expected a number between 1 and 25.")
            } ?: run {
                val existingMax = srcDir.listFiles()
                    ?.mapNotNull { Regex("""^Day(\d{2})\.kt$""").matchEntire(it.name)?.groupValues?.get(1)?.toInt() }
                    ?.maxOrNull()
                    ?: 0
                (existingMax + 1).also {
                    if (it > 25) throw GradleException("All 25 days already exist in src/.")
                }
            }

            val day = dayNum.toString().padStart(2, '0')
            srcDir.mkdirs()

            val ktFile = srcDir.resolve("Day$day.kt")
            if (ktFile.exists()) {
                throw GradleException("src/Day$day.kt already exists; refusing to overwrite.")
            }

            ktFile.writeText(
                """
                fun main() {
                  fun part1(input: List<String>): Long {
                    return 0L
                  }

                  fun part2(input: List<String>): Long {
                    return 0L
                  }

                  // Read the sample input from the `src/Day${day}_test.txt` file.
                  val testInput = readInput("Day${day}_test")
                  part1(testInput).println()

                  // Read the input from the `src/Day$day.txt` file.
                  val input = readInput("Day$day")
                  part1(input).println()
                  part2(input).println()
                }
                """.trimIndent() + "\n"
            )

            val testTxt = srcDir.resolve("Day${day}_test.txt")
            val inputTxt = srcDir.resolve("Day$day.txt")
            val createdTest = testTxt.createNewFile()
            val createdInput = inputTxt.createNewFile()

            println("Created Day $day scaffold:")
            println("  - src/Day$day.kt")
            println("  - src/Day${day}_test.txt ${if (createdTest) "(gitignored)" else "(kept existing)"}")
            println("  - src/Day$day.txt ${if (createdInput) "(gitignored)" else "(kept existing)"}")
            println()
            println("Run with:")
            println("  ./gradlew -q runDay -Pday=$day")
        }
    }
}
