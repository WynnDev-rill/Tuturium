import java.net.URI
import java.security.MessageDigest

plugins {
    id("com.android.application") version "8.9.2"
    id("org.jetbrains.kotlin.android") version "2.1.20"
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.20"
}

val keyPath = providers.environmentVariable("TUTURIUM_KEYSTORE")
// Pinned runtime only; model weights are never bundled in the APK.
val sherpaAar = layout.buildDirectory.file("offline-runtime/sherpa-onnx-static-1.13.4.aar")
val fetchSherpa = tasks.register("fetchSherpaRuntime") {
    outputs.file(sherpaAar)
    doLast {
        val destination = sherpaAar.get().asFile
        destination.parentFile.mkdirs()
        val temporary = File(destination.parentFile, destination.name + ".tmp")
        try {
            URI("https://github.com/k2-fsa/sherpa-onnx/releases/download/v1.13.4/sherpa-onnx-static-link-onnxruntime-1.13.4.aar")
                .toURL().openStream().use { input -> temporary.outputStream().use { input.copyTo(it) } }
            val sha = MessageDigest.getInstance("SHA-256")
                .digest(temporary.readBytes()).joinToString("") { "%02x".format(it.toInt() and 255) }
            check(sha == "dc5ac19a28dee3bffc5e5a5d50cb6afa977703fc4a7ee535a308506990fdd295")
            check(temporary.renameTo(destination))
        } finally { temporary.delete() }
    }
}

// This is the matching upstream Snapdragon build of the two optional GGML backends.
val snapdragonRuntime = layout.buildDirectory.dir("translation-snapdragon/b13093")
val fetchSnapdragon = tasks.register("fetchSnapdragonRuntime") {
    outputs.dir(snapdragonRuntime)
    doLast {
        val archive = temporaryDir.resolve("llama-b13093-bin-android-arm64-snapdragon.tar.gz")
        val digest = "88514dc33899f4ae77bb6e7f623f03ac339aef008d70ab322a8ebab7c5860807"
        fun verified(): Boolean = archive.isFile && MessageDigest.getInstance("SHA-256")
            .digest(archive.readBytes()).joinToString("") { "%02x".format(it.toInt() and 255) } == digest
        if (!verified()) {
            URI("https://github.com/ggml-org/llama.cpp/releases/download/b13093/${archive.name}")
                .toURL().openStream().use { input -> archive.outputStream().use { input.copyTo(it) } }
        }
        check(verified()) { "Checksum of the llama.cpp Snapdragon runtime does not match." }
        val root = snapdragonRuntime.get().asFile
        val distribution = tarTree(resources.gzip(archive))
        copy {
            from(distribution)
            include("*/lib/libggml-opencl.so", "*/lib/libggml-hexagon.so")
            eachFile { path = name }
            includeEmptyDirs = false
            into(root.resolve("jni/arm64-v8a"))
        }
        copy {
            from(distribution)
            include("*/lib/libggml-htp-v*.so", "*/LICENSE")
            eachFile { path = name }
            includeEmptyDirs = false
            into(root.resolve("assets/translation/snapdragon-b13093"))
        }
    }
}

// Libra has its own pinned ggml revision. Build it in a separate configure
// tree so the existing translation library and its Snapdragon plugins remain untouched.
// Only the JNI runtime is packaged; model weights are installed through Pustaka Suara.
val libraRuntimeRoot = layout.buildDirectory.dir("libra-runtime")
val buildLibraRuntime = tasks.register<Exec>("buildLibraRuntime") {
    inputs.file(rootProject.file("scripts/build-libra-runtime.sh"))
    inputs.dir(file("src/main/libra-native"))
    inputs.property("gpu", providers.environmentVariable("TUTURIUM_LIBRA_GPU").orElse("1"))
    inputs.property("abis", providers.environmentVariable("TUTURIUM_LIBRA_ABIS").orElse("arm64-v8a x86_64"))
    outputs.dir(libraRuntimeRoot.map { it.dir("jni") })
    outputs.dir(libraRuntimeRoot.map { it.dir("assets/licenses") })
    commandLine(
        "bash", rootProject.file("scripts/build-libra-runtime.sh").absolutePath,
        libraRuntimeRoot.get().dir("cache").asFile.absolutePath,
        libraRuntimeRoot.get().dir("jni").asFile.absolutePath,
        libraRuntimeRoot.get().dir("assets/licenses").asFile.absolutePath
    )
}

android {
    namespace = "id.tuturium.app"
    compileSdk = 35
    ndkVersion = "27.2.12479018"
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    defaultConfig {
        applicationId = "id.tuturium.app"
        resourceConfigurations += listOf("en", "id")
        minSdk = 26
        targetSdk = 35
        versionCode = 10359
        versionName = "1.3.59"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Client IDs are public identifiers, not OAuth client secrets.
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID",
            "\"662121711161-ukckhlfgtelnb8h85i69alnh1v5kldtp.apps.googleusercontent.com\"")
    }
    sourceSets["main"].jniLibs.srcDir(snapdragonRuntime.map { it.dir("jni") })
    sourceSets["main"].assets.srcDir(snapdragonRuntime.map { it.dir("assets") })
    sourceSets["main"].jniLibs.srcDir(libraRuntimeRoot.map { it.dir("jni") })
    sourceSets["main"].assets.srcDir(libraRuntimeRoot.map { it.dir("assets") })
    signingConfigs {
        if (keyPath.isPresent) create("production") {
            storeFile = file(keyPath.get())
            storePassword = providers.environmentVariable("TUTURIUM_STORE_PASSWORD").get()
            keyAlias = "tuturium"
            keyPassword = storePassword
        }
    }
    buildTypes {
        debug {
            ndk { abiFilters.addAll(setOf("arm64-v8a", "x86_64")) }
        }
        release {
            // This personal release targets 64-bit ARM devices; the debug APK remains
            // universal for emulator coverage. OCR quality/models stay unchanged.
            ndk { abiFilters.add("arm64-v8a") }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.findByName("production")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    packaging.resources.excludes += setOf("META-INF/DEPENDENCIES", "META-INF/{LICENSE,NOTICE}*", "META-INF/versions/9/OSGI-INF/MANIFEST.MF")
    // PDFBox's supported PDF encryption uses conventional algorithms. The provider also
    // ships lookup tables for the unused Picnic signatures and SIKE key encapsulation.
    packaging.resources.excludes += setOf(
        "org/bouncycastle/pqc/crypto/picnic/lowmc.properties",
        "org/bouncycastle/pqc/crypto/sike/*.properties"
    )
    packaging.jniLibs.pickFirsts += setOf("**/libc++_shared.so")
}

tasks.named("preBuild") { dependsOn(fetchSnapdragon, buildLibraRuntime) }
kotlin { compilerOptions.jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
dependencies {
    implementation(files(sherpaAar).builtBy(fetchSherpa))
    implementation("androidx.media3:media3-exoplayer:1.8.0")
    implementation("org.apache.commons:commons-compress:1.27.1")
    implementation(platform("androidx.compose:compose-bom:2025.05.01"))
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.10.2")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.google.android.gms:play-services-auth:21.6.0")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    implementation("org.jsoup:jsoup:1.19.1")
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mlkit:translate:17.0.3")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20250517")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation(platform("androidx.compose:compose-bom:2025.05.01"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
}
