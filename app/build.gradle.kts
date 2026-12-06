plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.hobidukkani"
    compileSdk {
        version = release(37)

    }
    buildFeatures {
        viewBinding = true   //her buton/text için findViewById yerine direkt binding ile erişim olanağı sağlar
    }

    defaultConfig {
        applicationId = "com.example.hobidukkani"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    implementation(platform("com.google.firebase:firebase-bom:34.4.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    //Rest API'den veri çekmek ve gelen json'u kotlin class'a çevirmek için kütüphane : RETROFİT
    implementation("com.squareup.retrofit2:retrofit:2.9.0") //api istekleri (get) vs.
    implementation("com.squareup.retrofit2:converter-gson:2.9.0") //json -> data/class
}