# Keep domain models for serialization
-keepclassmembers class com.financeapp.domain.model.** { *; }
-keepclassmembers class com.financeapp.common.model.** { *; }

# Keep Room entities
-keepclassmembers class com.financeapp.data.local.entity.** { *; }

# Keep Hilt generated classes
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Keep kotlinx.serialization
-keepclassmembers class kotlinx.serialization.** { *; }
-keep,includedescriptorclasses class com.financeapp.**$$serializer { *; }
-keepclassmembers class com.financeapp.** {
    *** Companion;
    kotlinx.serialization.KSerializer serializer(...);
}

# Kotlin coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Material3
-dontwarn androidx.compose.material3.**

# Coil
-dontwarn coil.**

# Biometric
-dontwarn android.hardware.biometrics.**

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
