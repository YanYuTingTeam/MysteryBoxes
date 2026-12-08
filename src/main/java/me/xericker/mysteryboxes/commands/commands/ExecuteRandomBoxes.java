package me.xericker.mysteryboxes.commands.commands;

import java.util.List;
import java.util.UUID;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteRandomBoxes {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else if (args.length < 3 || !PluginUtils.isInteger(args[2])) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      } else if (BoxManager.getBoxList().isEmpty()) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_NO_BOXES_REGISTERED));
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
               MenuData menuData = MenuDataManager.getMenuData(player);
               if (menuData != null) {
                  player.closeInventory();
               }
            }

            List<Box> boxes = BoxManager.getBoxList();
            Box randomBox = boxes.get(Main.getRandom().nextInt(boxes.size()));
            int value = Integer.parseInt(args[2]);
            playerData.setBoxes(randomBox, playerData.getBoxes(randomBox) + value);
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_BOX_RANDOM_ADD));
            return false;
         }
      }
   }
}
