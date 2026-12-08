package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class CraftBoxesInstanceValues {
   private static final MenuManager.MenuType MENU_TYPE = MenuManager.MenuType.CRAFT_BOXES;

   public static MenuManager.MenuType getMenuType() {
      return MENU_TYPE;
   }

   private static String getCategory(CraftBoxesInstanceValues.CraftBoxesValue craftBoxesValue) {
      return craftBoxesValue.category;
   }

   private static String getPath(CraftBoxesInstanceValues.CraftBoxesValue craftBoxesValue) {
      return craftBoxesValue.path;
   }

   public static String get(CraftBoxesInstanceValues.CraftBoxesValue craftBoxesValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         String value = configFile.getString(getCategory(craftBoxesValue) + "." + getPath(craftBoxesValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(craftBoxesValue));
         return null;
      }
   }

   public static List<String> getList(CraftBoxesInstanceValues.CraftBoxesValue craftBoxesValue) {
      try {
         FileConfiguration configFile = MenuInstanceManager.getInstance(getMenuType());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(craftBoxesValue) + "." + getPath(craftBoxesValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(craftBoxesValue));
         return null;
      }
   }

   public static enum CraftBoxesValue {
      MENU_TITLE("menu-settings", "title"),
      MENU_ROWS("menu-settings", "rows"),
      HIDE_UNCRAFTABLE_BOXES("menu-settings", "hide-uncraftable-boxes"),
      CRAFT_BOXES_ITEM_LORE("icon-settings.icon-craft-box.icon-builder.", "icon-lore"),
      GO_BACK_ICON_ENABLED("icon-settings.icon-go-back", "enabled"),
      GO_BACK_ICON_ITEM_SLOT("icon-settings.icon-go-back", "icon-slot"),
      PREVIOUS_MENU_ICON_ENABLED("icon-settings.icon-previous-menu", "enabled"),
      PREVIOUS_MENU_ICON_ITEM_SLOT("icon-settings.icon-previous-menu", "icon-slot");

      private String category;
      private String path;

      private CraftBoxesValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
