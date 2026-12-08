package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemMergeEvent;

public class EventItemMerge implements Listener {
   @EventHandler
   public void onItemMerge(ItemMergeEvent event) {
      if (event.getEntity().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
