package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class PluginManagerInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.PLUGIN_MANAGER;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(PluginManagerInstanceValues.PluginManagerValue pluginManagerValue) {
      return pluginManagerValue.category;
   }

   private static String getPath(PluginManagerInstanceValues.PluginManagerValue pluginManagerValue) {
      return pluginManagerValue.path;
   }

   public static String get(PluginManagerInstanceValues.PluginManagerValue pluginManagerValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(pluginManagerValue) + "." + getPath(pluginManagerValue));
         return ChatColor.translateAlternateColorCodes('&', value);
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(pluginManagerValue));
         return null;
      }
   }

   public static List<String> getList(PluginManagerInstanceValues.PluginManagerValue pluginManagerValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(pluginManagerValue) + "." + getPath(pluginManagerValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(pluginManagerValue));
         return Collections.singletonList("null");
      }
   }

   public static enum PluginManagerValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      PREVIOUS_MENU_ICON_ENABLED("icon-settings.icon-previous-menu", "enabled"),
      PREVIOUS_MENU_ICON_ITEM_SLOT("icon-settings.icon-previous-menu", "icon-slot");

      private String category;
      private String path;

      private PluginManagerValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
