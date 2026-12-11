package me.xericker.mysteryboxes.core.boxes.manager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;

public class LootPoolTest {
   private YamlConfiguration resource(String name) throws Exception {
      try (InputStreamReader reader = new InputStreamReader(getClass().getResourceAsStream("/" + name + ".yml"), StandardCharsets.UTF_8)) {
         return YamlConfiguration.loadConfiguration(reader);
      }
   }

   // Exercise configuration shipped before explicit item weights and permission nodes.
   private YamlConfiguration legacyPool() throws Exception {
      return resource("legacy-cosmetics");
   }

   @Test public void dividesQualityAcrossCategoriesAndExpandsIdsSeparatelyFromNames() throws Exception {
      YamlConfiguration yaml = legacyPool();
      yaml.set("pets.chocolate_donut.name", "Same ID, different category");
      yaml.set("pets.chocolate_donut.level", 0);
      LootPool pool = new LootPool(yaml);
      YamlConfiguration defaults = resource("common-box");
      YamlConfiguration custom = resource("rare-box");
      custom.set("reward-settings", null);
      custom.set("reward-settings.one-time-loot", false);
      Box box = new Box("rare", custom, Collections.singletonMap("cosmetics", pool), defaults);
      assertEquals(Box.BoxStatus.ENABLED, box.getBoxStatus());
      assertEquals(5, box.getBoxLoots().size());
      BoxLoot donut = box.getBoxLoots().keySet().stream().filter(l -> l.getLootId().equals("hats:chocolate_donut")).findFirst().get();
      assertEquals(0, donut.getLevel());
      assertEquals(30, donut.getLootSettings().lootChance, .00001);
      assertEquals("§r帽子-§a巧克力甜甜圈(普通)", donut.getLootSettings().lootName);
      assertEquals(Collections.singletonList("lp user {PLAYER} permission set gadgetsmenu.hats.chocolate_donut true"), donut.getCommandSettings().commands);
      assertFalse(donut.getCommandSettings().executeAsPlayer);
      assertFalse(donut.getConfigFile().getBoolean(donut.getSettingsPath() + "one-time-loot"));
      assertTrue(donut.getSoundSettings().enabled);
   }

   @Test public void rollsLevelThenUniformItemEvenAcrossCategories() throws Exception {
      YamlConfiguration yaml = legacyPool();
      yaml.set("pets.other.name", "Other");
      yaml.set("pets.other.level", 0);
      Random scripted = rolls(0.0, 0, .59, .5, .60, 0, .85, 0, .95, 0);
      java.util.function.Supplier<BoxLoot> draw = new LootPool(yaml).bind(resource("common-box"), new java.util.HashMap<>(), scripted);
      for (String id : new String[]{"pets:other", "hats:chocolate_donut", "pets:pig", "pets:wolf", "particles:flame"})
         assertEquals(id, draw.get().getLootId());
   }

   @Test public void requiresExactlyOneHundredPercentIncludingDecimalValues() throws Exception {
      YamlConfiguration yaml = legacyPool();
      yaml.set("levels.0.probability", 59.9);
      yaml.set("levels.1.probability", 25.1);
      new LootPool(yaml);
      yaml.set("levels.1.probability", 25.1000001);
      try { new LootPool(yaml); fail("sum exceeds 100"); } catch (IllegalArgumentException expected) {
         assertTrue(expected.getMessage().contains("sum to 100"));
      }
   }

   @Test public void rejectsInvalidPoolRatherThanDrawingFromWrongTier() throws Exception {
      for (String path : new String[]{"levels.0.probability", "pets.wolf.level", "particles.flame", "command"}) {
         YamlConfiguration yaml = legacyPool();
         if (path.equals("particles.flame") || path.equals("command")) yaml.set(path, null);
         else yaml.set(path, 99);
         try { new LootPool(yaml); fail(path); } catch (IllegalArgumentException expected) { }
      }
      Box box = new Box("missing", resource("common-box"), Collections.emptyMap(), resource("common-box"));
      assertEquals(Box.BoxStatus.INVALID_LOOT_SETTINGS, box.getBoxStatus());
   }

   private Random rolls(double... values) {
      return new Random() {
         int i;
         @Override public double nextDouble() { return values[i++]; }
      };
   }

   @Test public void weightsAcrossAllCategoriesAndUsesActualUnlockNode() throws Exception {
      YamlConfiguration yaml = legacyPool();
      yaml.set("command", "lp user {player} permission set {permission} true");
      yaml.set("categories.empty", "空分类");
      yaml.set("pets.Salt & Pepper Rabbit.name", "灰兔");
      yaml.set("pets.Salt & Pepper Rabbit.level", "0");
      yaml.set("pets.Salt & Pepper Rabbit.permission", "gadgetsmenu.pets.saltandpepperrabbit");
      yaml.set("pets.Salt & Pepper Rabbit.probability", 3);
      for (String id : new String[]{"pets.pig", "pets.wolf", "hats.chocolate_donut", "particles.flame"}) {
         yaml.set(id + ".permission", "gadgetsmenu." + id);
      }
      yaml.set("hats.chocolate_donut.probability", 1);
      yaml.set("pets.wolf.probability", 100000);
      LootPool immutablePool = new LootPool(yaml);
      yaml.set("pets.Salt & Pepper Rabbit.probability", 0);
      Map<BoxLoot, Float> chances = new HashMap<>();
      java.util.function.Supplier<BoxLoot> draw = immutablePool.bind(resource("common-box"), chances,
            rolls(.59, .74999, .59, .75, .60, .9999));
      BoxLoot rabbit = draw.get();
      assertEquals("pets:Salt & Pepper Rabbit", rabbit.getLootId());
      assertEquals(0, rabbit.getLevel());
      assertEquals("gadgetsmenu.pets.saltandpepperrabbit", rabbit.getPermission());
      assertEquals(45f, chances.get(rabbit), 0.00001);
      assertEquals("§r宠物-§a灰兔(普通)", rabbit.getLootSettings().lootName);
      assertEquals(Collections.singletonList("lp user {PLAYER} permission set gadgetsmenu.pets.saltandpepperrabbit true"),
            rabbit.getCommandSettings().commands);
      assertEquals("hats:chocolate_donut", draw.get().getLootId());
      assertEquals("pets:pig", draw.get().getLootId());
      assertEquals(100.0, chances.values().stream().mapToDouble(Float::doubleValue).sum(), 0.00001);
   }

