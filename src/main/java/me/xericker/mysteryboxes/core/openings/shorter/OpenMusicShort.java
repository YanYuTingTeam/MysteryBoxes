package me.xericker.mysteryboxes.core.openings.shorter;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

public class OpenMusicShort extends BukkitRunnable {
   private final Location musicLoc;
   private int noteValue;
   private float notePitch;

   public OpenMusicShort(Location musicLocation) {
      this.musicLoc = musicLocation;
   }

   public void run() {
      World world = this.musicLoc.getWorld();
      this.noteValue++;
      if (this.noteValue == 1) {
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_BASS, 1.0F, 0.5F + this.notePitch);
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_XYLOPHONE, 1.0F, 2.0F);
      } else if (this.noteValue == 2) {
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_BASS, 1.0F, 0.5F + this.notePitch);
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_XYLOPHONE, 1.0F, 2.0F);
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_HAT, 1.0F, 2.0F);
      } else if (this.noteValue == 3) {
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_BASS, 1.0F, 0.75F + this.notePitch);
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_XYLOPHONE, 1.0F, 2.0F);
      } else if (this.noteValue == 4) {
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_BASS, 1.0F, 0.75F + this.notePitch);
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_XYLOPHONE, 1.0F, 2.0F);
         world.playSound(this.musicLoc, Sound.BLOCK_NOTE_HAT, 1.0F, 2.0F);
         this.noteValue = 0;
         this.notePitch = (float)(this.notePitch + 0.125);
      }
   }
}
