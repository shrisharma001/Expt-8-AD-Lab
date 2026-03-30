# Add project specific ProGuard rules here.
# By default, the flags in this file are applied only to your project.

# Keep sleep tracker classes
-keep class com.sleep.tracker.** { *; }

# Keep JSON classes
-keepattributes *Annotation*
-keepattributes Signature
