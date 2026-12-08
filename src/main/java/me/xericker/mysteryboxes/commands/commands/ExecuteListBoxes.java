package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteListBoxes {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else {
         commandSender.sendMessage("§7-----------------------------------------------------");
         commandSender.sendMessage("");
         commandSender.sendMessage("§7Mystery Boxes:");
         if (!BoxManager.getBoxList().isEmpty()) {
            for (Box box : BoxManager.getBoxList()) {
               ChatColor boxColor = box.getBoxStatus() == Box.BoxStatus.ENABLED ? ChatColor.GREEN : ChatColor.RED;
               String boxString = "§f• " + boxColor + ChatColor.stripColor(box.getBoxSettings().boxName) + " §7(Box ID: §f" + box.getBoxId() + "§7)";
               if (commandSender instanceof Player) {
                  TextComponent boxComponent = new TextComponent(boxString);
                  boxComponent.setHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ComponentBuilder("§fLeft Click §7to learn more!").create()));
                  boxComponent.setClickEvent(new ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/mb boxinfo " + box.getBoxId()));
                  Player player = (Player)commandSender;
                  player.spigot().sendMessage(boxComponent);
               } else {
                  commandSender.sendMessage(boxString);
               }
            }
         } else {
            commandSender.sendMessage("§f• None");
         }

         commandSender.sendMessage("");
         commandSender.sendMessage("§7-----------------------------------------------------");
         return false;
      }
   }
}
