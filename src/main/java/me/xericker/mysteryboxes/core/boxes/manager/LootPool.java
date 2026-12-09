package me.xericker.mysteryboxes.core.boxes.manager;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Random;
import java.util.function.Supplier;
import me.xericker.mysteryboxes.other.RandomCollection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/** A pool is parsed once. Each box supplies its own reveal and duplicate settings. */
final class LootPool {
   private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
   private final List<Tier> tiers = new ArrayList<>();

   private static final class Tier {
      final double probability;
      final List<Entry> entries = new ArrayList<>();
      Tier(double probability) { this.probability = probability; }
   }

   private static final class Entry {
      final String id, name, command;
      Entry(String id, String name, String command) {
         this.id = id;
         this.name = name;
         this.command = command;
      }
   }

   static Map<String, LootPool> load(File folder, Logger log) {
      Map<String, LootPool> pools = new HashMap<>();
      File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
      if (files == null) {
         log.warning("Cannot read loot directory: " + folder);
         return pools;
      }
      for (File file : files) {
         try {
            YamlConfiguration yaml = new YamlConfiguration();
            yaml.load(file);
            String name = file.getName();
            pools.put(name.substring(0, name.length() - 4), new LootPool(yaml));
         } catch (IOException | InvalidConfigurationException | IllegalArgumentException ex) {
            log.warning("Invalid loot pool " + file + ": " + ex.getMessage());
         }
      }
      return pools;
   }

   LootPool(ConfigurationSection yaml) {
      ConfigurationSection levels = section(yaml, "levels");
      ConfigurationSection categories = section(yaml, "categories");
      String format = string(yaml, "finalname"), command = string(yaml, "command");
      Map<String, Tier> byLevel = new LinkedHashMap<>();
      BigDecimal total = BigDecimal.ZERO;
      for (String level : levels.getKeys(false)) {
         ConfigurationSection spec = section(levels, level);
         string(spec, "name");
         string(spec, "color");
         double probability = spec.getDouble("probability", Double.NaN);
         if (!(probability >= 0 && probability <= 100)) throw invalid(spec, "probability must be in [0,100]");
         Tier tier = new Tier(probability);
         byLevel.put(level, tier);
         tiers.add(tier);
         total = total.add(BigDecimal.valueOf(probability));
      }
      if (total.compareTo(HUNDRED) != 0) throw invalid(levels, "probabilities must sum to 100, got " + total);

      for (String category : categories.getKeys(false)) {
         checkId(category);
         String categoryName = string(categories, category);
         ConfigurationSection rewards = section(yaml, category);
         for (String id : rewards.getKeys(false)) {
            checkId(id);
            ConfigurationSection reward = section(rewards, id);
            String level = reward.getString("level");
            Tier tier = byLevel.get(level);
            if (tier == null) throw invalid(reward, "unknown level " + level);
            ConfigurationSection spec = section(levels, level);
            String display = format.replace("{categoriesname}", categoryName)
                  .replace("{levelcolor}", spec.getString("color")).replace("{levels}", spec.getString("name"))
                  .replace("{loot}", string(reward, "name"));
            String grant = command.replace("{categories}", category).replace("{loot}", id).replace("{player}", "{PLAYER}");
            tier.entries.add(new Entry(category + ":" + id, display, grant));
         }
      }
      for (Map.Entry<String, Tier> row : byLevel.entrySet()) {
         if (row.getValue().probability > 0 && row.getValue().entries.isEmpty())
            throw invalid(levels, "no rewards for level " + row.getKey());
      }
   }

   Supplier<BoxLoot> bind(FileConfiguration settings, Map<BoxLoot, Float> index, Random random) {
      RandomCollection<List<BoxLoot>> quality = new RandomCollection<>(random);
      for (Tier tier : tiers) {
         List<BoxLoot> rewards = new ArrayList<>();
         for (Entry entry : tier.entries) {
            // Individual chance is informational; it is never used to choose the quality.
            float chance = (float)(tier.probability / tier.entries.size());
            BoxLoot loot = BoxLoot.fromPool(settings, entry.id, entry.name, chance, entry.command);
            if (loot.getLootStatus() != BoxLoot.LootStatus.VALID) throw new IllegalArgumentException("reward-settings: " + loot.getLootStatus());
            index.put(loot, chance);
            rewards.add(loot);
         }
         quality.add(tier.probability, rewards);
      }
      return () -> {
         List<BoxLoot> rewards = quality.next();
         return rewards.get(random.nextInt(rewards.size()));
      };
   }

   private static void checkId(String id) {
      if (!id.matches("[a-zA-Z0-9_-]+")) throw new IllegalArgumentException("Invalid category or cosmetic ID: " + id);
   }

   private static IllegalArgumentException invalid(ConfigurationSection parent, String message) {
      return new IllegalArgumentException(parent.getCurrentPath() + ": " + message);
   }

   private static ConfigurationSection section(ConfigurationSection parent, String key) {
      ConfigurationSection value = parent.getConfigurationSection(key);
      if (value == null) throw invalid(parent, "missing section " + key);
      return value;
   }

   private static String string(ConfigurationSection parent, String key) {
      if (!parent.isString(key) || parent.getString(key).trim().isEmpty()) throw invalid(parent, "expected text for " + key);
      return parent.getString(key);
   }
}
