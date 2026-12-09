package me.xericker.mysteryboxes.classic;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.boxes.manager.Box;

public final class ClassicSettings {
   private static YamlConfiguration settings;
   private static OpeningSequence sequence;
   private static int fireworkPoints;
   private static double fireworkRadius;
   private static int fireworkFadeTicks;
   private ClassicSettings() {}

   public static void load(Main plugin) throws IOException, InvalidConfigurationException {
      String name = "classic-341.yml";
      File file = new File(plugin.getDataFolder(), name);
      if (!file.exists()) plugin.saveResource(name, false);
      YamlConfiguration loaded = new YamlConfiguration();
      loaded.load(file);
      try (InputStreamReader input = new InputStreamReader(plugin.getResource(name), StandardCharsets.UTF_8)) {
         YamlConfiguration defaults = new YamlConfiguration();
         defaults.load(input);
         loaded.setDefaults(defaults);
      }
      settings = loaded;
      ConfigurationSection animation = loaded.getConfigurationSection("animation");
      if (animation == null) animation = new YamlConfiguration();
      sequence = new OpeningSequence(animation);
      fireworkPoints = OpeningSequence.integer(animation, "reveal-firework.points", 24, 8, 64);
      fireworkRadius = OpeningSequence.decimal(animation, "reveal-firework.radius", 0.8, 0.1, 3);
      fireworkFadeTicks = OpeningSequence.integer(animation, "reveal-firework.fade-ticks", 5, 1, 20);
      int craft = slot("craft-slot", 48, 54);
      if (craft == slot("statistics-slot", 49, 54)) throw new IllegalArgumentException("Overlapping classic vault buttons");
   }

   public static int slot(String key, int fallback, int size) {
      int slot = settings.getInt("menus." + key, fallback);
      if (slot < 0 || slot >= size) throw new IllegalArgumentException("Invalid classic menu slot: " + key);
      return slot;
   }

   public static String text(String key) {
      return ChatColor.translateAlternateColorCodes('&', settings.getString("text." + key));
   }

   public static boolean enabled(String button) { return settings.getBoolean("menus." + button + "-enabled", true); }
   public static boolean grouped() { return settings.getBoolean("menus.group-boxes", true); }
   public static boolean confirmation() { return settings.getBoolean("menus.open-confirmation", true); }

   public static int animation(Box box) {
      int id = box.getConfigFile().getInt("opening-animation", settings.getInt("animations." + box.getBoxId(), 1));
      return id >= 1 && id <= 4 ? id : 1;
   }

   static OpeningSequence sequence() { return sequence; }
   static int revealFireworkPoints() { return fireworkPoints; }
   static double revealFireworkRadius() { return fireworkRadius; }
   static int revealFireworkFadeTicks() { return fireworkFadeTicks; }
}

