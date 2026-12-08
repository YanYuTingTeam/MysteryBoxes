package me.xericker.mysteryboxes.events;

import java.util.concurrent.TimeUnit;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

public class EventPlayerQuit implements Listener {
   @EventHandler
   public void onPlayerQuit(PlayerQuitEvent event) {
      Player player = event.getPlayer();
      me.xericker.mysteryboxes.classic.ClassicOpening.cancelFor(player);
      me.xericker.mysteryboxes.classic.ClassicVaultMode.clear(player);
      PlayerData playerData = PlayerDataManager.getPlayerData(player);
      PlayerDataManager.saveData(playerData, true);
      playerData.setExpiryTime(System.currentTimeMillis() + TimeUnit.SECONDS.toMillis(Main.getPlayerDataExpiry()));
   }
}
