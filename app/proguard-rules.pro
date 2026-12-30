# JadePass (玉通) R8 / ProGuard rules (AGP 8.6 full mode)

# Keep pure-JVM domain models & enums serialized across DataStore/JSON/Room
-keep class app.jadepass.srs.** { *; }
-keep class app.jadepass.dsp.** { *; }
-keep class app.jadepass.social.** { *; }

# Keep enum values/valueOf for DataStore & BackupManager JSON round-trips
-keepclassmembers enum app.jadepass.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep Room entity constructors/fields for schema & reflection safety
-keep class app.jadepass.data.*Entity { *; }

# Keep BundledSQLiteDriver native bindings
-keep class androidx.sqlite.driver.bundled.** { *; }
