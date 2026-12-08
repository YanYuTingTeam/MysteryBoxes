package me.xericker.mysteryboxes.commands.commands;

import java.util.UUID;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteDust {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      String function = args[0].toLowerCase();
      if (!CommandUtils.hasPermission(commandSender, function, true)) {
         return false;
      } else if (args.length >= 3 && PluginUtils.isInteger(args[2])) {
         int value = Integer.parseInt(args[2]);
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
               case "setdust":
                  playerData.setDust(value);
                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.DUST_RELATED_DUST_SET));
                  break;
               case "adddust":
                  playerData.setDust(playerData.getDust() + value);
                  if (value > 0) playerData.setStatistic(PlayerData.Statistic.DUST_GAINED, playerData.getStatistic(PlayerData.Statistic.DUST_GAINED) + value);
                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.DUST_RELATED_DUST_ADD));
                  break;
               case "removedust":
                  playerData.setDust(playerData.getDust() - value);
                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.DUST_RELATED_DUST_REMOVE));
            }

            if (player == null) {
               PlayerDataManager.saveData(playerData, true);
            }

            return false;
         }
      } else {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      }
   }
}
