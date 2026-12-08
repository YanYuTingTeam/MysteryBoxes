package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.ServerVersion;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.utils.MessageUtils;
import org.bukkit.command.CommandSender;

public class ExecuteVersion {
   public static boolean executeCommand(CommandSender sender, String[] args) {
      if (!CommandUtils.hasPermission(sender, args[0], true)) return false;
      sender.sendMessage("§7-----------------------------------------------------");
      sender.sendMessage(MessageUtils.getCenteredMessage("§a" + Main.getPlugin().getName()));
      sender.sendMessage(MessageUtils.getCenteredMessage("§7Version: §f" + Main.getPlugin().getDescription().getVersion()));
      sender.sendMessage(MessageUtils.getCenteredMessage("§7Minecraft target: §f" + ServerVersion.MAXIMUM));
      sender.sendMessage("§7-----------------------------------------------------");
      return true;
   }
}
