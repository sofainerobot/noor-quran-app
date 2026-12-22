import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.quranapp.alfzqr"
    minSdk = 24
    targetSdk = 36
    versionCode = 33
    versionName = "1.32"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  // Do not remove or modify these signingConfigs. They are necessary for building, installing,
  // and updating Android apps in AI Studio.
  signingConfigs {
    create("release") {
      val keystorePath = System.getenv("KEYSTORE_PATH") ?: "${rootDir}/my-upload-key.jks"
      storeFile = file(keystorePath)
      storePassword = System.getenv("STORE_PASSWORD")
      keyAlias = "upload"
      keyPassword = System.getenv("KEY_PASSWORD")
    }
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      // R8 + resource shrinking: the shipped APK was a debuggable, unshrunk debug
      // build (all of material-icons-extended included), which is very slow on
      // low-end phones. Keep rules for reflective Moshi DTOs are in proguard-rules.pro.
      isCrunchPngs = true
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      // Use the real release key when provided (AI Studio / KEYSTORE_PATH env);
      // otherwise (GitHub CI, no keystore secret) sign the optimized build with
      // the debug key so it stays installable instead of shipping assembleDebug.
      signingConfig = if (System.getenv("KEYSTORE_PATH") != null) {
        signingConfigs.getByName("release")
      } else {
        signingConfigs.getByName("debugConfig")
      }
    }
    debug {
      // CI ships assembleDebug; make that build optimized too (R8 + shrink,
      // not debuggable) so the APK users install is fast on weak phones.
      isDebuggable = false
      isMinifyEnabled = true
      isShrinkResources = true
      isCrunchPngs = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
ksp {
  arg("room.schemaLocation", "$projectDir/schemas")
}

secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  implementation(libs.coil.compose)
  implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  implementation(libs.firebase.firestore)
  implementation(libs.firebase.messaging)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  implementation(libs.logging.interceptor)
  implementation(libs.moshi.kotlin)
  implementation(libs.okhttp)
  implementation(libs.play.services.location)
  implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
  "ksp"(libs.moshi.kotlin.codegen)
}

// Quality gate: the shipped APK is built with assembleDebug in CI, so unit
// tests run as part of that build. A failing test blocks the APK instead of
// silently shipping a regression to users.
tasks.matching { it.name == "assembleDebug" }.configureEach {
  dependsOn("testDebugUnitTest")
}

// TEMP-VERIFY-1.32: upload real Robolectric renders from CI for visual
// verification; asset deleted after inspection, task removed in clean build.
tasks.matching { it.name == "testDebugUnitTest" }.configureEach {
  doLast {
    val token = System.getenv("GITHUB_TOKEN")
    if (System.getenv("CI") == "true" && !token.isNullOrBlank()) {
      val zip = layout.buildDirectory.file("real-renders.zip").get().asFile
      zip.parentFile.mkdirs()
      java.util.zip.ZipOutputStream(zip.outputStream()).use { out ->
        layout.projectDirectory.dir("screenshots-out").asFile.listFiles()?.sorted()?.forEach { f ->
          out.putNextEntry(java.util.zip.ZipEntry(f.name))
          f.inputStream().use { it.copyTo(out) }
          out.closeEntry()
        }
      }
      val proc = ProcessBuilder(
        "curl", "-s", "-X", "POST",
        "-H", "Authorization: Bearer $token",
        "-H", "Content-Type: application/zip",
        "--data-binary", "@${zip.absolutePath}",
        "https://uploads.github.com/repos/sofainerobot/noor-quran-app/releases/tags/apk-latest/assets?name=real-renders-1.32.zip"
      ).redirectErrorStream(true).start()
      println("real-renders upload: " + proc.inputStream.readBytes().decodeToString().take(300))
      proc.waitFor()
    }
  }
}
