package me.xericker.mysteryboxes.commands.commands;

import me.xericker.mysteryboxes.commands.CommandUtils;
import me.xericker.mysteryboxes.config.instances.LanguageInstanceValues;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ExecuteBoxInfo {
   public static boolean executeCommand(CommandSender commandSender, String[] args) {
      if (!CommandUtils.hasPermission(commandSender, args[0], true)) {
         return false;
      } else if (args.length < 2) {
         commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.PLUGIN_RELATED_INVALID_ARGUMENTS));
         return false;
      } else {
         Box box = BoxManager.getBox(args[1]);
         if (box == null) {
            commandSender.sendMessage(LanguageInstanceValues.get(LanguageInstanceValues.LanguageValue.BOX_RELATED_INVALID_BOX_ID));
            return false;
         } else {
            ChatColor boxColor = box.getBoxStatus() == Box.BoxStatus.ENABLED ? ChatColor.GREEN : ChatColor.RED;
            commandSender.sendMessage("§7-----------------------------------------------------");
            commandSender.sendMessage("");
            commandSender.sendMessage("§7Box ID: " + boxColor + box.getBoxId());
            commandSender.sendMessage("§7Box Status: " + boxColor + box.getBoxStatus());
            commandSender.sendMessage("");
            commandSender.sendMessage("§7Box Loots:");
            if (!box.getBoxLoots().isEmpty()) {
               for (BoxLoot boxLoot : box.getBoxLoots().keySet()) {
                  ChatColor lootColor = boxLoot.getLootStatus() == BoxLoot.LootStatus.VALID ? ChatColor.GREEN : ChatColor.RED;
                  String lootString = "§f• " + lootColor + boxLoot.getLootId() + " §7(Loot Status: " + lootColor + boxLoot.getLootStatus().name() + "§7)";
                  if (commandSender instanceof Player) {
                     TextComponent lootComponent = new TextComponent(lootString);
                     lootComponent.setHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ComponentBuilder("§fLeft Click §7to learn more!").create()));
                     lootComponent.setClickEvent(
                        new ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/mb lootinfo " + box.getBoxId() + " " + boxLoot.getLootId())
                     );
                     Player player = (Player)commandSender;
                     player.spigot().sendMessage(lootComponent);
                  } else {
                     commandSender.sendMessage(lootString);
                  }
               }
            } else {
               commandSender.sendMessage("§f• §rNone");
            }

            commandSender.sendMessage("");
            commandSender.sendMessage("§7-----------------------------------------------------");
            return false;
         }
      }
   }
}
