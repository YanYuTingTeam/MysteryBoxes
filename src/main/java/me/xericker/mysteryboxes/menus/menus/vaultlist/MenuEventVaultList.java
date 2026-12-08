package me.xericker.mysteryboxes.menus.menus.vaultlist;

import me.xericker.mysteryboxes.config.instances.VaultListInstanceValues;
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

public class MenuEventVaultList implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.VAULT_LIST) {
         event.setCancelled(true);
         if (event.getClickedInventory() != null
            && event.getClickedInventory() == event.getInventory()
            && event.getCurrentItem() != null
            && event.getCurrentItem().getType() != Material.AIR
            && event.getAction() == InventoryAction.PICKUP_ALL) {
            boolean previousMenuIconEnabled = Boolean.parseBoolean(
               VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.PREVIOUS_MENU_ICON_ENABLED)
            );
            int previousMenuIconSlot = Integer.parseInt(VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.PREVIOUS_MENU_ICON_ITEM_SLOT));
            if (previousMenuIconEnabled && event.getSlot() == previousMenuIconSlot && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
               MenuManager.openMenu(player, MenuManager.MenuType.MENU_LIST, true);
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            }

            boolean goBackIconEnabled = Boolean.parseBoolean(VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.GO_BACK_ICON_ENABLED));
            int goBackIconSlot = Integer.parseInt(VaultListInstanceValues.get(VaultListInstanceValues.VaultListValue.GO_BACK_ICON_ITEM_SLOT));
            if (goBackIconEnabled && event.getSlot() == goBackIconSlot) {
               MenuManager.openMenu(player, MenuManager.MenuType.VAULT_MANAGER, true);
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            }
         }
      }
   }
}
