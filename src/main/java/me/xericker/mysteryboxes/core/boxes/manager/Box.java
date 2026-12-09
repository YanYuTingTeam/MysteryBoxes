package me.xericker.mysteryboxes.core.boxes.manager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;
import me.xericker.mysteryboxes.other.RandomCollection;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.boxes.manager.data.lootreveals.LootRevealItemConfetti;
import me.xericker.mysteryboxes.core.boxes.manager.data.lootreveals.LootRevealLightning;
import me.xericker.mysteryboxes.core.boxes.manager.data.lootreveals.LootRevealTextHologram;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

public class Box {
   private FileConfiguration configFile;
   private String boxId;
   private String lootError;
   private Supplier<BoxLoot> draw;

   String getLootError() { return lootError; }
   private Box.BoxStatus boxStatus;
   private Map<BoxLoot, Float> boxLoots;
   private Box.BoxSettings boxSettings;
   private Box.IconSettings iconSettings;
   private Box.AnimationSettings animationSettings;
   private Box.ParticleSettings particleSettings;
   private Box.OpeningSettings openingSettings;
   private Box.CraftingSettings craftingSettings;
   private LootRevealLightning lootRevealLightning;
   private LootRevealItemConfetti lootRevealItemConfetti;
   private LootRevealTextHologram lootRevealTextHologram;

   public Box(String boxId, FileConfiguration fileConfig) {
      this(boxId, fileConfig, java.util.Collections.emptyMap(), null);
   }

   Box(String boxId, FileConfiguration fileConfig, Map<String, LootPool> pools, FileConfiguration defaults) {
      if (boxId.isEmpty()) {
         this.boxStatus = Box.BoxStatus.INVALID_BOX_SETTINGS;
      } else {
         this.boxId = boxId;
         configFile = fileConfig;
         this.boxStatus = Box.BoxStatus.ENABLED;
         this.boxLoots = new HashMap<>();
         this.boxSettings = new Box.BoxSettings();
         if (this.boxStatus != Box.BoxStatus.INVALID_BOX_SETTINGS && !this.getBoxSettings().enabled) {
            this.boxStatus = Box.BoxStatus.DISABLED;
         } else if (this.boxStatus != Box.BoxStatus.INVALID_BOX_SETTINGS) {
            this.iconSettings = new Box.IconSettings();
            this.animationSettings = new Box.AnimationSettings();
            this.particleSettings = new Box.ParticleSettings();
            this.openingSettings = new Box.OpeningSettings();
            this.craftingSettings = new Box.CraftingSettings();
            this.lootRevealLightning = new LootRevealLightning(configFile);
            this.lootRevealItemConfetti = new LootRevealItemConfetti(configFile);
            this.lootRevealTextHologram = new LootRevealTextHologram(configFile);
            if (this.lootRevealLightning.getLootRevealStatus() != Box.LootRevealStatus.INVALID
               && this.lootRevealItemConfetti.getLootRevealStatus() != Box.LootRevealStatus.INVALID
               && this.lootRevealTextHologram.getLootRevealStatus() != Box.LootRevealStatus.INVALID) {
               try {
                  if (fileConfig.contains("loot-id")) {
                     LootPool pool = pools.get(fileConfig.getString("loot-id"));
                     if (pool == null) throw new IllegalArgumentException("missing or invalid loot-id: " + fileConfig.getString("loot-id"));
                     YamlConfiguration settings = new YamlConfiguration();
                     settings.setDefaults(defaults);
                     // An existing single-loot box can opt in with one line and keep its custom
                     // sounds, labels and duplicate compensation. Never guess among multiple rows.
                     ConfigurationSection legacy = fileConfig.getConfigurationSection("loot-settings");
                     if (legacy != null && legacy.getKeys(false).size() == 1) {
                        copyRewardSettings(settings, legacy.getConfigurationSection(legacy.getKeys(false).iterator().next()));
                     }
                     copyRewardSettings(settings, fileConfig.getConfigurationSection("reward-settings"));
                     Map<BoxLoot, Float> index = new HashMap<>();
                     draw = pool.bind(settings, index, new Random());
                     this.boxLoots = index;
                     return;
                  }
                  ConfigurationSection lootSettings = configFile.getConfigurationSection("loot-settings");
                  if (lootSettings == null || lootSettings.getKeys(false).isEmpty()) {
                     this.boxStatus = Box.BoxStatus.INVALID_LOOT_SETTINGS;
                     return;
                  }

                  RandomCollection<BoxLoot> legacyDraw = new RandomCollection<>();
                  for (String lootId : lootSettings.getKeys(false)) {
                     BoxLoot boxLoot = new BoxLoot(configFile, lootId);
                     legacyDraw.add(boxLoot.getLootSettings().lootChance, boxLoot);
                     this.boxLoots.put(boxLoot, boxLoot.getLootSettings().lootChance);
                     if (boxLoot.getLootStatus() != BoxLoot.LootStatus.VALID) {
                        this.boxStatus = Box.BoxStatus.INVALID_LOOT_SETTINGS;
                     }
                  }
                  draw = legacyDraw::next;
               } catch (Exception var7) {
                  this.lootError = var7.getMessage();
                  this.boxStatus = Box.BoxStatus.INVALID_LOOT_SETTINGS;
               }
            } else {
               this.boxStatus = Box.BoxStatus.INVALID_LOOT_REVEAL_SETTINGS;
            }
         }
      }
   }

