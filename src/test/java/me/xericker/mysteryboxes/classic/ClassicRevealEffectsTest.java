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
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassicRevealEffectsTest {
   @Test public void particleFireworkShowsInitialAndFadeColorsWithoutARealRocketOrSound() {
      YamlConfiguration config = commonBox();
      config.set("loot-settings.mysteryloot.firework-settings.fireworks", Arrays.asList("BALL;false;false;0;RED;BLUE"));
      FireworkObject firework = new BoxLoot(config, "mysteryloot").getFireworkSettings().fireworks.get(0);
      List<Float> red = new ArrayList<>(), blue = new ArrayList<>();
      List<Effect> effects = new ArrayList<>();
      World.Spigot particles = new World.Spigot() {
         @Override public void playEffect(Location location, Effect effect, int id, int data, float x, float y, float z,
               float speed, int count, int radius) {
            effects.add(effect);
            if (effect == Effect.COLOURED_DUST) { red.add(x); blue.add(z); }
         }
      };
      World world = (World) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{World.class},
            (proxy, method, args) -> {
               if (method.getName().equals("spigot")) return particles;
               throw new AssertionError("Unexpected world call: " + method.getName());
            });
      Location center = new Location(world, 0, 70, 0);
      SilentFirework.display(center, firework, false, 8, 1);
      SilentFirework.display(center, firework, true, 8, 1);
      assertTrue(effects.contains(Effect.FIREWORKS_SPARK));
      assertEquals(16, red.size());
      assertEquals(1F, red.get(0), 0);
      assertEquals(0F, blue.get(0), 0);
      assertEquals(0F, red.get(8), 0.001F);
      assertEquals(1F, blue.get(8), 0);
   }

   @Test public void rewardKeepsConfiguredNonBlastSoundAndHonorsDisabledFireworks() {
      YamlConfiguration config = commonBox();
      String path = "loot-settings.mysteryloot.";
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
      effects.play(center, new Box("common-box", config), new BoxLoot(config, "mysteryloot"), player);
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

   private YamlConfiguration commonBox() {
      return YamlConfiguration.loadConfiguration(new InputStreamReader(getClass().getResourceAsStream("/common-box.yml"),
            StandardCharsets.UTF_8));
   }
}
