package me.xericker.mysteryboxes.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

public class CommandTabs implements TabCompleter {
   public List<String> onTabComplete(CommandSender commandSender, Command command, String label, String[] args) {
      if (commandSender instanceof org.bukkit.entity.Player) return java.util.Collections.emptyList();
      if (args.length == 0) {
         return null;
      } else {
         List<String> strings = new ArrayList<>();
         if (args.length == 1) {
            strings.add("setboxes");
            strings.add("addboxes");
            strings.add("removeboxes");
            strings.add("setboxesall");
            strings.add("addboxesall");
            strings.add("removeboxesall");
            strings.add("addrandomboxes");
            strings.add("addrandomboxesall");
            strings.add("setdust");
            strings.add("adddust");
            strings.add("removedust");
            strings.add("setdustall");
            strings.add("adddustall");
            strings.add("removedustall");
            strings.add("stats");
            strings.add("openboxes");
            strings.add("listboxes");
            strings.add("boxinfo");
            strings.add("lootinfo");
            strings.add("scanconfig");
            strings.add("scanlanguage");
            strings.add("menu");
            strings.add("menus");
            strings.add("help");
            strings.add("commands");
            strings.add("permissions");
            strings.add("version");
            strings.add("reload");
            strings.add("root");
            return strings;
         } else {
            String function = args[0];
            if (function.equalsIgnoreCase("boxinfo") && args.length == 2) {
               for (Box box : BoxManager.getBoxList()) {
                  strings.add(box.getBoxId());
               }

               return strings;
            } else {
               if (function.equalsIgnoreCase("lootinfo")) {
                  if (args.length == 2) {
                     for (Box box : BoxManager.getBoxList()) {
                        strings.add(box.getBoxId());
                     }

                     return strings;
                  }

                  if (args.length == 3) {
                     Box box = BoxManager.getBox(args[1]);
                     if (box == null) {
                        return Arrays.asList("§c<-Invalid Box ID");
                     }

                     for (BoxLoot boxLoot : box.getBoxLoots().keySet()) {
                        strings.add(boxLoot.getLootId());
                     }

                     return strings;
                  }
               }

               if (function.equalsIgnoreCase("setboxes") || function.equalsIgnoreCase("addboxes") || function.equalsIgnoreCase("removeboxes")) {
                  if (args.length == 2) {
                     for (Player player : Bukkit.getOnlinePlayers()) {
                        strings.add(player.getName());
                     }

                     return strings;
                  }

                  if (args.length == 3) {
                     String playerName = args[1];
                     Player player = Bukkit.getPlayer(playerName);
                     if (player == null && PlayerDataManager.readPlayerId(playerName) == null) {
                        return Arrays.asList("§c<-Invalid Player");
                     }

                     for (Box box : BoxManager.getBoxList()) {
                        strings.add(box.getBoxId());
                     }

                     return strings;
                  }

                  if (args.length == 4) {
                     Box box = BoxManager.getBox(args[2]);
                     if (box == null) {
                        return Arrays.asList("§c<-Invalid Box ID");
                     }

                     return Arrays.asList("0", "10", "100", "1000", "10000", "100000", "1000000");
                  }
               }

               return null;
            }
         }
      }
   }
}
