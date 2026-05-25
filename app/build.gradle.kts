import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "cyzen.shiftcalendar"
    compileSdk = 35

    defaultConfig {
        applicationId = "cyzen.shiftcalendar"
        minSdk = 24
        targetSdk = 35
        versionCode = 7
        versionName = "1.6"

        signingConfig = signingConfigs.getByName("debug")
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        release {
            vcsInfo.include = false //去除version-control-info.textproto
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }
    packaging {
        resources { //去除无用的文件
            excludes += "/META-INF/**"
            excludes += "DebugProbesKt.bin"
            excludes += "kotlin-tooling-metadata.json"
        }
    }
    dependenciesInfo {
        includeInApk = false
    }
    applicationVariants.configureEach {
        outputs.configureEach {
            if (this is com.android.build.gradle.internal.api.ApkVariantOutputImpl) {
                outputFileName = when (buildType.name) {
                    "release" -> "倒班日历${defaultConfig.versionName}.apk"
                    else -> "倒班日历debug${buildType.name}${defaultConfig.versionName}.apk"
                }
            }
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)

    implementation(libs.calendarview)
}
