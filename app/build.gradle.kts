
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.google.gms.google.services)


}

android {
    namespace = "com.example.composelearning"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.composelearning"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
            excludes += "google/type/color.proto"
            excludes += "/META-INF/DEPENDENCIES"
            excludes += "/META-INF/*.md"
            excludes += "META-INF/io.netty.versions.properties"
            excludes += "META-INF/INDEX.LIST"
            excludes += "mozilla/public-suffix-list.txt"

        }
    }
    configurations.all {
        resolutionStrategy {

            force(libs.proto.google.common.protos)
            force("com.google.protobuf:protobuf-javalite:4.31.1")
            exclude(group = "com.google.protobuf", module = "protobuf-java")
        }
    }


    dependencies {
        implementation(libs.androidx.core.ktx)
        implementation(libs.androidx.lifecycle.runtime.ktx)
        implementation(libs.androidx.activity.compose)
        implementation(platform(libs.androidx.compose.bom))
        implementation(libs.androidx.ui)
        implementation(libs.androidx.ui.graphics)
        implementation(libs.androidx.ui.tooling.preview)
        implementation(libs.androidx.material3)
        implementation(libs.androidx.navigation.runtime.ktx)
        implementation(libs.firebase.firestore.ktx) {
            exclude(group = "com.google.firebase", module = "protolite-well-known-types")
            exclude(group = "com.google.protobuf", module = "protobuf-java")
        }
        implementation(libs.androidx.navigation.compose)
        implementation(libs.firebase.auth) {
            exclude(
                group = "com.google.firebase",
                module = "protolite-well-known-types"
            )
            exclude(group = "com.google.protobuf", module = "protobuf-java")
        }
        implementation(libs.firebase.crashlytics.buildtools)
        implementation(libs.androidx.runtime.livedata)
        implementation(libs.play.services.base) {
            exclude(
                group = "com.google.api.grpc",
                module = "proto-google-common-protos"
            )
            exclude(group = "com.google.protobuf", module = "protobuf-java")
        }
        implementation(libs.protobuf.javalite)
        implementation(libs.proto.google.common.protos)
        implementation(libs.androidx.lifecycle.viewmodel.ktx)
        implementation(libs.play.services.auth)
        implementation(libs.play.services.wallet)
        implementation(libs.stripe.android)
        implementation(libs.financial.connections)
        implementation(libs.androidx.ui.test.android)
        implementation(libs.androidx.storage)
        implementation(libs.androidx.foundation.android)
        implementation(libs.androidx.foundation.android)
        implementation(libs.androidx.foundation.android)
        implementation(libs.androidx.animation.core.android)
        implementation(libs.androidx.animation.core.android)
        implementation(libs.androidx.animation.core.android)
        implementation(libs.androidx.animation.core.android)
        implementation(libs.androidx.animation.core.android)
        implementation(libs.androidx.animation.core.android)
        implementation(libs.androidx.foundation.layout.android)
        implementation(libs.androidx.foundation.layout.android)
        implementation(libs.androidx.foundation.layout.android)
        implementation(libs.androidx.foundation.layout.android)
        implementation(libs.androidx.hilt.navigation.compose)
        implementation(libs.billing)
        implementation(libs.retrofit)
        implementation(libs.converter.gson)
        implementation(libs.okhttp)
        implementation(libs.logging.interceptor)
        implementation(libs.kotlinx.coroutines.android)
        implementation(libs.koin.core)
        implementation(libs.koin.android)
        implementation(libs.koin.compose)
        implementation(platform(libs.firebase.bom))
        implementation(libs.firebase.database.ktx) {
            exclude(
                group = "com.google.firebase",
                module = "protolite-well-known-types"
            )
            exclude(group = "com.google.protobuf", module = "protobuf-java")
        }
        implementation(libs.firebase.appdistribution.gradle)
        testImplementation(libs.junit)
        androidTestImplementation(libs.androidx.junit)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(platform(libs.androidx.compose.bom))
        androidTestImplementation(libs.androidx.ui.test.junit4)
        debugImplementation(libs.androidx.ui.tooling)
        debugImplementation(libs.androidx.ui.test.manifest)
    }
}