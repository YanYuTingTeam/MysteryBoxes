package me.xericker.mysteryboxes.menus.menus.vault;

import me.xericker.mysteryboxes.config.instances.VaultInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.menus.customizeopening.MenuCustomizeOpening;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MenuEventVault implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.VAULT) {
         event.setCancelled(true);
         if (event.getClickedInventory() != null
            && event.getClickedInventory() == event.getInventory()
            && event.getCurrentItem() != null
            && event.getCurrentItem().getType() != Material.AIR
            && event.getAction() == InventoryAction.PICKUP_ALL) {
            if (event.getSlot() == event.getInventory().getSize() - 9) {
               menuData.setMenuPage(menuData.getMenuPage() - 1);
               MenuVault.open(player, menuData.getMenuPage());
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            } else if (event.getSlot() == event.getInventory().getSize() - 1) {
               menuData.setMenuPage(menuData.getMenuPage() + 1);
               MenuVault.open(player, menuData.getMenuPage());
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            } else {
               boolean vaultManagerIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.VAULT_MANAGER_ICON_ENABLED));
               int vaultManagerIconSlot = Integer.parseInt(VaultInstanceValues.get(VaultInstanceValues.VaultValue.VAULT_MANAGER_ITEM_SLOT));
               if (vaultManagerIconEnabled && event.getSlot() == vaultManagerIconSlot) {
                  MenuManager.openMenu(player, MenuManager.MenuType.VAULT_MANAGER, true);
                  MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
               } else {
                  boolean craftBoxesIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.CRAFT_BOXES_ICON_ENABLED));
                  int craftBoxesIconSlot = Integer.parseInt(VaultInstanceValues.get(VaultInstanceValues.VaultValue.CRAFT_BOXES_ITEM_SLOT));
                  if (craftBoxesIconEnabled && event.getSlot() == craftBoxesIconSlot) {
                     MenuManager.openMenu(player, MenuManager.MenuType.CRAFT_BOXES, true);
                     MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                  } else {
                     boolean statisticsIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.STATISTICS_ICON_ENABLED));
                     int statisticsIconSlot = Integer.parseInt(VaultInstanceValues.get(VaultInstanceValues.VaultValue.STATISTICS_ITEM_SLOT));
                     if (!statisticsIconEnabled || event.getSlot() != statisticsIconSlot) {
                        boolean lootHistoryIconEnabled = Boolean.parseBoolean(VaultInstanceValues.get(VaultInstanceValues.VaultValue.LOOT_HISTORY_ICON_ENABLED));
                        int lootHistoryIconSlot = Integer.parseInt(VaultInstanceValues.get(VaultInstanceValues.VaultValue.LOOT_HISTORY_ITEM_SLOT));
                        if (lootHistoryIconEnabled && event.getSlot() == lootHistoryIconSlot) {
                           MenuManager.openMenu(player, MenuManager.MenuType.LOOT_HISTORY, true);
                           MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                        } else {
                           boolean previousMenuIconEnabled = Boolean.parseBoolean(
                              VaultInstanceValues.get(VaultInstanceValues.VaultValue.PREVIOUS_MENU_ICON_ENABLED)
                           );
                           int previousMenuIconSlot = Integer.parseInt(VaultInstanceValues.get(VaultInstanceValues.VaultValue.PREVIOUS_MENU_ICON_ITEM_SLOT));
                           if (previousMenuIconEnabled
                              && event.getSlot() == previousMenuIconSlot
                              && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
                              MenuManager.openMenu(player, MenuManager.MenuType.MENU_LIST, true);
                              MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                           } else {
                              Box box = (Box)menuData.getMenuIcons().get(event.getSlot());
                              boolean openFeedback = OpenTryResults.sendTryResult(player, box, playerData.getBoxesToOpen());
                              if (openFeedback) {
                                 MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                              } else {
                                 playerData.setBoxToOpen(box);
                                 playerData.setBoxesToOpen(0);
                                 MenuCustomizeOpening.open(player);
                                 MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
