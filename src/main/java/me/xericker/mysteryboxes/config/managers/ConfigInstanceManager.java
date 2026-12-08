package me.xericker.mysteryboxes.config.managers;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.ConfigAPI;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigInstanceManager {
   public static void registerInstances() {
      try {
         for (ConfigInstanceManager.ConfigInstance configInstance : ConfigInstanceManager.ConfigInstance.values()) {
            String configId = getInstanceId(configInstance);
            if (ConfigAPI.getConfig(configId) != null) {
               ConfigAPI.saveConfig(configId);
               ConfigAPI.unregisterConfig(configId);
            }

            ConfigAPI.registerConfig(configId, configId + ".yml", Main.getPlugin().getDataFolder().getPath(), true, Main.getPlugin());
            ConfigAPI.saveConfig(configId);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public static String getInstanceId(ConfigInstanceManager.ConfigInstance configInstance) {
      return configInstance.name().toLowerCase().replace("_", "-");
   }

   public static FileConfiguration getInstance(ConfigInstanceManager.ConfigInstance configInstance) {
      ConfigAPI.Config config = ConfigAPI.getConfig(getInstanceId(configInstance));
      return config != null && config.getFileConfig() != null ? config.getFileConfig() : null;
   }

   public static void saveInstance(ConfigInstanceManager.ConfigInstance configInstance) {
      ConfigAPI.saveConfig(getInstanceId(configInstance));
   }

   public static enum ConfigInstance {
      CONFIG,
      LANGUAGE,
      PLAYERS,
      VAULTS;
   }
}
