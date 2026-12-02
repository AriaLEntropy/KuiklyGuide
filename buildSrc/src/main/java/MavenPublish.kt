import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.publish.maven.MavenPublication

/**
 * 发布坐标与 POM 元数据集中配置。
 *
 * 分发方式参照 KuiklyNotification：
 * - 本地 `maven-repo/`，推到 gh-pages 即成为公开 Maven 仓库；
 * - 需要 Central 时在 local.properties 提供 username/password。
 */
object MavenConfig {
    const val GROUP = "io.github.arialentropy"
    const val VERSION = "0.1.0"

    const val KUIKLY_ARTIFACT_ID = "KuiklyGuide"
    const val CORE_ARTIFACT_ID = "KuiklyGuideCore"

    const val LIB_NAME = "KuiklyGuide"
    const val LIB_DESCRIPTION =
        "Cross-platform onboarding guide component for Kuikly: Spotlight, paged walkthrough, resume and accessibility."
    const val LIB_URL = "https://github.com/AriaLEntropy/KuiklyGuide"
    const val LICENSE_NAME = "MIT"
    const val LICENSE_URL = "https://opensource.org/licenses/MIT"
    const val DEVELOPER_ID = "AriaLEntropy"
    const val DEVELOPER_NAME = "AnotherDearest"

    const val LOCAL_REPO_DIR = "maven-repo"

    private const val REPO_URL =
        "https://ossrh-staging-api.central.sonatype.com/service/local/staging/deploy/maven2"
    private const val SNAPSHOT_REPO_URL =
        "https://central.sonatype.com/repository/maven-snapshots/"

    private const val KEY_USER_NAME = "username"
    private const val KEY_USER_PASSWORD = "password"

    fun getUsername(project: Project): String =
        (project.findProperty(KEY_USER_NAME) as? String)?.takeIf { it.isNotEmpty() }
            ?: runCatching {
                java.util.Properties().apply {
                    val file = project.rootProject.file("local.properties")
                    if (file.exists()) file.inputStream().use { load(it) }
                }.getProperty(KEY_USER_NAME)
            }.getOrNull().orEmpty()

    fun getPassword(project: Project): String =
        (project.findProperty(KEY_USER_PASSWORD) as? String)?.takeIf { it.isNotEmpty() }
            ?: runCatching {
                java.util.Properties().apply {
                    val file = project.rootProject.file("local.properties")
                    if (file.exists()) file.inputStream().use { load(it) }
                }.getProperty(KEY_USER_PASSWORD)
            }.getOrNull().orEmpty()

    fun getRepoUrl(version: String): String =
        if (version.endsWith("-SNAPSHOT")) SNAPSHOT_REPO_URL else REPO_URL
}

object Publishing {
    fun applyPom(publication: MavenPublication, project: Project) {
        publication.pom {
            name.set(MavenConfig.LIB_NAME)
            description.set(MavenConfig.LIB_DESCRIPTION)
            url.set(MavenConfig.LIB_URL)
            licenses {
                license {
                    name.set(MavenConfig.LICENSE_NAME)
                    url.set(MavenConfig.LICENSE_URL)
                }
            }
            developers {
                developer {
                    id.set(MavenConfig.DEVELOPER_ID)
                    name.set(MavenConfig.DEVELOPER_NAME)
                }
            }
            scm {
                url.set(MavenConfig.LIB_URL)
                connection.set("scm:git:${MavenConfig.LIB_URL}.git")
                developerConnection.set("scm:git:${MavenConfig.LIB_URL}.git")
            }
        }
    }

    fun registerRepositories(repositoryHandler: RepositoryHandler, project: Project) {
        val localRepoDir = project.rootProject.layout.projectDirectory
            .dir(MavenConfig.LOCAL_REPO_DIR).asFile.toURI()
        repositoryHandler.maven {
            name = "localRepo"
            setUrl(localRepoDir)
        }
        val repoUser = MavenConfig.getUsername(project)
        val repoPassword = MavenConfig.getPassword(project)
        if (repoUser.isNotEmpty() && repoPassword.isNotEmpty()) {
            repositoryHandler.maven {
                name = "central"
                setUrl(java.net.URI(MavenConfig.getRepoUrl(MavenConfig.VERSION)))
                credentials {
                    username = repoUser
                    password = repoPassword
                }
            }
        }
    }
}
