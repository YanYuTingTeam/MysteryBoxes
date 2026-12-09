package me.xericker.mysteryboxes.menus.menus.customizeopening;

import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.instances.CustomizeOpeningInstanceValues;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.OpenLimitUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.openings.OpenEventCore;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.menus.MenuManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;

public class MenuEventCustomizeOpening implements Listener {
   @EventHandler
   public void onInventoryClick(InventoryClickEvent event) {
      Player player = (Player)event.getWhoClicked();
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      MenuData menuData = MenuDataManager.getMenuData(player);
      if (menuData != null
         && menuData.getCurrentMenuType() != null
         && menuData.getInventory() != null
         && menuData.getCurrentMenuType() == MenuManager.MenuType.CUSTOMIZE_OPENING) {
         event.setCancelled(true);
         if (event.getClickedInventory() != null
            && event.getClickedInventory() == event.getInventory()
            && event.getCurrentItem() != null
            && event.getCurrentItem().getType() != Material.AIR
            && event.getAction() == InventoryAction.PICKUP_ALL) {
            Box box = playerData.getBoxToOpen();
            int boxesToOpen = playerData.getBoxesToOpen();
            int boxesAvailable = playerData.getAvailableBoxes(box);
            boolean unlockBoxes = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.UNLOCK_DUST));
            if (unlockBoxes && boxesAvailable < 1) {
               boxesAvailable = 1;
            }

            boolean clickToDecreaseIconEnabled = Boolean.parseBoolean(
               CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CLICK_TO_DECREASE_ICON_ENABLED)
            );
            int clickToDecreaseIconSlot = Integer.parseInt(
               CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CLICK_TO_DECREASE_ICON_ITEM_SLOT)
            );
            boolean decreaseUnavailableIconEnabled = Boolean.parseBoolean(
               CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.DECREASE_UNAVAILABLE_ICON_ENABLED)
            );
            int decreaseUnavailableIconSlot = Integer.parseInt(
               CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.DECREASE_UNAVAILABLE_ICON_ITEM_SLOT)
            );
            boolean decreaseCondition = boxesToOpen > 1;
            if (!decreaseCondition
               || (!clickToDecreaseIconEnabled || event.getSlot() != clickToDecreaseIconSlot)
                  && (!decreaseUnavailableIconEnabled || event.getSlot() != decreaseUnavailableIconSlot)) {
               if (decreaseCondition
                  || (!clickToDecreaseIconEnabled || event.getSlot() != clickToDecreaseIconSlot)
                     && (!decreaseUnavailableIconEnabled || event.getSlot() != decreaseUnavailableIconSlot)) {
                  boolean clickToIncreaseIconEnabled = Boolean.parseBoolean(
                     CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CLICK_TO_INCREASE_ICON_ENABLED)
                  );
                  int clickToIncreaseIconSlot = Integer.parseInt(
                     CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CLICK_TO_INCREASE_ICON_ITEM_SLOT)
                  );
                  boolean increaseUnavailableIconEnabled = Boolean.parseBoolean(
                     CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.INCREASE_UNAVAILABLE_ICON_ENABLED)
                  );
                  int increaseUnavailableIconSlot = Integer.parseInt(
                     CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.INCREASE_UNAVAILABLE_ICON_ITEM_SLOT)
                  );
                  boolean increaseCondition = boxesToOpen < boxesAvailable && boxesToOpen < 9 && boxesToOpen < playerData.getOpenLimit();
                  if (!increaseCondition
                     || (!clickToIncreaseIconEnabled || event.getSlot() != clickToIncreaseIconSlot)
                        && (!increaseUnavailableIconEnabled || event.getSlot() != increaseUnavailableIconSlot)) {
                     if (increaseCondition
                        || (!clickToIncreaseIconEnabled || event.getSlot() != clickToIncreaseIconSlot)
                           && (!increaseUnavailableIconEnabled || event.getSlot() != increaseUnavailableIconSlot)) {
                        boolean openLimitClickToUpgradeIconEnabled = Boolean.parseBoolean(
                           CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.OPEN_LIMIT_CLICK_TO_UPGRADE_ICON_ENABLED)
                        );
                        int openLimitClickToUpgradeIconSlot = Integer.parseInt(
                           CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.OPEN_LIMIT_CLICK_TO_UPGRADE_ICON_ITEM_SLOT)
                        );
                        boolean openLimitNotEnoughDustIconEnabled = Boolean.parseBoolean(
                           CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.OPEN_LIMIT_NOT_ENOUGH_DUST_ICON_ENABLED)
                        );
                        int openLimitNotEnoughDustIconSlot = Integer.parseInt(
                           CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.OPEN_LIMIT_NOT_ENOUGH_DUST_ICON_ITEM_SLOT)
                        );
                        if (openLimitClickToUpgradeIconEnabled && event.getSlot() == openLimitClickToUpgradeIconSlot
                           || openLimitNotEnoughDustIconEnabled && event.getSlot() == openLimitNotEnoughDustIconSlot) {
                           if (OpenLimitUtils.isMaxedOut(player)) {
                              return;
                           }

                           if (!OpenLimitUtils.canUpgrade(player)) {
                              for (String message : LanguageInstanceValues.getList(LanguageInstanceValues.LanguageValue.BOX_RELATED_OPEN_LIMIT_NOT_ENOUGH_DUST)) {
                                 player.sendMessage(message);
                              }

                              MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.UNSUCCESSFUL);
                              return;
                           }

                           playerData.setDust(playerData.getDust() - OpenLimitUtils.getNextUpgradeCost(playerData.getOpenLimit()));
                           playerData.setOpenLimit(playerData.getOpenLimit() + 1);

                           for (String message : LanguageInstanceValues.getList(LanguageInstanceValues.LanguageValue.BOX_RELATED_OPEN_LIMIT_UPGRADE)) {
                              player.sendMessage(message);
                           }

                           player.playSound(player.getLocation(), Sound.BLOCK_NOTE_PLING, 1.0F, 2.0F);
                           MenuCustomizeOpening.open(player);
                        }

                        boolean confirmIconEnabled = Boolean.parseBoolean(
                           CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CONFIRM_ICON_ENABLED)
                        );
                        int confirmIconSlot = Integer.parseInt(
                           CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CONFIRM_ICON_ITEM_SLOT)
                        );
                        if (confirmIconEnabled && event.getSlot() == confirmIconSlot) {
                           boolean openFeedback = OpenTryResults.sendTryResult(player, playerData.getBoxToOpen(), boxesToOpen);
                           if (openFeedback) {
                              MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                           } else {
                              OpenEventCore.openBox(player);
                              player.closeInventory();
                           }
                        } else {
                           boolean cancelIconEnabled = Boolean.parseBoolean(
                              CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CANCEL_ICON_ENABLED)
                           );
                           int cancelIconSlot = Integer.parseInt(
                              CustomizeOpeningInstanceValues.get(CustomizeOpeningInstanceValues.CustomizeOpeningValue.CANCEL_ICON_ITEM_SLOT)
                           );
                           if (cancelIconEnabled && event.getSlot() == cancelIconSlot) {
                              MenuManager.openMenu(player, MenuManager.MenuType.VAULT, true);
                              MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.SUCCESSFUL);
                           }
                        }
                     } else {
                        MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.UNSUCCESSFUL);
                     }
                  } else {
                     playerData.setBoxesToOpen(boxesToOpen + 1);
                     player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BELL, 0.35F, 0.2F * boxesToOpen);
                     MenuCustomizeOpening.open(player);
                  }
               } else {
                  MenuManager.playMenuClickFeedback(player, MenuManager.MenuFeedback.UNSUCCESSFUL);
               }
            } else {
               playerData.setBoxesToOpen(boxesToOpen - 1);
               player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BELL, 0.35F, 0.2F * boxesToOpen);
               MenuCustomizeOpening.open(player);
            }
         }
      }
   }
}