   private static void copyRewardSettings(YamlConfiguration settings, ConfigurationSection source) {
      if (source == null) return;
      for (String key : source.getKeys(true)) {
         if (!source.isConfigurationSection(key) && !key.startsWith("loot-settings.") && !key.startsWith("command-settings.")) {
            settings.set("reward-settings." + key, source.get(key));
         }
      }
   }

   public FileConfiguration getConfigFile() {
      return configFile;
   }

   public String getBoxId() {
      return this.boxId;
   }

   public Box.BoxStatus getBoxStatus() {
      return this.boxStatus;
   }

   public BoxLoot drawLoot() {
      if (boxStatus != BoxStatus.ENABLED || draw == null) throw new IllegalStateException("Cannot draw from box: " + boxId);
      return draw.get();
   }

   public Map<BoxLoot, Float> getBoxLoots() {
      return this.boxLoots;
   }

   public Box.BoxSettings getBoxSettings() {
      return this.boxSettings;
   }

   public Box.IconSettings getIconSettings() {
      return this.iconSettings;
   }

   public Box.AnimationSettings getAnimationSettings() {
      return this.animationSettings;
   }

   public Box.ParticleSettings getParticleSettings() {
      return this.particleSettings;
   }

   public Box.OpeningSettings getOpeningSettings() {
      return this.openingSettings;
   }

   public Box.CraftingSettings getCraftingSettings() {
      return this.craftingSettings;
   }

   public LootRevealLightning getLootRevealLightning() {
      return this.lootRevealLightning;
   }

   public LootRevealItemConfetti getLootRevealItemConfetti() {
      return this.lootRevealItemConfetti;
   }

   public LootRevealTextHologram getLootRevealTextHologram() {
      return this.lootRevealTextHologram;
   }

   public class AnimationSettings {
      public String firstStateBoxName;
      public Material firstStateBoxType;
      public byte firstStateBoxData;
      public boolean firstStateBoxPlayerHead;
      public String firstStateBoxPlayerHeadOwner;
      public boolean firstStateBoxCustomHead;
      public String firstStateBoxCustomHeadValue;

