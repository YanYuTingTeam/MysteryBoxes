package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;

public class EventEntityPickupItem implements Listener {
   @EventHandler
   public void onEntityPickupItem(EntityPickupItemEvent event) {
      if (event.getItem().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
