package me.xericker.mysteryboxes.menus.menus.loothistory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.LootHistoryInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.icons.MenuIconBuilder;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistory;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistoryUtils;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MenuLootHistory implements Listener {
   public static void open(Player player) {
      open(player, 1);
   }

   public static void open(final Player player, final int menuPage) {
      (new BukkitRunnable() {
         public void run() {
            int _menuPage = Math.max(menuPage, 1);
            int menuRows = Integer.parseInt(LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.MENU_ROWS));
            String menuTitle = LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.MENU_TITLE);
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
            menuData.setCurrentMenuType(MenuManager.MenuType.LOOT_HISTORY);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuLootHistory.update(menuInv, player, _menuPage);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, Player player, final int page) {
      final PlayerData playerData = PlayerDataManager.getPlayerData(player);
      final MenuData menuData = MenuDataManager.getMenuData(player);
      menuData.setMenuPage(page);
      final boolean previousPageIconEnabled = Boolean.parseBoolean(
         LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.PREVIOUS_PAGE_ICON_ENABLED)
      );
      final MenuIconBuilder previousPageIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.LOOT_HISTORY), "icon-previous-page"
      );
      final boolean nextPageIconEnabled = Boolean.parseBoolean(LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.NEXT_PAGE_ICON_ENABLED));
      final MenuIconBuilder nextPageIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.LOOT_HISTORY), "icon-next-page"
      );
      final boolean goBackIconEnabled = Boolean.parseBoolean(LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.GO_BACK_ICON_ENABLED));
      final MenuIconBuilder goBackIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.LOOT_HISTORY), "icon-go-back"
      );
      final boolean previousMenuIconEnabled = Boolean.parseBoolean(
         LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.PREVIOUS_MENU_ICON_ENABLED)
      );
      final MenuIconBuilder previousMenuIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.LOOT_HISTORY), "icon-previous-menu"
      );
      BukkitTask bukkitTask = (new BukkitRunnable() {
         public void run() {
            inventory.clear();
            int currentIndex = 0;
            int startIndex = (inventory.getSize() - 9) * (page - 1);
            if (page == 2) {
               startIndex++;
            }

            List<LootHistory> reversedList = new ArrayList<>(playerData.getLootHistoryList());
            Collections.reverse(reversedList);
            int lootHistoryIconSlot = 0;

            for (LootHistory lootHistory : reversedList) {
               if (++currentIndex >= startIndex) {
                  menuData.getMenuIcons().put(lootHistoryIconSlot, lootHistory);
                  inventory.setItem(lootHistoryIconSlot, LootHistoryUtils.getIcon(lootHistory));
                  if (++lootHistoryIconSlot == inventory.getSize() - 9) {
                     break;
                  }
               }
            }

            if (previousPageIconEnabled && menuData.getMenuPage() > 1) {
               previousPageIcon.build();
            }

            if (nextPageIconEnabled && startIndex < playerData.getLootHistoryList().size() - (inventory.getSize() - 9)) {
               nextPageIcon.build();
            }

            if (goBackIconEnabled) {
               goBackIcon.build();
            }

            if (previousMenuIconEnabled && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
               previousMenuIcon.build();
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.LOOT_HISTORY, bukkitTask);
   }
}
