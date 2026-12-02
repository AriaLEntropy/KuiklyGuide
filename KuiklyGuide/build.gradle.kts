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
        val commonMain by getting {
            dependencies {
                api(project(":KuiklyGuideCore"))
                // Kuikly 运行时由宿主提供，不打包进产物
                compileOnly("com.tencent.kuikly-open:core:${Version.getKuiklyVersion()}")
            }
        }
        val commonTest by getting {
            dependencies {
                implementation(kotlin("test"))
                // 测试需要运行时；宿主的 app 同样会提供
                implementation("com.tencent.kuikly-open:core:${Version.getKuiklyVersion()}")
            }
        }
    }
}

android {
    namespace = "io.github.arialentropy.guide"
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
        artifactId = MavenConfig.KUIKLY_ARTIFACT_ID
    }
    Publishing.registerRepositories(repositories, project)
}
