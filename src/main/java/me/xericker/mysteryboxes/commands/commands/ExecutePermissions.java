package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.utils.MessageUtils;
import org.bukkit.command.CommandSender;

public class ExecutePermissions {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else {
         commandSender.sendMessage("§7-----------------------------------------------------");
         commandSender.sendMessage("");
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§a" + Main.getPlugin().getDescription().getName()));
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§7Version: §f" + Main.getPlugin().getDescription().getVersion()));
         commandSender.sendMessage("");
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§cThis command is temporarily disabled!"));
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§cThe improved version of this command"));
         commandSender.sendMessage(MessageUtils.getCenteredMessage("§cwill be available soon."));
         commandSender.sendMessage("");
         commandSender.sendMessage("§7-----------------------------------------------------");
         return false;
      }
   }
}
