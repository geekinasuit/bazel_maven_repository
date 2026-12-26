/*
 * Copyright (C) 2020 Square, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 *
 */
package kramer

import com.github.ajalt.clikt.core.CoreCliktCommand
import com.github.ajalt.clikt.core.context
import com.github.ajalt.clikt.core.findOrSetObject
import com.github.ajalt.clikt.core.main
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.options.counted
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.options.required
import com.github.ajalt.clikt.parameters.types.path
import com.squareup.tools.maven.resolution.GlobalConfig
import com.squareup.tools.maven.resolution.ProxyHelper
import com.squareup.tools.maven.resolution.Repositories
import java.io.PrintStream
import java.nio.file.FileSystem
import java.nio.file.FileSystems
import java.nio.file.Path
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlin.system.exitProcess
import okhttp3.OkHttpClient
import org.apache.maven.model.Repository

fun main(vararg argv: String) {
  Kramer()
    .subcommands(FetchArtifactCommand(), GenerateMavenRepo())
    .main(argv.toList())
  // Only the success path reaches here: clikt calls exitProcess for every failure it handles
  // (usage errors, ProgramResult, help), and an uncaught exception ends the JVM non-zero on its
  // own. Exit explicitly rather than returning: a pooled HTTP connection's reader thread is
  // non-daemon and would otherwise keep the JVM alive until the pool's idle timeout (minutes).
  exitProcess(0)
}

internal class Kramer(
  fs: FileSystem = FileSystems.getDefault(),
  private val output: PrintStream = System.out
) : CoreCliktCommand() {

  init {
    // CoreCliktCommand leaves all of these to the program, and does nothing for them by default.
    // The repository rules judge success by exit status, and users may point
    // BAZEL_MAVEN_SETTINGS at a settings file.
    context {
      exitProcess = { status -> kotlin.system.exitProcess(status) }
      readEnvvar = { name -> System.getenv(name) }
      echoMessage = { _, message, newline, err ->
        val stream = if (err) System.err else System.out
        if (newline) stream.println(message) else stream.print(message)
      }
    }
  }

  /** the settings overrides that might be supplied differently in different environments */
  private val settingsFile by option(
    "--settings",
    envvar = "BAZEL_MAVEN_SETTINGS",
    help = "Settings which can be optionally specified, which override values in the main config"
  ).path(mustExist = true)

  /** the settings from the main specification that are used by all commands */
  private val configFile by option(
    "--config",
    help = "Settings which can be optionally specified, which override values in the main config"
  ).path(mustExist = true).required()

  private val verbosity: Int by option(
    "-v", "--verbose",
    help = "Verbosity (can be specified multiple times)"
  ).counted()

  private val localRepository: Path by option(
    "--local_maven_cache",
    help = "The prefix into which maven artifacts will be cached (e.g. @maven//foo/bar). " +
      "The tool will create the local cache directory if it does not exist."
  )
    .path(canBeFile = false, canBeSymlink = false, canBeDir = true)
    .default(fs.getPath("${System.getProperties()["user.home"]}", ".m2/repository"))

  internal val kontext by findOrSetObject {
    Kontext(verbosity = verbosity, localRepository = localRepository, output = output)
  }

  override fun run() {
    GlobalConfig.verbose = verbosity > 0
    GlobalConfig.debug = verbosity > 1
    kontext.settings = kontext.parseJson(settingsFile, Settings())
    kontext.config = kontext.parseJson(configFile, KramerConfig::class)
  }
}

internal class Kontext(
  val verbosity: Int = 0,
  val localRepository: Path,
  val output: PrintStream = System.out
) {
  lateinit var settings: Settings

  lateinit var config: KramerConfig

  private val httpClients = Collections.newSetFromMap(ConcurrentHashMap<OkHttpClient, Boolean>())

  /**
   * Supplies the resolver's HTTP clients (proxy-aware, as maven-archeologist's own default is) while
   * keeping a handle on each so [shutdownHttp] can release them. Every client the helper returns
   * shares one connection pool and dispatcher, so releasing through any of them drains them all.
   */
  val httpClient: (url: String) -> OkHttpClient = { url ->
    ProxyHelper.createProxyingClientFromEnv(url).also { httpClients.add(it) }
  }

  /**
   * Closes pooled connections so their reader threads end with the command. A reader thread
   * inherits daemon status from whichever thread opened the connection: fetch-artifact opens it
   * from the main thread, so the reader is non-daemon and would otherwise hold the JVM open until
   * the pool's idle timeout; gen-maven-repo opens it from a coroutine dispatcher's daemon worker,
   * so it only benefits from releasing the sockets. Every request is made with the synchronous
   * `execute()`, which never touches the dispatcher's executor; if an async `enqueue()` is ever
   * introduced, shut that executor down here too.
   */
  fun shutdownHttp() {
    httpClients.forEach { it.connectionPool.evictAll() }
  }

  val repositories: List<Repository> by lazy {
    val mirrors = settings.mirrors.map { it.id to it.url }.toMap()
    val repositories = config.repositories.ifEmpty { Repositories.DEFAULT }
    repositories.map { repo ->
      mirrors[repo.id]?.let { mirror ->
        Repository().apply {
          id = repo.id
          url = mirror
          releases = repo.releases
          snapshots = repo.snapshots
        }
      } ?: repo
    }
  }

  fun out(newline: Boolean = true, msg: () -> String) {
    output.print(msg.invoke())
    if (newline) output.println()
  }

  fun info(newline: Boolean = true, msg: () -> String) {
    if (verbosity > 0) {
      output.print(msg.invoke())
      if (newline) output.println()
    }
  }

  fun verbose(newline: Boolean = true, msg: () -> String) {
    if (verbosity > 1) {
      output.print(msg.invoke())
      if (newline) output.println()
    }
  }
}
