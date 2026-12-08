package me.xericker.mysteryboxes.core.boxes.manager.data;

import org.bukkit.Sound;

public class SoundObject {
   private Sound sound;
   private float volume;
   private float pitch;

   SoundObject(Sound sound, float volume, float pitch) {
      this.sound = sound;
      this.volume = volume;
      this.pitch = pitch;
   }

   public Sound getSound() {
      return this.sound;
   }

   public float getVolume() {
      return this.volume;
   }

   public float getPitch() {
      return this.pitch;
   }
}
