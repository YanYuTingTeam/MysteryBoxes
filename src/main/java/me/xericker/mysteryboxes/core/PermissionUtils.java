package me.xericker.mysteryboxes.core;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.entity.Player;

public class PermissionUtils {
   public static boolean hasPermission(Player player, String permission) {
      boolean unlockPermissions = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.UNLOCK_PERMISSIONS));
      return unlockPermissions || player.hasPermission(permission);
   }

   public static boolean hasMenuPermission(Player player, MenuManager.MenuType menuType) {
      String pluginName = Main.getPlugin().getName().toLowerCase();
      String menuName = menuType.name().toLowerCase().replace("_", "-");
      String unlockMenus = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.PERMISSION_UNLOCK_MENUS);
      return hasPermission(player, unlockMenus) || hasPermission(player, pluginName + ".menu." + menuName);
   }

   public static boolean hasOpenPermission(Player player, Box box) {
      String unlockOpenings = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.PERMISSION_UNLOCK_OPENINGS);
      return hasPermission(player, unlockOpenings) || hasPermission(player, box.getOpeningSettings().requiredPermission);
   }

   public static boolean hasCraftPermission(Player player, Box box) {
      String unlockCraftings = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.PERMISSION_UNLOCK_CRAFTINGS);
      return hasPermission(player, unlockCraftings) || hasPermission(player, box.getCraftingSettings().requiredPermission);
   }
}
