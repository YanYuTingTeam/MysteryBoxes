package me.xericker.mysteryboxes.menus.menus.customizeopening;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.CustomizeOpeningInstanceValues;
import me.xericker.mysteryboxes.config.managers.MenuInstanceManager;
import me.xericker.mysteryboxes.core.OpenLimitUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.utils.BoxIconUtils;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.menus.icons.MenuIconBuilder;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.DyeColor;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

public class MenuCustomizeOpening implements Listener {
   public static void open(final Player player) {
      (new BukkitRunnable() {
         public void run() {
            int menuRows = Integer.parseInt(CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.MENU_ROWS));
            String menuTitle = CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.MENU_TITLE);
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
            menuData.setCurrentMenuType(MenuManager.MenuType.CUSTOMIZE_OPENING);
            menuData.setInventory(menuInv);
            menuData.setInventoryTitle(menuTitle);
            menuData.setPreviousMenuType(previousMenu);
            MenuCustomizeOpening.update(menuInv, player);
         }
      }).runTaskLater(Main.getPlugin(), 1L);
   }

   private static void update(final Inventory inventory, final Player player) {
      final PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      final boolean clickToDecreaseIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CLICK_TO_DECREASE_ICON_ENABLED)
      );
      final MenuIconBuilder clickToDecreaseIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-click-to-decrease"
      );
      final boolean decreaseUnavailableIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.DECREASE_UNAVAILABLE_ICON_ENABLED)
      );
      final MenuIconBuilder decreaseUnavailableIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-decrease-unavailable"
      );
      final boolean clickToIncreaseIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CANCEL_ICON_ENABLED)
      );
      final MenuIconBuilder clickToIncreaseIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-click-to-increase"
      );
      final boolean increaseUnavailableIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CANCEL_ICON_ENABLED)
      );
      final MenuIconBuilder increaseUnavailableIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-increase-unavailable"
      );
      final boolean openLimitClickToUpgradeIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.OPEN_LIMIT_CLICK_TO_UPGRADE_ICON_ENABLED)
      );
      final MenuIconBuilder openLimitClickToUpgradeIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-open-limit-click-to-upgrade"
      );
      final boolean openLimitNotEnoughDustIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.OPEN_LIMIT_NOT_ENOUGH_DUST_ICON_ENABLED)
      );
      final MenuIconBuilder openLimitNotEnoughDustIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-open-limit-not-enough-dust"
      );
      final boolean confirmIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CONFIRM_ICON_ENABLED)
      );
      final MenuIconBuilder confirmIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-confirm"
      );
      final boolean cancelIconEnabled = Boolean.parseBoolean(
         CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CANCEL_ICON_ENABLED)
      );
      final MenuIconBuilder statisticsIcon = new MenuIconBuilder(
         inventory, player, MenuInstanceManager.getInstance(MenuManager.MenuType.CUSTOMIZE_OPENING), "icon-cancel"
      );
      BukkitTask bukkitTask = (new BukkitRunnable() {
         public void run() {
            inventory.clear();
            Box box = playerData.getBoxToOpen();
            int boxesAvailable = playerData.getAvailableBoxes(box);
            int boxesToOpen = playerData.getBoxesToOpen();
            int i = 9;

            for (int y = 1; i < 18; y++) {
               ItemStack infoIcon = BoxIconUtils.getOpenBoxIcon(player, box, true, null);
               if (boxesToOpen < y) {
                  boolean unlocked = y <= playerData.getOpenLimit();
                  infoIcon.setType(unlocked ? Material.INK_SACK : Material.BARRIER);
                  infoIcon.setDurability(unlocked ? DyeColor.GRAY.getDyeData() : (short)0);
               }

               inventory.setItem(i, infoIcon);
               i++;
            }

            boolean decreaseCondition = boxesToOpen > 1;
            if (decreaseCondition) {
               if (clickToDecreaseIconEnabled) {
                  clickToDecreaseIcon.build();
               }
            } else if (decreaseUnavailableIconEnabled) {
               decreaseUnavailableIcon.build();
            }

            boolean increaseCondition = boxesToOpen < boxesAvailable && boxesToOpen < 9 && boxesToOpen < playerData.getOpenLimit();
            if (increaseCondition) {
               if (clickToIncreaseIconEnabled) {
                  clickToIncreaseIcon.build();
               }
            } else if (increaseUnavailableIconEnabled) {
               increaseUnavailableIcon.build();
            }

            if (!OpenLimitUtils.isMaxedOut(player)) {
               if (OpenLimitUtils.canUpgrade(player)) {
                  if (openLimitClickToUpgradeIconEnabled) {
                     openLimitClickToUpgradeIcon.build();
                  }
               } else if (openLimitNotEnoughDustIconEnabled) {
                  openLimitNotEnoughDustIcon.build();
               }
            }

            if (confirmIconEnabled) {
               confirmIcon.build();
            }

            if (cancelIconEnabled) {
               statisticsIcon.build();
            }

            player.updateInventory();
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 20L);
      menuData.getMenuTasks().put(MenuManager.MenuType.CUSTOMIZE_OPENING, bukkitTask);
   }
}
