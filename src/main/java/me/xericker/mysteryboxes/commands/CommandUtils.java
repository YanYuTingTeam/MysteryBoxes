package me.xericker.mysteryboxes.commands;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.PermissionUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class CommandUtils {
   public static boolean hasPermission(Object object, String permission, boolean sendMessage) {
      if (!(object instanceof Player)) {
         return true;
      } else {
         Player player = (Player)object;
         boolean hasPermission = PermissionUtils.hasPermission(player, Main.getPlugin().getDescription().getName().toLowerCase() + ".command." + permission);
         if (hasPermission) {
            return true;
         } else {
            if (sendMessage) {
               player.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_PERMISSION));
            }

            return false;
         }
      }
   }

   public static boolean isPlayer(CommandSender commandSender, boolean sendMessage) {
      if (commandSender instanceof Player) {
         return true;
      } else if (!sendMessage) {
         return false;
      } else {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_SENDER));
         return false;
      }
   }
}
