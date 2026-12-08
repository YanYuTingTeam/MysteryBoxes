package me.xericker.mysteryboxes.classic;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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

   @Test public void customRewardFileSurvivesMigrationExactly() throws Exception {
      Path root = folder.newFolder().toPath();
      Path path = Files.createDirectories(root.resolve("mystery-boxes")).resolve("common-box.yml");
      byte[] custom = "# Customized\nloot-settings:\n  hats:\n    one-time-loot: true\n".getBytes(StandardCharsets.UTF_8);
      Files.write(path, custom);
      LegacyDefaults.migrate(root, Logger.getAnonymousLogger());
      assertArrayEquals(custom, Files.readAllBytes(path));
   }
}
