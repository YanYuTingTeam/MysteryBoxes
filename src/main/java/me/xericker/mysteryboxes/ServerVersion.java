package me.xericker.mysteryboxes;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ServerVersion {
   public static final String MAXIMUM = "1.12.2";
   private static final Pattern BUKKIT_VERSION = Pattern.compile("^1\\.(\\d{1,2})(?:\\.(\\d{1,3}))?(?:-.*)?$");

   private ServerVersion() {}

   static boolean withinLegacyCeiling(String bukkitVersion) {
      if (bukkitVersion == null) return false;
      Matcher parts = BUKKIT_VERSION.matcher(bukkitVersion);
      if (!parts.matches()) return false;
      int minor = Integer.parseInt(parts.group(1));
      int patch = parts.group(2) == null ? 0 : Integer.parseInt(parts.group(2));
      return minor < 12 || (minor == 12 && patch <= 2);
   }
}
