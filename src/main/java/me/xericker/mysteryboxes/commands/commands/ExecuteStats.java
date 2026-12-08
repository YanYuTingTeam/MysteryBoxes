package me.xericker.mysteryboxes.commands.commands;

import java.util.UUID;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteStats {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else if (args.length < 2) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      } else {
         String playerName = args[1];
         Player player = Bukkit.getPlayer(playerName);
         if (player == null && PlayerDataManager.readPlayerId(playerName) == null) {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_PLAYER_NOT_FOUND));
            return false;
         } else {
            UUID playerId = player != null ? player.getUniqueId() : PlayerDataManager.readPlayerId(playerName);
            commandSender.sendMessage("§a" + PlayerDataManager.readPlayerName(playerId) + "'s Statistics");
            commandSender.sendMessage(PlaceholderUtils.translate(playerId, "§7Mystery Dust: §f{DUST_AVAILABLE}"));
            commandSender.sendMessage(PlaceholderUtils.translate(playerId, "§7Dust Gained: §f{STATISTIC_DUST_GAINED}"));
            commandSender.sendMessage(PlaceholderUtils.translate(playerId, "§7Boxes Opened: §f{STATISTIC_BOXES_OPENED}"));
            commandSender.sendMessage(PlaceholderUtils.translate(playerId, "§7Boxes Crafted: §f{STATISTIC_BOXES_CRAFTED}"));
            commandSender.sendMessage(PlaceholderUtils.translate(playerId, "§7Time Spent: §f{STATISTIC_TIME_SPENT}s"));
            return false;
         }
      }
   }
}
