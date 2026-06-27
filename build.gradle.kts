plugins {
    id("com.financeapp.android-app-convention") apply false
    id("com.financeapp.android-library-convention") apply false
    id("com.financeapp.kotlin-library-convention") apply false
}

tasks {
    register("clean", Delete::class) {
        delete(rootProject.buildDir)
    }
}