package kramer.integration

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.After
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Paths

/**
 * Runs the distributable jar the way the repository rules do, with `java -jar`. The other tests
 * load kramer's classes from the test classpath, so they cannot catch a jar that is packaged wrong.
 * Depends on network access to the maven repositories in kramer-config.json.
 */
class DeployJarSmokeTest {
  private val runfiles =
    Paths.get(System.getenv("JAVA_RUNFILES")!!, System.getenv("TEST_WORKSPACE")!!)
  private val configDir = runfiles.resolve("src/test/kotlin/kramer/integration")
  private val tmpDir = Files.createTempDirectory("deploy-jar-test-")

  @After fun tearDown() {
    tmpDir.toFile().deleteRecursively()
  }

  @Test fun generatesARepository() {
    val log = tmpDir.resolve("output.log").toFile()
    val exitCode = ProcessBuilder(
      Paths.get(System.getProperty("java.home"), "bin", "java").toString(),
      "-jar",
      runfiles.resolve("kramer_bin_deploy.jar").toString(),
      "--local_maven_cache=${tmpDir.resolve("cache")}",
      "--config=${configDir.resolve("kramer-config.json")}",
      "gen-maven-repo",
      "--workspace=${tmpDir.resolve("workspace")}",
      "--specification=${configDir.resolve("test-simple-config.json")}"
    )
      .redirectErrorStream(true)
      .redirectOutput(log)
      .start()
      .waitFor()

    assertWithMessage(log.readText()).that(exitCode).isEqualTo(0)
    assertThat(log.readText()).contains("Generated 1 build files in ")
  }
}
