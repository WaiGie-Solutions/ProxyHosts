plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.kover)
    alias(libs.plugins.detekt)
}

android {
    namespace = "com.waigiesolutions.proxyhosts"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.waigiesolutions.proxyhosts"
        minSdk = 23
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

kover {
    reports {
        total {
            filters {
                excludes {
                    annotatedBy("*KoverIgnore")
                    classes(
                        "*_Factory*",
                        "*_MembersInjector*",
                        "*_HiltModules*",
                        "*Hilt_*",
                        "*_Impl*",
                        "*ComposableSingletons*",
                        "*_Application*",
                        "*_Hilt_*",
                        "dagger.hilt.internal.*",
                        "hilt_aggregated_deps.*"
                    )
                }
            }
        }
        verify {
            rule {
                bound {
                    minValue = 100
                }
            }
        }
    }
}

fun getSigningProperty(name: String): String? {
    return project.properties[name]?.toString() ?: System.getenv(name)
}

val keystorePath = getSigningProperty("KEYSTORE_PATH")
val keystorePassword = getSigningProperty("KEYSTORE_PASSWORD")
val keystoreAlias = getSigningProperty("KEYSTORE_ALIAS")
val keystoreKeyPassword = getSigningProperty("KEYSTORE_KEY_PASSWORD")

if (keystorePath != null && keystorePassword != null && keystoreAlias != null) {
    val keystoreFile = file(keystorePath)
    if (keystoreFile.exists()) {
        android.signingConfigs.create("release") {
            storeFile = keystoreFile
            storePassword = keystorePassword
            keyAlias = keystoreAlias
            keyPassword = keystoreKeyPassword ?: keystorePassword
        }
    }
}

if (keystorePath != null && keystorePassword != null && keystoreAlias != null) {
    android.buildTypes.getByName("release") {
        signingConfig = android.signingConfigs.getByName("release")
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.minidns.core)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.junit)
    testImplementation("androidx.test:core:1.7.0")
    testImplementation("androidx.compose.ui:ui-test-junit4:1.10.5")
    androidTestImplementation("io.mockk:mockk-android:1.14.9")
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
