package me.xericker.mysteryboxes.commands.commands;

import java.util.ArrayList;
import java.util.List;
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

public class ExecuteBoxesAll {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      String function = args[0].toLowerCase();
      if (!CommandUtils.hasPermission(commandSender, function, true)) {
         return false;
      } else if (args.length >= 3 && PluginUtils.isInteger(args[2])) {
         int value = Integer.parseInt(args[2]);
         Box box = BoxManager.getBox(args[1]);
         if (box == null) {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_INVALID_BOX_ID));
            return false;
         } else {
            List<PlayerData> playerDataList = new ArrayList<>();

            for (Player player : Bukkit.getOnlinePlayers()) {
               playerDataList.add(PlayerDataManager.getPlayerData(player.getUniqueId()));
               player.closeInventory();
            }

            switch (function) {
               case "setboxesall":
                  for (PlayerData playerData : playerDataList) {
                     playerData.setBoxes(box, value);
                  }

                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_ALL_SET));
                  break;
               case "addboxesall":
                  for (PlayerData playerData : playerDataList) {
                     playerData.setBoxes(box, playerData.getBoxes(box) + value);
                  }

                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_ALL_SET));
                  break;
               case "removeboxesall":
                  for (PlayerData playerData : playerDataList) {
                     playerData.setBoxes(box, playerData.getBoxes(box) - value);
                  }

                  commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_ALL_REMOVE));
            }

            return false;
         }
      } else {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      }
   }
}
