# Keep JavascriptInterface bridge methods from being obfuscated or removed in release builds
-keepclassmembers class org.banaraslitfest.app.ui.components.AndroidBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface
-keepattributes *Annotation*
