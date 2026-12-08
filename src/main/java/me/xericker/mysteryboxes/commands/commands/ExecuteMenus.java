package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.menus.MenuManager;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteMenus {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else if (!CommandUtils.isPlayer(commandSender, true)) {
         return false;
      } else {
         Player player = (Player)commandSender;
         MenuManager.openMenu(player, MenuManager.MenuType.MENU_LIST);
         return false;
      }
   }
}
