plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.kotlin.plugin.serialization")
}

group = "com.financeapp"
version = "1.0.0"

repositories {
    mavenCentral()
    google()
}

dependencies {
    add("implementation", "org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
    add("implementation", "org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")
    add("implementation", "org.jetbrains.kotlinx:kotlinx-datetime:0.6.0")

    add("testImplementation", "org.junit.jupiter:junit-jupiter:5.11.0")
    add("testImplementation", "io.mockk:mockk:1.13.14")
    add("testImplementation", "app.cash.turbine:turbine:1.0.0")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-Xopt-in=kotlin.RequiresOptIn",
            "-Xopt-in=kotlinx.serialization.ExperimentalSerializationApi"
        )
    }
}
