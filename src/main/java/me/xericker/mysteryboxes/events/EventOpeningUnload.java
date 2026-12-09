package me.xericker.mysteryboxes.events;

import me.xericker.mysteryboxes.classic.ClassicOpening;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkUnloadEvent;
import org.bukkit.event.world.WorldUnloadEvent;

public final class EventOpeningUnload implements Listener {
   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onChunkUnload(ChunkUnloadEvent event) {
      ClassicOpening.unload(event.getChunk());
   }

   @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
   public void onWorldUnload(WorldUnloadEvent event) {
      ClassicOpening.unload(event.getWorld());
   }
}
