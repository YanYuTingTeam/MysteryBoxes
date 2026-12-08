package me.xericker.mysteryboxes.mysql;

import java.sql.ResultSet;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.UUID;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistory;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistoryManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.Material;
import org.bukkit.scheduler.BukkitRunnable;

public class MySQLSync {
   private UUID playerId;
   private static final String TABLE_STATISTICS = "MYSTERYBOXES_STATISTICS";
   private static final String TABLE_BOXES = "MYSTERYBOXES_BOXES";
   private static final String TABLE_DUST = "MYSTERYBOXES_DUST";
   private static final String TABLE_LOOT_HISTORY = "MYSTERYBOXES_LOOT_HISTORY";
   private static final String TABLE_MISC = "MYSTERYBOXES_MISC";

   public UUID getPlayerId() {
      return this.playerId;
   }

   public MySQLSync(UUID playerId) {
      this.playerId = playerId;
   }

   public void loadDataAsync() {
      (new BukkitRunnable() {
         public void run() {
            MySQLSync.this.loadData();
         }
      }).runTaskAsynchronously(Main.getPlugin());
   }

   public void loadData() {
      try {
         PlayerData playerData = PlayerDataManager.getPlayerData(this.playerId);
         MySQLConnection mySQLConnection = Main.getMySQLConnection();
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_STATISTICS (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_BOXES (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_DUST (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_LOOT_HISTORY (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_MISC (PLAYER_ID VARCHAR(255));");

         for (PlayerData.Statistic statistic : PlayerData.Statistic.values()) {
            if (MySQLUtils.isColumnMissing("MYSTERYBOXES_STATISTICS", statistic.name())) {
               MySQLUtils.update("ALTER TABLE MYSTERYBOXES_STATISTICS ADD " + statistic.name() + " INT;");
            }

            ResultSet resultSet = MySQLUtils.query(
               "SELECT " + statistic.name() + " FROM " + "MYSTERYBOXES_STATISTICS" + " WHERE PLAYER_ID='" + this.playerId + "';"
            );
            if (resultSet != null && resultSet.next()) {
               playerData.setStatistic(statistic, resultSet.getInt(statistic.name()));
            }
         }

         for (Box box : BoxManager.getBoxList()) {
            String boxId = box.getBoxId().replace("-", "_");
            if (MySQLUtils.isColumnMissing("MYSTERYBOXES_BOXES", boxId)) {
               MySQLUtils.update("ALTER TABLE MYSTERYBOXES_BOXES ADD " + boxId + " INT;");
            }

            ResultSet resultSet = MySQLUtils.query("SELECT " + boxId + " FROM " + "MYSTERYBOXES_BOXES" + " WHERE PLAYER_ID='" + this.playerId + "';");
            if (resultSet != null && resultSet.next()) {
               playerData.setBoxes(box, resultSet.getInt(boxId));
            }
         }

         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_DUST", "MYSTERY_DUST")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_DUST ADD MYSTERY_DUST INT;");
         }

         ResultSet resultSet = MySQLUtils.query("SELECT MYSTERY_DUST FROM MYSTERYBOXES_DUST WHERE PLAYER_ID='" + this.playerId + "';");
         if (resultSet != null && resultSet.next()) {
            playerData.setDust(resultSet.getInt("MYSTERY_DUST"));
         }

         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_LOOT_HISTORY", "HISTORY_ID")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_LOOT_HISTORY ADD HISTORY_ID VARCHAR(255);");
         }

         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_LOOT_HISTORY", "VALUE")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_LOOT_HISTORY ADD VALUE TEXT;");
         }

         resultSet = MySQLUtils.query("SELECT HISTORY_ID,VALUE FROM MYSTERYBOXES_LOOT_HISTORY WHERE PLAYER_ID='" + this.playerId + "';");

