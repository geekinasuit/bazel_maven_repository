import static org.junit.Assert.assertEquals;

import com.google.auto.value.AutoValue;
import com.google.common.collect.ImmutableList;
import org.junit.Test;

public class ConsumerTest {
  @AutoValue
  abstract static class Name {
    abstract String value();

    static Name of(String value) {
      return new AutoValue_ConsumerTest_Name(value);
    }
  }

  @Test
  public void mavenDependenciesAndProcessorWork() {
    assertEquals(ImmutableList.of("a"), ImmutableList.of(Name.of("a").value()));
  }
}
