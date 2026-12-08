package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class CustomizeOpeningInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.CUSTOMIZE_OPENING;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(CustomizeOpeningInstanceValues.CustomizeOpeningValue customizeOpeningValue) {
      return customizeOpeningValue.category;
   }

   private static String getPath(CustomizeOpeningInstanceValues.CustomizeOpeningValue customizeOpeningValue) {
      return customizeOpeningValue.path;
   }

   public static String get(CustomizeOpeningInstanceValues.CustomizeOpeningValue customizeOpeningValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(customizeOpeningValue) + "." + getPath(customizeOpeningValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(customizeOpeningValue));
         return null;
      }
   }

   public static List<String> getList(CustomizeOpeningInstanceValues.CustomizeOpeningValue customizeOpeningValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(customizeOpeningValue) + "." + getPath(customizeOpeningValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(customizeOpeningValue));
         return null;
      }
   }

   public static enum CustomizeOpeningValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      CLICK_TO_DECREASE_ICON_ENABLED("icon-settings.icon-click-to-decrease", "enabled"),
      CLICK_TO_DECREASE_ICON_ITEM_SLOT("icon-settings.icon-click-to-decrease", "icon-slot"),
      DECREASE_UNAVAILABLE_ICON_ENABLED("icon-settings.icon-decrease-unavailable", "enabled"),
      DECREASE_UNAVAILABLE_ICON_ITEM_SLOT("icon-settings.icon-decrease-unavailable", "icon-slot"),
      CLICK_TO_INCREASE_ICON_ENABLED("icon-settings.icon-click-to-increase", "enabled"),
      CLICK_TO_INCREASE_ICON_ITEM_SLOT("icon-settings.icon-click-to-increase", "icon-slot"),
      INCREASE_UNAVAILABLE_ICON_ENABLED("icon-settings.icon-increase-unavailable", "enabled"),
      INCREASE_UNAVAILABLE_ICON_ITEM_SLOT("icon-settings.icon-increase-unavailable", "icon-slot"),
      OPEN_LIMIT_CLICK_TO_UPGRADE_ICON_ENABLED("icon-settings.icon-open-limit-click-to-upgrade", "enabled"),
      OPEN_LIMIT_CLICK_TO_UPGRADE_ICON_ITEM_SLOT("icon-settings.icon-open-limit-click-to-upgrade", "icon-slot"),
      OPEN_LIMIT_NOT_ENOUGH_DUST_ICON_ENABLED("icon-settings.icon-open-limit-not-enough-dust", "enabled"),
      OPEN_LIMIT_NOT_ENOUGH_DUST_ICON_ITEM_SLOT("icon-settings.icon-open-limit-not-enough-dust", "icon-slot"),
      CONFIRM_ICON_ENABLED("icon-settings.icon-confirm", "enabled"),
      CONFIRM_ICON_ITEM_SLOT("icon-settings.icon-confirm", "icon-slot"),
      CANCEL_ICON_ENABLED("icon-settings.icon-cancel", "enabled"),
      CANCEL_ICON_ITEM_SLOT("icon-settings.icon-cancel", "icon-slot");

      private String category;
      private String path;

      private CustomizeOpeningValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
