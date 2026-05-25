# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in the Android SDK's default ProGuard configuration.

# Preserve Hilt-generated components
-keep class * extends dagger.hilt.android.internal.managers.* { *; }
