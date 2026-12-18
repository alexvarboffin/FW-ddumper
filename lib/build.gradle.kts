plugins {
    `java-library`
}

dependencies {
    implementation(fileTree("libs") {
        include("*.jar")
    })
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}
