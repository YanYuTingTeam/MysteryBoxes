package me.xericker.mysteryboxes.core.boxes.manager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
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

   @Test public void dividesQualityAcrossCategoriesAndExpandsIdsSeparatelyFromNames() throws Exception {
      YamlConfiguration yaml = resource("loots/cosmetics");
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
      assertEquals(30, donut.getLootSettings().lootChance, .00001);
      assertEquals("§r帽子-§a巧克力甜甜圈(普通)", donut.getLootSettings().lootName);
      assertEquals(Collections.singletonList("lp user {PLAYER} permission set gadgetsmenu.hats.chocolate_donut true"), donut.getCommandSettings().commands);
      assertFalse(donut.getCommandSettings().executeAsPlayer);
      assertFalse(donut.getConfigFile().getBoolean(donut.getSettingsPath() + "one-time-loot"));
      assertTrue(donut.getSoundSettings().enabled);
   }

   @Test public void rollsLevelThenUniformItemEvenAcrossCategories() throws Exception {
      YamlConfiguration yaml = resource("loots/cosmetics");
      yaml.set("pets.other.name", "Other");
      yaml.set("pets.other.level", 0);
      double[] rolls = {0.0, .59, .60, .85, .95};
      int[] picks = {0, 1, 0, 0, 0};
      int[] expectedSizes = {2, 2, 1, 1, 1};
      java.util.Random scripted = new java.util.Random() {
         int turn;
         boolean selectedTier;
         public double nextDouble() {
            assertFalse(selectedTier);
            selectedTier = true;
            return rolls[turn];
         }
         public int nextInt(int size) {
            assertTrue(selectedTier);
            selectedTier = false;
            assertEquals(expectedSizes[turn], size);
            return picks[turn++];
         }
      };
      java.util.function.Supplier<BoxLoot> draw = new LootPool(yaml).bind(resource("common-box"), new java.util.HashMap<>(), scripted);
      for (String id : new String[]{"pets:other", "hats:chocolate_donut", "pets:pig", "pets:wolf", "particles:flame"})
         assertEquals(id, draw.get().getLootId());
   }

   @Test public void requiresExactlyOneHundredPercentIncludingDecimalValues() throws Exception {
      YamlConfiguration yaml = resource("loots/cosmetics");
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
         YamlConfiguration yaml = resource("loots/cosmetics");
         if (path.equals("particles.flame") || path.equals("command")) yaml.set(path, null);
         else yaml.set(path, 99);
         try { new LootPool(yaml); fail(path); } catch (IllegalArgumentException expected) { }
      }
      Box box = new Box("missing", resource("common-box"), Collections.emptyMap(), resource("common-box"));
      assertEquals(Box.BoxStatus.INVALID_LOOT_SETTINGS, box.getBoxStatus());
   }
}
