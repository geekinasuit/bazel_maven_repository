package kramer.integration

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.After
import org.junit.Test
import java.io.DataInputStream
import java.nio.file.Files
import java.nio.file.Paths
import java.util.zip.ZipFile

/**
 * Runs the distributable jar the way the repository rules do, with `java -jar`. The other tests
 * load kramer's classes from the test classpath and call the commands in-process, so they cannot
 * catch a jar that is packaged wrong, or how the process exits and what it reads from and writes to
 * its environment.
 *
 * `generatesARepository` depends on network access to the maven repositories in kramer-config.json.
 */
class DeployJarSmokeTest {
  private val runfiles =
    Paths.get(System.getenv("JAVA_RUNFILES")!!, System.getenv("TEST_WORKSPACE")!!)
  private val configDir = runfiles.resolve("src/test/kotlin/kramer/integration")
  private val tmpDir = Files.createTempDirectory("deploy-jar-test-")

  private class Result(val exitCode: Int, val stdout: String, val stderr: String) {
    override fun toString() = "exit code $exitCode\nstdout:\n$stdout\nstderr:\n$stderr"
  }

  private fun runJar(vararg args: String, env: Map<String, String> = emptyMap()): Result {
    val stdout = tmpDir.resolve("stdout.log").toFile()
    val stderr = tmpDir.resolve("stderr.log").toFile()
    val builder = ProcessBuilder(
      Paths.get(System.getProperty("java.home"), "bin", "java").toString(),
      "-jar",
      runfiles.resolve("kramer_bin_deploy.jar").toString(),
      *args
    )
      .redirectOutput(stdout)
      .redirectError(stderr)
    builder.environment().remove("BAZEL_MAVEN_SETTINGS")
    builder.environment().putAll(env)
    val exitCode = builder.start().waitFor()
    return Result(exitCode, stdout.readText(), stderr.readText())
  }

  @After fun tearDown() {
    tmpDir.toFile().deleteRecursively()
  }

  @Test fun generatesARepository() {
    val result = runJar(
      "--local_maven_cache=${tmpDir.resolve("cache")}",
      "--config=${configDir.resolve("kramer-config.json")}",
      "gen-maven-repo",
      "--workspace=${tmpDir.resolve("workspace")}",
      "--specification=${configDir.resolve("test-simple-config.json")}"
    )

    assertWithMessage(result.toString()).that(result.exitCode).isEqualTo(0)
    assertThat(result.stdout).contains("Generated 1 build files in ")
  }

  /** Class file version 65 is Java 21. Bundled dependencies keep their own, older, targets. */
  @Test fun kramerClassesTargetJava21() {
    ZipFile(runfiles.resolve("kramer_bin_deploy.jar").toFile()).use { jar ->
      val versions = jar.entries().asSequence()
        .filter { it.name.startsWith("kramer/") && it.name.endsWith(".class") }
        .associate { entry ->
          entry.name to DataInputStream(jar.getInputStream(entry)).use { classFile ->
            classFile.readInt() // magic number
            classFile.readUnsignedShort() // minor version
            classFile.readUnsignedShort() // major version
          }
        }

      assertThat(versions).containsKey("kramer/KramerKt.class")
      assertThat(versions.filterValues { it != 65 }).isEmpty()
    }
  }

  @Test fun badOptionExitsNonZeroAndReportsOnStderr() {
    val result = runJar("--config=${tmpDir.resolve("missing.json")}", "gen-maven-repo")

    assertWithMessage(result.toString()).that(result.exitCode).isEqualTo(1)
    assertThat(result.stderr).contains("does not exist")
    assertThat(result.stdout).isEmpty()
  }

  @Test fun badSubcommandOptionExitsNonZero() {
    val result = runJar(
      "--config=${configDir.resolve("kramer-config.json")}",
      "gen-maven-repo",
      "--specification=${tmpDir.resolve("missing.json")}"
    )

    assertWithMessage(result.toString()).that(result.exitCode).isEqualTo(1)
    assertThat(result.stderr).contains("does not exist")
  }

  /** A failure raised by the command itself, after the options have parsed. */
  @Test fun rejectedSpecificationExitsNonZero() {
    val result = runJar(
      "--config=${configDir.resolve("kramer-config.json")}",
      "gen-maven-repo",
      "--workspace=${tmpDir.resolve("workspace")}",
      "--specification=${configDir.resolve("test-overconfigured-config.json")}"
    )

    assertWithMessage(result.toString()).that(result.exitCode).isEqualTo(1)
    assertThat(result.stdout).contains("ERROR: Invalid config: ")
  }

  @Test fun readsSettingsFileFromEnvironment() {
    val result = runJar(
      "--config=${configDir.resolve("kramer-config.json")}",
      "gen-maven-repo",
      env = mapOf("BAZEL_MAVEN_SETTINGS" to tmpDir.resolve("missing-settings.json").toString())
    )

    assertWithMessage(result.toString()).that(result.exitCode).isEqualTo(1)
    assertThat(result.stderr).contains("missing-settings.json")
  }
}
