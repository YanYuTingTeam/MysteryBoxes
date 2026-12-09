package me.xericker.mysteryboxes.menus.menus.vault;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.instances.VaultInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.utils.BoxIconUtils;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.icons.MenuIconBuilder;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MenuVault implements Listener {
   public static void open(Player player) {
      open(player, 1);
   }

   public static void open(final Player player, final int menuPage) {
      (new BukkitRunnable() {
         public void run() {
            int _menuPage = menuPage <= 0 ? 1 : menuPage;
            int menuRows = Integer.parseInt(VaultInstanceValues.get(VaultInstanceValues.VaultValue.MENU_ROWS));
            String menuTitle = VaultInstanceValues.get(VaultInstanceValues.VaultValue.MENU_TITLE);
            menuTitle = menuTitle.replace("{PAGE}", "" + _menuPage);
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
            menuData.setCurrentMenuType(MenuManager.MenuType.VAULT);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuVault.update(menuInv, player, _menuPage);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, final Player player, final int page) {
      final PlayerData playerData = PlayerDataManager.getPlayerData(player);
      final MenuData menuData = MenuDataManager.getMenuData(player);
      menuData.setMenuPage(page);
      final boolean vaultManagerIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.VAULT_MANAGER_ICON_ENABLED));
      final MenuIconBuilder previousPageIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT), "icon-vault-manager"
      );
      final boolean craftBoxesIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.CRAFT_BOXES_ICON_ENABLED));
      final MenuIconBuilder craftBoxesIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT), "icon-craft-boxes"
      );
      final boolean statisticsIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.STATISTICS_ICON_ENABLED));
      final MenuIconBuilder statisticsIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT), "icon-statistics"
      );
      final boolean lootHistoryIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.LOOT_HISTORY_ICON_ENABLED));
      final MenuIconBuilder lootHistoryIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT), "icon-loot-history"
      );
      final boolean previousMenuIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.PREVIOUS_MENU_ICON_ENABLED));
      final MenuIconBuilder previousMenuIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.VAULT), "icon-previous-menu"
      );
      final boolean hideUnopenableBoxes = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.HIDE_UNOPENABLE_BOXES));
      BukkitTask bukkitTask = (new BukkitRunnable() {
            public void run() {
               inventory.clear();
               List<Box> boxes = new ArrayList<>();
               boolean groupBoxesByType = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.GROUP_BOXES_BY_TYPE));
               boolean unlockBoxes = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.UNLOCK_BOXES));

               for (Box box : BoxManager.getBoxList()) {
                  for (int i = 0; i < (!groupBoxesByType ? playerData.getAvailableBoxes(box) : 1); i++) {
                     if ((box.getOpeningSettings().canBeOpen || !hideUnopenableBoxes) && (unlockBoxes || playerData.getAvailableBoxes(box) != 0)) {
                        boxes.add(box);
                     }
                  }
               }

               int currentIndex = 0;
               int startIndex = (inventory.getSize() - 9) * (page - 1);
               if (page == 2) {
                  startIndex++;
               }

               int boxIconSlot = 0;

               for (Box box : boxes) {
                  if (++currentIndex >= startIndex) {
                     OpenTryResults.OpenTryResult openTryResult = OpenTryResults.getTryResult(player, box, playerData.getBoxesToOpen());
                     ItemStack boxIcon = BoxIconUtils.getOpenBoxIcon(player, box, true, openTryResult);
                     menuData.getMenuIcons().put(boxIconSlot, box);
                     inventory.setItem(boxIconSlot, boxIcon);
                     if (++boxIconSlot == inventory.getSize() - 9) {
                        break;
                     }
                  }
               }

               if (menuData.getMenuPage() > 1) {
                  ItemStack previousPage = ItemStackUtils.getItemStack(
                     Material.ARROW, 1, true, "§aPrevious Page", Collections.singletonList("§7Click for Page " + (page - 1) + "!")
                  );
                  inventory.setItem(inventory.getSize() - 9, previousPage);
               }

               if (startIndex < boxes.size() - (inventory.getSize() - 9)) {
                  ItemStack nextPage = ItemStackUtils.getItemStack(
                     Material.ARROW, 1, true, "§aNext Page", Collections.singletonList("§7Click for Page " + (page + 1) + "!")
                  );
                  inventory.setItem(inventory.getSize() - 1, nextPage);
               }

               if (vaultManagerIconEnabled) {
                  previousPageIcon.build();
               }

               if (craftBoxesIconEnabled) {
                  craftBoxesIcon.build();
               }

               if (statisticsIconEnabled) {
                  statisticsIcon.build();
               }

               if (lootHistoryIconEnabled) {
                  lootHistoryIcon.build();
               }

               if (previousMenuIconEnabled && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
                  previousMenuIcon.build();
               }
            }
         })
         .runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.VAULT, bukkitTask);
   }
}
