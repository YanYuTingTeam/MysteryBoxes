package me.xericker.mysteryboxes.config;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.DyeColor;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

/** Converts v380 box and menu settings already on disk before their normal loaders run. */
public final class LegacyDefaults {
   private LegacyDefaults() {}

   public static void migrate(Path dataFolder, Logger logger) throws IOException, InvalidConfigurationException {
      for (String folder : new String[]{"mystery-boxes", "menus", "loots"}) {
         Path directory = dataFolder.resolve(folder);
         if (!Files.isDirectory(directory)) continue;
         boolean lootPool = folder.equals("loots");
         try (DirectoryStream<Path> entries = Files.newDirectoryStream(directory, lootPool ? "cosmetics.yml" : "*.yml")) {
            for (Path file : entries) {
               if (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)) continue;
               if (lootPool && !isStock(file, "loots/cosmetics.yml")) continue;
               YamlConfiguration config = new YamlConfiguration();
               try {
                  config.load(file.toFile());
               } catch (InvalidConfigurationException ex) {
                  throw new InvalidConfigurationException("Invalid YAML in " + file, ex);
               }
               boolean replaceStock = lootPool || (folder.equals("mystery-boxes") && isStock(file, file.getFileName().toString()));
               if (!replaceStock && !convert(config)) continue;
               Path backup = dataFolder.resolve("legacy-backup").resolve(folder).resolve(file.getFileName());
               backupOnce(file, backup);
               Path temporary = Files.createTempFile(directory, ".legacy-", ".tmp");
               try {
                  if (replaceStock) {
                     String resource = (lootPool ? "/loots/" : "/") + file.getFileName();
                     try (java.io.InputStream input = LegacyDefaults.class.getResourceAsStream(resource)) {
                        if (input == null) throw new IOException("Missing resource " + resource);
                        Files.copy(input, temporary, StandardCopyOption.REPLACE_EXISTING);
                     }
                  } else config.save(temporary.toFile());
                  try {
                     Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                  } catch (AtomicMoveNotSupportedException ex) {
                     Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                  }
               } finally {
                  Files.deleteIfExists(temporary);
               }
               logger.info("Updated settings in " + file + " (original in " + backup + ")");
            }
         }
      }
   }

   private static boolean isStock(Path file, String key) throws IOException {
      java.util.Properties known = new java.util.Properties();
      try (java.io.InputStream input = LegacyDefaults.class.getResourceAsStream("/classic-stock.properties")) {
         known.load(input);
      }
      String hashes = known.getProperty(key);
      if (hashes == null) return false;
      java.nio.charset.Charset utf8 = java.nio.charset.StandardCharsets.UTF_8;
      byte[] normalized = new String(Files.readAllBytes(file), utf8).replace("\r\n", "\n").getBytes(utf8);
      try {
         StringBuilder hex = new StringBuilder();
         for (byte value : java.security.MessageDigest.getInstance("SHA-256").digest(normalized)) hex.append(String.format("%02x", value));
         return java.util.Arrays.asList(hashes.split(",")).contains(hex.toString());
      } catch (java.security.NoSuchAlgorithmException error) {
         throw new IllegalStateException(error);
      }
   }

   private static void backupOnce(Path file, Path backup) throws IOException {
      if (Files.isRegularFile(backup, LinkOption.NOFOLLOW_LINKS)) return;
      Files.createDirectories(backup.getParent());
      Path staged = Files.createTempFile(backup.getParent(), ".original-", ".tmp");
      try {
         Files.copy(file, staged, StandardCopyOption.REPLACE_EXISTING);
         try {
            Files.move(staged, backup);
         } catch (FileAlreadyExistsException ex) {
            if (!Files.isRegularFile(backup, LinkOption.NOFOLLOW_LINKS)) throw ex;
         }
      } finally {
         Files.deleteIfExists(staged);
      }
   }

   static boolean convert(YamlConfiguration config) {
      boolean changed = false;
      for (String key : config.getKeys(true)) {
         if (key.startsWith("loot-settings.") && key.endsWith(".sound-settings.sounds")) {
            if (!config.isList(key)) continue;
            List<Object> sounds = new ArrayList<>(config.getList(key));
            boolean renamed = false;
            for (int i = 0; i < sounds.size(); i++) {
               if (!(sounds.get(i) instanceof String)) continue;
               String sound = (String)sounds.get(i);
               if (sound.startsWith("ENTITY_ENDER_DRAGON_GROWL;")) {
                  sounds.set(i, "ENTITY_ENDERDRAGON_GROWL" + sound.substring(sound.indexOf(';')));
                  renamed = true;
               }
            }
            if (renamed) {
               config.set(key, sounds);
               changed = true;
            }
         } else if (isItemType(key) && config.isString(key)) {
            String material = config.getString(key);
            if (!material.endsWith("_CONCRETE")) continue;
            String name = material.substring(0, material.length() - "_CONCRETE".length());
            DyeColor color;
            try {
               color = DyeColor.valueOf(name.equals("LIGHT_GRAY") ? "SILVER" : name);
            } catch (IllegalArgumentException ex) {
               continue;
            }
            config.set(key, "CONCRETE");
            config.set(key.substring(0, key.length() - "type".length()) + "data", (int)color.getWoolData());
            changed = true;
         }
      }
      return changed;
   }

   private static boolean isItemType(String key) {
      return (key.startsWith("icon-settings.") && key.endsWith(".icon-type"))
         || key.equals("animation-settings.first-state-box-type")
         || key.equals("loot-reveal-settings.item-confetti.item-type")
         || (key.startsWith("loot-settings.") && key.endsWith(".animation-settings.second-state-box-type"));
   }
}
