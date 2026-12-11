package me.xericker.mysteryboxes.core.boxes.manager.data;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.FireworkEffect.Type;
import org.bukkit.configuration.file.FileConfiguration;

public class BoxLoot {
   private FileConfiguration configFile;
   private String lootId;
   private final String settingsPath;
   private final String permission;
   private final int level;
   private BoxLoot.LootStatus lootStatus;
   private BoxLoot.LootSettings lootSettings;
   private BoxLoot.AnimationSettings animationSettings;
   private BoxLoot.MessageSettings messageSettings;
   private BoxLoot.BroadcastSettings broadcastSettings;
   private BoxLoot.CommandSettings commandSettings;
   private BoxLoot.SoundSettings soundSettings;
   private BoxLoot.FireworkSettings fireworkSettings;

   public BoxLoot(FileConfiguration configFile, String lootId) {
      this(configFile, lootId, "loot-settings." + lootId + ".", null, 0, null, null, -1);
   }

   public static BoxLoot fromPool(FileConfiguration settings, String id, String name, float chance, String command) {
      return fromPool(settings, id, name, chance, command, null);
   }

   public static BoxLoot fromPool(FileConfiguration settings, String id, String name, float chance, String command, String permission) {
      return fromPool(settings, id, name, chance, command, permission, -1);
   }

   public static BoxLoot fromPool(FileConfiguration settings, String id, String name, float chance, String command, String permission, int level) {
      return new BoxLoot(settings, id, "reward-settings.", name, chance, command, permission, level);
   }

   /** Numeric loot-pool tier, or -1 for a named tier or an ungraded reward. */
   public int getLevel() {
      return level;
   }

   public String getPermission() {
      return permission;
   }

   public String getSettingsPath() {
      return settingsPath;
   }

   private BoxLoot(FileConfiguration configFile, String lootId, String path, String name, float chance, String command, String permission, int level) {
      this.settingsPath = path;
      this.permission = permission;
      this.level = level;
      this.configFile = configFile;
      this.lootId = lootId;
      this.lootStatus = BoxLoot.LootStatus.VALID;
      this.lootSettings = name == null ? new LootSettings() : new LootSettings(name, chance);
      this.animationSettings = new BoxLoot.AnimationSettings();
      this.messageSettings = new BoxLoot.MessageSettings();
      this.broadcastSettings = new BoxLoot.BroadcastSettings();
      this.commandSettings = command == null ? new CommandSettings() : new CommandSettings(command);
      this.soundSettings = new BoxLoot.SoundSettings();
      this.fireworkSettings = new BoxLoot.FireworkSettings();
   }

   public FileConfiguration getConfigFile() {
      return this.configFile;
   }

   public String getLootId() {
      return this.lootId;
   }

   public BoxLoot.LootStatus getLootStatus() {
      return this.lootStatus;
   }

   public BoxLoot.LootSettings getLootSettings() {
      return this.lootSettings;
   }

   public BoxLoot.SoundSettings getSoundSettings() {
      return this.soundSettings;
   }

   public BoxLoot.FireworkSettings getFireworkSettings() {
      return this.fireworkSettings;
   }

   public BoxLoot.MessageSettings getMessageSettings() {
      return this.messageSettings;
   }

   public BoxLoot.BroadcastSettings getBroadcastSettings() {
      return this.broadcastSettings;
   }

   public BoxLoot.CommandSettings getCommandSettings() {
      return this.commandSettings;
   }

   public BoxLoot.AnimationSettings getAnimationSettings() {
      return this.animationSettings;
   }

   public class AnimationSettings {
      public String secondStateBoxTopName;
      public String secondStateBoxBottomName;
      public Material secondStateBoxType;
      public byte secondStateBoxData;
      public boolean secondStateBoxPlayerHead;
      public String secondStateBoxPlayerHeadOwner;
      public boolean secondStateBoxCustomHead;
      public String secondStateBoxCustomHeadValue;

