package consumer;

import com.google.auto.value.AutoValue;
import javax.inject.Inject;

public class Engine {
  @Inject
  public Engine() {}

  public Spec spec() {
    return Spec.builder().setCylinders(4).build();
  }

  @AutoValue
  public abstract static class Spec {
    public abstract int cylinders();

    static Builder builder() {
      return new AutoValue_Engine_Spec.Builder();
    }

    @AutoValue.Builder
    interface Builder {
      Builder setCylinders(int cylinders);

      Spec build();
    }
  }
}
