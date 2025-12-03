# Add project specific ProGuard rules here.
# By default, the Kotlin metadata is kept by the ProGuard rules shipped with
# Kotlin and R8.

# Retain certain classes that are used by Compose.
-keep public class * extends androidx.compose.ui.tooling.preview.PreviewParameterProvider

# -----------------------------------------------------------------------------
# Rules for Kotlinx Serialization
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

# -----------------------------------------------------------------------------
 # Rules for TomTom SDK
 # These rules are essential for shrinking the large TomTom libraries.
 # -----------------------------------------------------------------------------
 -keep public class com.tomtom.sdk.** {
     public *;
 }

-dontwarn com.google.protobuf.AbstractMessage$Builder
-dontwarn com.google.protobuf.AbstractMessage$BuilderParent
-dontwarn com.google.protobuf.AbstractMessage
-dontwarn com.google.protobuf.BoolValueKt$Dsl$Companion
-dontwarn com.google.protobuf.BoolValueKt$Dsl
-dontwarn com.google.protobuf.Descriptors$Descriptor
-dontwarn com.google.protobuf.Descriptors$EnumDescriptor
-dontwarn com.google.protobuf.Descriptors$EnumValueDescriptor
-dontwarn com.google.protobuf.Descriptors$FieldDescriptor
-dontwarn com.google.protobuf.Descriptors$FileDescriptor
-dontwarn com.google.protobuf.Descriptors$OneofDescriptor
-dontwarn com.google.protobuf.ExtensionRegistry
-dontwarn com.google.protobuf.GeneratedMessage$GeneratedExtension
-dontwarn com.google.protobuf.GeneratedMessage
-dontwarn com.google.protobuf.GeneratedMessageV3$Builder
-dontwarn com.google.protobuf.GeneratedMessageV3$BuilderParent
-dontwarn com.google.protobuf.GeneratedMessageV3$FieldAccessorTable
-dontwarn com.google.protobuf.GeneratedMessageV3$UnusedPrivateParameter
-dontwarn com.google.protobuf.GeneratedMessageV3
-dontwarn com.google.protobuf.Int32ValueKt$Dsl$Companion
-dontwarn com.google.protobuf.Int32ValueKt$Dsl
-dontwarn com.google.protobuf.Int64ValueKt$Dsl$Companion
-dontwarn com.google.protobuf.Int64ValueKt$Dsl
-dontwarn com.google.protobuf.MapEntry$Builder
-dontwarn com.google.protobuf.MapEntry
-dontwarn com.google.protobuf.MapField
-dontwarn com.google.protobuf.MapFieldBuilder$Converter
-dontwarn com.google.protobuf.MapFieldBuilder
-dontwarn com.google.protobuf.MapFieldReflectionAccessor
-dontwarn com.google.protobuf.Message$Builder
-dontwarn com.google.protobuf.Message
-dontwarn com.google.protobuf.MessageOrBuilder
-dontwarn com.google.protobuf.ProtocolMessageEnum
-dontwarn com.google.protobuf.RepeatedFieldBuilderV3
-dontwarn com.google.protobuf.SingleFieldBuilderV3
-dontwarn com.google.protobuf.StringValueKt$Dsl$Companion
-dontwarn com.google.protobuf.StringValueKt$Dsl
-dontwarn com.google.protobuf.UInt32ValueKt$Dsl$Companion
-dontwarn com.google.protobuf.UInt32ValueKt$Dsl
-dontwarn com.google.protobuf.UInt64ValueKt$Dsl$Companion
-dontwarn com.google.protobuf.UInt64ValueKt$Dsl
-dontwarn com.google.protobuf.UnknownFieldSet
-dontwarn com.google.protobuf.kotlin.ByteStringsKt
-dontwarn com.google.protobuf.kotlin.DslList
-dontwarn com.google.protobuf.kotlin.DslProxy
-dontwarn com.google.protobuf.kotlin.ProtoDslMarker

-dontwarn com.google.protobuf.kotlin.DslMap
-dontwarn com.tomtom.sdk.location.AlphaEMobilityServiceProviderApi
-dontwarn com.tomtom.sdk.location.AlphaPlugAndChargeApi