package me.xericker.mysteryboxes.classic;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.UUID;
import java.util.logging.Logger;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.config.LegacyDefaults;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import static org.junit.Assert.*;

public class ClassicRegressionTest {
   @Rule public TemporaryFolder folder = new TemporaryFolder();

   @Test public void batchUsesBalanceWithoutBuyingUpgrades() {
      assertEquals(0, ClassicMenus.batchSize(0, false));
      assertEquals(2, ClassicMenus.batchSize(2, false));
      assertEquals(5, ClassicMenus.batchSize(8, false));
      assertEquals(5, ClassicMenus.batchSize(0, true));
   }

   @Test public void boxesKeepIndependentConfiguration() {
      YamlConfiguration common = new YamlConfiguration(), rare = new YamlConfiguration();
      common.set("box-settings.box-enabled", false);
      rare.set("box-settings.box-enabled", false);
      Box one = new Box("one", common), two = new Box("two", rare);
      assertSame(common, one.getConfigFile());
      assertSame(rare, two.getConfigFile());
   }

   @Test public void receiptUsesPlayerBoxAndLootIds() {
      UUID player = UUID.randomUUID();
      UUID receipt = ClassicRewards.firstReceipt(player, "box", "loot");
      assertEquals(receipt, ClassicRewards.firstReceipt(player, "box", "loot"));
      assertNotEquals(receipt, ClassicRewards.firstReceipt(player, "other", "loot"));
      assertNotEquals(receipt, ClassicRewards.firstReceipt(player, "box", "other"));
      assertNotEquals(receipt, ClassicRewards.firstReceipt(UUID.randomUUID(), "box", "loot"));
   }

   private static YamlConfiguration resource(String name) throws Exception {
      try (InputStreamReader reader = new InputStreamReader(ClassicRegressionTest.class.getResourceAsStream("/" + name), StandardCharsets.UTF_8)) {
         return YamlConfiguration.loadConfiguration(reader);
      }
   }

   @Test public void defaultsHaveNoStatusHintsInBoxesOrClassicMenu() throws Exception {
      for (String name : Arrays.asList("common-box", "rare-box", "epic-box", "crafted-box")) {
         YamlConfiguration config = resource(name + ".yml");
         assertFalse(config.contains("icon-settings.open-try-results"));
         assertFalse(config.contains("icon-settings.craft-try-results"));
         assertFalse(config.saveToString().contains("{TRY_RESULT}"));
      }
      assertFalse(resource("menu-craft-boxes.yml").saveToString().contains("{TRY_RESULT}"));
      YamlConfiguration classic = resource("classic-341.yml");
      for (String key : Arrays.asList("text.status", "text.click-open", "text.click-craft")) assertFalse(classic.contains(key));
   }

   @Test public void oldIconTokensDisappearWithoutRemovingAdjacentTextOrIntentionalBlankLines() throws Exception {
      YamlConfiguration config = resource("common-box.yml");
      config.set("icon-settings.icon-name", "&bBox{TRY_RESULT}");
      config.set("icon-settings.icon-lore", Arrays.asList("&7{TRY_RESULT}", "", "keep{TRY_RESULT}", "{BOX_DESCRIPTION}"));
      config.set("box-settings.box-description", Arrays.asList("{TRY_RESULT}", "description"));
      Box box = new Box("test", config);
      assertEquals("§bBox", box.getIconSettings().iconName);
      assertEquals(Arrays.asList("", "keep", "{BOX_DESCRIPTION}"), box.getIconSettings().iconLore);
      assertEquals(Arrays.asList("description"), box.getBoxSettings().boxDescription);
   }

   @Test public void customRewardFileSurvivesMigrationExactly() throws Exception {
      Path root = folder.newFolder().toPath();
      Path path = Files.createDirectories(root.resolve("mystery-boxes")).resolve("common-box.yml");
      byte[] custom = "# Customized\nloot-settings:\n  hats:\n    one-time-loot: true\n".getBytes(StandardCharsets.UTF_8);
      Files.write(path, custom);
      LegacyDefaults.migrate(root, Logger.getAnonymousLogger());
      assertArrayEquals(custom, Files.readAllBytes(path));
   }

   @Test public void replacesOnlyStockCosmeticsAndKeepsTheOriginal() throws Exception {
      Path root = folder.newFolder().toPath();
      Path pool = Files.createDirectories(root.resolve("loots")).resolve("cosmetics.yml");
      try (java.io.InputStream in = getClass().getResourceAsStream("/legacy-cosmetics.yml")) {
         Files.copy(in, pool);
      }
      byte[] original = Files.readAllBytes(pool);
      Path backup = root.resolve("legacy-backup/loots/cosmetics.yml");
      LegacyDefaults.migrate(root, Logger.getAnonymousLogger());
      assertArrayEquals(original, Files.readAllBytes(backup));
      assertEquals(resource("loots/cosmetics.yml").saveToString(), YamlConfiguration.loadConfiguration(pool.toFile()).saveToString());

      byte[] custom = "# Custom pool\ncommand: 'say test'\n".getBytes(StandardCharsets.UTF_8);
      Files.write(pool, custom);
      LegacyDefaults.migrate(root, Logger.getAnonymousLogger());
      assertArrayEquals(custom, Files.readAllBytes(pool));
      assertArrayEquals(original, Files.readAllBytes(backup));
   }
}
