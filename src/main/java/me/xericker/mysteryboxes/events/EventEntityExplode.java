package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityExplodeEvent;

public class EventEntityExplode implements Listener {
   @EventHandler
   public void onEntityExplode(EntityExplodeEvent event) {
      if (event.getEntity().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
