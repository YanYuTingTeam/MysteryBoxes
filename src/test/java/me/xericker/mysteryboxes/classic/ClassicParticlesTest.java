package me.xericker.mysteryboxes.classic;

import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassicParticlesTest {
   private final List<Packet> packets = new ArrayList<>();
   private final World.Spigot spigot = new World.Spigot() {
      @Override public void playEffect(Location location, Effect effect, int id, int data, float x, float y, float z,
            float speed, int count, int radius) {
         packets.add(new Packet(location.clone(), effect, x, y, z, speed, count));
      }
   };
   private final World world = (World) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{World.class},
         (proxy, method, args) -> {
            if (method.getName().equals("spigot")) return spigot;
            throw new AssertionError(method.getName());
         });

   @Test public void straightLinksFollowEveryConfiguredHelmetAtDifferentTicks() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("orbit.count", 8);
      config.set("particles.links.points-per-line", 11);
      OpeningSequence sequence = new OpeningSequence(config);
      for (int tick : new int[]{0, 20, 54}) {
         Location gift = new Location(world, -3.5, 66.25 + sequence.giftHeight(tick), 7.5);
         for (int chest = 0; chest < sequence.orbitCount; chest++) {
            double angle = sequence.orbitAngle(tick, chest);
            Location end = new Location(world, -3.5 + 1.8 * Math.cos(angle), 66.85, 7.5 + 1.8 * Math.sin(angle));
            sequence.linkParticles(tick, gift, end);
            assertEquals(11, packets.size());
            for (int i = 0; i <= 10; i++) {
               Packet sample = packets.get(i);
               double fraction = i / 10.0;
               assertEquals(gift.getX() + (end.getX() - gift.getX()) * fraction, sample.at.getX(), 1e-9);
               assertEquals(gift.getY() + (end.getY() - gift.getY()) * fraction, sample.at.getY(), 1e-9);
               assertEquals(gift.getZ() + (end.getZ() - gift.getZ()) * fraction, sample.at.getZ(), 1e-9);
               assertEquals(Effect.COLOURED_DUST, sample.effect);
               assertEquals(0, sample.count);
               assertEquals(fraction >= 0.72, sample.x > sample.z);
            }
            packets.clear();
         }
      }
   }

   @Test public void glyphsApproachTheGiftOnlyInTheFinalSecond() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("particles.rise-interval-ticks", 7); // Doesn't quantize the rune cue.
      for (int burst : new int[]{120, 87, 12}) {
         config.set("timing.burst-tick", burst);
         OpeningSequence sequence = new OpeningSequence(config);
         Location origin = new Location(world, 1, 70, 4);
         Location target = origin.clone().add(0, sequence.giftHeight(burst), 0);
         int lead = Math.min(20, burst);
         for (int tick = 0; tick < burst; tick++) {
            packets.clear();
            sequence.risingParticles(origin, tick);
            int glyphs = 0;
            for (Packet p : packets) {
               if (p.effect != Effect.FLYING_GLYPH) continue;
               glyphs++;
               assertEquals(0, p.count);
               assertEquals(1, p.speed, 0);
               Location start = p.at.clone().add(p.x, p.y, p.z);
               assertTrue(start.distance(target) > 0.8 * lead / 20);
               for (int life = 30; life <= 39; life++) {
                  double f = lead / (double)life;
                  Location end = start.clone().subtract(f*p.x, f*p.y + 1.2*Math.pow(f, 4), f*p.z);
                  assertTrue(end.distance(target) < 0.26);
               }
            }
            assertEquals(tick == burst - lead ? 20 : 0, glyphs);
         }
      }
      config.set("particles.runes-enabled", false);
      packets.clear();
      new OpeningSequence(config).risingParticles(new Location(world, 0, 70, 0), 0);
      assertFalse(packets.stream().anyMatch(p -> p.effect == Effect.FLYING_GLYPH));
   }

   @Test public void lavaExpandsFromOneGiftWithTheConfiguredTotal() {
      OpeningSequence sequence = new OpeningSequence(new YamlConfiguration());
      Location center = new Location(world, 1, 75, 4);
      int total = 0;
      for (int age = -1; age <= 4; age++) {
         sequence.lavaBurst(center, age);
         assertEquals(age < 0 || age == 4 ? 0 : age == 0 ? 1 : 5, packets.size());
         for (Packet packet : packets) {
            assertEquals(Effect.LAVA_POP, packet.effect);
            assertEquals(age * 0.20, Math.hypot(packet.at.getX()-1, packet.at.getZ()-4), 1e-6);
            assertTrue(Math.abs(packet.at.getY()-75) <= age * 0.14 + 1e-6);
            assertEquals(0, packet.x, 0);
            assertEquals(0, packet.y, 0);
            assertEquals(0, packet.z, 0);
            total += packet.count;
         }
         packets.clear();
      }
      assertEquals(20, total);
   }

   @Test public void previousConfigSwitchesSurviveNewPackagedDefaults() throws Exception {
      YamlConfiguration old = new YamlConfiguration();
      try (InputStreamReader input = new InputStreamReader(getClass().getResourceAsStream("/classic-341.yml"), StandardCharsets.UTF_8)) {
         old.setDefaults(YamlConfiguration.loadConfiguration(input));
      }
      old.set("animation.particles.helix.enabled", false);
      old.set("animation.particles.flame.enabled", false);
      OpeningSequence sequence = new OpeningSequence(old.getConfigurationSection("animation"));
      Location center = new Location(world, 0, 70, 0);
      sequence.linkParticles(0, center, center.clone().add(1, -1, 0));
      sequence.lavaBurst(center, 0);
      assertTrue(packets.isEmpty());

      old.set("animation.particles.links.enabled", true);
      old.set("animation.particles.lava.enabled", true);
      sequence = new OpeningSequence(old.getConfigurationSection("animation"));
      sequence.linkParticles(0, center, center.clone().add(1, -1, 0));
      assertEquals(12, packets.size());
      packets.clear();
      sequence.lavaBurst(center, 0);
      assertEquals(Effect.LAVA_POP, packets.get(0).effect);
   }

   @Test public void legacyLavaDensityIsPreservedAcrossFourFrames() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("orbit.count", 7);
      Location gift = new Location(world, 0, 70, 0);
      new OpeningSequence(config).lavaBurst(gift, 0);
      assertEquals(8, packets.get(0).count);
      config.set("particles.flame.points", 24);
      new OpeningSequence(config).lavaBurst(gift, 0);
      assertEquals(6, packets.get(1).count);
   }

   private static class Packet {
      final Location at;
      final Effect effect;
      final float x, y, z, speed;
      final int count;

      Packet(Location at, Effect effect, float x, float y, float z, float speed, int count) {
         this.at = at;
         this.effect = effect;
         this.x = x;
         this.y = y;
         this.z = z;
         this.speed = speed;
         this.count = count;
      }
   }
}
