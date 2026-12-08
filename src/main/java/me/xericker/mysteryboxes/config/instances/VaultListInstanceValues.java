package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class VaultListInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.VAULT_LIST;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(VaultListInstanceValues.VaultListValue vaultListValue) {
      return vaultListValue.category;
   }

   private static String getPath(VaultListInstanceValues.VaultListValue vaultListValue) {
      return vaultListValue.path;
   }

   public static String get(VaultListInstanceValues.VaultListValue vaultListValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(vaultListValue) + "." + getPath(vaultListValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(vaultListValue));
         return null;
      }
   }

   public static List<String> getList(VaultListInstanceValues.VaultListValue vaultListValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(vaultListValue) + "." + getPath(vaultListValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(vaultListValue));
         return null;
      }
   }

   public static enum VaultListValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      GO_BACK_ICON_ENABLED("icon-settings.icon-go-back", "enabled"),
      GO_BACK_ICON_ITEM_SLOT("icon-settings.icon-go-back", "icon-slot"),
      PREVIOUS_MENU_ICON_ENABLED("icon-settings.icon-previous-menu", "enabled"),
      PREVIOUS_MENU_ICON_ITEM_SLOT("icon-settings.icon-previous-menu", "icon-slot");

      private String category;
      private String path;

      private VaultListValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
