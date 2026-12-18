pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

include(":app", ":libsuperuser", ":lib")

include(":ui")
project(":ui").projectDir = file("D:/walhalla/sdk/UI/ui/")

include(":wads")
project(":wads").projectDir = file("D:/walhalla/sdk/UI/wads/")

include(":threader")
project(":threader").projectDir = file("D:/walhalla/sdk/multithreader/threader/")
