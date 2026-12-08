package me.xericker.mysteryboxes.menus.menus.craftboxes;

import me.xericker.mysteryboxes.config.instances.CraftBoxesInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.craftings.CraftEventCore;
import me.xericker.mysteryboxes.core.craftings.CraftTryResults;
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

public class MenuEventCraftBoxes implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.CRAFT_BOXES) {
         event.setCancelled(true);
         if (event.getClickedInventory() != null
            && event.getClickedInventory() == event.getInventory()
            && event.getCurrentItem() != null
            && event.getCurrentItem().getType() != Material.AIR
            && event.getAction() == InventoryAction.PICKUP_ALL) {
            int previousMenuIconSlot = Integer.parseInt(CraftBoxesInstanceValues.get(CraftBoxesInstanceValues.CraftBoxesValue.PREVIOUS_MENU_ICON_ITEM_SLOT));
            if (event.getSlot() == previousMenuIconSlot && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
               MenuManager.openMenu(player, MenuManager.MenuType.MENU_LIST, true);
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            }

            int goBackIconSlot = Integer.parseInt(CraftBoxesInstanceValues.get(CraftBoxesInstanceValues.CraftBoxesValue.GO_BACK_ICON_ITEM_SLOT));
            if (event.getSlot() == goBackIconSlot) {
               MenuManager.openMenu(player, MenuManager.MenuType.VAULT, true);
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            } else if (menuData.getMenuIcons().get(event.getSlot()) != null) {
               Box box = (Box)menuData.getMenuIcons().get(event.getSlot());
               boolean craftFeedback = CraftTryResults.sendCraftFeedback(player, box);
               if (craftFeedback) {
                  MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.UNSUCCESSFUL);
               } else {
                  new CraftEventCore(player, box);
                  player.closeInventory();
               }
            }
         }
      }
   }
}
