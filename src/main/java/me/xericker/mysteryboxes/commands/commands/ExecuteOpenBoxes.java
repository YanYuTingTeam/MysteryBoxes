package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.openings.OpenEventCore;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteOpenBoxes {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else if (args.length < 4) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      } else if (!PluginUtils.isInteger(args[3])) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      } else {
         String playerName = args[1];
         Player player = Bukkit.getPlayer(playerName);
         if (player == null) {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_PLAYER_NOT_FOUND));
            return false;
         } else {
            Box box = BoxManager.getBox(args[2]);
            int boxesToOpen = Integer.parseInt(args[3]);
            if (boxesToOpen < 1 || boxesToOpen > 5) {
               commandSender.sendMessage("§cChoose between one and five Mystery Boxes.");
               return false;
            }
            if (box == null) {
               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_INVALID_BOX_ID));
               return false;
            } else if (OpenTryResults.sendTryResult(commandSender, player, box, boxesToOpen, null)) {
               return false;
            } else {
               PlayerData playerData = PlayerDataManager.getPlayerData(player);
               playerData.setBoxToOpen(box);
               playerData.setBoxesToOpen(boxesToOpen);
               playerData.setClickedVault(null);
               OpenEventCore.openBox(player);
               return false;
            }
         }
      }
   }
}
