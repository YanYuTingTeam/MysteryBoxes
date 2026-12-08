package me.xericker.mysteryboxes.menus.menus.menulist;

import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.config.instances.MenuListInstanceValues;
import me.xericker.mysteryboxes.core.PermissionUtils;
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

public class MenuEventMenuList implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.MENU_LIST) {
         event.setCancelled(true);
         if (event.getClickedInventory() != null
            && event.getClickedInventory() == event.getInventory()
            && event.getCurrentItem() != null
            && event.getCurrentItem().getType() != Material.AIR
            && event.getAction() == InventoryAction.PICKUP_ALL) {
            boolean closeIconEnabled = Boolean.parseBoolean(MenuListInstanceValues.get(MenuListInstanceValues.MenuListValue.CLOSE_ICON_ENABLED));
            int closeIconSlot = Integer.parseInt(MenuListInstanceValues.get(MenuListInstanceValues.MenuListValue.CLOSE_ICON_ITEM_SLOT));
            if (closeIconEnabled && event.getSlot() == closeIconSlot) {
               player.closeInventory();
               MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
            } else {
               MenuManager.MenuType menuType = (MenuManager.MenuType)menuData.getMenuIcons().get(event.getSlot());
               if (menuType != null) {
                  if (!MenuManager.isMenuVisible(menuType)) {
                     player.sendMessage("§dMysteryBoxes§8> §cThis menu can't be opened!");
                     MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.UNSUCCESSFUL);
                  } else if (!PermissionUtils.hasMenuPermission(player, menuType)) {
                     player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_PERMISSION));
                     MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.UNSUCCESSFUL);
                  } else {
                     MenuManager.openMenu(player, menuType);
                     MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                  }
               }
            }
         }
      }
   }
}
