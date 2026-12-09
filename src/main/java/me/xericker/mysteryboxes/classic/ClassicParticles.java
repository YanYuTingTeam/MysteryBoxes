package me.xericker.mysteryboxes.classic;

import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

final class ClassicParticles {
   private final int riseInterval;
   private final boolean links;
   private final int linkPoints;
   private final Color linkColor;
   private final Color tipColor;
   private final double tipStart;
   private final boolean runes;
   private final boolean portal;
   private final boolean lava;
   private final int lavaCount;
   private final float horizontalSpread;
   private final float verticalSpread;

   ClassicParticles(ConfigurationSection config, int orbitCount) {
      riseInterval = OpeningSequence.integer(config, "particles.rise-interval-ticks", 2, 1, 20);
      // Retain explicit switches from classic-341 files installed before links and lava.
      links = config.getBoolean("particles.links.enabled", config.getBoolean("particles.helix.enabled", true));
      linkPoints = OpeningSequence.integer(config, "particles.links.points-per-line", 12, 2, 32);
      linkColor = Color.fromRGB(OpeningSequence.integer(config, "particles.links.color", 0x6453D2, 0, 0xFFFFFF));
      tipColor = Color.fromRGB(OpeningSequence.integer(config, "particles.links.tip-color", 0xFF477A, 0, 0xFFFFFF));
      tipStart = OpeningSequence.decimal(config, "particles.links.tip-start", 0.72, 0, 1);
      runes = config.getBoolean("particles.runes-enabled", true);
      portal = config.getBoolean("particles.portal-enabled", true);
      lava = config.getBoolean("particles.lava.enabled", config.getBoolean("particles.flame.enabled", true));
      int sites = orbitCount + 1;
      int oldCount = OpeningSequence.integer(config, "particles.flame.points", 4 * sites, 1, 64);
      lavaCount = OpeningSequence.integer(config, "particles.lava.count-per-box", (oldCount + sites - 1) / sites, 1, 32);
      horizontalSpread = (float) OpeningSequence.decimal(config, "particles.lava.horizontal-spread", 0.20, 0, 2);
      verticalSpread = (float) OpeningSequence.decimal(config, "particles.lava.vertical-spread", 0.14, 0, 2);
   }

   void rise(Location origin, int tick, double top, double base) {
      if (tick % riseInterval != 0) return;
      if (runes) emit(origin.clone().add(0, top, 0), Effect.FLYING_GLYPH, 0.25F, 0.2F, 0.25F, 0.55F, 2);
      if (portal && tick % (3 * riseInterval) == 0) {
         emit(origin.clone().add(0, base, 0), Effect.PORTAL, 0.36F, 0.15F, 0.36F, 0.12F, 2);
      }
   }

   void link(int tick, Location gift, Location satellite) {
      if (!links || tick % riseInterval != 0) return;
      double dx = satellite.getX() - gift.getX();
      double dy = satellite.getY() - gift.getY();
      double dz = satellite.getZ() - gift.getZ();
      for (int i = 0; i < linkPoints; i++) {
         double fraction = i / (double) (linkPoints - 1);
         Location point = gift.clone().add(dx * fraction, dy * fraction, dz * fraction);
         Color color = fraction < tipStart ? linkColor : tipColor;
         // Zero-count legacy dust encodes RGB as offsets; zero red means vanilla red.
         emit(point, Effect.COLOURED_DUST, Math.max(0.001F, color.getRed() / 255F),
               color.getGreen() / 255F, color.getBlue() / 255F, 1, 0);
      }
   }

   void lavaBurst(Location center) {
      // A single packet samples this cloud locally. Native lava supplies lift, smoke and gravity.
      if (lava) emit(center, Effect.LAVA_POP, horizontalSpread, verticalSpread, horizontalSpread, 0, lavaCount);
   }

   // Spigot's directional particle API is available on both 1.8 and 1.12.
   @SuppressWarnings("deprecation")
   static void emit(Location location, Effect effect, float x, float y, float z, float speed, int count) {
      location.getWorld().spigot().playEffect(location, effect, 0, 0, x, y, z, speed, count, 32);
   }
}