         while (resultSet != null && resultSet.next()) {
            String historyId = resultSet.getString("HISTORY_ID");
            if (historyId != null) {
               String[] lootHistoryParts = resultSet.getString("VALUE").split(";");
               if (lootHistoryParts.length >= 5) {
                  String acquireData = lootHistoryParts[0];
                  String boxIdx = lootHistoryParts[1];
                  String iconTypeString = lootHistoryParts[2];
                  String lootName = lootHistoryParts[3];
                  String boxName = lootHistoryParts[4];
                  if (!PluginUtils.isStringEmpty(acquireData)
                     && !PluginUtils.isStringEmpty(boxIdx)
                     && !PluginUtils.isStringEmpty(iconTypeString)
                     && !PluginUtils.isStringEmpty(lootName)
                     && !PluginUtils.isStringEmpty(boxName)) {
                     boolean duplicate = false;

                     for (LootHistory lootHistory : playerData.getLootHistoryList()) {
                        if (lootHistory.getHistoryId().equals(UUID.fromString(historyId))) {
                           duplicate = true;
                        }
                     }

                     if (!duplicate) {
                        Material iconType = Material.matchMaterial(iconTypeString);
                        LootHistoryManager.createExistingData(playerData, UUID.fromString(historyId), acquireData, boxIdx, iconType, lootName, boxName);
                     }
                  }
               }
            }
         }

         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_MISC", "OPEN_LIMIT")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_MISC ADD OPEN_LIMIT INT;");
         }

         resultSet = MySQLUtils.query("SELECT OPEN_LIMIT FROM MYSTERYBOXES_MISC WHERE PLAYER_ID='" + this.playerId + "';");
         if (resultSet != null && resultSet.next()) {
            int openLimit = resultSet.getInt("OPEN_LIMIT");
            if (openLimit < 1) {
               openLimit = 1;
            } else if (openLimit > 9) {
               openLimit = 9;
            }

            playerData.setOpenLimit(openLimit);
         } else {
            playerData.setOpenLimit(1);
         }

         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_MISC", "LAST_OPENING")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_MISC ADD LAST_OPENING VARCHAR(255);");
         }

         resultSet = MySQLUtils.query("SELECT LAST_OPENING FROM MYSTERYBOXES_MISC WHERE PLAYER_ID='" + this.playerId + "';");
         if (resultSet != null && resultSet.next()) {
            String lastOpening = resultSet.getString("LAST_OPENING");
            if (!PluginUtils.isStringEmpty(lastOpening)) {
               DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy,HH:mm:ss");
               playerData.setLastOpening(dateFormat.parse(lastOpening));
            }
         }

         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_MISC (PLAYER_ID VARCHAR(255));");
         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_MISC", "LAST_CRAFTING")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_MISC ADD LAST_CRAFTING VARCHAR(255);");
         }

         resultSet = MySQLUtils.query("SELECT LAST_CRAFTING FROM MYSTERYBOXES_MISC WHERE PLAYER_ID='" + this.playerId + "';");
         if (resultSet != null && resultSet.next()) {
            String lastCrafting = resultSet.getString("LAST_CRAFTING");
            if (!PluginUtils.isStringEmpty(lastCrafting)) {
               DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy,HH:mm:ss");
               playerData.setLastOpening(dateFormat.parse(lastCrafting));
            }
         }
      } catch (Exception var14) {
         var14.printStackTrace();
      }
   }

   public void saveDataAsync() {
      (new BukkitRunnable() {
         public void run() {
            MySQLSync.this.saveData();
         }
      }).runTaskAsynchronously(Main.getPlugin());
   }

   public void saveData() {
      try {
         PlayerData playerData = PlayerDataManager.getPlayerData(this.playerId);
         MySQLConnection MySQLConnection = Main.getMySQLConnection();
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_STATISTICS (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_BOXES (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_DUST (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_LOOT_HISTORY (PLAYER_ID VARCHAR(255));");
         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_MISC (PLAYER_ID VARCHAR(255));");

         for (PlayerData.Statistic statistic : playerData.getStatisticList().keySet()) {
            if (MySQLUtils.isColumnMissing("MYSTERYBOXES_STATISTICS", statistic.name())) {
               MySQLUtils.update("ALTER TABLE MYSTERYBOXES_STATISTICS ADD " + statistic.name() + " INT;");
            }

            ResultSet resultSet = MySQLUtils.query(
               "SELECT " + statistic.name() + " FROM " + "MYSTERYBOXES_STATISTICS" + " WHERE PLAYER_ID='" + this.playerId + "';"
            );
            if (resultSet != null && !resultSet.next()) {
               MySQLUtils.update(
                  "INSERT INTO MYSTERYBOXES_STATISTICS(PLAYER_ID, "
                     + statistic.name()
                     + ") VALUES ('"
                     + this.playerId
                     + "', "
                     + playerData.getStatistic(statistic)
                     + ");"
               );
            } else {
               MySQLUtils.update(
                  "UPDATE MYSTERYBOXES_STATISTICS SET "
                     + statistic.name()
                     + "="
                     + playerData.getStatistic(statistic)
                     + " WHERE PLAYER_ID='"
                     + this.playerId
                     + "';"
               );
            }
         }

         for (Box box : playerData.getBoxList().keySet()) {
            String boxId = box.getBoxId().replace("-", "_");
            if (MySQLUtils.isColumnMissing("MYSTERYBOXES_BOXES", boxId)) {
               MySQLUtils.update("ALTER TABLE MYSTERYBOXES_BOXES ADD " + boxId + " INT;");
            }

            ResultSet resultSet = MySQLUtils.query("SELECT " + boxId + " FROM " + "MYSTERYBOXES_BOXES" + " WHERE PLAYER_ID='" + this.playerId + "';");
            if (resultSet != null && !resultSet.next()) {
               MySQLUtils.update("INSERT INTO MYSTERYBOXES_BOXES(PLAYER_ID, " + boxId + ") VALUES ('" + this.playerId + "', " + playerData.getBoxes(box) + ");");
            } else {
               MySQLUtils.update("UPDATE MYSTERYBOXES_BOXES SET " + boxId + "=" + playerData.getBoxes(box) + " WHERE PLAYER_ID='" + this.playerId + "';");
            }
         }

         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_DUST (PLAYER_ID VARCHAR(255));");
         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_DUST", "MYSTERY_DUST")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_DUST ADD MYSTERY_DUST INT;");
         }

         ResultSet resultSet = MySQLUtils.query("SELECT MYSTERY_DUST FROM MYSTERYBOXES_DUST WHERE PLAYER_ID='" + this.playerId + "';");
         if (resultSet != null && resultSet.next()) {
            MySQLUtils.update("UPDATE MYSTERYBOXES_DUST SET MYSTERY_DUST=" + playerData.getDust() + " WHERE PLAYER_ID='" + this.playerId + "';");
         } else {
            MySQLUtils.update("INSERT INTO MYSTERYBOXES_DUST(PLAYER_ID, MYSTERY_DUST) VALUES ('" + this.playerId + "', " + playerData.getDust() + ");");
         }

         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_LOOT_HISTORY (PLAYER_ID VARCHAR(255));");
         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_LOOT_HISTORY", "HISTORY_ID")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_LOOT_HISTORY ADD HISTORY_ID VARCHAR(255) UNIQUE;");
         }

         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_LOOT_HISTORY", "VALUE")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_LOOT_HISTORY ADD VALUE TEXT;");
         }

         for (int i = 0; i < playerData.getLootHistoryList().size(); i++) {
            LootHistory lootHistory = playerData.getLootHistoryList().get(i);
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
            MySQLUtils.update(
               "INSERT INTO MYSTERYBOXES_LOOT_HISTORY (PLAYER_ID, HISTORY_ID, VALUE) SELECT '"
                  + this.playerId
                  + "', '"
                  + lootHistory.getHistoryId()
                  + "', '"
                  + value
                  + "' WHERE NOT EXISTS (SELECT HISTORY_ID FROM "
                  + "MYSTERYBOXES_LOOT_HISTORY"
                  + " WHERE HISTORY_ID='"
                  + lootHistory.getHistoryId()
                  + "');"
            );
         }

         MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_MISC (PLAYER_ID VARCHAR(255));");
         if (MySQLUtils.isColumnMissing("MYSTERYBOXES_MISC", "OPEN_LIMIT")) {
            MySQLUtils.update("ALTER TABLE MYSTERYBOXES_MISC ADD OPEN_LIMIT INT;");
         }

         resultSet = MySQLUtils.query("SELECT OPEN_LIMIT FROM MYSTERYBOXES_MISC WHERE PLAYER_ID='" + this.playerId + "';");
         if (resultSet != null && resultSet.next()) {
            MySQLUtils.update("UPDATE MYSTERYBOXES_MISC SET OPEN_LIMIT=" + playerData.getOpenLimit() + " WHERE PLAYER_ID='" + this.playerId + "';");
         } else {
            MySQLUtils.update("INSERT INTO MYSTERYBOXES_MISC(PLAYER_ID, OPEN_LIMIT) VALUES ('" + this.playerId + "', " + playerData.getOpenLimit() + ");");
         }

         if (playerData.getLastOpening() != null) {
            MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_MISC (PLAYER_ID VARCHAR(255));");
            if (MySQLUtils.isColumnMissing("MYSTERYBOXES_MISC", "LAST_OPENING")) {
               MySQLUtils.update("ALTER TABLE MYSTERYBOXES_MISC ADD LAST_OPENING VARCHAR(255);");
            }

            resultSet = MySQLUtils.query("SELECT LAST_OPENING FROM MYSTERYBOXES_MISC WHERE PLAYER_ID='" + this.playerId + "';");
            DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy,HH:mm:ss");
            String lastOpening = dateFormat.format(playerData.getLastOpening());
            if (resultSet != null && resultSet.next()) {
               MySQLUtils.update("UPDATE MYSTERYBOXES_MISC SET LAST_OPENING='" + lastOpening + "' WHERE PLAYER_ID='" + this.playerId + "';");
            } else {
               MySQLUtils.update("INSERT INTO MYSTERYBOXES_MISC(PLAYER_ID, LAST_OPENING) VALUES ('" + this.playerId + "', '" + lastOpening + "');");
            }
         }

         if (playerData.getLastCrafting() != null) {
            MySQLUtils.update("CREATE TABLE IF NOT EXISTS MYSTERYBOXES_MISC (PLAYER_ID VARCHAR(255));");
            if (MySQLUtils.isColumnMissing("MYSTERYBOXES_MISC", "LAST_CRAFTING")) {
               MySQLUtils.update("ALTER TABLE MYSTERYBOXES_MISC ADD LAST_CRAFTING VARCHAR(255);");
            }

            resultSet = MySQLUtils.query("SELECT LAST_CRAFTING FROM MYSTERYBOXES_MISC WHERE PLAYER_ID='" + this.playerId + "';");
            DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy,HH:mm:ss");
            String lastCrafting = dateFormat.format(playerData.getLastCrafting());
            if (resultSet != null && resultSet.next()) {
               MySQLUtils.update("UPDATE MYSTERYBOXES_MISC SET LAST_CRAFTING='" + lastCrafting + "' WHERE PLAYER_ID='" + this.playerId + "';");
            } else {
               MySQLUtils.update("INSERT INTO MYSTERYBOXES_MISC(PLAYER_ID, LAST_CRAFTING) VALUES ('" + this.playerId + "', '" + lastCrafting + "');");
            }
         }
      } catch (Exception var8) {
         var8.printStackTrace();
      }
   }
}
