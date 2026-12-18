import java.text.SimpleDateFormat
import java.util.Date

plugins {
    id("com.android.library")
}

android {
    namespace = "eu.chainfire.libsuperuser"
    compileSdk = 37

    defaultConfig {
        minSdk = rootProject.extra["minSdkVersion"] as Int
        targetSdk = rootProject.extra["targetSdkVersion"] as Int
    }

    sourceSets.getByName("main") {
        manifest.srcFile("AndroidManifest.xml")
        java.setSrcDirs(listOf("src"))
        resources.setSrcDirs(listOf("src"))
        aidl.setSrcDirs(listOf("src"))
        renderscript.setSrcDirs(listOf("src"))
        res.setSrcDirs(listOf("res"))
        assets.setSrcDirs(listOf("assets"))
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}

version = "1.0.0." + SimpleDateFormat("yyyyMMddHHmm").format(Date())
group = "eu.chainfire"
