package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.Main;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;

public class EventPlayerArmorStandManipulate implements Listener {
   @EventHandler
   public void onPlayerArmorStandManipulateEvent(PlayerArmorStandManipulateEvent event) {
      if (event.getRightClicked().hasMetadata(Main.getMetadataValue())) {
         event.setCancelled(true);
      }
   }
}
