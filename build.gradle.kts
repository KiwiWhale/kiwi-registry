plugins {
    alias(libs.plugins.kotlin.jvm)
    alias(libs.plugins.doenv)
    alias(libs.plugins.dokka)
    alias(libs.plugins.mavenPublish)
}

group = "io.github.kiwiwhale.kiwiregistry"
version = "2.0.0"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(kotlin("test"))
}

kotlin {
    jvmToolchain(25)
}

tasks.test {
    useJUnitPlatform()
}

dokka {
    dokkaPublications.html {
        moduleName.set("KiwiRegistry")

        pluginsConfiguration.html {
            footerMessage.set("(c) KiwiWhale")
        }
    }
}

mavenPublishing {
    publishToMavenCentral()
    signAllPublications()

    coordinates("io.github.kiwiwhale", "kiwi-registry", rootProject.version.toString())

    pom {
        name.set("kiwi-registry")
        description.set("A lightweight and extensible registry library for Kotlin")
        inceptionYear.set("2026")
        url.set("https://github.com/KiwiWhale/kiwi-registry")
        licenses {
            license {
                name.set("Apache 2.0 License")
                url.set("https://opensource.org/license/apache-2.0")
            }
        }
        developers {
            developer {
                id.set("mrjimin")
                name.set("mrjimin")
                url.set("https://github.com/mrjimin")
            }
        }
        scm {
            url.set("https://github.com/KiwiWhale/kiwi-registry")
            connection.set("scm:git:git://github.com/KiwiWhale/kiwi-registry.git")
            developerConnection.set("scm:git:ssh://git@github.com/KiwiWhale/kiwi-registry.git")
        }
    }
}