package me.xericker.mysteryboxes.core.boxes.manager.data.lootreveals;

import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.Main;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.configuration.MemoryConfiguration;
import org.bukkit.configuration.file.FileConfiguration;

public class LootRevealTextHologram {
   private Box.LootRevealStatus lootRevealStatus;
   private boolean enabled;
   private String particleText;
   private Particle particleType;
   private double heightOffset;

   public LootRevealTextHologram(FileConfiguration boxFile) {
      try {
         String path = "loot-reveal-settings.text-hologram.";
         this.enabled = boxFile.getBoolean(path + "enabled");
         this.heightOffset = boxFile.getDouble(path + "height-offset");
         this.particleText = boxFile.getString(path + "particle-text");
         this.particleType = Particle.valueOf(boxFile.getString(path + "particle-type"));
         this.lootRevealStatus = Box.LootRevealStatus.VALID;
      } catch (Exception var3) {
         this.lootRevealStatus = Box.LootRevealStatus.INVALID;
      }
   }

   public void display(Location origin) {
      Location location = origin.clone().add(0, this.heightOffset, 0);
      location.setDirection(location.getDirection().multiply(-1));
      MemoryConfiguration parameters = new MemoryConfiguration();
      parameters.set("text", this.particleText);
      parameters.set("font", "SansSerif-ITALIC-20");
      parameters.set("particle", this.particleType.name());
      parameters.set("type", "INSTANT");
      Main.getEffectManager().start("Text", parameters, location);
   }

   public Box.LootRevealStatus getLootRevealStatus() {
      return this.lootRevealStatus;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public Particle getParticleType() {
      return this.particleType;
   }

   public String getParticleText() {
      return this.particleText;
   }

   public double getHeightOffset() {
      return this.heightOffset;
   }
}
