package me.xericker.mysteryboxes.menus.menus.menulist;

import java.util.Arrays;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.MenuListInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.core.PermissionUtils;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.icons.MenuIconBuilder;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MenuMenuList implements Listener {
   public static void open(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            int menuRows = Integer.parseInt(MenuListInstanceValues.get(MenuListInstanceValues.MenuListValue.MENU_ROWS));
            String menuTitle = MenuListInstanceValues.get(MenuListInstanceValues.MenuListValue.MENU_TITLE);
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
            menuData.setCurrentMenuType(MenuManager.MenuType.MENU_LIST);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuMenuList.update(menuInv, player);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, final Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      final MenuData menuData = MenuDataManager.getMenuData(player);
      final boolean closeIconEnabled = Boolean.parseBoolean(MenuListInstanceValues.get(MenuListInstanceValues.MenuListValue.CLOSE_ICON_ENABLED));
      final MenuIconBuilder closeIcon = new MenuIconBuilder(inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.MENU_LIST), "icon-close");
      BukkitTask bukkitTask = (new BukkitRunnable() {
            public void run() {
               inventory.clear();
               int menuIconSlot = 11;

               for (MenuManager.MenuType menuType : MenuManager.MenuType.values()) {
                  if (MenuManager.isMenuVisible(menuType)) {
                     String tryResult = "§eClick to open!";
                     ChatColor chatColor = ChatColor.GREEN;
                     if (!PermissionUtils.hasMenuPermission(player, menuType)) {
                        tryResult = "§cNo permission!";
                        chatColor = ChatColor.RED;
                     }

                     ItemStack menuIcon = ItemStackUtils.getItemStack(
                        MenuManager.getMenuicon(menuType),
                        1,
                        true,
                        "§7Menu: " + chatColor + MenuManager.menuTypeToName(menuType),
                        Arrays.asList(
                           "",
                           "§7Required permission:",
                           chatColor + "mysteryboxes.menu." + MenuManager.menuTypeToID(menuType),
                           "",
                           "§7Alternate permission:",
                           chatColor + "mysteryboxes.menu.*",
                           "",
                           "§8You can also open this menu",
                           "§8by typing: /mb menu " + MenuManager.menuTypeToID(menuType),
                           "",
                           tryResult
                        )
                     );
                     inventory.setItem(menuIconSlot, menuIcon);
                     menuData.getMenuIcons().put(menuIconSlot, menuType);
                     menuIconSlot++;
                     if (menuIconSlot != 16 && menuIconSlot != 25) {
                        if (menuIconSlot == 34) {
                           break;
                        }
                     } else {
                        menuIconSlot += 4;
                     }
                  }
               }

               if (closeIconEnabled) {
                  closeIcon.build();
               }
            }
         })
         .runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.MENU_LIST, bukkitTask);
   }
}
