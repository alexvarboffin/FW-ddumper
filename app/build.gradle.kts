import java.io.FileInputStream
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    // id("io.fabric")
    // id("com.google.gms.google-services")
}

// maven { url = uri("https://maven.fabric.io/public") }

val localProps = Properties()
val localPropertiesFile = rootProject.file("local.properties")
if (localPropertiesFile.canRead()) {
    localProps.load(FileInputStream(localPropertiesFile))
}
val keystorePropsFile = localProps.getProperty("keystore.props.file")?.let { file(it) }
val hasReleaseKeystore = keystorePropsFile != null && keystorePropsFile.isFile

val versionPropsFile = file("version.properties")
if (!versionPropsFile.canRead()) {
    throw GradleException("Could not read version.properties!")
}
val versionProps = Properties()
versionProps.load(FileInputStream(versionPropsFile))
val code = versionProps.getProperty("VERSION_CODE").toInt() + 1
versionProps.setProperty("VERSION_CODE", code.toString())
versionPropsFile.writer().use { versionProps.store(it, null) }

android {
    namespace = "com.walhalla.fwdumper"
    compileSdk = 37

    buildFeatures {
        dataBinding = true
    }

    if (hasReleaseKeystore) {
        signingConfigs {
            create("config") {
                val keyProps = Properties()
                keyProps.load(FileInputStream(keystorePropsFile))
                storeFile = file(keyProps.getProperty("RELEASE_STORE_FILE")!!)
                keyAlias = keyProps.getProperty("RELEASE_KEY_ALIAS")!!
                storePassword = keyProps.getProperty("RELEASE_STORE_PASSWORD")!!
                keyPassword = keyProps.getProperty("RELEASE_KEY_PASSWORD")!!
            }
        }
    }

    defaultConfig {
        multiDexEnabled = false
        resourceConfigurations += setOf("ru", "en")
        vectorDrawables.useSupportLibrary = true
        applicationId = "com.walhalla.fwdumper"
        minSdk = rootProject.extra["minSdkVersion"] as Int
        targetSdk = rootProject.extra["targetSdkVersion"] as Int
        versionCode = code
        versionName = "1.3.$code.release"
        testInstrumentationRunner = "android.support.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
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

    flavorDimensions += "W"
    productFlavors {
        create("full") {
            dimension = "W"
            if (hasReleaseKeystore) {
                signingConfig = signingConfigs.getByName("config")
            }
        }
    }
    kotlinOptions {
        jvmTarget = "21"
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(fileTree("libs") { include("*.jar") })
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.preference)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    implementation(project(":libsuperuser"))
    // implementation("com.crashlytics.sdk.android:crashlytics:2.10.0@aar") { transitive = false }
    implementation(project(":lib"))
    implementation(project(":ui"))
    implementation(project(":wads"))
    implementation(project(":threader"))
    implementation("com.google.android.gms:play-services-ads:17.2.0") {
        exclude(group = "com.android.support")
    }
    implementation(libs.play.services.ads.base)
    implementation(libs.firebase.ads)
}
