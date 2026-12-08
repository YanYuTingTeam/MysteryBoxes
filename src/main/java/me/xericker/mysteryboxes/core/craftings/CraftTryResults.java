package me.xericker.mysteryboxes.core.craftings;

import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.PermissionUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.entity.Player;

public class CraftTryResults {
   public static CraftTryResults.CraftTryResult getCraftFeedback(Player player, Box box) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      boolean unlockDust = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.UNLOCK_DUST));
      if (!box.getCraftingSettings().canBeCraft || box.getBoxStatus() != Box.BoxStatus.ENABLED) {
         return CraftTryResults.CraftTryResult.UNAVAILABLE;
      } else if (!PermissionUtils.hasCraftPermission(player, box)) {
         return CraftTryResults.CraftTryResult.NO_PERMISSION;
      } else if (!unlockDust && playerData.getDust() < box.getCraftingSettings().requiredDust) {
         return CraftTryResults.CraftTryResult.NO_DUST;
      } else if (playerData.isBusyOpening()) {
         return CraftTryResults.CraftTryResult.DURING_OPENING;
      } else if (playerData.isBusyCrafting()) {
         return CraftTryResults.CraftTryResult.DURING_CRAFTING;
      } else {
         return playerData.getClickedVault() == null || !playerData.getClickedVault().isDuringOpening() && !playerData.getClickedVault().isDuringCrafting()
            ? CraftTryResults.CraftTryResult.CLICK_TO_CRAFT
            : CraftTryResults.CraftTryResult.VAULT_BUSY;
      }
   }

   public static boolean sendCraftFeedback(Player player, Box box) {
      CraftTryResults.CraftTryResult craftTryResult = getCraftFeedback(player, box);
      if (craftTryResult == CraftTryResults.CraftTryResult.UNAVAILABLE) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_CANNOT_CRAFT));
         return true;
      } else if (craftTryResult == CraftTryResults.CraftTryResult.NO_PERMISSION) {
         player.sendMessage(box.getCraftingSettings().noPermissionMessage);
         return true;
      } else if (craftTryResult == CraftTryResults.CraftTryResult.NO_DUST) {
         player.sendMessage(box.getCraftingSettings().noDustMessage);
         return true;
      } else if (craftTryResult == CraftTryResults.CraftTryResult.DURING_OPENING) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_DURING_OPENING));
         return true;
      } else if (craftTryResult == CraftTryResults.CraftTryResult.DURING_CRAFTING) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_PLAYER_DURING_CRAFTING));
         return true;
      } else if (craftTryResult == CraftTryResults.CraftTryResult.VAULT_BUSY) {
         player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.VAULT_RELATED_VAULT_BUSY));
         return true;
      } else {
         return false;
      }
   }

   public static String translateTryResult(Box box, CraftTryResults.CraftTryResult craftTryResult, String string) {
      String placeholder = "{TRY_RESULT}";
      if (craftTryResult == CraftTryResults.CraftTryResult.UNAVAILABLE) {
         return string.replace(placeholder, box.getIconSettings().craftTryResultUnavailable);
      } else if (craftTryResult == CraftTryResults.CraftTryResult.NO_PERMISSION) {
         return string.replace(placeholder, box.getIconSettings().craftTryResultNoPermission);
      } else if (craftTryResult == CraftTryResults.CraftTryResult.NO_DUST) {
         return string.replace(placeholder, box.getIconSettings().craftTryResultNotEnoughDust);
      } else if (craftTryResult == CraftTryResults.CraftTryResult.DURING_OPENING) {
         return string.replace(placeholder, box.getIconSettings().craftTryResultDuringOpening);
      } else if (craftTryResult == CraftTryResults.CraftTryResult.DURING_CRAFTING) {
         return string.replace(placeholder, box.getIconSettings().craftTryResultDuringCrafting);
      } else {
         return craftTryResult == CraftTryResults.CraftTryResult.VAULT_BUSY
            ? string.replace(placeholder, box.getIconSettings().craftTryResultVaultBusy)
            : string.replace(placeholder, box.getIconSettings().craftTryResultClickToCraft);
      }
   }

   public static enum CraftTryResult {
      CLICK_TO_CRAFT,
      VAULT_BUSY,
      DURING_OPENING,
      DURING_CRAFTING,
      NO_DUST,
      NO_PERMISSION,
      UNAVAILABLE;
   }
}
