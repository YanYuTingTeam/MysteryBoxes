package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.utils.MessageUtils;
import org.bukkit.command.CommandSender;

public class ExecuteReload {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else {
         commandSender.sendMessage("§7-----------------------------------------------------");
         commandSender.sendMessage("");
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§aPlugMan §7is a simple, easy to use plugin that lets"));
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§7server admins manage plugins from either in-game"));
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§7or console without the need to restart the server."));
         commandSender.sendMessage("");
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§7Download: §rhttps://dev.bukkit.org/projects/plugman"));
         commandSender.sendMessage("");
         commandSender.sendMessage("§7-----------------------------------------------------");
         return false;
      }
   }
}
