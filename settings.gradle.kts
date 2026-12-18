pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

include(":app", ":libsuperuser", ":lib")

include(":ui")
project(":ui").projectDir = file("G:\\Android\\WalhallaUI\\features\\ui/")

include(":shared")
project(":shared").projectDir = file("G:\\Android\\WalhallaUI\\shared/")

include(":wads")
project(":wads").projectDir = file("G:\\Android\\WalhallaUI\\features\\wads/")

include(":threader")
project(":threader").projectDir = file("G:\\Android\\multithreader\\threader/")
