package me.xericker.mysteryboxes.other;

import java.net.MalformedURLException;
import java.net.URL;

/** Version information for the legacy fork. The upstream feed describes a different server target. */
public class UpdateCheck {
   private final int pluginId;

   public UpdateCheck(int pluginId) {
      this.pluginId = pluginId;
   }

   public int getPluginId() { return pluginId; }

   public URL getPluginUrl() {
      try {
         return new URL("https://api.spigotmc.org/legacy/update.php?resource=" + pluginId);
      } catch (MalformedURLException ex) {
         throw new IllegalStateException(ex);
      }
   }

   public UpdateCheckResult getUpdateCheckResult() { return UpdateCheckResult.LEGACY_BUILD; }
   public int getVersionsBehind() { return 0; }
   public int getCurrentVersion() { return 380; }
   /** A separate release feed has not been configured. */
   public int getLatestVersion() { return -1; }

   public enum UpdateCheckResult { UP_TO_DATE, OUT_DATED, UNRELEASED, ERROR, LEGACY_BUILD }
}
