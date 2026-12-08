package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class MenuListInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.MENU_LIST;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(MenuListInstanceValues.MenuListValue menuListValue) {
      return menuListValue.category;
   }

   private static String getPath(MenuListInstanceValues.MenuListValue menuListValue) {
      return menuListValue.path;
   }

   public static String get(MenuListInstanceValues.MenuListValue menuListValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(menuListValue) + "." + getPath(menuListValue));
         return ChatColor.translateAlternateColorCodes('&', value);
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(menuListValue));
         return null;
      }
   }

   public static List<String> getList(MenuListInstanceValues.MenuListValue menuListValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(menuListValue) + "." + getPath(menuListValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(menuListValue));
         return null;
      }
   }

   public static enum MenuListValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      CLOSE_ICON_ENABLED("icon-settings.icon-close", "enabled"),
      CLOSE_ICON_ITEM_SLOT("icon-settings.icon-close", "icon-slot");

      private String category;
      private String path;

      private MenuListValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
