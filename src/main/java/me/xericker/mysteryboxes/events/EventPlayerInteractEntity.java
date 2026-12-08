package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;

public class EventPlayerInteractEntity implements Listener {
   @EventHandler
   public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
      if (event.getRightClicked().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
