# Kotlin serialization
-keepattributes *Annotation*, InnerClasses, Signature
-dontwarn kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class * {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.oiltracker.app.data.backup.**$$serializer { *; }
-keepclassmembers class com.oiltracker.app.data.backup.** { *** Companion; }
-keepclasseswithmembers class com.oiltracker.app.data.backup.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.oiltracker.app.data.backup.** { *; }

# Room generated implementations are referenced by reflection during setup.
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.paging.**
