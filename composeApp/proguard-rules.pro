# Add project specific ProGuard rules here.
# By default, the Kotlin metadata is kept by the ProGuard rules shipped with
# Kotlin and R8.

# Retain certain classes that are used by Compose.
-keep public class * extends androidx.compose.ui.tooling.preview.PreviewParameterProvider

# -----------------------------------------------------------------------------
# Rules for Kotlinx Serialization (the correct version)
# -----------------------------------------------------------------------------
-keepclassmembers class **.*$$serializer {
    <methods>;
    <fields>;
}

-keep class * implements kotlinx.serialization.Serializable {
    <fields>;
    <init>(...);
}

-keep class * implements kotlinx.serialization.KSerializer {
    <methods>;
    <fields>;
}
# -----------------------------------------------------------------------------

# Keep any class/method/field that is annotated with @Keep
-keep @androidx.annotation.Keep class * {*;}

-keepclasseswithmembers class * {
    @androidx.annotation.Keep <methods>;
}

-keepclasseswithmembers class * {
    @androidx.annotation.Keep <fields>;
}

-keepclasseswithmembers class * {
    @androidx.annotation.Keep <init>(...);
}
