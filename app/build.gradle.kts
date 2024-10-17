plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    id ("androidx.navigation.safeargs.kotlin")
    alias(libs.plugins.ksp)
    alias(libs.plugins.hiltAndroidGradlePlugin)
    id("kotlin-parcelize")

}

android {
    namespace = "com.example.skillcinema"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.skillcinema"
        minSdk = 23
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }

    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation(libs.fragment)

    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    implementation(libs.viewpager2)
    implementation(libs.dotsindikator)

    implementation(libs.paging.runtime)


    implementation (libs.glide)

    implementation(libs.dagger.hilt.android)
    ksp(libs.dagger.hilt.android.compiler)

    implementation(libs.retrofit2)
    implementation(libs.retrofit2.moshi.converter)
    implementation(libs.moshi)
    ksp(libs.moshi.codegen.ksp)
    implementation(libs.moshi.kotlin)

    implementation(libs.parallax.scroll)

    implementation(libs.expandable.textview)



}