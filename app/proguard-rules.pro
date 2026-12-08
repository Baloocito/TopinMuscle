# TopinMuscle ProGuard rules

# Keep Room entities
-keep class cl.topingames.topinmuscle.data.db.entities.** { *; }

# Keep domain models for Kotlinx Serialization
-keep class cl.topingames.topinmuscle.domain.model.** { *; }
-keepclassmembers class cl.topingames.topinmuscle.domain.model.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class **$$serializer {
    static **$$serializer INSTANCE;
}
