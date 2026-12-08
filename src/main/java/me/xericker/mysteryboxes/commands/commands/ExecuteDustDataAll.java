package me.xericker.mysteryboxes.commands.commands;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteDustDataAll {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      String function = args[0].toLowerCase();
      if (!CommandUtils.hasPermission(commandSender, function, true)) {
         return false;
      } else if (args.length >= 2 && PluginUtils.isInteger(args[1])) {
         int value = Integer.parseInt(args[1]);
         List<PlayerData> playerDataList = new ArrayList<>();

         for (Player player : Bukkit.getOnlinePlayers()) {
            playerDataList.add(PlayerDataManager.getPlayerData(player.getUniqueId()));
            player.closeInventory();
         }

         switch (function) {
            case "setdustall":
               for (PlayerData playerData : playerDataList) {
                  playerData.setDust(value);
               }

               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.DUST_RELATED_DUST_ALL_SET));
               break;
            case "adddustall":
               for (PlayerData playerData : playerDataList) {
                  playerData.setDust(playerData.getDust() + value);
                  if (value > 0) playerData.setStatistic(PlayerData.Statistic.DUST_GAINED, playerData.getStatistic(PlayerData.Statistic.DUST_GAINED) + value);
               }

               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.DUST_RELATED_DUST_ALL_ADD));
               break;
            case "removedustall":
               for (PlayerData playerData : playerDataList) {
                  playerData.setDust(playerData.getDust() - value);
               }

               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.DUST_RELATED_DUST_ALL_REMOVE));
         }

         return false;
      } else {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      }
   }
}
