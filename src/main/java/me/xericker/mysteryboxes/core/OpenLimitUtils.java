package me.xericker.mysteryboxes.core;

import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class OpenLimitUtils {
   public static boolean isMaxedOut(Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      return playerData.getOpenLimit() == 9;
   }

   public static boolean canUpgrade(Player player) {
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      boolean unlimitedDust = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.UNLOCK_DUST));
      return unlimitedDust || playerData.getDust() >= getNextUpgradeCost(playerData.getOpenLimit());
   }

   public static int getNextUpgradeCost(int upgrade) {
      return getUpgradeCost(upgrade + 1);
   }

   public static int getUpgradeCost(int upgrade) {
      FileConfiguration configFile = ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.CONFIG);
      return Integer.parseInt(ConfigUtils.getInstanceValue(configFile, "open-limit-upgrades.upgrade-" + upgrade));
   }
}
