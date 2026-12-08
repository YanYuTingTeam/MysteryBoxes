package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteMenu {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.isPlayer(commandSender, true)) {
         return false;
      } else {
         Player player = (Player)commandSender;
         if (args.length == 2 && (args[1].equalsIgnoreCase("vault") || args[1].equalsIgnoreCase("mysteryvault"))) {
            MenuManager.openMenu(player, MenuManager.MenuType.VAULT, true);
         } else if (args.length == 2 && (args[1].equalsIgnoreCase("mysteryvaultmanager") || args[1].equalsIgnoreCase("vault-manager"))) {
            me.xericker.mysteryboxes.classic.ClassicMenus.manager(player);
         } else {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         }
         return true;
      }
   }
}
