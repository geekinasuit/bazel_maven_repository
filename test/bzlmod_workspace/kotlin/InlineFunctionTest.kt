package consumer

import kotlin.test.assertFailsWith
import org.junit.Test

class InlineFunctionTest {
  // assertFailsWith is inline with a reified type: compiling this needs the function body, which an
  // interface jar would have stripped.
  @Test fun inlineFunctionFromMavenArtifact() {
    assertFailsWith<UnsupportedOperationException> { throw UnsupportedOperationException() }
  }
}
