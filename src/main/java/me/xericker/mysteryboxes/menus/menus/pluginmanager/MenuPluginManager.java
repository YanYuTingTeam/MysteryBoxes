package me.xericker.mysteryboxes.menus.menus.pluginmanager;

import java.util.Arrays;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.ServerVersion;
import me.xericker.mysteryboxes.config.instances.PluginManagerInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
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

public class MenuPluginManager implements Listener {
   public static void open(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            int menuRows = Integer.parseInt(PluginManagerInstanceValues.get(PluginManagerInstanceValues.PluginManagerValue.MENU_ROWS));
            String menuTitle = PluginManagerInstanceValues.get(PluginManagerInstanceValues.PluginManagerValue.MENU_TITLE);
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
            menuData.setCurrentMenuType(MenuManager.MenuType.PLUGIN_MANAGER);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuPluginManager.update(menuInv, player);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      final MenuData menuData = MenuDataManager.getMenuData(player);
      final boolean previousMenuIconEnabled = Boolean.parseBoolean(
         PluginManagerInstanceValues.get(PluginManagerInstanceValues.PluginManagerValue.PREVIOUS_MENU_ICON_ENABLED)
      );
      final MenuIconBuilder previousMenuIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.PLUGIN_MANAGER), "icon-previous-menu"
      );
      BukkitTask bukkitTask = (new BukkitRunnable() {
            public void run() {
               inventory.clear();
               ItemStack pluginInfoIcon = ItemStackUtils.getItemStack(
                  Material.BOOK,
                  1,
                  true,
                  "§aPlugin Information",
                  Arrays.asList(
                     "",
                     "§7Name: §r" + Main.getPlugin().getDescription().getName(),
                     "§7Developer: §r" + (String)Main.getPlugin().getDescription().getAuthors().get(0),
                     "§7Minecraft target: §r" + ServerVersion.MAXIMUM,
                     "§7Version: §r" + Main.getPlugin().getDescription().getVersion()
                  )
               );
               inventory.setItem(22, pluginInfoIcon);
               if (previousMenuIconEnabled && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
                  previousMenuIcon.build();
               }
            }
         })
         .runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.PLUGIN_MANAGER, bukkitTask);
   }
}
