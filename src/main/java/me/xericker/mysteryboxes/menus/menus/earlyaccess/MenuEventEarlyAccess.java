package me.xericker.mysteryboxes.menus.menus.earlyaccess;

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

public class MenuEventEarlyAccess implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.EARLY_ACCESS) {
         event.setCancelled(true);
         if (event.getClickedInventory() == null
            || event.getClickedInventory() != event.getInventory()
            || event.getCurrentItem() == null
            || event.getCurrentItem().getType() == Material.AIR
            || event.getAction() != InventoryAction.PICKUP_ALL) {
            ;
         }
      }
   }
}
