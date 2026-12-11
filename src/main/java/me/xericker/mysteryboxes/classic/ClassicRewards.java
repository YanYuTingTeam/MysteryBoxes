package me.xericker.mysteryboxes.classic;

import java.nio.charset.StandardCharsets;
import java.util.UUID;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.openings.OpenEventCore;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistory;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistoryManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import org.bukkit.entity.Player;
import org.bukkit.configuration.file.FileConfiguration;

final class ClassicRewards {
   static UUID firstReceipt(UUID playerId, String boxId, String lootId) {
      return UUID.nameUUIDFromBytes(("MysteryBoxes/3.4.1/" + playerId + "/" + boxId + "/" + lootId).getBytes(StandardCharsets.UTF_8));
   }

   static void grant(Player player, PlayerData data, Box box, BoxLoot loot) {
      FileConfiguration config = loot.getConfigFile();
      String path = loot.getSettingsPath();
      if (config.getBoolean(path + "one-time-loot")) {
         UUID first = firstReceipt(player.getUniqueId(), box.getBoxId(), loot.getLootId());
         boolean duplicate = (loot.getPermission() != null && player.hasPermission(loot.getPermission()))
               || data.getLootHistoryList().stream().map(LootHistory::getHistoryId).anyMatch(first::equals);
         if (duplicate) {
            OpenEventCore.saveLootHistory(player, box, loot);
            for (String message : config.getStringList(path + "already-had-loot-messages")) {
               player.sendMessage(PlaceholderUtils.translate(player, box, loot, message));
            }
            for (String command : config.getStringList(path + "already-had-loot-commands")) {
               org.bukkit.Bukkit.dispatchCommand(org.bukkit.Bukkit.getConsoleSender(), PlaceholderUtils.translate(player, box, loot, command));
            }
            return;
         }
         LootHistoryManager.recordFirstDrop(data, first, box.getBoxId(), box.getIconSettings().iconType,
               loot.getLootSettings().lootName, box.getBoxSettings().boxName);
      } else {
         OpenEventCore.saveLootHistory(player, box, loot);
      }
      OpenEventCore.lootMessages(player, box, loot);
      OpenEventCore.lootBroadcasts(player, box, loot);
      OpenEventCore.lootCommands(player, box, loot);
   }
}
