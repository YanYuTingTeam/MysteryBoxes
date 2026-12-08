package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class LootHistoryInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.LOOT_HISTORY;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(LootHistoryInstanceValues.LootHistoryValue lootHistoryValue) {
      return lootHistoryValue.category;
   }

   private static String getPath(LootHistoryInstanceValues.LootHistoryValue lootHistoryValue) {
      return lootHistoryValue.path;
   }

   public static String get(LootHistoryInstanceValues.LootHistoryValue lootHistoryValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(lootHistoryValue) + "." + getPath(lootHistoryValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(lootHistoryValue));
         return null;
      }
   }

   public static List<String> getList(LootHistoryInstanceValues.LootHistoryValue lootHistoryValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(lootHistoryValue) + "." + getPath(lootHistoryValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(lootHistoryValue));
         return null;
      }
   }

   public static enum LootHistoryValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      PREVIOUS_PAGE_ICON_ENABLED("icon-settings.icon-previous-page", "enabled"),
      PREVIOUS_PAGE_ICON_SLOT("icon-settings.icon-previous-page", "icon-slot"),
      NEXT_PAGE_ICON_ENABLED("icon-settings.icon-next-page", "enabled"),
      NEXT_PAGE_ICON_SLOT("icon-settings.icon-next-page", "icon-slot"),
      GO_BACK_ICON_ENABLED("icon-settings.icon-go-back", "enabled"),
      GO_BACK_ICON_ITEM_SLOT("icon-settings.icon-go-back", "icon-slot"),
      PREVIOUS_MENU_ICON_ENABLED("icon-settings.icon-previous-menu", "enabled"),
      PREVIOUS_MENU_ICON_ITEM_SLOT("icon-settings.icon-previous-menu", "icon-slot");

      private String category;
      private String path;

      private LootHistoryValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
