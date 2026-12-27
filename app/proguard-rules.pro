# Keep Kotlin Serialization models
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class misionero.y.rumbo.model.**$$serializer { *; }
-keepclassmembers class misionero.y.rumbo.model.** {
    *** Companion;
}
-keepclasseswithmembers class misionero.y.rumbo.model.** {
    kotlinx.serialization.KSerializer serializer(...);
}
