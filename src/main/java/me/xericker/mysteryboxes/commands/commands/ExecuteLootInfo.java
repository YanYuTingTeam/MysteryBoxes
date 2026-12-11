package me.xericker.mysteryboxes.commands.commands;

import java.util.Arrays;
import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.boxes.manager.data.FireworkObject;
import me.xericker.mysteryboxes.core.boxes.manager.data.SoundObject;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public class ExecuteLootInfo {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, "lootinfo", true)) {
         return false;
      } else if (args.length < 3) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      } else {
         Box box = BoxManager.getBox(args[1]);
         if (box == null) {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_INVALID_BOX_ID));
            return false;
         } else {
            BoxLoot boxLoot = null;
            String lootId = String.join(" ", Arrays.copyOfRange(args, 2, args.length));

            for (BoxLoot boxLoot2 : box.getBoxLoots().keySet()) {
               if (boxLoot2.getLootId().equalsIgnoreCase(lootId)) {
                  boxLoot = boxLoot2;
                  break;
               }
            }

            if (boxLoot == null) {
               commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_INVALID_LOOT_ID));
               return false;
            } else {
               ChatColor boxColor = box.getBoxStatus() == Box.BoxStatus.ENABLED ? ChatColor.GREEN : ChatColor.RED;
               ChatColor lootColor = boxLoot.getLootStatus() == BoxLoot.LootStatus.VALID ? ChatColor.GREEN : ChatColor.RED;
               commandSender.sendMessage("§7-----------------------------------------------------");
               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot Settings:");
               commandSender.sendMessage("§8loot-name: §r" + ChatColor.stripColor(boxLoot.getLootSettings().lootName));
               commandSender.sendMessage("§8loot-chance: §r" + boxLoot.getLootSettings().lootChance + "%");
               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot Animation Settings:");
               commandSender.sendMessage("§8box-top-name: §r" + boxLoot.getAnimationSettings().secondStateBoxTopName);
               commandSender.sendMessage("§8box-bottom-name: §r" + boxLoot.getAnimationSettings().secondStateBoxBottomName);
               commandSender.sendMessage("§8box-type: §r" + boxLoot.getAnimationSettings().secondStateBoxType.name());
               commandSender.sendMessage("§8box-data: §r" + boxLoot.getAnimationSettings().secondStateBoxData);
               commandSender.sendMessage("§8box player-head: §r" + boxLoot.getAnimationSettings().secondStateBoxPlayerHead);
               commandSender.sendMessage("§8box-player-name: §r" + boxLoot.getAnimationSettings().secondStateBoxPlayerHeadOwner);
               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot Sounds:");
               commandSender.sendMessage("§8enabled: §r" + boxLoot.getSoundSettings().enabled);
               if (!boxLoot.getSoundSettings().sounds.isEmpty()) {
                  commandSender.sendMessage("§8sounds:");

                  for (SoundObject soundObject : boxLoot.getSoundSettings().sounds) {
                     commandSender.sendMessage(
                        "§f• " + soundObject.getSound().name() + "§f: §rpitch(" + soundObject.getPitch() + ")§f, §rvolume(" + soundObject.getVolume() + ")"
                     );
                  }
               }

               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot Fireworks:");
               commandSender.sendMessage("§8enabled: §r" + boxLoot.getFireworkSettings().enabled);
               if (!boxLoot.getFireworkSettings().fireworks.isEmpty()) {
                  commandSender.sendMessage("§8fireworks:");

                  for (FireworkObject FIreworkObject : boxLoot.getFireworkSettings().fireworks) {
                     commandSender.sendMessage(
                        "§f• "
                           + FIreworkObject.getType().name()
                           + "§f: §rflicker("
                           + FIreworkObject.isFlicker()
                           + ")§f, §rtrail("
                           + FIreworkObject.isTrail()
                           + ")§f, §rcolors("
                           + FIreworkObject.getColors().size()
                           + ")§f, §rfade colors("
                           + FIreworkObject.getColors().size()
                           + ")"
                     );
                  }
               }

               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot Messages:");
               commandSender.sendMessage("§8enabled: §r" + boxLoot.getMessageSettings().enabled);
               commandSender.sendMessage("§8messages: §r" + boxLoot.getMessageSettings().messages.size());
               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot Broadcasts:");
               commandSender.sendMessage("§8enabled §r" + boxLoot.getBroadcastSettings().enabled);
               commandSender.sendMessage("§8broadcast-to-player: §r" + boxLoot.getBroadcastSettings().broadcastToPlayer);
               commandSender.sendMessage("§8broadcasts: §r" + boxLoot.getBroadcastSettings().broadcasts.size());
               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot Commands:");
               commandSender.sendMessage("§8enabled: §r" + boxLoot.getCommandSettings().enabled);
               commandSender.sendMessage("§8execute-as-player: §r" + boxLoot.getCommandSettings().executeAsPlayer);
               commandSender.sendMessage("§8commands: §r" + boxLoot.getCommandSettings().commands.size());
               commandSender.sendMessage("");
               commandSender.sendMessage("§7Box ID: " + boxColor + box.getBoxId());
               commandSender.sendMessage("§7Box Status: " + boxColor + box.getBoxId());
               commandSender.sendMessage("");
               commandSender.sendMessage("§7Loot ID: " + lootColor + boxLoot.getLootId());
               commandSender.sendMessage("§7Loot Status: " + lootColor + boxLoot.getLootStatus().name());
               commandSender.sendMessage("");
               commandSender.sendMessage("§7-----------------------------------------------------");
               return false;
            }
         }
      }
   }
}
