package me.xericker.mysteryboxes.playerdata.playerdata.configs;

import java.util.UUID;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import org.bukkit.configuration.file.FileConfiguration;

public class PlayerDataUtils {
   private static Object read(UUID uuid, PlayerDataConfigs.PlayerDataConfig playerDataConfig, String path) {
      try {
         FileConfiguration dataFile = PlayerDataConfigs.getConfig(uuid, playerDataConfig);
         return dataFile == null ? null : dataFile.get(path);
      } catch (Exception var4) {
         var4.printStackTrace();
         return null;
      }
   }

   private static void write(UUID uuid, PlayerDataConfigs.PlayerDataConfig playerDataConfig, String path, Object value) {
      try {
         FileConfiguration dataFile = PlayerDataConfigs.getConfig(uuid, playerDataConfig);
         if (dataFile == null) {
            return;
         }

         dataFile.set(path, value);
         PlayerDataConfigs.saveConfig(uuid, playerDataConfig);
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public static Object getObject(UUID uuid, PlayerDataConfigs.PlayerDataConfig playerDataConfig, String path) {
      return read(uuid, playerDataConfig, path);
   }

   public static void setObject(UUID uuid, PlayerDataConfigs.PlayerDataConfig playerDataConfig, String path, Object value) {
      write(uuid, playerDataConfig, path, value);
   }

   public static int getMysteryBoxes(UUID uuid, Box box) {
      return read(uuid, PlayerDataConfigs.PlayerDataConfig.MYSTERY_BOXES, box.getBoxId()) == null
         ? 0
         : (Integer)read(uuid, PlayerDataConfigs.PlayerDataConfig.MYSTERY_BOXES, box.getBoxId());
   }

   public static void setMysteryBoxes(UUID uuid, Box box, int value) {
      if (value < 0) {
         value = 0;
      }

      write(uuid, PlayerDataConfigs.PlayerDataConfig.MYSTERY_BOXES, box.getBoxId(), value);
   }

   public static int getMysteryDust(UUID uuid) {
      return read(uuid, PlayerDataConfigs.PlayerDataConfig.MYSTERY_DUST, "VALUE") == null
         ? 0
         : (Integer)read(uuid, PlayerDataConfigs.PlayerDataConfig.MYSTERY_DUST, "VALUE");
   }

   public static void setMysteryDust(UUID uuid, int value) {
      if (value < 0) {
         value = 0;
      }

      write(uuid, PlayerDataConfigs.PlayerDataConfig.MYSTERY_DUST, "VALUE", value);
   }

   public static int getStatistic(UUID uuid, PlayerData.Statistic statistic) {
      return read(uuid, PlayerDataConfigs.PlayerDataConfig.STATISTICS, statistic.name()) == null
         ? 0
         : (Integer)read(uuid, PlayerDataConfigs.PlayerDataConfig.STATISTICS, statistic.name());
   }

   public static void setStatistic(UUID uuid, PlayerData.Statistic statistic, int value) {
      if (value < 0) {
         value = 0;
      }

      write(uuid, PlayerDataConfigs.PlayerDataConfig.STATISTICS, statistic.name(), value);
   }
}
