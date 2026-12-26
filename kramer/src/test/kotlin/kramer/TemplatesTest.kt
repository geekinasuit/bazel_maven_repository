package kramer

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TemplatesTest {

  // Bazel 8 rejects a glob that matches nothing, and an .aar need not contain any of these paths.
  @Test fun aarArtifactTemplateGlobsMayMatchNothing() {
    val template = aarArtifactTemplate("maven", emptyList())
    val globs = Regex("""glob\([^)]*\)""").findAll(template).map { it.value }.toList()

    assertThat(globs).containsExactly(
      """glob(["libs/*.jar"], allow_empty = True)""",
      """glob(["res/**/*"], allow_empty = True)""",
      """glob(["assets/**/*"], allow_empty = True)""",
      """glob(["proguard.txt"], allow_empty = True)"""
    )
  }
}
