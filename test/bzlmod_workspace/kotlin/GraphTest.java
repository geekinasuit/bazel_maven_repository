package consumer;

import static com.google.common.truth.Truth.assertThat;

import org.junit.Test;

public class GraphTest {
  @Test
  public void generatedCodeWorks() {
    assertThat(Graph.create().vehicle().getEngine().spec().cylinders()).isEqualTo(4);
  }
}
