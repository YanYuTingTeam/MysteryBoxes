package me.xericker.mysteryboxes.core.boxes.manager;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;
import java.util.logging.Logger;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.other.RandomCollection;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

/** A pool is parsed once. Each box supplies its own reveal and duplicate settings. */
final class LootPool {
   private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
   private final List<Tier> tiers = new ArrayList<>();

   private static final class Tier {
      final int level;
      final double probability;
      final List<Entry> entries = new ArrayList<>();
      double totalWeight;
      Tier(String key, double probability) {
         this.probability = probability;
         int numeric;
         try {
            numeric = Integer.parseInt(key);
         } catch (NumberFormatException namedLevel) {
            numeric = -1;
         }
         level = Math.max(-1, numeric);
      }
   }

   private static final class Entry {
      final String id, name, command, permission;
      final double weight;

      Entry(String id, String name, String command, String permission, double weight) {
         this.id = id;
         this.name = name;
         this.command = command;
         this.permission = permission;
         this.weight = weight;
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
         Tier tier = new Tier(level, probability);
         byLevel.put(level, tier);
         tiers.add(tier);
         total = total.add(BigDecimal.valueOf(probability));
      }
      if (total.compareTo(HUNDRED) != 0) throw invalid(levels, "probabilities must sum to 100, got " + total);

      for (String category : categories.getKeys(false)) {
         if (!category.matches("[a-zA-Z0-9_-]+")) throw invalid(categories, "invalid category " + category);
         String categoryName = string(categories, category);
         // The category labels may also include categories without any catalogued rewards yet.
         if (!yaml.contains(category)) continue;
         ConfigurationSection rewards = section(yaml, category);
         for (String id : rewards.getKeys(false)) {
            if (!id.matches("[a-zA-Z0-9_-][a-zA-Z0-9_ &-]*") || !id.equals(id.trim())) {
               throw invalid(rewards, "invalid cosmetic ID " + id);
            }
            ConfigurationSection reward = section(rewards, id);
            String level = reward.getString("level");
            Tier tier = byLevel.get(level);
            if (tier == null) throw invalid(reward, "unknown level " + level);
            ConfigurationSection spec = section(levels, level);
            String display = format.replace("{categoriesname}", categoryName)
                  .replace("{levelcolor}", spec.getString("color")).replace("{levels}", spec.getString("name"))
                  .replace("{loot}", string(reward, "name"));
            double weight = reward.getDouble("probability", reward.contains("probability") ? Double.NaN : 1);
            if (!Double.isFinite(weight) || weight < 0) throw invalid(reward, "probability must be a finite non-negative weight");
            String permission = null;
            if (reward.contains("permission") || command.contains("{permission}")) {
               permission = string(reward, "permission");
               if (!permission.matches("[A-Za-z0-9_-]+(?:[.][A-Za-z0-9_-]+)*")) throw invalid(reward, "invalid permission " + permission);
            }
            String grant = command.replace("{categories}", category).replace("{loot}", id).replace("{player}", "{PLAYER}");
            if (permission != null) grant = grant.replace("{permission}", permission);
            double totalWeight = tier.totalWeight + weight;
            if (!Double.isFinite(totalWeight) || (weight > 0 && totalWeight == tier.totalWeight)) {
               throw invalid(reward, "relative weight is outside the range of the other rewards");
            }
            tier.totalWeight = totalWeight;
            tier.entries.add(new Entry(category + ":" + id, display, grant, permission, weight));
         }
      }
      for (Map.Entry<String, Tier> row : byLevel.entrySet()) {
         if (row.getValue().probability > 0 && row.getValue().totalWeight == 0)
            throw invalid(levels, "no positive-weight rewards for level " + row.getKey());
      }
   }

   Supplier<BoxLoot> bind(FileConfiguration settings, Map<BoxLoot, Float> index, Random random) {
      RandomCollection<Supplier<BoxLoot>> quality = new RandomCollection<>(random);
      for (Tier tier : tiers) {
         RandomCollection<BoxLoot> rewards = new RandomCollection<>(random);
         for (Entry entry : tier.entries) {
            // Individual chance is informational; it is never used to choose the quality.
            float chance = tier.totalWeight == 0 ? 0 : (float)(tier.probability * (entry.weight / tier.totalWeight));
            BoxLoot loot = BoxLoot.fromPool(settings, entry.id, entry.name, chance, entry.command, entry.permission, tier.level);
            if (loot.getLootStatus() != BoxLoot.LootStatus.VALID) throw new IllegalArgumentException("reward-settings: " + loot.getLootStatus());
            index.put(loot, chance);
            rewards.add(entry.weight, loot);
         }
         quality.add(tier.probability, rewards::next);
      }
      return () -> quality.next().get();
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
