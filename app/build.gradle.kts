plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ua.kpi.smartgrid.pr6"
    compileSdk = 36

    defaultConfig {
        applicationId = "ua.kpi.smartgrid.pr6"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Build Flavors для ПЗ №27 (Середній та Просунутий рівні)
    flavorDimensions += "version"
    productFlavors {
        create("demo") {
            dimension = "version"
            applicationIdSuffix = ".demo"
            versionNameSuffix = "-demo"
        }
        create("full") {
            dimension = "version"
            versionNameSuffix = "-full"
        }
    }


    signingConfigs {
        create("release") {
            storeFile = file("C:\\keys\\smartgrid_key.jks")
            storePassword = "String123!"
            keyAlias = "smartgrid_key"
            keyPassword = "String123!"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true       // Увімкнення R8/ProGuard (ПЗ №27)
            isShrinkResources = true     // Видалення невикористаних ресурсів
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    // Базові залежності Android + Jetpack Compose
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation(platform(libs.androidx.compose.bom))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // ПЗ №22: серіалізація JSON
    implementation("com.google.code.gson:gson:2.10.1")
    // ПЗ №23: завантаження фото з URI
    implementation("io.coil-kt:coil-compose:2.6.0")
    // ПЗ №22, №24, №26: графіки та діаграми
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

    // ПЗ №25: Unit-тести та Compose UI-тести
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.7.0")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}