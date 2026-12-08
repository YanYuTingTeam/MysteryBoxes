package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityTargetEvent;

public class EventEntityTarget implements Listener {
   @EventHandler
   public void onEntityTarget(EntityTargetEvent event) {
      if (event.getEntity().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
         event.setTarget(null);
      }
   }
}
