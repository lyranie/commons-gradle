plugins {
    kotlin("jvm") version "2.3.20"

    `java-gradle-plugin`
    `maven-publish`

    alias(libs.plugins.dotenv)
}

group = project.property("group") as String
version = project.property("version") as String

repositories {
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation(libs.detekt)
    implementation(libs.ktlint)
}

kotlin {
    jvmToolchain(21)
}

gradlePlugin {
    plugins {
        create("commons-gradle") {
            id = "dev.lyranie.commons-gradle"
            implementationClass = "dev.lyranie.commons.CommonsGradlePlugin"
        }
    }
}

publishing {
    publications {
        withType<MavenPublication> {
            artifactId = project.property("artifact") as String
        }
    }

    repositories {
        maven {
            url = uri("https://repo.repsy.io/lyranie/maven")
            credentials {
                username = env.fetch("REPSY_USERNAME", "")
                password = env.fetch("REPSY_PASSWORD", "")
            }
        }
    }
}

tasks {
    publish {
        dependsOn(build)
    }
}