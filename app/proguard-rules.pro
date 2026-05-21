-keepattributes Signature
-keepattributes *Annotation*
-keep class com.ttstream.plus.data.remote.dto.** { *; }
-keep class com.ttstream.plus.data.local.database.entity.** { *; }
-keepclassmembers class com.ttstream.plus.data.remote.dto.** {
    <fields>;
}
