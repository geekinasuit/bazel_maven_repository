package android.consumer;

import androidx.core.util.Pair;

/** Uses a class that only the androidx.core .aar provides. */
public final class Greeting {
  private Greeting() {}

  public static Pair<String, Integer> greetingWithResource() {
    return Pair.create("greeting", R.string.greeting);
  }
}
