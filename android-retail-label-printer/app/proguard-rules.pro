# Keep Room generated code.
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }

# Keep SUNMI SDK classes (AIDL service interfaces are accessed reflectively/by name).
-keep class com.sunmi.** { *; }
-keep interface com.sunmi.** { *; }
-keep class woyou.aidlservice.** { *; }
-dontwarn com.sunmi.**
-dontwarn woyou.aidlservice.**
