package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

public class EventEntityDamageByEntity implements Listener {
   @EventHandler
   public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
      if (event.getDamager().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
