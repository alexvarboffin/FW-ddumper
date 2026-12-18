import com.android.build.gradle.AppExtension
import java.io.FileInputStream
import java.util.Properties

buildscript {
    repositories {
        google()
        jcenter()
        //maven { url = uri("https://maven.fabric.io/public") }
    }
    dependencies {
        classpath("com.android.tools.build:gradle:3.4.1")
        // classpath("io.fabric.tools:gradle:1.29.0")
        classpath("com.google.gms:google-services:4.2.0")
    }
}

apply(plugin = "com.android.application")
//apply(plugin = "io.fabric")
apply(plugin = "com.google.gms.google-services")

// repositories {
//     maven { url = uri("https://maven.fabric.io/public") }
// }

configure<AppExtension> {
    dataBinding.isEnabled = true

    signingConfigs.create("config") {
        val localProps = Properties()
        localProps.load(FileInputStream(project.file("../local.properties")))
        val keyProps = Properties()
        keyProps.load(FileInputStream(project.file(localProps.getProperty("keystore.props.file")!!)))

        storeFile = project.file(keyProps.getProperty("RELEASE_STORE_FILE")!!)
        keyAlias = keyProps.getProperty("RELEASE_KEY_ALIAS")!!
        storePassword = keyProps.getProperty("RELEASE_STORE_PASSWORD")!!
        keyPassword = keyProps.getProperty("RELEASE_KEY_PASSWORD")!!
    }

    compileSdkVersion(28)
    buildToolsVersion("28.0.3")

    val versionPropsFile = project.file("version.properties")
    if (versionPropsFile.canRead()) {
        val versionProps = Properties()
        versionProps.load(FileInputStream(versionPropsFile))
        val code = versionProps.getProperty("VERSION_CODE").toInt() + 1
        versionProps.setProperty("VERSION_CODE", code.toString())
        versionPropsFile.writer().use { versionProps.store(it, null) }

        defaultConfig.apply {
            multiDexEnabled = false
            resConfigs("ru", "en")
            vectorDrawables.useSupportLibrary = true
            applicationId = "com.walhalla.fwdumper"
            minSdkVersion(rootProject.extra["minSdkVersion"] as Int)
            targetSdkVersion(rootProject.extra["targetSdkVersion"] as Int)
            versionCode = code
            versionName = "1.3.$code.release"
            testInstrumentationRunner = "android.support.test.runner.AndroidJUnitRunner"
            // signingConfig signingConfigs.config
        }
    } else {
        throw GradleException("Could not read version.properties!")
    }

    val proguardOptimize = getDefaultProguardFile("proguard-android-optimize.txt")
    buildTypes.getByName("release") {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(proguardOptimize, "proguard-rules.pro")
    }
    buildTypes.getByName("debug") {
    }

    compileOptions.sourceCompatibility = JavaVersion.VERSION_1_8
    compileOptions.targetCompatibility = JavaVersion.VERSION_1_8

    flavorDimensions("W")
    productFlavors.create("full") {
        dimension = "W"
        signingConfig = signingConfigs.getByName("config")
        // 32:B7:84:6F:A3:69:8F:90:7B:EF:75:81:55:F2:3D:40:EE:3F:CC:DD
    }
}

dependencies {
    "implementation"(fileTree("libs") { include("*.jar") })
    "implementation"("androidx.appcompat:appcompat:1.1.0-alpha05")
    "implementation"("androidx.preference:preference:1.1.0-alpha05")
    "implementation"("com.google.android.material:material:1.1.0-alpha06")
    "implementation"("androidx.constraintlayout:constraintlayout:2.0.0-beta1")
    // "implementation"("androidx.legacy:legacy-support-v4:1.0.0")
    "testImplementation"("junit:junit:4.13-beta-2")
    // "androidTestImplementation"("androidx.test:runner:1.1.0")
    // "androidTestImplementation"("androidx.test.espresso:espresso-core:3.1.0")
    "implementation"(project(":libsuperuser"))
    // implementation("com.crashlytics.sdk.android:crashlytics:2.10.0@aar") { transitive = false }
    "implementation"(project(":lib"))
    "implementation"(project(":ui"))
    "implementation"(project(":wads"))
    "implementation"(project(":threader"))
    "implementation"("com.google.android.gms:play-services-ads:17.2.0") {
        exclude(mapOf("group" to "com.android.support"))
    }
    "implementation"("com.google.android.gms:play-services-ads-base:17.2.1")
    "implementation"("com.google.firebase:firebase-ads:17.2.1")
}
