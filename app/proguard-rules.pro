# Preserve line numbers and source file names for Google Play Console stack trace deobfuscation
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep modular package descriptors in case reflection/ServiceLoader is used for Play Feature Delivery
-keep class com.example.calculator.packages.CalculatorPackage { *; }
-keep class * implements com.example.calculator.packages.CalculatorPackage { *; }

# Strip debug/verbose logs from release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