      AnimationSettings() {
         try {
            String path = "animation-settings.";
            this.firstStateBoxName = ConfigUtils.getInstanceValue(Box.this.configFile, path + "first-state-box-name");
            this.firstStateBoxType = Material.matchMaterial(ConfigUtils.getInstanceValue(Box.this.configFile, path + "first-state-box-type"));
            this.firstStateBoxData = (byte)Box.this.configFile.getInt(path + "first-state-box-data");
            this.firstStateBoxPlayerHead = Box.this.configFile.getBoolean(path + "first-state-box-player-head");
            this.firstStateBoxPlayerHeadOwner = ConfigUtils.getInstanceValue(Box.this.configFile, path + "first-state-box-player-head-owner");
            this.firstStateBoxCustomHead = Box.this.configFile.getBoolean(path + "first-state-box-custom-head");
            this.firstStateBoxCustomHeadValue = ConfigUtils.getInstanceValue(Box.this.configFile, path + "first-state-box-custom-head-value");
            if (this.firstStateBoxName.isEmpty()
               || this.firstStateBoxPlayerHead && this.firstStateBoxPlayerHeadOwner.isEmpty()
               || this.firstStateBoxCustomHead && this.firstStateBoxCustomHeadValue.isEmpty()) {
               Box.this.boxStatus = Box.BoxStatus.INVALID_ANIMATION_SETTINGS;
            }
         } catch (Exception var3) {
            Box.this.boxStatus = Box.BoxStatus.INVALID_ANIMATION_SETTINGS;
         }
      }
   }

   // Do not render retired placeholders from pre-upgrade files. Never rewrite custom YAML.
   private static final String OLD_STATUS_TOKEN = "{TRY_RESULT}";

   private static List<String> withoutStatusLines(List<String> lines) {
      List<String> visible = new ArrayList<>(lines.size());
      for (String line : lines) {
         if (line.contains(OLD_STATUS_TOKEN)) {
            line = line.replace(OLD_STATUS_TOKEN, "");
            if (ChatColor.stripColor(line).trim().isEmpty()) continue;
         }
         visible.add(line);
      }
      return visible;
   }

   public class BoxSettings {
      public boolean enabled;
      public String boxName;
      public List<String> boxDescription;

      BoxSettings() {
         try {
            String path = "box-settings.";
            this.enabled = Box.this.configFile.getBoolean(path + "box-enabled");
            this.boxName = ConfigUtils.getInstanceValue(Box.this.configFile, path + "box-name");
            this.boxDescription = withoutStatusLines(ConfigUtils.getInstanceValueList(Box.this.configFile, path + "box-description"));
            if (this.boxName.isEmpty()) {
               Box.this.boxStatus = Box.BoxStatus.INVALID_BOX_SETTINGS;
            }
         } catch (Exception var3) {
            Box.this.boxStatus = Box.BoxStatus.INVALID_BOX_SETTINGS;
         }
      }
   }

   public static enum BoxStatus {
      ENABLED,
      DISABLED,
      INVALID_BOX_SETTINGS,
      INVALID_ICON_SETTINGS,
      INVALID_ANIMATION_SETTINGS,
      INVALID_PARTICLE_SETTINGS,
      INVALID_LOOT_REVEAL_SETTINGS,
      INVALID_OPENING_SETTINGS,
      INVALID_CRAFTING_SETTINGS,
      INVALID_LOOT_SETTINGS;
   }

   public class CraftingSettings {
      public boolean canBeCraft;
      public int requiredDust;
      public boolean craftingExclusive;
      public String requiredPermission;
      public String noPermissionMessage;
      public String noDustMessage;

