package me.xericker.mysteryboxes.commands.commands;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

public class ExecuteScanConfig {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else {
         List<ConfigInstanceValues.ConfigValue> pathsMissing = new ArrayList<>();
         List<ConfigInstanceValues.ConfigValue> pathsEmpty = new ArrayList<>();
         FileConfiguration configFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.CONFIG);

         for (ConfigInstanceValues.ConfigValue configValue : ConfigInstanceValues.ConfigValue.values()) {
            String path = ConfigInstanceValues.getCategory(configValue) + "." + ConfigInstanceValues.getPath(configValue);
            if (configFile.get(path) == null) {
               pathsMissing.add(configValue);
            } else if (configFile.getStringList(path).isEmpty() && configFile.getString(path).isEmpty()) {
               pathsEmpty.add(configValue);
            }
         }

         commandSender.sendMessage("§7-----------------------------------------------------");
         commandSender.sendMessage("");
         commandSender.sendMessage("§7Paths Scanned: §r" + ConfigInstanceValues.ConfigValue.values().length);
         commandSender.sendMessage("§7Paths Missing: §r" + pathsMissing.size() + " " + (pathsMissing.size() == 0 ? "§a§lOK" : "§c§lERROR"));
         commandSender.sendMessage("§7Paths Empty: §r" + pathsEmpty.size() + " " + (pathsEmpty.size() == 0 ? "§a§lOK" : "§c§lERROR"));
         commandSender.sendMessage("§7File: §rconfig.yml");
         commandSender.sendMessage("");
         if (pathsMissing.size() > 0) {
            commandSender.sendMessage("§7Paths Missing:");

            for (ConfigInstanceValues.ConfigValue configValuex : pathsMissing) {
               commandSender.sendMessage("§f• §c''" + ConfigInstanceValues.getCategory(configValuex) + "." + ConfigInstanceValues.getPath(configValuex) + "''");
               commandSender.sendMessage("  §f• §7" + configValuex.name());
            }

            commandSender.sendMessage("");
         }

         if (pathsEmpty.size() > 0) {
            commandSender.sendMessage("§7Paths Empty:");

            for (ConfigInstanceValues.ConfigValue configValuex : pathsEmpty) {
               commandSender.sendMessage("§f• §c''" + ConfigInstanceValues.getCategory(configValuex) + "." + ConfigInstanceValues.getPath(configValuex) + "''");
               commandSender.sendMessage("  §f• §7" + configValuex.name());
            }

            commandSender.sendMessage("");
         }

         commandSender.sendMessage("§7-----------------------------------------------------");
         return false;
      }
   }
}
