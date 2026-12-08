package me.xericker.mysteryboxes.menus.menus.loothistory;

import me.xericker.mysteryboxes.config.instances.LootHistoryInstanceValues;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MenuEventLootHistory implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.LOOT_HISTORY) {
         event.setCancelled(true);
         if (event.getClickedInventory() != null
            && event.getClickedInventory() == event.getInventory()
            && event.getCurrentItem() != null
            && event.getCurrentItem().getType() != Material.AIR
            && event.getAction() == InventoryAction.PICKUP_ALL) {
            boolean previousPageIconEnabled = Boolean.parseBoolean(
               LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.PREVIOUS_PAGE_ICON_ENABLED)
            );
            int previousPageIconSlot = Integer.parseInt(LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.PREVIOUS_PAGE_ICON_SLOT));
            if (previousPageIconEnabled && event.getSlot() == previousPageIconSlot) {
               menuData.setMenuPage(menuData.getMenuPage() - 1);
               MenuLootHistory.open(player, menuData.getMenuPage());
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            } else {
               boolean nextPageIconEnabled = Boolean.parseBoolean(
                  LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.NEXT_PAGE_ICON_ENABLED)
               );
               int nextPageIconSlot = Integer.parseInt(LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.NEXT_PAGE_ICON_SLOT));
               if (nextPageIconEnabled && event.getSlot() == nextPageIconSlot) {
                  menuData.setMenuPage(menuData.getMenuPage() + 1);
                  MenuLootHistory.open(player, menuData.getMenuPage());
                  MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
               }

               boolean previousMenuIconEnabled = Boolean.parseBoolean(
                  LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.PREVIOUS_MENU_ICON_ENABLED)
               );
               int previousMenuIconSlot = Integer.parseInt(
                  LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.PREVIOUS_MENU_ICON_ITEM_SLOT)
               );
               if (previousMenuIconEnabled && event.getSlot() == previousMenuIconSlot && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
                  MenuManager.openMenu(player, MenuManager.MenuType.MENU_LIST, true);
                  MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
               } else {
                  boolean goBackIconEnabled = Boolean.parseBoolean(
                     LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.GO_BACK_ICON_ENABLED)
                  );
                  int goBackIconSlot = Integer.parseInt(LootHistoryInstanceValues.get(LootHistoryInstanceValues.LootHistoryValue.GO_BACK_ICON_ITEM_SLOT));
                  if (goBackIconEnabled && event.getSlot() == goBackIconSlot) {
                     MenuManager.openMenu(player, MenuManager.MenuType.VAULT, true);
                     MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                  }
               }
            }
         }
      }
   }
}
