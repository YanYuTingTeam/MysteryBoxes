package me.xericker.mysteryboxes.utils;

import java.util.Collections;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;

public class WorldUtils {
   public static void spawnFirework(Location location, Type type, boolean flicker, boolean trail, int power, Color color, Color fadeColor) {
      spawnFirework(location, type, flicker, trail, power, Collections.singletonList(color), Collections.singletonList(fadeColor));
   }

   public static void spawnFirework(Location location, Type type, boolean flicker, boolean trail, int power, List<Color> colors, List<Color> fadeColors) {
      Firework firework = (Firework)location.getWorld().spawn(location, Firework.class);
      firework.setMetadata(Main.getMetadataValue(), Main.getFixedMetadataValue());
      FireworkMeta fireworkMeta = firework.getFireworkMeta();
      fireworkMeta.addEffect(FireworkEffect.builder().with(type).flicker(flicker).trail(trail).withColor(colors).withFade(fadeColors).build());
      if (power > 0) {
         fireworkMeta.setPower(power);
      }

      firework.setFireworkMeta(fireworkMeta);
      if (power == 0) {
         firework.detonate();
      }
   }

   public static void displayStepSound(Location location, Material material, int amount) {
      displayStepSound(null, location, material, amount);
   }

   public static void displayStepSound(Player player, Location location, Material material, int amount) {
      if (amount <= 0) {
         amount = 1;
      }

      for (int i = 0; i < amount; i++) {
         if (player != null) {
            player.playEffect(location, Effect.STEP_SOUND, material);
         } else {
            location.getWorld().playEffect(location, Effect.STEP_SOUND, material);
         }
      }
   }

   public static void displayParticle(Location location, String value) {
      String[] particleParts = value.split(";");
      Particle particle = Particle.valueOf(particleParts[0]);
      int amount = Integer.parseInt(particleParts[1]);
      float speed = Float.parseFloat(particleParts[2]);
      float xOffset = Float.parseFloat(particleParts[3]);
      float yOffset = Float.parseFloat(particleParts[4]);
      float zOffset = Float.parseFloat(particleParts[5]);
      location.getWorld().spawnParticle(particle, location, amount, xOffset, yOffset, zOffset, speed);
   }
}
