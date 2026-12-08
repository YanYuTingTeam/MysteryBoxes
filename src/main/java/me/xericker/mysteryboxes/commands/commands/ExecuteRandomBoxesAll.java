package me.xericker.mysteryboxes.commands.commands;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class ExecuteRandomBoxesAll {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else if (args.length >= 2 && PluginUtils.isInteger(args[1])) {
         if (BoxManager.getBoxList().isEmpty()) {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_NO_BOXES_REGISTERED));
            return false;
         } else {
            List<Box> boxes = BoxManager.getBoxList();
            List<String> playerIds = new ArrayList<>();

            for (Player player : Bukkit.getOnlinePlayers()) {
               Box randomBox = boxes.get(Main.getRandom().nextInt(boxes.size()));
               int value = Integer.parseInt(args[1]);
               PlayerData playerData = PlayerDataManager.getPlayerData(player.getUniqueId());
               playerData.setBoxes(randomBox, playerData.getBoxes(randomBox) + value);
               playerIds.add(player.getUniqueId().toString());
            }

            FileConfiguration fileConfig = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.PLAYERS);
            if (fileConfig == null) {
               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_PLAYERS_NOT_FOUND));
               return false;
            } else {
               ConfigurationSection configurationSection = fileConfig.getConfigurationSection("uuids");
               if (configurationSection == null) {
                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_PLAYERS_NOT_FOUND));
                  return false;
               } else {
                  for (String playerId : configurationSection.getKeys(false)) {
                     if (!playerIds.contains(playerId)) {
                        Box randomBox = boxes.get(Main.getRandom().nextInt(boxes.size()));
                        int value = Integer.parseInt(args[1]);
                        PlayerData playerData = PlayerDataManager.getPlayerData(playerId);
                        playerData.setBoxes(randomBox, playerData.getBoxes(randomBox) + value);
                        PlayerDataManager.saveData(playerData, true);
                     }
                  }

                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_ALL_RANDOM_ADD));
                  return false;
               }
            }
         }
      } else {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      }
   }
}
