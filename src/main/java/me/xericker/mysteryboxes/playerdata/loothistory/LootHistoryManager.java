package me.xericker.mysteryboxes.playerdata.loothistory;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.UUID;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.configs.PlayerDataConfigs;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class LootHistoryManager {
   public static void createNewData(PlayerData playerData, String boxId, Material iconType, String lootName, String boxName) {
      if (playerData != null && boxId != null && iconType != null && lootName != null && boxName != null) {
         playerData.getLootHistoryList().add(new LootHistory(playerData, boxId, iconType, lootName, boxName));
      }
   }

   public static void recordFirstDrop(PlayerData playerData, UUID receipt, String boxId, Material icon, String lootName, String boxName) {
      playerData.getLootHistoryList().add(new LootHistory(playerData, receipt, null, boxId, icon, lootName, boxName));
   }

   public static void createExistingData(
      PlayerData playerData, UUID historyId, String acquireDate, String boxId, Material iconType, String lootName, String boxName
   ) {
      if (playerData != null && historyId != null && acquireDate != null && boxId != null && iconType != null && lootName != null && boxName != null) {
         playerData.getLootHistoryList().add(new LootHistory(playerData, historyId, acquireDate, boxId, iconType, lootName, boxName));
      }
   }

   public static void loadDataFromFile(PlayerData playerData) {
      FileConfiguration lootHistoryFile = PlayerDataConfigs.getConfig(playerData.getPlayerId(), PlayerDataConfigs.PlayerDataConfig.LOOT_HISTORY);
      if (lootHistoryFile != null) {
         for (String historyId : lootHistoryFile.getKeys(false)) {
            String[] historyParts = lootHistoryFile.getString(historyId).split(";");
            if (historyParts.length >= 5) {
               String acquireDate = historyParts[0];
               String boxId = historyParts[1];
               String iconTypeString = historyParts[2];
               String lootName = historyParts[3];
               String boxName = historyParts[4];
               if (!PluginUtils.isStringEmpty(historyId)
                  && !PluginUtils.isStringEmpty(acquireDate)
                  && !PluginUtils.isStringEmpty(boxId)
                  && !PluginUtils.isStringEmpty(iconTypeString)
                  && !PluginUtils.isStringEmpty(lootName)
                  && !PluginUtils.isStringEmpty(boxName)) {
                  Material iconType = Material.matchMaterial(iconTypeString);
                  createExistingData(playerData, UUID.fromString(historyId), acquireDate, boxId, iconType, lootName, boxName);
               }
            }
         }
      }
   }

   public static void saveDataToFile(PlayerData playerData) {
      FileConfiguration lootHistoryFile = PlayerDataConfigs.getConfig(playerData.getPlayerId(), PlayerDataConfigs.PlayerDataConfig.LOOT_HISTORY);
      if (lootHistoryFile != null) {
         for (LootHistory lootHistory : playerData.getLootHistoryList()) {
            DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy,HH:mm:ss");
            String acquireDate = dateFormat.format(lootHistory.getAcquireDate());
            String value = acquireDate
               + ";"
               + lootHistory.getBoxId()
               + ";"
               + lootHistory.getIconType().name()
               + ";"
               + lootHistory.getLootName()
               + ";"
               + lootHistory.getBoxName();
            lootHistoryFile.set(String.valueOf(lootHistory.getHistoryId()), value);
         }

         PlayerDataConfigs.saveConfig(playerData.getPlayerId(), PlayerDataConfigs.PlayerDataConfig.LOOT_HISTORY);
      }
   }
}
