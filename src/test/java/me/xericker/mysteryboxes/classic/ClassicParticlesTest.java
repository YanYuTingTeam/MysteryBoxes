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
         packets.add(new Packet(location.clone(), effect, x, y, z, count));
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

   @Test public void eachBurstSourceGetsOneNativeLavaCloudWithConfiguredScatter() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("particles.lava.count-per-box", 7);
      config.set("particles.lava.horizontal-spread", 0.36);
      config.set("particles.lava.vertical-spread", 0.19);
      OpeningSequence sequence = new OpeningSequence(config);
      Location center = new Location(world, 1, 75, 4);
      sequence.lavaBurst(center);
      assertEquals(1, packets.size());
      Packet packet = packets.get(0);
      assertEquals(Effect.LAVA_POP, packet.effect);
      assertEquals(center.toVector(), packet.at.toVector());
      assertEquals(7, packet.count);
      assertEquals(0.36F, packet.x, 1e-6);
      assertEquals(0.19F, packet.y, 1e-6);
      assertEquals(packet.x, packet.z, 0);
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
      sequence.lavaBurst(center);
      assertTrue(packets.isEmpty());

      old.set("animation.particles.links.enabled", true);
      old.set("animation.particles.lava.enabled", true);
      sequence = new OpeningSequence(old.getConfigurationSection("animation"));
      sequence.linkParticles(0, center, center.clone().add(1, -1, 0));
      assertEquals(12, packets.size());
      packets.clear();
      sequence.lavaBurst(center);
      assertEquals(Effect.LAVA_POP, packets.get(0).effect);
   }

   @Test public void legacyLavaTotalIsSharedByTheGiftAndAllConfiguredOrbiters() {
      YamlConfiguration config = new YamlConfiguration();
      config.set("orbit.count", 7);
      Location gift = new Location(world, 0, 70, 0);
      new OpeningSequence(config).lavaBurst(gift);
      assertEquals(4, packets.get(0).count);
      config.set("particles.flame.points", 24);
      new OpeningSequence(config).lavaBurst(gift);
      assertEquals(3, packets.get(1).count);
   }

   private static class Packet {
      final Location at;
      final Effect effect;
      final float x, y, z;
      final int count;

      Packet(Location at, Effect effect, float x, float y, float z, int count) {
         this.at = at;
         this.effect = effect;
         this.x = x;
         this.y = y;
         this.z = z;
         this.count = count;
      }
   }
}