      CraftingSettings() {
         try {
            String path = "crafting-settings.";
            this.canBeCraft = Box.this.configFile.getBoolean(path + "can-be-craft");
            this.craftingExclusive = Box.this.configFile.getBoolean(path + "crafting-exclusive");
            this.requiredDust = Box.this.configFile.getInt(path + "required-dust");
            this.requiredPermission = ConfigUtils.getInstanceValue(Box.this.configFile, path + "required-permission");
            this.noPermissionMessage = ConfigUtils.getInstanceValue(Box.this.configFile, path + "no-permission-message");
            this.noDustMessage = ConfigUtils.getInstanceValue(Box.this.configFile, path + "no-dust-message");
            if (this.requiredPermission.isEmpty() || this.noPermissionMessage.isEmpty() || this.noDustMessage.isEmpty()) {
               Box.this.boxStatus = Box.BoxStatus.INVALID_CRAFTING_SETTINGS;
            }
         } catch (Exception var3) {
            Box.this.boxStatus = Box.BoxStatus.INVALID_CRAFTING_SETTINGS;
         }
      }
   }

   public class IconSettings {
      public String iconName;
      public List<String> iconLore;
      public Material iconType;
      public int iconAmount;
      public byte iconData;
      public boolean iconGlow;
      public boolean customHead;
      public String customHeadValue;

      IconSettings() {
         try {
            String path = "icon-settings.";
            this.iconName = ConfigUtils.getInstanceValue(Box.this.configFile, path + "icon-name");
            if (this.iconName.contains(OLD_STATUS_TOKEN)) {
               this.iconName = this.iconName.replace(OLD_STATUS_TOKEN, "");
               if (ChatColor.stripColor(this.iconName).trim().isEmpty()) this.iconName = boxSettings.boxName;
            }
            this.iconLore = withoutStatusLines(ConfigUtils.getInstanceValueList(Box.this.configFile, path + "icon-lore"));
            this.iconType = Material.matchMaterial(ConfigUtils.getInstanceValue(Box.this.configFile, path + "icon-type"));
            this.iconAmount = Box.this.configFile.getInt(path + "icon-amount");
            this.iconData = (byte)Box.this.configFile.getInt(path + "icon-data");
            this.iconGlow = Box.this.configFile.getBoolean(path + "icon-glow");
            this.customHead = Box.this.configFile.getBoolean(path + "custom-head");
            this.customHeadValue = Box.this.configFile.getString(path + "custom-head-value");
            if (this.iconName.isEmpty()) {
               Box.this.boxStatus = Box.BoxStatus.INVALID_ICON_SETTINGS;
            }
         } catch (Exception var3) {
            Box.this.boxStatus = Box.BoxStatus.INVALID_ICON_SETTINGS;
         }
      }
   }

   public static enum LootRevealStatus {
      VALID,
      INVALID;
   }

   public class OpeningSettings {
      public boolean canBeOpen;
      public String requiredPermission;
      public String noPermissionMessage;

      OpeningSettings() {
         try {
            String path = "opening-settings.";
            this.canBeOpen = Box.this.configFile.getBoolean(path + "can-be-open");
            this.requiredPermission = ConfigUtils.getInstanceValue(Box.this.configFile, path + "required-permission");
            this.noPermissionMessage = ConfigUtils.getInstanceValue(Box.this.configFile, path + "no-permission-message");
            if (this.requiredPermission.isEmpty() || this.noPermissionMessage.isEmpty()) {
               Box.this.boxStatus = Box.BoxStatus.INVALID_OPENING_SETTINGS;
            }
         } catch (Exception var3) {
            Box.this.boxStatus = Box.BoxStatus.INVALID_OPENING_SETTINGS;
         }
      }
   }

   public class ParticleSettings {
      public List<String> spiralParticles;
      public List<String> explosionParticles;
      public List<String> boxParticles;

      ParticleSettings() {
         try {
            String path = "particle-settings.";
            this.spiralParticles = ConfigUtils.getInstanceValueList(Box.this.configFile, path + "spiral-particles");
            this.explosionParticles = ConfigUtils.getInstanceValueList(Box.this.configFile, path + "explosion-particles");
            this.boxParticles = ConfigUtils.getInstanceValueList(Box.this.configFile, path + "box-particles");
         } catch (Exception var3) {
            Box.this.boxStatus = Box.BoxStatus.INVALID_PARTICLE_SETTINGS;
         }
      }
   }
}
