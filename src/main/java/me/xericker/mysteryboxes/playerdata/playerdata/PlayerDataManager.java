package me.xericker.mysteryboxes.playerdata.playerdata;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Level;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxfinder.BoxFinder;
import me.xericker.mysteryboxes.core.boxfinder.BoxFinderManager;
import me.xericker.mysteryboxes.mysql.MySQLSync;
import me.xericker.mysteryboxes.mysql.MySQLUtils;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistoryManager;
import me.xericker.mysteryboxes.playerdata.playerdata.configs.PlayerDataConfigs;
import me.xericker.mysteryboxes.playerdata.playerdata.configs.PlayerDataUtils;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class PlayerDataManager {
   private static List<PlayerData> playerDataList = new ArrayList<>();

   public static List<PlayerData> getPlayerDataList() {
      return playerDataList;
   }

   public static PlayerData getPlayerData(Player player) {
      return getPlayerData(player.getUniqueId());
   }

   public static PlayerData getPlayerData(String playerId) {
      return getPlayerData(UUID.fromString(playerId));
   }

   public static PlayerData getPlayerData(UUID playerId) {
      for (PlayerData playerData : getPlayerDataList()) {
         if (playerData.getPlayerId().equals(playerId)) {
            return playerData;
         }
      }

      createData(playerId);
      return getPlayerData(playerId);
   }

   public static void createData(UUID playerId) {
      for (PlayerData playerData : getPlayerDataList()) {
         if (playerData.getPlayerId().equals(playerId)) {
            return;
         }
      }

      PlayerData playerDatax = new PlayerData(playerId);
      getPlayerDataList().add(playerDatax);
      if (Bukkit.getPlayer(playerId) != null) {
         Player player = Bukkit.getPlayer(playerId);
         writePlayerId(player.getName(), playerId);
         writePlayerName(playerId, player.getName());
         playerDatax.setPlayerName(player.getName());
      }

      if (playerDatax.getPlayerName() == null && readPlayerName(playerId) != null) {
         playerDatax.setPlayerName(readPlayerName(playerId));
      }

      loadData(playerDatax);
   }

   public static void removeData(UUID playerId) {
      for (int i = 0; i < getPlayerDataList().size(); i++) {
         PlayerData playerData = getPlayerDataList().get(i);
         if (playerData.getPlayerId().equals(playerId)) {
            getPlayerDataList().remove(playerData);
         }
      }
   }

   public static void loadData(PlayerData playerData) {
      try {
         UUID playerId = playerData.getPlayerId();
         DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy,HH:mm:ss");
         if (MySQLUtils.isConnected()) {
            MySQLSync mySQLSync = new MySQLSync(playerId);
            mySQLSync.loadDataAsync();
            return;
         }

         for (PlayerData.Statistic statistic : PlayerData.Statistic.values()) {
            int value = PlayerDataUtils.getStatistic(playerId, statistic);
            playerData.getStatisticList().put(statistic, value);
         }

         for (Box box : BoxManager.getBoxList()) {
            int value = PlayerDataUtils.getMysteryBoxes(playerId, box);
            playerData.getBoxList().put(box, value);
         }

         playerData.setDust(PlayerDataUtils.getMysteryDust(playerId));
         LootHistoryManager.loadDataFromFile(playerData);
         Object openLimit = PlayerDataUtils.getObject(playerId, PlayerDataConfigs.PlayerDataConfig.MISC, "OPEN_LIMIT");
         if (openLimit != null) {
            playerData.setOpenLimit((Integer)openLimit);
         } else {
            playerData.setOpenLimit(1);
         }

         for (BoxFinder boxFinder : BoxFinderManager.getBoxFinderList()) {
            double value = (Double)PlayerDataUtils.getObject(playerId, PlayerDataConfigs.PlayerDataConfig.BOX_FINDER_PLAY_TIME, boxFinder.getBoxFinderId());
            playerData.getBoxFinderPlayTimeList().put(boxFinder, value);
         }

         for (BoxFinder boxFinder : BoxFinderManager.getBoxFinderList()) {
            int value = (Integer)PlayerDataUtils.getObject(playerId, PlayerDataConfigs.PlayerDataConfig.BOX_FINDER_COOLDOWN, boxFinder.getBoxFinderId());
            playerData.getBoxFinderPenaltyList().put(boxFinder, Long.parseLong(String.valueOf(value)));
         }

         openLimit = PlayerDataUtils.getObject(playerId, PlayerDataConfigs.PlayerDataConfig.MISC, "LAST_OPENING");
         if (openLimit != null) {
            playerData.setLastOpening(dateFormat.parse(String.valueOf(openLimit)));
         }

         Object lastCrafting = PlayerDataUtils.getObject(playerId, PlayerDataConfigs.PlayerDataConfig.MISC, "LAST_CRAFTING");
         if (lastCrafting != null) {
            playerData.setLastCrafting(dateFormat.parse(String.valueOf(lastCrafting)));
         }
      } catch (Exception var8) {
         Main.getPlugin().getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         Main.getPlugin().getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var8.printStackTrace();
         Main.getPlugin().getLogger().log(Level.WARNING, "|--------------------------------------------------|");
      }
   }

   public static void saveData(PlayerData playerData, boolean asyncMySQL) {
      try {
         UUID playerId = playerData.getPlayerId();
         DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyy,HH:mm:ss");
         if (MySQLUtils.isConnected()) {
            MySQLSync mySQLSync = new MySQLSync(playerId);
            if (asyncMySQL) {
               mySQLSync.saveDataAsync();
            } else {
               mySQLSync.saveData();
            }

            return;
         }

         if (!playerData.getStatisticList().isEmpty()) {
            for (PlayerData.Statistic statistic : playerData.getStatisticList().keySet()) {
               PlayerDataUtils.setStatistic(playerId, statistic, playerData.getStatistic(statistic));
            }
         }

         for (Box box : playerData.getBoxList().keySet()) {
            PlayerDataUtils.setMysteryBoxes(playerId, box, playerData.getBoxes(box));
         }

         PlayerDataUtils.setMysteryDust(playerId, playerData.getDust());
         LootHistoryManager.saveDataToFile(playerData);
         PlayerDataUtils.setObject(playerId, PlayerDataConfigs.PlayerDataConfig.MISC, "OPEN_LIMIT", playerData.getOpenLimit());

         for (BoxFinder boxFinder : playerData.getBoxFinderPlayTimeList().keySet()) {
            PlayerDataUtils.setObject(
               playerId, PlayerDataConfigs.PlayerDataConfig.BOX_FINDER_PLAY_TIME, boxFinder.getBoxFinderId(), playerData.getBoxFinderPlayTime(boxFinder)
            );
         }

         for (BoxFinder boxFinder : playerData.getBoxFinderPenaltyList().keySet()) {
            PlayerDataUtils.setObject(
               playerId, PlayerDataConfigs.PlayerDataConfig.BOX_FINDER_COOLDOWN, boxFinder.getBoxFinderId(), playerData.getBoxFinderPenalty(boxFinder)
            );
         }

         if (playerData.getLastOpening() != null) {
            String dateString = dateFormat.format(playerData.getLastOpening());
            PlayerDataUtils.setObject(playerId, PlayerDataConfigs.PlayerDataConfig.MISC, "LAST_OPENING", dateString);
         }

         if (playerData.getLastCrafting() != null) {
            String dateString = dateFormat.format(playerData.getLastCrafting());
            PlayerDataUtils.setObject(playerId, PlayerDataConfigs.PlayerDataConfig.MISC, "LAST_CRAFTING", dateString);
         }
      } catch (Exception var6) {
         Main.getPlugin().getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         Main.getPlugin().getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var6.printStackTrace();
         Main.getPlugin().getLogger().log(Level.WARNING, "|--------------------------------------------------|");
      }
   }

   public static String readPlayerName(UUID playerId) {
      FileConfiguration playersFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.PLAYERS);
      return playersFile != null && playersFile.contains("uuids." + playerId.toString()) ? playersFile.getString("uuids." + playerId.toString()) : null;
   }

   public static void writePlayerName(UUID playerId, String playerName) {
      FileConfiguration playersFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.PLAYERS);
      if (playersFile != null) {
         playersFile.set("uuids." + playerId.toString(), playerName);
         ConfigInstanceManager.saveInstance(ConfigInstanceManager.ConfigInstance.PLAYERS);
      }
   }

   public static UUID readPlayerId(String playerName) {
      FileConfiguration playersFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.PLAYERS);
      return playersFile != null && playersFile.contains("names." + playerName) ? UUID.fromString(playersFile.getString("names." + playerName)) : null;
   }

   public static void writePlayerId(String playerName, UUID playerId) {
      FileConfiguration playersFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.PLAYERS);
      if (playersFile != null) {
         playersFile.set("names." + playerName, playerId.toString());
         ConfigInstanceManager.saveInstance(ConfigInstanceManager.ConfigInstance.PLAYERS);
      }
   }
}
