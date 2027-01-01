# GlassNotes release: R8 minification + resource shrinking (same approach as GlassTavern).
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature, Exceptions

# Coil image loading and its OkHttp/Okio networking stack.
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.conscrypt.**
-dontwarn org.bouncycastle.**
-dontwarn org.openjsse.**

# Commons Net FTP/FTPS client.
-keep class org.apache.commons.net.** { *; }
-dontwarn org.apache.commons.net.**
-dontwarn javax.naming.**