   @Test public void rejectsInvalidPermissionsAndWeights() throws Exception {
      for (Object value : new Object[]{-1, Double.NaN, Double.POSITIVE_INFINITY, "", "not numeric", 0}) {
         YamlConfiguration yaml = legacyPool();
         yaml.set("pets.wolf.probability", value);
         try { new LootPool(yaml); fail("weight " + value); } catch (IllegalArgumentException expected) { }
      }
      for (String perm : new String[]{"", "bad permission", "lp.*", "gadgetsmenu..hats"}) {
         YamlConfiguration yaml = legacyPool();
         yaml.set("pets.pig.permission", "gadgetsmenu.hats.rabbit");
         yaml.set("hats.chocolate_donut.permission", perm);
         try { new LootPool(yaml); fail("permission " + perm); } catch (IllegalArgumentException expected) { }
      }
      YamlConfiguration missing = legacyPool();
      missing.set("command", "grant {player} {permission}");
      try { new LootPool(missing); fail("missing permission"); } catch (IllegalArgumentException expected) { }
   }

   @Test public void differentTiersCanGrantTheSamePermission() throws Exception {
      YamlConfiguration yaml = legacyPool();
      String shared = "gadgetsmenu.hats.shared";
      yaml.set("pets.pig.permission", shared);
      yaml.set("hats.chocolate_donut.permission", shared);
      java.util.function.Supplier<BoxLoot> draw = new LootPool(yaml).bind(resource("common-box"), new HashMap<>(),
            rolls(.65, 0, .12, 0));
      BoxLoot rare = draw.get(), common = draw.get();
      assertNotEquals(rare.getLootId(), common.getLootId());
      assertEquals(1, rare.getLevel());
      assertEquals(0, common.getLevel());
      assertEquals(shared, rare.getPermission());
      assertEquals(shared, common.getPermission());
   }

   @Test public void namedTiersAndExistingEntryPointsRemainUngraded() throws Exception {
      YamlConfiguration yaml = legacyPool();
      yaml.createSection("levels.legend", yaml.getConfigurationSection("levels.3").getValues(false));
      yaml.set("levels.3", null);
      yaml.set("particles.flame.level", "legend");
      YamlConfiguration defaults = resource("common-box");
      BoxLoot named = new LootPool(yaml).bind(defaults, new HashMap<>(), rolls(.99, 0)).get();
      assertEquals("particles:flame", named.getLootId());
      assertEquals(-1, named.getLevel());
      assertEquals(-1, new BoxLoot(defaults, "old").getLevel());
      assertEquals(-1, BoxLoot.fromPool(defaults, "old", "Old", 100, "grant").getLevel());
      assertEquals(-1, BoxLoot.fromPool(defaults, "old", "Old", 100, "grant", "test.old").getLevel());
   }

   @Test public void allBundledBoxesUseTheCatalogAndReportActualDrawChances() throws Exception {
      LootPool pool = new LootPool(resource("loots/cosmetics"));
      Map<String, LootPool> catalog = Collections.singletonMap("cosmetics", pool);
      YamlConfiguration defaults = resource("common-box");
      for (String id : new String[]{"common-box", "rare-box", "epic-box", "crafted-box"}) {
         Box box = new Box(id, resource(id), catalog, defaults);
         assertEquals(id + ": " + box.getLootError(), Box.BoxStatus.ENABLED, box.getBoxStatus());
         assertEquals(382, box.getBoxLoots().size());
         Map<String, Float> chances = new HashMap<>();
         Set<String> permissions = new HashSet<>();
         double total = 0, global = 0;
         for (Map.Entry<BoxLoot, Float> row : box.getBoxLoots().entrySet()) {
            BoxLoot loot = row.getKey();
            String permission = loot.getPermission();
            assertNotNull(permission);
            assertTrue("catalog has duplicate unlock " + permission, permissions.add(permission));
            assertEquals(Collections.singletonList("lp user {PLAYER} permission set " + permission + " true"),
                  loot.getCommandSettings().commands);
            assertFalse(loot.getCommandSettings().executeAsPlayer);
            float chance = row.getValue();
            chances.put(permission, chance);
            total += chance;
            if (permission.startsWith("gadgetsmenuaddon.global.")) global += chance;
         }
         assertEquals(100, total, .0001);
         assertTrue(global > 0 && global < 1);
         float legendaryNative = chances.get("gadgetsmenu.pets.pigzombie");
         float hero = chances.get("gadgetsmenuaddon.global.cloak.yxpf");
         float phoenix = chances.get("gadgetsmenuaddon.global.cloak.hfhzy");
         assertTrue(legendaryNative > hero && hero > phoenix && phoenix > 0);
      }
   }
}
