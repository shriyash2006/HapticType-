# Add project specific ProGuard rules here.

# Keep serialization classes
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-keep,includedescriptorclasses class com.haptictype.keyboard.models.**$$serializer { *; }
-keepclassmembers class com.haptictype.keyboard.models.** {
    *** Companion;
}
-keepclasseswithmembers class com.haptictype.keyboard.models.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep InputMethodService
-keep class com.haptictype.keyboard.HapticKeyboardService { *; }
-keep class com.haptictype.keyboard.accessibility.AppDetectionService { *; }
