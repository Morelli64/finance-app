plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
}

pluginManager.apply("com.google.devtools.ksp")

android {
    namespace = "com.financeapp.${project.name.replace(":", ".")}"
    compileSdk = 34

    defaultConfig {
        minSdk = 24
        targetSdk = 34
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf(
            "-Xopt-in=kotlin.RequiresOptIn",
            "-Xopt-in=kotlinx.serialization.ExperimentalSerializationApi",
            "-Xopt-in=androidx.lifecycle.ExperimentalLifecycleApi",
            "-Xopt-in=androidx.compose.material3.ExperimentalMaterial3Api"
        )
    }

    buildFeatures {
        compose = true
        viewBinding = true
        dataBinding = false
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1,LICENSE,NOTICE}/*"
        }
    }
}

dependencies {
    add("implementation", platform("androidx.compose:compose-bom:2024.08.00"))
    add("implementation", "androidx.core:core-ktx:1.13.1")
    add("implementation", "androidx.lifecycle:lifecycle-runtime-ktx:2.8.2")
    add("implementation", "androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.2")
    add("implementation", "androidx.activity:activity-ktx:1.9.0")
    add("implementation", "androidx.activity:activity-compose:1.9.0")
    add("implementation", "androidx.compose.material3:material3:1.3.0")
    add("implementation", "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
    add("implementation", "org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")
    add("implementation", "org.jetbrains.kotlinx:kotlinx-datetime:0.6.0")

    add("testImplementation", "org.junit.jupiter:junit-jupiter:5.11.0")
    add("testImplementation", "io.mockk:mockk:1.13.14")
    add("testImplementation", "app.cash.turbine:turbine:1.0.0")
    add("testImplementation", "org.robolectric:robolectric:4.13")
    add("androidTestImplementation", "androidx.test.espresso:espresso-core:3.6.1")
    add("androidTestImplementation", "androidx.compose.ui:ui-test-junit4")
    add("androidTestImplementation", "androidx.compose.ui:ui-test-manifest")
}
