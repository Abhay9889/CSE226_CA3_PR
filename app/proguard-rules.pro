# Retrofit
-keepattributes Signature
-keepattributes *Annotation*
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * { @retrofit2.http.* <methods>; }

# Gson
-keepattributes Signature
-keep class com.google.gson.** { *; }
-keep class com.rent2ride.app.data.remote.dto.** { *; }

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

# Coil
-keep class coil.** { *; }

# Domain models
-keep class com.rent2ride.app.domain.model.** { *; }