      AnimationSettings() {
         try {
            String path = settingsPath + "animation-settings.";
            this.secondStateBoxTopName = ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "second-state-box-top-name");
            this.secondStateBoxBottomName = ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "second-state-box-bottom-name");
            this.secondStateBoxType = Material.matchMaterial(ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "second-state-box-type"));
            this.secondStateBoxData = (byte)BoxLoot.this.configFile.getInt(path + "second-state-box-data");
            this.secondStateBoxPlayerHead = Boolean.parseBoolean(ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "second-state-box-player-head"));
            this.secondStateBoxPlayerHeadOwner = ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "second-state-box-player-head-owner");
            this.secondStateBoxCustomHead = Boolean.parseBoolean(ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "second-state-box-custom-head"));
            this.secondStateBoxCustomHeadValue = ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "second-state-box-custom-head-value");
            if (this.secondStateBoxTopName.isEmpty()
               || this.secondStateBoxBottomName.isEmpty()
               || this.secondStateBoxPlayerHead && this.secondStateBoxPlayerHeadOwner.isEmpty()
               || this.secondStateBoxCustomHead && this.secondStateBoxCustomHeadValue.isEmpty()) {
               BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_ANIMATION_SETTINGS;
            }
         } catch (Exception var3) {
            BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_ANIMATION_SETTINGS;
         }
      }
   }

   public class BroadcastSettings {
      public boolean enabled;
      public boolean broadcastToPlayer;
      public List<String> broadcasts;

      BroadcastSettings() {
         try {
            String path = settingsPath + "broadcast-settings.";
            this.enabled = BoxLoot.this.configFile.getBoolean(path + "enabled");
            this.broadcastToPlayer = BoxLoot.this.configFile.getBoolean(path + "broadcast-to-player");
            this.broadcasts = new ArrayList<>(ConfigUtils.getInstanceValueList(BoxLoot.this.configFile, path + "broadcasts"));
            if (this.broadcasts.isEmpty()) {
               BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_BROADCAST_SETTINGS;
            }
         } catch (Exception var3) {
            BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_BROADCAST_SETTINGS;
         }
      }
   }

   public class CommandSettings {
      public boolean enabled;
      public boolean executeAsPlayer;
      public List<String> commands;

      CommandSettings(String command) {
         enabled = true;
         executeAsPlayer = false;
         commands = java.util.Collections.singletonList(command);
      }

      CommandSettings() {
         try {
            String path = settingsPath + "command-settings.";
            this.enabled = BoxLoot.this.configFile.getBoolean(path + "enabled");
            this.executeAsPlayer = BoxLoot.this.configFile.getBoolean(path + "execute-as-player");
            this.commands = new ArrayList<>(ConfigUtils.getInstanceValueList(BoxLoot.this.configFile, path + "commands"));
            if (this.commands.isEmpty()) {
               BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_COMMAND_SETTINGS;
            }
         } catch (Exception var3) {
            BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_COMMAND_SETTINGS;
         }
      }
   }

   public class FireworkSettings {
      public boolean enabled;
      public List<FireworkObject> fireworks;

      FireworkSettings() {
         try {
            String path = settingsPath + "firework-settings.";
            this.enabled = BoxLoot.this.configFile.getBoolean(path + "enabled");
            this.fireworks = new ArrayList<>();

            for (String firework : BoxLoot.this.configFile.getStringList(path + "fireworks")) {
               this.fireworks.add(this.getFirework(firework));
            }

            if (this.fireworks.isEmpty()) {
               BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_FIREWORK_SETTINGS;
            }
         } catch (Exception var5) {
            BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_FIREWORK_SETTINGS;
         }
      }

      private FireworkObject getFirework(String string) {
         String[] fireworkParts = string.split(";");
         Type type = Type.valueOf(fireworkParts[0].toUpperCase());
         boolean flicker = Boolean.parseBoolean(fireworkParts[1]);
         boolean trail = Boolean.parseBoolean(fireworkParts[2]);
         int power = Integer.parseInt(fireworkParts[3]);
         List<Color> colors = new ArrayList<>();
         String[] colorParts = fireworkParts[4].split(",");

         for (String color : colorParts) {
            colors.add(me.xericker.mysteryboxes.other.Color.valueOf(color.toUpperCase()).getColor());
         }

         List<Color> fadeColors = new ArrayList<>();
         String[] fadeColorParts = fireworkParts[5].split(",");

         for (String fadeColor : fadeColorParts) {
            fadeColors.add(me.xericker.mysteryboxes.other.Color.valueOf(fadeColor.toUpperCase()).getColor());
         }

         return new FireworkObject(type, flicker, trail, power, colors, fadeColors);
      }
   }

   public class LootSettings {
      public String lootName;
      public float lootChance;

      LootSettings(String name, float chance) {
         lootName = org.bukkit.ChatColor.translateAlternateColorCodes('&', name);
         lootChance = chance;
      }

      LootSettings() {
         try {
            String path = settingsPath + "loot-settings.";
            this.lootName = ConfigUtils.getInstanceValue(BoxLoot.this.configFile, path + "loot-name");
            this.lootChance = (float)BoxLoot.this.configFile.getDouble(path + "loot-chance");
            if (this.lootName.isEmpty() || this.lootChance <= 0.0F || this.lootChance > 100.0F) {
               BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_LOOT_SETTINGS;
            }
         } catch (Exception var3) {
            BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_LOOT_SETTINGS;
         }
      }
   }

   public static enum LootStatus {
      ERROR_LOOT_SETTINGS,
      ERROR_ANIMATION_SETTINGS,
      ERROR_MESSAGE_SETTINGS,
      ERROR_BROADCAST_SETTINGS,
      ERROR_COMMAND_SETTINGS,
      ERROR_SOUND_SETTINGS,
      ERROR_FIREWORK_SETTINGS,
      VALID;
   }

   public class MessageSettings {
      public boolean enabled;
      public List<String> messages;

      MessageSettings() {
         try {
            String path = settingsPath + "message-settings.";
            this.enabled = BoxLoot.this.configFile.getBoolean(path + "enabled");
            this.messages = new ArrayList<>();
            this.messages.addAll(ConfigUtils.getInstanceValueList(BoxLoot.this.configFile, path + "messages"));
            if (this.messages.isEmpty()) {
               BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_MESSAGE_SETTINGS;
            }
         } catch (Exception var3) {
            BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_MESSAGE_SETTINGS;
         }
      }
   }

   public class SoundSettings {
      public boolean enabled;
      public List<SoundObject> sounds;

      SoundSettings() {
         try {
            String path = settingsPath + "sound-settings.";
            this.enabled = BoxLoot.this.configFile.getBoolean(path + "enabled");
            this.sounds = new ArrayList<>();

            for (String sound : BoxLoot.this.configFile.getStringList(path + "sounds")) {
               this.sounds.add(this.getSound(sound));
            }

            if (this.sounds.isEmpty()) {
               BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_SOUND_SETTINGS;
            }
         } catch (Exception var5) {
            BoxLoot.this.lootStatus = BoxLoot.LootStatus.ERROR_SOUND_SETTINGS;
         }
      }

      private SoundObject getSound(String string) {
         String[] soundParts = string.split(";");
         Sound sound = Sound.valueOf(soundParts[0].toUpperCase());
         float volume = Float.parseFloat(soundParts[1]);
         float pitch = Float.parseFloat(soundParts[2]);
         return new SoundObject(sound, volume, pitch);
      }
   }
}
