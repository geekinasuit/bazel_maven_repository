package kramer.integration

import com.github.ajalt.clikt.core.CoreCliktCommand
import com.github.ajalt.clikt.core.ProgramResult
import com.github.ajalt.clikt.core.parse
import java.io.ByteArrayOutputStream

/**
 * Executes a non-terminating run (via [CoreCliktCommand.parse]) which traps any exceptions and
 * reports them, returning the output print stream as a string for assertions.
 *
 * For expected-errors, call [CoreCliktCommand.fail].]
 */
fun CoreCliktCommand.test(args: List<String>, output: ByteArrayOutputStream): String {
  println("Testing with args: [\n    ${args.joinToString("\n    ")}\n]")
  try {
    parse(args)
    return output.toString()
  } catch (e: ProgramResult) {
    throw AssertionError("Program exited with unexpected code: ${e.statusCode}. output: $output")
  } catch (e: Exception) {
    throw AssertionError("Exception running command:\n $output", e)
  }
}

/**
 * Executes a non-terminating run (via [CoreCliktCommand.parse]) asserts that the command failed
 * with a ProgramResult with a non-0 exit code, and returns the output stream, throwing an
 * [AssertionError] if the program returns without error.
 *
 * For regular no-error-expected tests, call [CoreCliktCommand.test].]
 */
fun CoreCliktCommand.fail(args: List<String>, output: ByteArrayOutputStream): String {
  println("Testing with args: [\n    ${args.joinToString("\n    ")}\n]")
  try {
    parse(args)
    throw AssertionError("Expected program to fail, but returned normally:\n $output")
  } catch (e: ProgramResult) {
    if (e.statusCode == 0)
      throw AssertionError("Expected program to fail, but returned a 0 exit status:\n $output")
    return output.toString()
  } catch (e: Exception) {
    throw AssertionError("Unexpected exception running command:\n $output", e)
  }
}

/** Names of the live, non-daemon OkHttp threads in this JVM (connection readers, notably). */
fun liveOkHttpThreads(): List<String> = Thread.getAllStackTraces().keys
  .filter { it.isAlive && !it.isDaemon && it.name.startsWith("OkHttp") }
  .map { it.name }

/**
 * Names of the non-daemon OkHttp threads still alive after waiting up to [timeoutMillis] for them
 * to end. A closed connection's reader thread exits asynchronously, hence the wait.
 */
fun survivingOkHttpThreads(timeoutMillis: Long = 5_000): List<String> {
  val deadline = System.currentTimeMillis() + timeoutMillis
  var survivors = liveOkHttpThreads()
  while (survivors.isNotEmpty() && System.currentTimeMillis() < deadline) {
    Thread.sleep(100)
    survivors = liveOkHttpThreads()
  }
  return survivors
}
