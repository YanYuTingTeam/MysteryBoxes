package me.xericker.mysteryboxes.menus.menus.vaultmanager;

import me.xericker.mysteryboxes.config.instances.VaultManagerInstanceValues;
import me.xericker.mysteryboxes.core.vaults.editor.VaultEditor;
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

public class MenuEventVaultManager implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.VAULT_MANAGER) {
         event.setCancelled(true);
         if (event.getClickedInventory() != null
            && event.getClickedInventory() == event.getInventory()
            && event.getCurrentItem() != null
            && event.getCurrentItem().getType() != Material.AIR
            && event.getAction() == InventoryAction.PICKUP_ALL) {
            boolean previousMenuIconEnabled = Boolean.parseBoolean(
               VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.PREVIOUS_MENU_ICON_ENABLED)
            );
            int previousMenuIconSlot = Integer.parseInt(
               VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.PREVIOUS_MENU_ICON_ITEM_SLOT)
            );
            if (previousMenuIconEnabled && event.getSlot() == previousMenuIconSlot && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
               MenuManager.openMenu(player, MenuManager.MenuType.MENU_LIST, true);
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            } else {
               boolean goBackIconEnabled = Boolean.parseBoolean(
                  VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.GO_BACK_ICON_ENABLED)
               );
               int goBackIconSlot = Integer.parseInt(VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.GO_BACK_ICON_ITEM_SLOT));
               if (goBackIconEnabled && event.getSlot() == goBackIconSlot) {
                  MenuManager.openMenu(player, MenuManager.MenuType.VAULT, true);
                  MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
               } else {
                  boolean vaultEditorIconEnabled = Boolean.parseBoolean(
                     VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.VAULT_EDITOR_ICON_ENABLED)
                  );
                  int vaultEditorIconSlot = Integer.parseInt(
                     VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.VAULT_EDITOR_ICON_ITEM_SLOT)
                  );
                  if (vaultEditorIconEnabled && event.getSlot() == vaultEditorIconSlot) {
                     if (!playerData.isVaultEditor()) {
                        VaultEditor.enableEditor(player);
                        player.closeInventory();
                     } else {
                        VaultEditor.disableEditor(player);
                        player.closeInventory();
                     }
                  } else {
                     boolean vaultListIconEnabled = Boolean.parseBoolean(
                        VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.VAULT_LIST_ICON_ENABLED)
                     );
                     int vaultListIconSlot = Integer.parseInt(
                        VaultManagerInstanceValues.get(VaultManagerInstanceValues.VaultManagerValue.VAULT_LIST_ICON_ITEM_SLOT)
                     );
                     if (vaultListIconEnabled && event.getSlot() == vaultListIconSlot) {
                        MenuManager.openMenu(player, MenuManager.MenuType.VAULT_LIST, true);
                        MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                     }
                  }
               }
            }
         }
      }
   }
}
