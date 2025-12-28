plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.laith.lab5"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.laith.lab5"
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

    kotlinOptions {
        jvmTarget = "11"
    }
}

dependencies {
    // Core Android
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    // Material Components (для кнопок, BottomNavigation, диалогов)
    implementation(libs.material)

    // Razorpay (если используется)
    implementation("com.razorpay:checkout:1.6.33")

    // Networking (если потребуется)
    implementation("com.squareup.okhttp3:okhttp:4.11.0")

    // JSON processing
    implementation("org.json:json:20220320")

    // RecyclerView (иногда требуется отдельно)
    implementation("androidx.recyclerview:recyclerview:1.3.2")

    // LiveData / ViewModel (для CartRepository наблюдение)
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
