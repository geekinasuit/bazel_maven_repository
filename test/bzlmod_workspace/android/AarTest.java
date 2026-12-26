import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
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
          found |= defines(read(apk, entry), "Landroidx/core/util/Pair;");
        }
      }
      assertTrue("androidx.core.util.Pair is not defined in any dex file", found);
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

  /**
   * True if the dex file defines the class. A dex file also names every class it merely refers
   * to, so finding the name in it would not be enough.
   */
  private static boolean defines(byte[] dex, String descriptor) {
    // Offsets are from the header_item and class_def_item layouts of the dex format.
    ByteBuffer data = ByteBuffer.wrap(dex).order(ByteOrder.LITTLE_ENDIAN);
    int stringIds = data.getInt(0x3c);
    int typeIds = data.getInt(0x44);
    int classDefCount = data.getInt(0x60);
    int classDefs = data.getInt(0x64);
    for (int i = 0; i < classDefCount; i++) {
      int type = data.getInt(classDefs + i * 32);
      int string = data.getInt(typeIds + type * 4);
      int start = data.getInt(stringIds + string * 4);
      // A string is its length as a uleb128, then its bytes, then a zero.
      while (dex[start++] < 0) {}
      int end = start;
      while (dex[end] != 0) {
        end++;
      }
      if (descriptor.equals(new String(dex, start, end - start, StandardCharsets.UTF_8))) {
        return true;
      }
    }
    return false;
  }

  private static byte[] read(ZipFile zip, ZipEntry entry) throws IOException {
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    try (InputStream in = zip.getInputStream(entry)) {
      byte[] buffer = new byte[8192];
      for (int n = in.read(buffer); n >= 0; n = in.read(buffer)) {
        bytes.write(buffer, 0, n);
      }
    }
    return bytes.toByteArray();
  }
}
