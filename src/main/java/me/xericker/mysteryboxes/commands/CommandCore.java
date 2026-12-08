package me.xericker.mysteryboxes.commands;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.commands.commands.ExecuteBoxInfo;
import me.xericker.mysteryboxes.commands.commands.ExecuteBoxes;
import me.xericker.mysteryboxes.commands.commands.ExecuteBoxesAll;
import me.xericker.mysteryboxes.commands.commands.ExecuteCommands;
import me.xericker.mysteryboxes.commands.commands.ExecuteDust;
import me.xericker.mysteryboxes.commands.commands.ExecuteDustDataAll;
import me.xericker.mysteryboxes.commands.commands.ExecuteListBoxes;
import me.xericker.mysteryboxes.commands.commands.ExecuteLootInfo;
import me.xericker.mysteryboxes.commands.commands.ExecuteMenu;
import me.xericker.mysteryboxes.commands.commands.ExecuteMenus;
import me.xericker.mysteryboxes.commands.commands.ExecuteOpenBoxes;
import me.xericker.mysteryboxes.commands.commands.ExecutePermissions;
import me.xericker.mysteryboxes.commands.commands.ExecuteRandomBoxesAll;
import me.xericker.mysteryboxes.commands.commands.ExecuteReload;
import me.xericker.mysteryboxes.commands.commands.ExecuteRoot;
import me.xericker.mysteryboxes.commands.commands.ExecuteScanConfig;
import me.xericker.mysteryboxes.commands.commands.ExecuteScanLanguage;
import me.xericker.mysteryboxes.commands.commands.ExecuteStats;
import me.xericker.mysteryboxes.commands.commands.ExecuteVersion;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class CommandCore implements CommandExecutor {
   // Paper 1.12 auto-links dotted permission names when passed through sendMessage(String).
   private static void plainHelp(CommandSender sender, String text) {
      ((org.bukkit.entity.Player)sender).spigot().sendMessage(new net.md_5.bungee.api.chat.TextComponent(text));
   }

   public boolean onCommand(CommandSender commandSender, Command command, String label, String[] args) {
      if (args.length == 0) {
         Bukkit.dispatchCommand(commandSender, "version " + Main.getPlugin().getDescription().getName());
         return false;
      } else {
         String function = args[0];
         if (commandSender instanceof org.bukkit.entity.Player) {
            if (function.equalsIgnoreCase("help") || function.equalsIgnoreCase("commands")) {
               String[] usages = {"setboxes <player> <box> <amount>", "addboxes <player> <box> <amount>", "removeboxes <player> <box> <amount>",
                     "setboxesall <box> <amount>", "addboxesall <box> <amount>", "removeboxesall <box> <amount>",
                     "setdust <player> <amount>", "adddust <player> <amount>", "removedust <player> <amount>",
                     "stats <player>", "listboxes", "openboxes <player> <box> <1-5>"};
               for (String usage : usages) {
                  String name = usage.split(" ")[0];
                  if (CommandUtils.hasPermission(commandSender, name, false)) {
                     plainHelp(commandSender, "§e/mb " + usage + " §7mysteryboxes.command." + name);
                  }
               }
               if (me.xericker.mysteryboxes.core.PermissionUtils.hasMenuPermission((org.bukkit.entity.Player)commandSender,
                     me.xericker.mysteryboxes.menus.MenuManager.MenuType.VAULT)) {
                  plainHelp(commandSender, "§e/mb menu mysteryvault §7mysteryboxes.menu.vault");
               }
               return true;
            }
            if (function.equalsIgnoreCase("menus") || function.equalsIgnoreCase("root") || function.equalsIgnoreCase("permissions")) {
               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
               return true;
            }
         }
         if (function.equalsIgnoreCase("setboxes") || function.equalsIgnoreCase("addboxes") || function.equalsIgnoreCase("removeboxes")) {
            return ExecuteBoxes.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("setboxesall") || function.equalsIgnoreCase("removeboxesall") || function.equalsIgnoreCase("addboxesall")) {
            return ExecuteBoxesAll.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("addrandomboxes")) {
            return ExecuteBoxesAll.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("addrandomboxesall")) {
            return ExecuteRandomBoxesAll.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("setdust") || function.equalsIgnoreCase("adddust") || function.equalsIgnoreCase("removedust")) {
            return ExecuteDust.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("setdustall") || function.equalsIgnoreCase("adddustall") || function.equalsIgnoreCase("removedustall")) {
            return ExecuteDustDataAll.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("stats")) {
            return ExecuteStats.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("openboxes")) {
            return ExecuteOpenBoxes.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("listboxes")) {
            return ExecuteListBoxes.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("boxinfo")) {
            return ExecuteBoxInfo.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("lootinfo")) {
            return ExecuteLootInfo.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("scanconfig")) {
            return ExecuteScanConfig.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("scanlanguage")) {
            return ExecuteScanLanguage.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("menu")) {
            return ExecuteMenu.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("menus")) {
            return ExecuteMenus.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("help") || function.equalsIgnoreCase("commands")) {
            return ExecuteCommands.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("permissions")) {
            return ExecutePermissions.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("version")) {
            return ExecuteVersion.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("reload")) {
            return ExecuteReload.executeCommand(commandSender, args);
         } else if (function.equalsIgnoreCase("root")) {
            return ExecuteRoot.executeCommand(commandSender, args);
         } else {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
            return false;
         }
      }
   }
}
