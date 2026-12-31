package consumer;

import dagger.Component;

/** Dagger generates the implementation, which constructs a Kotlin class from a Java one. */
@Component
public interface Graph {
  Vehicle vehicle();

  static Graph create() {
    return DaggerGraph.create();
  }
}
