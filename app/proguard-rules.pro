# Keep annotations and DTO field names used by Retrofit/Gson.
-keepattributes Signature
-keepattributes *Annotation*
-keep class bi.bss.mobile.core.network.model.** { *; }
-keep class com.google.gson.** { *; }
-keep class retrofit2.** { *; }
-dontwarn okhttp3.**
-dontwarn retrofit2.**
