plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}
android {
    namespace = "id.tilas.demo"
    compileSdk = 36
    defaultConfig {
        applicationId = "id.tilas.demo"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "0.3.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    // ADR-0005: the Demo (local outcomes, Teleport) runs in `debug` and the optimized `demo`; `release` (live) never does.
    buildTypes {
        // ADR-0007: Tanya Penjaga's Worker URL. Not a secret (the Gemini key lives only in the Worker); empty hides the feature.
        val askUrl = "\"https://tilas-ask.tilas-ask.workers.dev\""
        debug { buildConfigField("boolean", "DEMO", "true"); buildConfigField("boolean", "DEBUG_TOOLS_DEFAULT", "true"); buildConfigField("String", "ASK_URL", askUrl) }
        release { buildConfigField("boolean", "DEMO", "false"); buildConfigField("boolean", "DEBUG_TOOLS_DEFAULT", "false"); buildConfigField("String", "ASK_URL", "\"\"") }
        create("demo") {
            initWith(getByName("release"))
            buildConfigField("boolean", "DEMO", "true")
            buildConfigField("boolean", "DEBUG_TOOLS_DEFAULT", "false")
            buildConfigField("String", "ASK_URL", askUrl)
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Sideloaded for the course demo: the debug key is enough, no store upload.
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += "release"
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    sourceSets["main"].assets.srcDir("../../content")
    // content/ also holds docs; keep them out of the APK (defaults plus *.md).
    androidResources { ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:.*:!CVS:!thumbs.db:!picasa.ini:!*~:!*.md" }
    sourceSets["androidTest"].assets.srcDir("$projectDir/schemas")
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }
dependencies {
    implementation("org.maplibre.gl:android-sdk:13.7.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:okhttp-dnsoverhttps:4.12.0")
    val camerax = "1.4.2"
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")
    // Bundled model: offline, no Google Play Services needed.
    implementation("com.google.mlkit:text-recognition:16.0.1")
    // 2.3.x matches Kotlin 2.2; 3.x+ needs Kotlin 2.3+.
    implementation("io.github.sceneview:arsceneview:2.3.3")
    implementation(platform("androidx.compose:compose-bom:2025.05.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    // Installs the baseline profiles that Compose, Room and Lifecycle ship, so the demo APK starts AOT-compiled.
    implementation("androidx.profileinstaller:profileinstaller:1.4.1")
    implementation("androidx.compose.material3:material3")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
    implementation("androidx.room:room-runtime:2.7.2")
    implementation("androidx.room:room-ktx:2.7.2")
    ksp("androidx.room:room-compiler:2.7.2")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
    androidTestImplementation("androidx.room:room-testing:2.7.2")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test:rules:1.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.05.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
