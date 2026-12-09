package me.xericker.mysteryboxes.menus;

import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.PermissionUtils;
import org.apache.commons.lang.WordUtils;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.scheduler.BukkitTask;

public class MenuManager implements Listener {
   public static String menuTypeToName(MenuManager.MenuType menuType) {
      String menuString = menuType.name();
      menuString = menuString.replace("_", " ");
      return WordUtils.capitalizeFully(menuString);
   }

   public static String menuTypeToID(MenuManager.MenuType menuType) {
      String menuString = menuType.name();
      menuString = menuString.replace("_", "-");
      return menuString.toLowerCase();
   }

   public static void openMenu(Player player, MenuManager.MenuType menuType) {
      openMenu(player, menuType, false, false);
   }

   public static void openMenu(Player player, MenuManager.MenuType menuType, boolean permissionCheck) {
      openMenu(player, menuType, permissionCheck, true);
   }

   public static void openMenu(Player player, MenuManager.MenuType menuType, boolean permissionCheck, boolean permissionMessage) {
      if (permissionCheck && !PermissionUtils.hasMenuPermission(player, menuType)) {
         if (permissionMessage) {
            String message = LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_PERMISSION);
            player.sendMessage(message);
         }
      } else {
         if (menuType == MenuType.VAULT) me.xericker.mysteryboxes.classic.ClassicMenus.vault(player, null);
         if (menuType == MenuType.VAULT_MANAGER) me.xericker.mysteryboxes.classic.ClassicMenus.manager(player);
      }
   }

   private static Sound endermanTeleportSound() {
      try {
         return Sound.valueOf("ENTITY_ENDERMEN_TELEPORT");
      } catch (IllegalArgumentException legacy) {
         return Sound.valueOf("ENDERMAN_TELEPORT"); // Bukkit 1.8
      }
   }

   public static void playMenuClickFeedback(Player player, MenuManager.MenuFeedback menuFeedback) {
      if (menuFeedback == MenuManager.MenuFeedback.SUCCESSFUL) {
         player.playSound(player.getLocation(), Sound.BLOCK_WOOD_BUTTON_CLICK_ON, 1.0F, 1.0F);
      } else if (menuFeedback == MenuManager.MenuFeedback.UNSUCCESSFUL) {
         player.playSound(player.getLocation(), endermanTeleportSound(), 1.0F, 1.0F);
      }
   }

   @EventHandler
   public void onInventoryClose(InventoryCloseEvent event) {
      Player player = (Player)event.getPlayer();
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null) {
         for (BukkitTask bukkitTask : menuData.getMenuTasks().values()) {
            if (bukkitTask != null) {
               bukkitTask.cancel();
            }
         }

         MenuDataManager.removeMenuData(player);
      }
   }

   public static Material getMenuicon(MenuManager.MenuType menuType) {
      return menuType.menuIcon;
   }

   public static boolean isMenuVisible(MenuManager.MenuType menuType) {
      return menuType.menuVisible;
   }

   public static enum MenuFeedback {
      SUCCESSFUL,
      UNSUCCESSFUL;
   }

   public static enum MenuType {
      MENU_LIST(Material.CHEST, false),
      PLUGIN_MANAGER(Material.CHEST, true),
      EARLY_ACCESS(Material.CHEST, true),
      VAULT(Material.CHEST, true),
      CUSTOMIZE_OPENING(Material.CHEST, false),
      VAULT_MANAGER(Material.CHEST, true),
      VAULT_LIST(Material.CHEST, true),
      LOOT_HISTORY(Material.CHEST, true),
      CRAFT_BOXES(Material.CHEST, true);

      private Material menuIcon;
      private boolean menuVisible;

      private MenuType(Material menuIcon, boolean menuVisible) {
         this.menuIcon = menuIcon;
         this.menuVisible = menuVisible;
      }
   }
}
