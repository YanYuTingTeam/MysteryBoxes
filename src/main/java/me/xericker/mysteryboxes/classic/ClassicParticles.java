package me.xericker.mysteryboxes.classic;

import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

final class ClassicParticles {
   private final int riseInterval;
   private final boolean helix;
   private final double helixRadius;
   private final int helixPoints;
   private final boolean runes;
   private final boolean portal;
   private final boolean flame;
   private final int flameDuration;
   private final int flamePoints;

   ClassicParticles(ConfigurationSection config) {
      riseInterval = OpeningSequence.integer(config, "particles.rise-interval-ticks", 2, 1, 20);
      helix = config.getBoolean("particles.helix.enabled", true);
      helixRadius = OpeningSequence.decimal(config, "particles.helix.radius", 0.35, 0.05, 4);
      helixPoints = OpeningSequence.integer(config, "particles.helix.points-per-strand", 5, 1, 24);
      runes = config.getBoolean("particles.runes-enabled", true);
      portal = config.getBoolean("particles.portal-enabled", true);
      flame = config.getBoolean("particles.flame.enabled", true);
      flameDuration = OpeningSequence.integer(config, "particles.flame.duration-ticks", 10, 1, 40);
      flamePoints = OpeningSequence.integer(config, "particles.flame.points", 20, 1, 64);
   }

   void rise(Location origin, int tick, double start, double top, double base) {
      if (tick % riseInterval != 0) return;
      if (helix) {
         for (int i = 1; i <= helixPoints; i++) {
            double y = start + (top - start) * i / helixPoints;
            double angle = tick * 0.18 - (y - start) * Math.PI * 2;
            double x = helixRadius * Math.cos(angle);
            double z = helixRadius * Math.sin(angle);
            emit(origin.clone().add(x, y, z), Effect.COLOURED_DUST, 1, 0.04F, 0.05F, 1, 0);
            // With legacy REDSTONE a red offset of exactly zero means vanilla red.
            emit(origin.clone().add(-x, y, -z), Effect.COLOURED_DUST, 0.001F, 0.12F, 1, 1, 0);
         }
      }
      if (runes) emit(origin.clone().add(0, top, 0), Effect.FLYING_GLYPH, 0.25F, 0.2F, 0.25F, 0.55F, 2);
      if (portal && tick % (3 * riseInterval) == 0) {
         emit(origin.clone().add(0, base, 0), Effect.PORTAL, 0.36F, 0.15F, 0.36F, 0.12F, 2);
      }
   }

   void burst(Location origin, int age, double base, double top) {
      if (!flame || age < 0 || age >= flameDuration || age % 2 != 0) return;
      double progress = age / (double) flameDuration;
      for (int i = 0; i < flamePoints; i++) {
         // Distribute the flames around the column, then carry them outward and down.
         double band = (i + 0.5) / flamePoints;
         double angle = i * Math.PI * (3 - Math.sqrt(5));
         double x = Math.cos(angle);
         double z = Math.sin(angle);
         double radius = 0.18 + Math.sin(Math.PI * band) * (0.25 + progress);
         double y = base + (top - base) * band - 0.55 * progress * progress;
         Location position = origin.clone().add(x * radius, y, z * radius);
         emit(position, Effect.FLAME, (float) x, (float) -progress, (float) z, 0.08F, 0);
      }
   }

   // Spigot's directional particle API is available on both 1.8 and 1.12.
   @SuppressWarnings("deprecation")
   static void emit(Location location, Effect effect, float x, float y, float z, float speed, int count) {
      location.getWorld().spigot().playEffect(location, effect, 0, 0, x, y, z, speed, count, 32);
   }
}
