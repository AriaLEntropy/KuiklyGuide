plugins {
    kotlin("multiplatform")
    id("com.android.library")
    id("maven-publish")
}

version = MavenConfig.VERSION
group = MavenConfig.GROUP

kotlin {
    androidTarget {
        compilations.all {
            kotlinOptions {
                jvmTarget = "1.8"
            }
        }
        publishLibraryVariants("release")
    }

    js(IR) {
        browser {
            commonWebpackConfig {
                output?.library = null
            }
        }
    }

    iosX64()
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        val commonMain by getting
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
            }
        }
    }
}

android {
    namespace = "io.github.arialentropy.guide.core"
    compileSdk = 34
    defaultConfig {
        minSdk = 21
        targetSdk = 30
    }
}

publishing {
    publications.withType<MavenPublication>().configureEach {
        Publishing.applyPom(this, project)
    }
    publications.named<MavenPublication>("kotlinMultiplatform") {
        artifactId = MavenConfig.CORE_ARTIFACT_ID
    }
    Publishing.registerRepositories(repositories, project)
}
