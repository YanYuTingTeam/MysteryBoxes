package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class EventEntityDamage implements Listener {
   @EventHandler
   public void onEntityDamage(EntityDamageEvent event) {
      if (event.getEntity().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
