package me.xericker.mysteryboxes.core.openings;

import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.classic.ClassicOpening;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.PermissionUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class OpenTryResults {
   public static OpenTryResults.OpenTryResult getTryResult(Player player, Box box, int boxesToOpen) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      return getTryResult(player, box, boxesToOpen, playerData, playerData.getClickedVault());
   }

   private static OpenTryResult getTryResult(Player player, Box box, int boxesToOpen, PlayerData playerData, Vault vault) {
      boolean unlockBoxes = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.UNLOCK_BOXES));
      if (!box.getOpeningSettings().canBeOpen || box.getBoxStatus() != Box.BoxStatus.ENABLED) {
         return OpenTryResults.OpenTryResult.UNAVAILABLE;
      } else if (!PermissionUtils.hasOpenPermission(player, box)) {
         return OpenTryResults.OpenTryResult.NO_PERMISSION;
      } else if (vault == null && ClassicOpening.isVirtualVaultBusy(player)) {
         return OpenTryResults.OpenTryResult.DURING_OPENING;
      } else if (playerData.isBusyCrafting()) {
         return OpenTryResults.OpenTryResult.DURING_CRAFTING;
      } else if (vault != null && (vault.isDuringOpening() || vault.isDuringCrafting())) {
         return OpenTryResult.VAULT_BUSY;
      } else if (!unlockBoxes && playerData.getAvailableBoxes(box) == 0) {
         return OpenTryResults.OpenTryResult.NO_BOXES;
      } else if (!unlockBoxes && playerData.getAvailableBoxes(box) < boxesToOpen) {
         return OpenTryResults.OpenTryResult.NOT_ENOUGH_BOXES;
      } else {
         return OpenTryResult.CLICK_TO_OPEN;
      }
   }

   public static boolean sendTryResult(Player player, Box box, int boxesToOpen) {
      OpenTryResults.OpenTryResult openTryResult = getTryResult(player, box, boxesToOpen);
      if (openTryResult == OpenTryResults.OpenTryResult.UNAVAILABLE) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_CONSOLE_CANNOT_OPEN));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.NO_PERMISSION) {
         player.sendMessage(box.getOpeningSettings().noPermissionMessage);
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.NO_BOXES) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_CONSOLE_NO_BOXES));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.NOT_ENOUGH_BOXES) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_CONSOLE_NO_BOXES));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.DURING_OPENING) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_DURING_OPENING));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.DURING_CRAFTING) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_DURING_CRAFTING));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.VAULT_BUSY) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.VAULT_RELATED_VAULT_BUSY));
         return true;
      } else {
         return false;
      }
   }

   public static boolean sendTryResult(CommandSender commandSender, Player player, Box box, int boxesToOpen) {
      return sendTryResult(commandSender, player, box, boxesToOpen, PlayerDataManager.getPlayerData(player).getClickedVault());
   }

   public static boolean sendTryResult(CommandSender commandSender, Player player, Box box, int boxesToOpen, Vault vault) {
      OpenTryResult openTryResult = getTryResult(player, box, boxesToOpen, PlayerDataManager.getPlayerData(player), vault);
      if (openTryResult == OpenTryResults.OpenTryResult.UNAVAILABLE) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_CANNOT_CRAFT));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.NO_PERMISSION) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_NO_PERMISSION));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.NO_BOXES) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_NO_BOXES));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.NOT_ENOUGH_BOXES) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_NOT_ENOUGH_BOXES));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.DURING_OPENING) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_CONSOLE_DURING_OPENING));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.DURING_CRAFTING) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_CONSOLE_DURING_CRAFTING));
         return true;
      } else if (openTryResult == OpenTryResults.OpenTryResult.VAULT_BUSY) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.VAULT_RELATED_VAULT_BUSY));
         return true;
      } else {
         return false;
      }
   }

   public static String translateTryResult(Box box, OpenTryResults.OpenTryResult openTryResult, String string) {
      String placeholder = "{TRY_RESULT}";
      if (openTryResult == OpenTryResults.OpenTryResult.UNAVAILABLE) {
         return string.replace(placeholder, box.getIconSettings().openTryResultUnavailable);
      } else if (openTryResult == OpenTryResults.OpenTryResult.NO_PERMISSION) {
         return string.replace(placeholder, box.getIconSettings().openTryResultNoPermission);
      } else if (openTryResult == OpenTryResults.OpenTryResult.NO_BOXES) {
         return string.replace(placeholder, box.getIconSettings().openTryResultNoBoxes);
      } else if (openTryResult == OpenTryResults.OpenTryResult.NOT_ENOUGH_BOXES) {
         return string.replace(placeholder, box.getIconSettings().openTryResultNotEnoughBoxes);
      } else if (openTryResult == OpenTryResults.OpenTryResult.DURING_OPENING) {
         return string.replace(placeholder, box.getIconSettings().openTryResultDuringOpening);
      } else if (openTryResult == OpenTryResults.OpenTryResult.DURING_CRAFTING) {
         return string.replace(placeholder, box.getIconSettings().openTryResultDuringCrafting);
      } else {
         return openTryResult == OpenTryResults.OpenTryResult.VAULT_BUSY
            ? string.replace(placeholder, box.getIconSettings().openTryResultVaultBusy)
            : string.replace(placeholder, box.getIconSettings().openTryResultClickToOpen);
      }
   }

   public static enum OpenTryResult {
      CLICK_TO_OPEN,
      VAULT_BUSY,
      DURING_OPENING,
      DURING_CRAFTING,
      NOT_ENOUGH_BOXES,
      NO_BOXES,
      NO_PERMISSION,
      UNAVAILABLE;
   }
}
