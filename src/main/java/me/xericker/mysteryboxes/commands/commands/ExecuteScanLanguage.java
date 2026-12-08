package me.xericker.mysteryboxes.commands.commands;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

public class ExecuteScanLanguage {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else {
         List<LanguageInstanceValues.LanguageValue> pathsMissing = new ArrayList<>();
         List<LanguageInstanceValues.LanguageValue> pathsEmpty = new ArrayList<>();
         FileConfiguration configFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.LANGUAGE);

         for (LanguageInstanceValues.LanguageValue languageValue : LanguageInstanceValues.LanguageValue.values()) {
            String path = LanguageInstanceValues.getCategory(languageValue) + "." + LanguageInstanceValues.getPath(languageValue);
            if (configFile.get(path) == null) {
               pathsMissing.add(languageValue);
            } else if (configFile.getStringList(path).isEmpty() && configFile.getString(path).isEmpty()) {
               pathsEmpty.add(languageValue);
            }
         }

         commandSender.sendMessage("§7-----------------------------------------------------");
         commandSender.sendMessage("");
         commandSender.sendMessage("§7Paths Scanned: §r" + LanguageInstanceValues.LanguageValue.values().length);
         commandSender.sendMessage("§7Paths Missing: §r" + pathsMissing.size() + " " + (pathsMissing.size() == 0 ? "§a§lOK" : "§c§lERROR"));
         commandSender.sendMessage("§7Paths Empty: §r" + pathsEmpty.size() + " " + (pathsEmpty.size() == 0 ? "§a§lOK" : "§c§lERROR"));
         commandSender.sendMessage("§7File: §rlanguage.yml");
         commandSender.sendMessage("");
         if (pathsMissing.size() > 0) {
            commandSender.sendMessage("§7Paths Missing:");

            for (LanguageInstanceValues.LanguageValue languageValuex : pathsMissing) {
               commandSender.sendMessage(
                  "§f• §c''" + LanguageInstanceValues.getCategory(languageValuex) + "." + LanguageInstanceValues.getPath(languageValuex) + "''"
               );
               commandSender.sendMessage("  §f• §7" + languageValuex.name());
            }

            commandSender.sendMessage("");
         }

         if (pathsEmpty.size() > 0) {
            commandSender.sendMessage("§7Paths Empty:");

            for (LanguageInstanceValues.LanguageValue languageValuex : pathsEmpty) {
               commandSender.sendMessage(
                  "§f• §c''" + LanguageInstanceValues.getCategory(languageValuex) + "." + LanguageInstanceValues.getPath(languageValuex) + "''"
               );
               commandSender.sendMessage("  §f• §7" + languageValuex.name());
            }

            commandSender.sendMessage("");
         }

         commandSender.sendMessage("§7-----------------------------------------------------");
         return false;
      }
   }
}
