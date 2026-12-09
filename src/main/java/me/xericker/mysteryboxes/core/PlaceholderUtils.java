package me.xericker.mysteryboxes.core;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class PlaceholderUtils {
   public static String translate(Player player, String string) {
      return translate(player.getUniqueId(), null, null, string);
   }

   public static List<String> translate(Player player, List<String> strings) {
      return translate(player, null, null, strings);
   }

   public static String translate(Player player, Box box, String string) {
      return translate(player.getUniqueId(), box, null, string);
   }

   public static List<String> translate(Player player, Box box, List<String> strings) {
      List<String> strings2 = new ArrayList<>();

      for (String string : strings) {
         strings2.add(translate(player.getUniqueId(), box, null, string));
      }

      return strings2;
   }

   public static String translate(Player player, BoxLoot boxLoot, String string) {
      return translate(player.getUniqueId(), null, boxLoot, string);
   }

   public static List<String> translate(Player player, BoxLoot boxLoot, List<String> strings) {
      return translate(player, null, boxLoot, strings);
   }

   public static String translate(Player player, Box box, BoxLoot boxLoot, String string) {
      return translate(player.getUniqueId(), box, boxLoot, string);
   }

   public static List<String> translate(Player player, Box box, BoxLoot boxLoot, List<String> strings) {
      List<String> strings2 = new ArrayList<>();

      for (String string : strings) {
         strings2.add(translate(player.getUniqueId(), box, boxLoot, string));
      }

      return strings2;
   }

   public static String translate(UUID playerId, String string) {
      return translate(playerId, null, null, string);
   }

   public static List<String> translate(UUID playerId, List<String> strings) {
      return translate(playerId, null, null, strings);
   }

   public static String translate(UUID playerId, Box box, String string) {
      return translate(playerId, box, null, string);
   }

   public static List<String> translate(UUID playerId, Box box, List<String> strings) {
      List<String> strings2 = new ArrayList<>();

      for (String string : strings) {
         strings2.add(translate(playerId, box, null, string));
      }

      return strings2;
   }

   public static String translate(UUID playerId, BoxLoot boxLoot, String string) {
      return translate(playerId, null, boxLoot, string);
   }

   public static List<String> translate(UUID playerId, BoxLoot boxLoot, List<String> strings) {
      return translate(playerId, null, boxLoot, strings);
   }

   public static List<String> translate(UUID playerId, Box box, BoxLoot boxLoot, List<String> strings) {
      List<String> strings2 = new ArrayList<>();

      for (String string : strings) {
         strings2.add(translate(playerId, box, boxLoot, string));
      }

      return strings2;
   }

   public static String translate(UUID playerId, Box box, BoxLoot boxLoot, String string) {
      if (playerId == null) {
         return string;
      } else {
         PlayerData playerData = PlayerDataManager.getPlayerData(playerId);
         string = ChatColor.translateAlternateColorCodes('&', string);
         string = string.replace("{PLAYER}", playerData.getPlayerName());
         string = string.replace("{DUST_AVAILABLE}", "" + playerData.getDust());
         string = string.replace("{BOXES_AVAILABLE}", "" + playerData.getBoxesAvailable());
         if (box != null) {
            string = string.replace("{BOX_NAME}", box.getBoxSettings().boxName);
            string = string.replace("{BOX_AVAILABLE}", "" + playerData.getAvailableBoxes(box));
         }

         if (boxLoot != null) {
            string = string.replace("{LOOT_NAME}", boxLoot.getLootSettings().lootName);
         }

         string = string.replace("{OPEN_LIMIT}", "" + playerData.getOpenLimit());
         string = string.replace("{OPEN_LIMIT_SYMBOL}", PluginUtils.convertToRoman(playerData.getOpenLimit()));
         string = string.replace("{OPEN_LIMIT_NEXT}", "" + (playerData.getOpenLimit() + 1));
         string = string.replace("{OPEN_LIMIT_NEXT_SYMBOL}", PluginUtils.convertToRoman(playerData.getOpenLimit() + 1));
         string = string.replace("{OPEN_LIMIT_PREVIOUS}", "" + (playerData.getOpenLimit() - 1));
         string = string.replace("{OPEN_LIMIT_PREVIOUS_SYMBOL}", PluginUtils.convertToRoman(playerData.getOpenLimit() - 1));

         for (int i = 2; i < 10; i++) {
            string = string.replace("{OPEN_LIMIT_COST_" + i + "}", "" + OpenLimitUtils.getUpgradeCost(i));
         }

         for (Box box2 : BoxManager.getBoxList()) {
            string = string.replace("{BOX_AVAILABLE_" + box2.getBoxId().toUpperCase() + "}", "" + playerData.getAvailableBoxes(box2));
         }

         for (PlayerData.Statistic statistic : PlayerData.Statistic.values()) {
            string = string.replace("{STATISTIC_" + statistic.name().toUpperCase() + "}", "" + playerData.getStatistic(statistic));
         }

         String lastOpening = "N/A";
         if (playerData.getLastOpening() != null) {
            DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy HH:mm:ss");
            lastOpening = dateFormat.format(playerData.getLastOpening());
         }

         string = string.replace("{STATISTIC_LAST_OPENING}", lastOpening);
         String lastCrafting = "N/A";
         if (playerData.getLastCrafting() != null) {
            DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy HH:mm:ss");
            lastCrafting = dateFormat.format(playerData.getLastCrafting());
         }

         return string.replace("{STATISTIC_LAST_CRAFTING}", lastCrafting);
      }
   }
}
