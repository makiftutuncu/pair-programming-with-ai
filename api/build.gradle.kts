plugins {
    kotlin("jvm") version "2.3.20"
    `maven-publish`
}

group = "dev.akif.shoppinglist"
version = "1.0.0"

repositories {
    mavenCentral()
    mavenLocal()
}

val tapikVersion = "0.5.0-SNAPSHOT"

dependencies {
    implementation("dev.akif.tapik:core:$tapikVersion")
    implementation("dev.akif.tapik:jackson:$tapikVersion")
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

java {
    withSourcesJar()
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = rootProject.name
        }
    }
}

tasks.test {
    useJUnitPlatform()
}
