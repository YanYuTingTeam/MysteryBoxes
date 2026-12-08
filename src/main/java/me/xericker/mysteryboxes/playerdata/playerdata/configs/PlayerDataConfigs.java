package me.xericker.mysteryboxes.playerdata.playerdata.configs;

import java.util.UUID;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.ConfigAPI;
import org.bukkit.configuration.file.FileConfiguration;

public class PlayerDataConfigs {
   public static FileConfiguration getConfig(UUID uuid, PlayerDataConfigs.PlayerDataConfig playerDataConfig) {
      try {
         String id = translateConfigId(uuid, playerDataConfig);
         String directory = translateConfigDir(playerDataConfig);
         if (ConfigAPI.getConfig(id) == null) {
            ConfigAPI.registerConfig(id, uuid.toString() + ".yml", directory, false, Main.getPlugin());
         }

         return ConfigAPI.getConfig(id).getFileConfig();
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   private static String translateConfigId(UUID uuid, PlayerDataConfigs.PlayerDataConfig playerDataConfig) {
      return playerDataConfig.name() + ";" + uuid.toString();
   }

   private static String translateConfigDir(PlayerDataConfigs.PlayerDataConfig playerDataConfig) {
      return Main.getPlugin().getDataFolder() + "/player-data/" + playerDataConfig.name().replace("_", "-").toLowerCase();
   }

   public static void saveConfig(UUID uuid, PlayerDataConfigs.PlayerDataConfig playerDataConfig) {
      String id = translateConfigId(uuid, playerDataConfig);
      ConfigAPI.saveConfig(id);
   }

   public static enum PlayerDataConfig {
      MYSTERY_BOXES,
      MYSTERY_DUST,
      LOOT_HISTORY,
      STATISTICS,
      BOX_FINDER_PLAY_TIME,
      BOX_FINDER_COOLDOWN,
      PRIZES,
      MISC;
   }
}
