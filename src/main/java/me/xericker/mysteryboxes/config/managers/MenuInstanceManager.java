package me.xericker.mysteryboxes.config.managers;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.ConfigAPI;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.configuration.file.FileConfiguration;

public class MenuInstanceManager {
   public static void registerInstances() {
      try {
         for (MenuManager.MenuType menuType : MenuManager.MenuType.values()) {
            String configId = getInstanceId(menuType);
            if (ConfigAPI.getConfig(configId) != null) {
               ConfigAPI.saveConfig(configId);
               ConfigAPI.unregisterConfig(configId);
            }

            ConfigAPI.registerConfig(configId, configId + ".yml", Main.getPlugin().getDataFolder().getPath() + "/menus", true, Main.getPlugin());
            ConfigAPI.saveConfig(configId);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }
   }

   public static String getInstanceId(MenuManager.MenuType menuType) {
      return "menu-" + menuType.name().toLowerCase().replace("_", "-");
   }

   public static FileConfiguration getInstance(MenuManager.MenuType menuType) {
      ConfigAPI.Config config = ConfigAPI.getConfig(getInstanceId(menuType));
      return config != null && config.getFileConfig() != null ? config.getFileConfig() : null;
   }
}
