package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

public class EventPlayerInteractAtEntity implements Listener {
   @EventHandler
   public void onPlayerInteractAtEntity(PlayerInteractAtEntityEvent event) {
      if (event.getRightClicked().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
