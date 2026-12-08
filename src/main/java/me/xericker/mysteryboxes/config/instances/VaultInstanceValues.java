package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class VaultInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.VAULT;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(VaultInstanceValues.VaultValue vaultValue) {
      return vaultValue.category;
   }

   private static String getPath(VaultInstanceValues.VaultValue vaultValue) {
      return vaultValue.path;
   }

   public static String get(VaultInstanceValues.VaultValue vaultValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(vaultValue) + "." + getPath(vaultValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(vaultValue));
         return null;
      }
   }

   public static List<String> getList(VaultInstanceValues.VaultValue vaultValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(vaultValue) + "." + getPath(vaultValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(vaultValue));
         return null;
      }
   }

   public static enum VaultValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      GROUP_BOXES_BY_TYPE("menu-settings", "group-boxes-by-type"),
      HIDE_UNOPENABLE_BOXES("menu-settings", "hide-unopenable-boxes"),
      CRAFT_BOXES_ICON_ENABLED("icon-settings.icon-craft-boxes", "enabled"),
      CRAFT_BOXES_ITEM_SLOT("icon-settings.icon-craft-boxes", "icon-slot"),
      VAULT_MANAGER_ICON_ENABLED("icon-settings.icon-vault-manager", "enabled"),
      VAULT_MANAGER_ITEM_SLOT("icon-settings.icon-vault-manager", "icon-slot"),
      STATISTICS_ICON_ENABLED("icon-settings.icon-statistics", "enabled"),
      STATISTICS_ITEM_SLOT("icon-settings.icon-statistics", "icon-slot"),
      LOOT_HISTORY_ICON_ENABLED("icon-settings.icon-loot-history", "enabled"),
      LOOT_HISTORY_ITEM_SLOT("icon-settings.icon-loot-history", "icon-slot"),
      PREVIOUS_MENU_ICON_ENABLED("icon-settings.icon-previous-menu", "enabled"),
      PREVIOUS_MENU_ICON_ITEM_SLOT("icon-settings.icon-previous-menu", "icon-slot");

      private String category;
      private String path;

      private VaultValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
