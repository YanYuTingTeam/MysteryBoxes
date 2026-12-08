package me.xericker.mysteryboxes.commands.commands;

import java.util.UUID;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteBoxes {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      String function = args[0].toLowerCase();
      if (!CommandUtils.hasPermission(commandSender, function, true)) {
         return false;
      } else if (args.length >= 4 && PluginUtils.isInteger(args[3])) {
         int value = Integer.parseInt(args[3]);
         Box box = BoxManager.getBox(args[2]);
         if (box == null) {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_INVALID_BOX_ID));
            return false;
         } else {
            String playerName = args[1];
            Player player = Bukkit.getPlayer(playerName);
            if (player == null && PlayerDataManager.readPlayerId(playerName) == null) {
               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_PLAYER_NOT_FOUND));
               return false;
            } else {
               UUID playerId = player != null ? player.getUniqueId() : PlayerDataManager.readPlayerId(playerName);
               PlayerData playerData = PlayerDataManager.getPlayerData(playerId);
               if (player != null) {
                  player.closeInventory();
               }

               switch (function) {
                  case "setboxes":
                     playerData.setBoxes(box, value);
                     commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_SET));
                     break;
                  case "addboxes":
                     playerData.setBoxes(box, playerData.getBoxes(box) + value);
                     commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_ADD));
                     break;
                  case "removeboxes":
                     playerData.setBoxes(box, playerData.getBoxes(box) - value);
                     commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_REMOVE));
               }

               if (player == null) {
                  PlayerDataManager.saveData(playerData, true);
               }

               return false;
            }
         }
      } else {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      }
   }
}
