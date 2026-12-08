package me.xericker.mysteryboxes.commands.commands;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.utils.MessageUtils;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.ClickEvent.Action;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteCommands {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else {
         String commandPrefix = "/mb";
         List<CommandEntry> commands = new ArrayList<>();
         commands.add(new CommandEntry("setboxes", "<player> <box ID> <value>"));
         commands.add(new CommandEntry("addboxes", "<player> <box ID> <value>"));
         commands.add(new CommandEntry("removeboxes", "<player> <box ID> <value>"));
         commands.add(new CommandEntry("setboxesall", "<box ID> <value>"));
         commands.add(new CommandEntry("addboxesall", "<box ID> <value>"));
         commands.add(new CommandEntry("removeboxesall", "<box ID> <value>"));
         commands.add(new CommandEntry("addrandomboxes", "<player> <value>"));
         commands.add(new CommandEntry("addrandomboxesall", "<value>"));
         commands.add(new CommandEntry("setdust", "<player> <value>"));
         commands.add(new CommandEntry("adddust", "<player> <value>"));
         commands.add(new CommandEntry("removedust", "<player> <value>"));
         commands.add(new CommandEntry("setdustall", "<value>"));
         commands.add(new CommandEntry("adddustall", "<value>"));
         commands.add(new CommandEntry("removedustall", "<value>"));
         commands.add(new CommandEntry("stats", "<player>"));
         commands.add(new CommandEntry("openboxes", "<player> <box ID> <value>"));
         commands.add(new CommandEntry("listboxes"));
         commands.add(new CommandEntry("boxinfo", "<box ID>"));
         commands.add(new CommandEntry("lootinfo", "<box ID> <loot ID>"));
         commands.add(new CommandEntry("scanconfig"));
         commands.add(new CommandEntry("scanlanguage"));
         commands.add(new CommandEntry("menu", "<menu ID>").setCustomPermission("mysteryboxes.menu.<menu ID>"));
         commands.add(new CommandEntry("menus"));
         commands.add(new CommandEntry("commands"));
         commands.add(new CommandEntry("permissions"));
         commands.add(new CommandEntry("reload"));
         commands.add(new CommandEntry("root"));
         int maxPages = commands.size() / 5;
         if (commands.size() / 5.0 > maxPages) {
            maxPages++;
         }

         int page = 1;
         if (args.length > 1) {
            page = Integer.parseInt(args[1]);
         }

         if (page <= 0) {
            page = 1;
         }

         if (page > maxPages) {
            page = maxPages;
         }

         if (commandSender instanceof Player) {
            Player player = (Player)commandSender;
            commandSender.sendMessage("§7-----------------------------------------------------");
            commandSender.sendMessage("");
            commandSender.sendMessage(MessageUtils.getCenteredMessage("§a" + Main.getPlugin().getDescription().getName()));
            commandSender.sendMessage(MessageUtils.getCenteredMessage("§7Version: §f" + Main.getPlugin().getDescription().getVersion()));
            commandSender.sendMessage("");
            TextComponent nextPageComponent = new TextComponent("§fLeft Click §7for §e> Next Page");
            nextPageComponent.setClickEvent(new ClickEvent(Action.RUN_COMMAND, "/" + Main.getPlugin().getName().toLowerCase() + " commands " + (page + 1)));
            TextComponent previousComponent = new TextComponent("§fLeft Click §7for §6< Previous Page");
            previousComponent.setClickEvent(new ClickEvent(Action.RUN_COMMAND, "/" + Main.getPlugin().getName().toLowerCase() + " commands " + (page - 1)));
            if (page < maxPages) {
               player.spigot().sendMessage(nextPageComponent);
            } else {
               player.spigot().sendMessage(previousComponent);
            }

            int startIndex = 5 * page - 5;
            int i = startIndex;

            for (int y = 0; i < commands.size() && y != 5; y++) {
               CommandEntry commandEntry = commands.get(i);
               String commandString = "§f• §r" + commandPrefix + " " + commandEntry.getMainArgument();
               if (commandEntry.getRestArguments() != null) {
                  commandString = commandString + " " + commandEntry.getRestArguments();
               }

               TextComponent commandComponent = new TextComponent(commandString);
               commandComponent.setHoverEvent(
                  new HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§fLeft Click §7to Suggest Command").create())
               );
               commandComponent.setClickEvent(
                  new ClickEvent(Action.SUGGEST_COMMAND, "/" + Main.getPlugin().getName().toLowerCase() + " " + commandEntry.getMainArgument() + " ")
               );
               player.spigot().sendMessage(commandComponent);
               String permission = commandEntry.hasCustomPermission() ? commandEntry.getCustomPermission() : commandEntry.getPermission();
               TextComponent permissionComponent = new TextComponent("  §f• §7" + permission);
               permissionComponent.setHoverEvent(
                  new HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, new ComponentBuilder("§fLeft Click §7to put the permission in chat").create())
               );
               permissionComponent.setClickEvent(new ClickEvent(Action.SUGGEST_COMMAND, permission));

               player.spigot().sendMessage(permissionComponent);
               i++;
            }

            if (page > 1) {
               player.spigot().sendMessage(previousComponent);
            } else {
               player.spigot().sendMessage(nextPageComponent);
            }

            commandSender.sendMessage("");
            commandSender.sendMessage(MessageUtils.getCenteredMessage("§7Commands"));
            commandSender.sendMessage(MessageUtils.getCenteredMessage("§7Page §f" + page + " §7of §f" + maxPages));
            commandSender.sendMessage("");
            commandSender.sendMessage("§7-----------------------------------------------------");
         } else {
            commandSender.sendMessage("-------------------------------------------------------");
            commandSender.sendMessage(Main.getPlugin().getDescription().getName());
            commandSender.sendMessage("Version: " + Main.getPlugin().getDescription().getVersion());
            commandSender.sendMessage("-------------------------------------------------------");

            for (CommandEntry CommandEntry : commands) {
               String commandStringx = commandPrefix + " " + CommandEntry.getMainArgument();
               if (CommandEntry.getRestArguments() != null) {
                  commandStringx = commandStringx + " " + CommandEntry.getRestArguments();
               }

               commandSender.sendMessage("Command: " + commandStringx);
               commandSender.sendMessage("Permission: " + CommandEntry.getPermission());
            }

            commandSender.sendMessage("-------------------------------------------------------");
         }

         return false;
      }
   }
}
