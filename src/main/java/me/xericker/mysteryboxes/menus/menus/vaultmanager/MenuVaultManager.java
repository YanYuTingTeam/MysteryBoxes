package me.xericker.mysteryboxes.menus.menus.vaultmanager;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.VaultManagerInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.icons.MenuIconBuilder;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MenuVaultManager {
   public static void open(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            int menuRows = Integer.parseInt(VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.MENU_ROWS));
            String menuTitle = VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.MENU_TITLE);
            MenuData menuData = MenuDataManager.getMenuData(player);
            Inventory menuInv = Bukkit.createInventory(null, menuRows * 9, menuTitle);

            for (MenuManager.MenuType menuType : menuData.getMenuTasks().keySet()) {
               if (menuData.getMenuTasks().get(menuType) != null) {
                  menuData.getMenuTasks().get(menuType).cancel();
               }
            }

            MenuManager.MenuType previousMenu = menuData.getCurrentMenuType();
            MenuDataManager.removeMenuData(player);
            player.openInventory(menuInv);
            menuData = MenuDataManager.getMenuData(player);
            menuData.setCurrentMenuType(MenuManager.MenuType.VAULT_MANAGER);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuVaultManager.update(menuInv, player);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      final MenuData menuData = MenuDataManager.getMenuData(player);
      final boolean vaultEditorIconEnabled = Boolean.parseBoolean(
         VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.VAULT_EDITOR_ICON_ENABLED)
      );
      final MenuIconBuilder vaultEditorIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT_MANAGER), "icon-vault-editor"
      );
      final boolean vaultListIconEnabled = Boolean.parseBoolean(
         VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.VAULT_LIST_ICON_ENABLED)
      );
      final MenuIconBuilder vaultListIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT_MANAGER), "icon-vault-list"
      );
      final boolean goBackIconEnabled = Boolean.parseBoolean(VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.GO_BACK_ICON_ENABLED));
      final MenuIconBuilder goBackIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT_MANAGER), "icon-go-back"
      );
      final boolean previousMenuIconEnabled = Boolean.parseBoolean(
         VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.PREVIOUS_MENU_ICON_ENABLED)
      );
      final MenuIconBuilder previousMenuIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT_MANAGER), "icon-previous-menu"
      );
      BukkitTask bukkitTask = (new BukkitRunnable() {
         public void run() {
            inventory.clear();
            if (vaultEditorIconEnabled) {
               vaultEditorIcon.build();
            }

            if (vaultListIconEnabled) {
               vaultListIcon.build();
            }

            if (goBackIconEnabled) {
               goBackIcon.build();
            }

            if (previousMenuIconEnabled && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
               previousMenuIcon.build();
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.VAULT_MANAGER, bukkitTask);
   }
}
