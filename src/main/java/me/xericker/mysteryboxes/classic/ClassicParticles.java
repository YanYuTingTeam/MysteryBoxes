package me.xericker.mysteryboxes.classic;

import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

final class ClassicParticles {
   static final int LAVA_FRAMES = 4;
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
      lavaCount = sites * OpeningSequence.integer(config, "particles.lava.count-per-box", (oldCount + sites - 1) / sites, 1, 32);
      horizontalSpread = (float) OpeningSequence.decimal(config, "particles.lava.horizontal-spread", 0.20, 0, 2);
      verticalSpread = (float) OpeningSequence.decimal(config, "particles.lava.vertical-spread", 0.14, 0, 2);
   }

   void rise(Location origin, int tick, double base) {
      if (portal && tick % (3 * riseInterval) == 0) {
         emit(origin.clone().add(0, base, 0), Effect.PORTAL, 0.36F, 0.15F, 0.36F, 0.12F, 2);
      }
   }

   // A single shell: spawning more particles later would leave glyphs at the rim.
   void gatherRunes(Location target, int lead) {
      if (!runes) return;
      // Native glyph position = anchor + offset*(1-f) - (0,1.2*f^4,0).
      // Aim at the burst using the midpoint of the client-random 30..39 tick lifetime.
      double f = lead / 34.5;
      double drop = 1.2 * Math.pow(f, 4);
      double radius = 1.35 * lead / 20.0;
      int directions = 20;
      for (int i = 0; i < directions; i++) {
         double angle = i * Math.PI * (3 - Math.sqrt(5));
         double h = (2.0 * i + 1) / directions - 1;
         double radial = Math.sqrt(1 - h * h);
         double dx = radius * radial * Math.cos(angle), dy = 0.65 * radius * h;
         double dz = radius * radial * Math.sin(angle);
         float vx = (float)(dx / f), vy = (float)((dy - drop) / f), vz = (float)(dz / f);
         Location anchor = target.clone().add(dx - vx, dy - vy, dz - vz);
         emit(anchor, Effect.FLYING_GLYPH, vx, vy, vz, 1, 0);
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

   void lavaBurst(Location center, int age) {
      if (!lava || age < 0 || age >= LAVA_FRAMES) return;
      int rays = (lavaCount + LAVA_FRAMES - 1) / LAVA_FRAMES;
      int count = lavaCount / LAVA_FRAMES + (age < lavaCount % LAVA_FRAMES ? 1 : 0);
      if (age == 0) {
         emit(center, Effect.LAVA_POP, 0, 0, 0, 0, count);
         return;
      }
      // Legacy clients supply their own lava velocity. Advance the emission points
      // along the same rays each tick instead of sending ignored velocity offsets.
      for (int i = 0; i < count; i++) {
         double angle = 2 * Math.PI * i / rays;
         double dy = verticalSpread * age * Math.cos(2 * angle);
         Location point = center.clone().add(horizontalSpread * age * Math.cos(angle), dy,
               horizontalSpread * age * Math.sin(angle));
         emit(point, Effect.LAVA_POP, 0, 0, 0, 0, 1);
      }
   }

   // Spigot's directional particle API is available on both 1.8 and 1.12.
   @SuppressWarnings("deprecation")
   static void emit(Location location, Effect effect, float x, float y, float z, float speed, int count) {
      location.getWorld().spigot().playEffect(location, effect, 0, 0, x, y, z, speed, count, 32);
   }
}
