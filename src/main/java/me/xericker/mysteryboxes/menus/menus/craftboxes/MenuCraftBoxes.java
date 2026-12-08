package me.xericker.mysteryboxes.menus.menus.craftboxes;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.CraftBoxesInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.utils.BoxIconUtils;
import me.xericker.mysteryboxes.core.craftings.CraftTryResults;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.icons.MenuIconBuilder;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MenuCraftBoxes implements Listener {
   public static void open(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            int menuRows = Integer.parseInt(CraftBoxesInstanceValues.get(CraftBoxesInstanceValues.CraftBoxesValue.MENU_ROWS));
            String menuTitle = CraftBoxesInstanceValues.get(CraftBoxesInstanceValues.CraftBoxesValue.MENU_TITLE);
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
            menuData.setCurrentMenuType(MenuManager.MenuType.CRAFT_BOXES);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuCraftBoxes.update(menuInv, player);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, final Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      final MenuData menuData = MenuDataManager.getMenuData(player);
      final boolean goBackIconEnabled = Boolean.parseBoolean(CraftBoxesInstanceValues.get(CraftBoxesInstanceValues.CraftBoxesValue.GO_BACK_ICON_ENABLED));
      final MenuIconBuilder goBackIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CRAFT_BOXES), "icon-go-back"
      );
      final boolean previousMenuIconEnabled = Boolean.parseBoolean(
         CraftBoxesInstanceValues.get(CraftBoxesInstanceValues.CraftBoxesValue.PREVIOUS_MENU_ICON_ENABLED)
      );
      final MenuIconBuilder previousMenuIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CRAFT_BOXES), "icon-previous-menu"
      );
      final boolean hideUncraftableBoxes = Boolean.parseBoolean(CraftBoxesInstanceValues.get(CraftBoxesInstanceValues.CraftBoxesValue.HIDE_UNCRAFTABLE_BOXES));
      BukkitTask bukkitTask = (new BukkitRunnable() {
         public void run() {
            inventory.clear();
            int boxIconSlot = 0;

            for (Box box : BoxManager.getBoxList()) {
               if (box.getCraftingSettings().canBeCraft || !hideUncraftableBoxes) {
                  CraftTryResults.CraftTryResult craftTryResult = CraftTryResults.getCraftFeedback(player, box);
                  ItemStack boxIcon = BoxIconUtils.getCraftBoxIcon(player, box, true, craftTryResult);
                  menuData.getMenuIcons().put(boxIconSlot, box);
                  inventory.setItem(boxIconSlot, boxIcon);
                  if (++boxIconSlot == inventory.getSize() - 9) {
                     break;
                  }
               }
            }

            if (goBackIconEnabled) {
               goBackIcon.build();
            }

            if (previousMenuIconEnabled && menuData.getPreviousMenuType() == MenuManager.MenuType.MENU_LIST) {
               previousMenuIcon.build();
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.CRAFT_BOXES, bukkitTask);
   }
}
