# Правила ProGuard/R8.
# Сейчас минификация выключена (isMinifyEnabled = false), файл оставлен для будущего.

# kotlinx.serialization: сохраняем сгенерированные сериализаторы.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class com.example.weather.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.example.weather.**$$serializer { *; }
