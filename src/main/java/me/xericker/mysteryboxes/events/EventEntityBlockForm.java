package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.EntityBlockFormEvent;

public class EventEntityBlockForm implements Listener {
   @EventHandler
   public void onEntityBlockForm(EntityBlockFormEvent event) {
      if (event.getEntity().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
