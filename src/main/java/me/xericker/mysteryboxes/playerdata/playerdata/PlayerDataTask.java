package me.xericker.mysteryboxes.playerdata.playerdata;

import java.util.concurrent.TimeUnit;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitRunnable;

public class PlayerDataTask extends BukkitRunnable {
   public void run() {
      for (int i = 0; i < PlayerDataManager.getPlayerDataList().size(); i++) {
         PlayerData playerData = PlayerDataManager.getPlayerDataList().get(i);
         if (Bukkit.getPlayer(playerData.getPlayerId()) == null
            && TimeUnit.MILLISECONDS.toSeconds(playerData.getExpiryTime() - System.currentTimeMillis()) <= 0L) {
            PlayerDataManager.removeData(playerData.getPlayerId());
            MenuDataManager.removeMenuData(playerData.getPlayerId());
         }
      }
   }
}
