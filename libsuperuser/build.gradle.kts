import com.android.build.gradle.LibraryExtension
import java.text.SimpleDateFormat
import java.util.Date

buildscript {
    repositories {
        google()
        jcenter()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:3.4.1")
    }
}

apply(plugin = "com.android.library")
// apply(plugin = "com.github.dcendents.android-maven")
// apply(plugin = "com.jfrog.bintray")

configure<LibraryExtension> {
    compileSdkVersion(28)
    buildToolsVersion("28.0.3")

    defaultConfig.minSdkVersion(rootProject.extra["minSdkVersion"] as Int)
    defaultConfig.targetSdkVersion(rootProject.extra["targetSdkVersion"] as Int)

    sourceSets.getByName("main") {
        manifest.srcFile("AndroidManifest.xml")
        java.setSrcDirs(listOf("src"))
        resources.setSrcDirs(listOf("src"))
        aidl.setSrcDirs(listOf("src"))
        renderscript.setSrcDirs(listOf("src"))
        res.setSrcDirs(listOf("res"))
        assets.setSrcDirs(listOf("assets"))
    }

    compileOptions.sourceCompatibility = JavaVersion.VERSION_1_6
}

version = "1.0.0." + SimpleDateFormat("yyyyMMddHHmm").format(Date())
group = "eu.chainfire"

dependencies {
}
