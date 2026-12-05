# Demo build (R8). Libraries ship their own consumer rules; add keeps here only for what breaks on a device run.

# ML Kit text recognition creates its component registrars by reflection (no-arg constructor). Without this the
# demo APK logged NoSuchMethodException for TextRegistrar / CommonComponentRegistrar / VisionCommonRegistrar.
-keep class com.google.mlkit.**.*Registrar { <init>(); }
