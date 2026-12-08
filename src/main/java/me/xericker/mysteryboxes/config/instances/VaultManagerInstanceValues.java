package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class VaultManagerInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.VAULT_MANAGER;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(VaultManagerInstanceValues.VaultManagerValue vaultManagerValue) {
      return vaultManagerValue.category;
   }

   private static String getPath(VaultManagerInstanceValues.VaultManagerValue vaultManagerValue) {
      return vaultManagerValue.path;
   }

   public static String get(VaultManagerInstanceValues.VaultManagerValue vaultManagerValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(vaultManagerValue) + "." + getPath(vaultManagerValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(vaultManagerValue));
         return null;
      }
   }

   public static List<String> getList(VaultManagerInstanceValues.VaultManagerValue vaultManagerValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(vaultManagerValue) + "." + getPath(vaultManagerValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(vaultManagerValue));
         return null;
      }
   }

   public static enum VaultManagerValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      VAULT_EDITOR_ICON_ENABLED("icon-settings.icon-vault-editor", "enabled"),
      VAULT_EDITOR_ICON_ITEM_SLOT("icon-settings.icon-vault-editor", "icon-slot"),
      VAULT_LIST_ICON_ENABLED("icon-settings.icon-vault-list", "enabled"),
      VAULT_LIST_ICON_ITEM_SLOT("icon-settings.icon-vault-list", "icon-slot"),
      GO_BACK_ICON_ENABLED("icon-settings.icon-go-back", "enabled"),
      GO_BACK_ICON_ITEM_SLOT("icon-settings.icon-go-back", "icon-slot"),
      PREVIOUS_MENU_ICON_ENABLED("icon-settings.icon-previous-menu", "enabled"),
      PREVIOUS_MENU_ICON_ITEM_SLOT("icon-settings.icon-previous-menu", "icon-slot");

      private String category;
      private String path;

      private VaultManagerValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
