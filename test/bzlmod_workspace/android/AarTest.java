import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.junit.Test;

/** Checks that what the androidx.core .aar provides reached the built application. */
public class AarTest {
  private static final String APK =
      System.getenv("TEST_SRCDIR") + "/" + System.getenv("TEST_WORKSPACE") + "/android/app.apk";

  @Test
  public void aarClassesAreInTheApk() throws IOException {
    try (ZipFile apk = new ZipFile(APK)) {
      boolean found = false;
      for (ZipEntry entry : Collections.list(apk.entries())) {
        if (entry.getName().endsWith(".dex")) {
          // Latin-1 maps bytes to chars one to one, so a substring search works on binary dex.
          found |= read(apk, entry).contains("Landroidx/core/util/Pair;");
        }
      }
      assertTrue("androidx.core.util.Pair is not in any dex file", found);
    }
  }

  @Test
  public void aarResourcesAreInTheApk() throws IOException {
    // A layout the .aar ships for one API level only, so the packager cannot drop it in favor of
    // a newer variant.
    String layout = "res/layout/custom_dialog.xml";
    try (ZipFile apk = new ZipFile(APK)) {
      StringBuilder resources = new StringBuilder();
      for (ZipEntry entry : Collections.list(apk.entries())) {
        if (entry.getName().startsWith("res/")) {
          resources.append("\n  ").append(entry.getName());
        }
      }
      assertNotNull(layout + " is not in the APK, which has:" + resources, apk.getEntry(layout));
    }
  }

  private static String read(ZipFile zip, ZipEntry entry) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (InputStream in = zip.getInputStream(entry)) {
      byte[] buffer = new byte[8192];
      for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) {
        bytes.write(buffer, 0, n);
      }
    }
    return new String(bytes.toByteArray(), StandardCharsets.ISO_8859_1);
  }
}
