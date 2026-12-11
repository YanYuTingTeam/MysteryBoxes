package me.xericker.mysteryboxes.classic;

import java.io.InputStreamReader;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.boxes.manager.data.FireworkObject;
import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.util.Consumer;
import org.bukkit.util.Vector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassicRevealEffectsTest {
   @Test public void whiteRocketIsConfiguredBeforeSpawnAndDetonatedAtTheGift() {
      List<String> events = new ArrayList<>();
      FireworkMeta meta = stub(FireworkMeta.class, (proxy, method, args) -> {
         switch (method.getName()) {
            case "setPower": assertEquals(0, args[0]); return null;
            case "addEffect":
               FireworkEffect star = (FireworkEffect) args[0];
               assertEquals(FireworkEffect.Type.BALL, star.getType());
               assertEquals(Arrays.asList(Color.WHITE), star.getColors());
               events.add("white star");
               return null;
            default: throw new AssertionError(method.getName());
         }
      });
      MetadataValue marker = stub(MetadataValue.class, (proxy, method, args) -> { throw new AssertionError(); });
      Firework rocket = stub(Firework.class, (proxy, method, args) -> {
         switch (method.getName()) {
            case "getFireworkMeta": return meta;
            case "setFireworkMeta": assertSame(meta, args[0]); events.add("applied"); return null;
            case "setVelocity": assertEquals(new Vector(), args[0]); events.add("stationary"); return null;
            case "setMetadata": assertEquals("box", args[0]); assertSame(marker, args[1]); events.add("tagged"); return null;
            case "detonate": events.add("detonated"); return null;
            default: throw new AssertionError(method.getName());
         }
      });
      Location gift = new Location(null, 12.5, 70.4, -9.5);
      gift.setWorld(stub(World.class, (proxy, method, args) -> {
         assertEquals("spawn", method.getName());
         assertSame(gift, args[0]);
         assertSame(Firework.class, args[1]);
         @SuppressWarnings("unchecked") Consumer<Firework> configure = (Consumer<Firework>) args[2];
         configure.accept(rocket);
         events.add("spawned");
         return rocket;
      }));
      ClassicRevealEffects.detonateWhiteRocket(gift, "box", marker);
      assertEquals(Arrays.asList("white star", "applied", "stationary", "tagged", "spawned", "detonated"), events);
   }

   private static <T> T stub(Class<T> type, java.lang.reflect.InvocationHandler handler) {
      return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
   }

   @Test public void optingIntoPrizeAppearanceShowsConfiguredInitialAndFadeColors() {
      YamlConfiguration config = commonBox();
      config.set("reward-settings.firework-settings.fireworks", Arrays.asList("BALL;false;false;0;RED;BLUE"));
      List<FireworkObject> fireworks = BoxLoot.fromPool(config, "hats:test", "Test", 100, "test").getFireworkSettings().fireworks;
      List<Float> red = new ArrayList<>(), blue = new ArrayList<>();
      List<Effect> effects = new ArrayList<>();
      World.Spigot particles = new World.Spigot() {
         @Override public void playEffect(Location location, Effect effect, int id, int data, float x, float y, float z,
               float speed, int count, int radius) {
            effects.add(effect);
            if (effect == Effect.COLOURED_DUST) { red.add(x); blue.add(z); }
         }
      };
      Location center = new Location(particleWorld(particles), 0, 70, 0);
      YamlConfiguration animation = new YamlConfiguration();
      animation.set("reveal-firework.points", 8);
      SilentFirework renderer = new SilentFirework(animation);
      renderer.display(center, fireworks, 0);
      renderer.display(center, fireworks, renderer.fadeTicks);
      assertTrue(effects.contains(Effect.FIREWORKS_SPARK));
      assertEquals(16, red.size());
      assertEquals(1F, red.get(0), 0);
      assertEquals(0F, blue.get(0), 0);
      assertEquals(0F, red.get(8), 0.001F);
      assertEquals(1F, blue.get(8), 0);
   }

   private World particleWorld(World.Spigot particles) {
      return (World) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{World.class},
            (proxy, method, args) -> {
               if (method.getName().equals("spigot")) return particles;
               throw new AssertionError("Unexpected world call: " + method.getName());
            });
   }

   @Test public void rewardKeepsConfiguredNonBlastSoundAndHonorsDisabledFireworks() {
      YamlConfiguration config = commonBox();
      String path = "reward-settings.";
      config.set(path + "sound-settings.sounds", Arrays.asList("ENTITY_GENERIC_EXPLODE;1;1",
            "ENTITY_FIREWORK_LARGE_BLAST_FAR;1;1", "BLOCK_NOTE_PLING;0.6;1.5"));
      config.set(path + "firework-settings.enabled", false);
      List<Sound> played = new ArrayList<>();
      World world = (World) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{World.class},
            (proxy, method, args) -> {
               if (!method.getName().equals("playSound")) throw new AssertionError(method.getName());
               played.add((Sound) args[1]);
               assertEquals(0.6F, (Float) args[2], 0);
               assertEquals(1.5F, (Float) args[3], 0);
               return null;
            });
      Location center = new Location(world, 0, 70, 0);
      Player player = (Player) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{Player.class},
            (proxy, method, args) -> {
               if (method.getName().equals("getLocation")) return center;
               throw new AssertionError(method.getName());
            });
      ClassicRevealEffects effects = new ClassicRevealEffects();
      effects.play(center, new Box("common-box", config), BoxLoot.fromPool(config, "hats:test", "Test", 100, "test"), player, -1);
      effects.tick();
      assertEquals(Arrays.asList(Sound.BLOCK_NOTE_PLING), played);
      assertFalse(effects.hasPendingEffects());
   }

   @Test public void recognizesLegacyBlastNamesWithoutSuppressingTwinkles() {
      for (String name : Arrays.asList("EXPLODE", "FIREWORK_BLAST", "FIREWORK_BLAST2", "FIREWORK_LARGE_BLAST",
            "FIREWORK_LARGE_BLAST2")) assertTrue(name, ClassicRevealEffects.isBlast(name));
      assertFalse(ClassicRevealEffects.isBlast("FIREWORK_TWINKLE"));
      assertFalse(ClassicRevealEffects.isBlast("ENTITY_FIREWORK_TWINKLE_FAR"));
   }

   @Test public void qualityCuePlaysOnceAtTheGiftAndHonorsTheSoundSwitch() {
      YamlConfiguration config = commonBox();
      config.set("reward-settings.firework-settings.enabled", false);
      List<Sound> played = new ArrayList<>();
      Location center = new Location(null, 0.5, 72.4, 0.5);
      center.setWorld(stub(World.class, (proxy, method, args) -> {
         assertEquals("playSound", method.getName());
         assertEquals(center.toVector(), ((Location) args[0]).toVector());
         played.add((Sound) args[1]);
         return null;
      }));
      Player player = stub(Player.class, (proxy, method, args) -> {
         assertEquals("getLocation", method.getName());
         return center;
      });
      Box box = new Box("common-box", config);
      for (int level : new int[]{0, 1, 2, 3, 4}) {
         Sound expected = level == 0 ? Sound.BLOCK_PORTAL_TRIGGER : Sound.ENTITY_ENDERDRAGON_GROWL;
         config.set("reward-settings.sound-settings.sounds", Arrays.asList(expected.name() + ";1;1", "BLOCK_NOTE_PLING;1;1"));
         for (boolean enabled : new boolean[]{true, false}) {
            config.set("reward-settings.sound-settings.enabled", enabled);
            BoxLoot loot = BoxLoot.fromPool(config, "hats:test", "Test", 100, "test");
            played.clear();
            new ClassicRevealEffects().play(center, box, loot, player, level);
            assertEquals(enabled ? Arrays.asList(expected, Sound.BLOCK_NOTE_PLING) : java.util.Collections.emptyList(), played);
         }
      }
   }

   private YamlConfiguration commonBox() {
      return YamlConfiguration.loadConfiguration(new InputStreamReader(getClass().getResourceAsStream("/common-box.yml"),
            StandardCharsets.UTF_8));
   }
}
