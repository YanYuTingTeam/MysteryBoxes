package me.xericker.mysteryboxes.classic;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues.ConfigValue;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.openings.OpenEventCore;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import me.xericker.mysteryboxes.other.CustomHead;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

/** One opening owns its display entities, vault reservation and pending rewards. */
public final class ClassicOpening extends BukkitRunnable {
   private static final Map<UUID, ClassicOpening> active = new HashMap<>();
   private final Player player;
   private final PlayerData data;
   private final Box box;
   private final Vault vault;
   private final Location origin;
   private final int animation;
   private final List<BoxLoot> rewards;
   private final List<ArmorStand> displays = new ArrayList<>();
   // Centre of a 1.12 full-size armour stand helmet relative to the entity's feet.
   private static final double HELMET_OFFSET = 1.78;
   private static final String GIFT_SKIN = "https://textures.minecraft.net/texture/6cef9aa14e884773eac134a4ee8972063f466de678363cf7b1a21a85b7";
   private ArmorStand gift;
   private ArmorStand title;
   private ArmorStand resultLabel;
   private final List<ArmorStand> orbiters = new ArrayList<>();
   private final OpeningSequence.SoundSink sounds;
   private int tick;
   private int delivered;
   private boolean closed;

   private ClassicOpening(Player player, PlayerData data, Box box, int amount) {
      this.player = player;
      this.data = data;
      this.box = box;
      this.vault = data.getClickedVault();
      this.animation = ClassicSettings.animation(box);
      this.origin = vault == null ? player.getLocation().add(player.getLocation().getDirection().setY(0).multiply(1.6))
                                  : vault.getLocation().add(0.5, 0, 0.5);
      this.sounds = (sound, volume, pitch) -> origin.getWorld().playSound(origin, sound, volume, pitch);
      this.rewards = OpenEventCore.getBoxLoots(box, amount);
   }

   public static void start(Player player, Box box, int amount) {
      if (box == null || amount < 1 || amount > 5 || active.containsKey(player.getUniqueId())) return;
      if (OpenTryResults.sendTryResult(player, box, amount)) return;
      PlayerData data = PlayerDataManager.getPlayerData(player);
      ClassicOpening opening = new ClassicOpening(player, data, box, amount);
      active.put(player.getUniqueId(), opening);
      data.setBusyOpening(true);
      if (opening.vault != null) opening.vault.setDuringOpening(true);
      try {
         opening.runTaskTimer(Main.getPlugin(), 1L, 1L);
      } catch (RuntimeException error) {
         opening.finish();
         throw error;
      }
   }

   @Override public void run() {
      if (!player.isOnline() || !origin.getWorld().equals(player.getWorld())) { finish(); return; }
      try {
         if (tick == 0) spawnDisplays();
         OpeningSequence.play(tick, sounds);
         if (tick <= OpeningSequence.BURST_TICK) moveGift();
         if (tick < OpeningSequence.BURST_TICK) {
            moveOrbiters();
         } else if (tick == OpeningSequence.BURST_TICK) {
            burst();
         } else if (tick >= OpeningSequence.REWARD_TICK && delivered < rewards.size()
               && (tick - OpeningSequence.REWARD_TICK) % 4 == 0) {
            reveal(delivered++);
            if (closed) return;
         } else if (tick > OpeningSequence.REWARD_TICK + 4 * rewards.size() + 35) {
            finish();
            return;
         }
         tick++;
      } catch (RuntimeException error) {
         finish();
         throw error;
      }
   }

   private ItemStack stageItem(boolean first) {
      String prefix = first ? "falling-mystery-box-" : "falling2-mystery-box-";
      String texture = box.getConfigFile().getString(prefix + "head-texture", "");
      if (!texture.isEmpty()) return me.xericker.mysteryboxes.other.CustomHead.headFromBase64(texture);
      if (box.getConfigFile().getBoolean("use-player-head-instead-of-block")) {
         String owner = box.getConfigFile().getString(prefix + "head-owner-name", "");
         if (!owner.isEmpty()) return me.xericker.mysteryboxes.utils.ItemStackUtils.getPlayerHead(owner, 1, true, null, null);
      }
      if (first && animation == 1 && !box.getConfigFile().isSet(prefix + "type")) {
         return CustomHead.headFromUrl(GIFT_SKIN);
      }
      Material fallback = first ? Material.ENDER_CHEST : ClassicSettings.revealBlock(box);
      Material material = Material.matchMaterial(box.getConfigFile().getString(prefix + "type", fallback.name()));
      return new ItemStack(material == null ? fallback : material, 1, (short)box.getConfigFile().getInt(prefix + "data"));
   }

   private void spawnDisplays() {
      String stars = "✬✬✬✬";
      String label = box.getConfigFile().getString("falling-mystery-box-type-name", "&bMystery Box &7(&e" +
            stars.substring(0, animation) + "&8" + stars.substring(animation) + "&7)");
      gift = spawnDisplay();
      gift.setHelmet(stageItem(true));
      title = spawnDisplay();
      title.setCustomName(ChatColor.translateAlternateColorCodes('&', label));
      title.setCustomNameVisible(true);
      Material[] defaults = {Material.ENDER_CHEST, Material.GOLD_BLOCK, Material.EMERALD_BLOCK, Material.DIAMOND_BLOCK};
      Material type = Material.matchMaterial(box.getConfigFile().getString("classic-orbit-material", defaults[animation - 1].name()));
      for (int i = 0; i < OpeningSequence.ORBITERS; i++) {
         ArmorStand satellite = spawnDisplay();
         satellite.setHelmet(new ItemStack(type == null ? defaults[animation - 1] : type));
         orbiters.add(satellite);
      }
   }

   private ArmorStand spawnDisplay() {
      ArmorStand stand = origin.getWorld().spawn(origin, ArmorStand.class);
      displays.add(stand);
      OpenEventCore.updateEntity(stand, null);
      stand.setMarker(true);
      return stand;
   }

   private Location giftCenter() {
      return origin.clone().add(0, OpeningSequence.giftHeight(tick), 0);
   }

   private void moveGift() {
      Location center = giftCenter();
      Location feet = center.clone().subtract(0, HELMET_OFFSET, 0);
      feet.setYaw(origin.getYaw() + tick * 4.5F);
      gift.teleport(feet);
      // Marker nameplates render half a block above their anchor. Keep the title
      // on the gift and the result on a separate line above it.
      if (tick <= OpeningSequence.RISE_TICKS) title.teleport(center.subtract(0, 0.18, 0));
   }

   private void moveOrbiters() {
      double radius = OpeningSequence.orbitRadius(tick);
      for (int i = 0; i < orbiters.size(); i++) {
         double angle = OpeningSequence.orbitAngle(tick, i);
         double bob = animation == 1 ? 0 : Math.sin(angle * 2 + tick * 0.04) * animation * 0.055;
         Location feet = origin.clone().add(radius * Math.cos(angle), 0.65 + bob - HELMET_OFFSET, radius * Math.sin(angle));
         feet.setYaw((float)Math.toDegrees(angle));
         orbiters.get(i).teleport(feet);
         if (animation != 1 && tick % 2 == 0) {
            Location particles = feet.add(0, HELMET_OFFSET, 0);
            double red = animation == 2 ? 1 : 0.03;
            double green = animation == 2 ? 0.65 : 0.85;
            double blue = animation == 4 ? 1 : 0.12;
            particles.getWorld().spawnParticle(Particle.REDSTONE, particles, 0, red, green, blue, 1);
            particles.getWorld().spawnParticle(Particle.FIREWORKS_SPARK, particles, 1, 0, 0, 0, 0);
         }
      }
   }

   private void burst() {
      for (ArmorStand satellite : orbiters) satellite.remove();
      Location center = giftCenter();
      World world = center.getWorld();
      world.spawnParticle(Particle.LAVA, center, 12, 0.18, 0.18, 0.18, 0);
      world.spawnParticle(Particle.FLAME, center, 14, 0.16, 0.16, 0.16, 0.04);
      if (box.getConfigFile().getBoolean("effects.particle-wave.enabled")) particleWave(center);
   }

   private boolean hasRevealAppearance() {
      return animation != 1 || box.getConfigFile().isSet("falling2-mystery-box-type")
            || box.getConfigFile().isSet("falling2-mystery-box-head-texture")
            || box.getConfigFile().getBoolean("use-player-head-instead-of-block");
   }

   private void reveal(int index) {
      boolean unlimited = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigValue.UNLOCK_BOXES));
      if (!unlimited && data.getBoxes(box) <= 0) { finish(); return; }
      BoxLoot loot = rewards.get(index);
      if (index == 0) {
         if (hasRevealAppearance()) gift.setHelmet(stageItem(false));
         resultLabel = spawnDisplay();
         resultLabel.teleport(giftCenter().add(0, 0.09, 0));
         resultLabel.setCustomNameVisible(true);
      }
      String label = box.getConfigFile().getString("falling-mystery-box-loot-name", "&rLoot: {LOOT_NAME}");
      resultLabel.setCustomName(ChatColor.translateAlternateColorCodes('&', label.replace("{LOOT_NAME}", loot.getLootSettings().lootName)));
      if (!unlimited) data.setBoxes(box, data.getBoxes(box) - 1);
      data.setStatistic(PlayerData.Statistic.BOXES_OPENED, data.getStatistic(PlayerData.Statistic.BOXES_OPENED) + 1);
      data.setLastOpening(Calendar.getInstance().getTime());
      ClassicRewards.grant(player, data, box, loot);
      if (index == 0 && !closed) me.xericker.mysteryboxes.core.openings.shorter.OpenEffectsShort.effectLootReveal(gift, box, loot, player, false);
   }

   private void particleWave(Location center) {
      Particle particle;
      try { particle = Particle.valueOf(box.getConfigFile().getString("effects.particle-wave.particle-type", "FIREWORKS_SPARK")); }
      catch (IllegalArgumentException ex) { return; }
      if (particle.getDataType() != Void.class) return;
      int count = Math.min(120, Math.max(1, box.getConfigFile().getInt("effects.particle-wave.points-amount", 20)));
      double speed = box.getConfigFile().getDouble("effects.particle-wave.particle-speed", 0);
      for (int i = 0; i < count; i++) {
         double angle = i * Math.PI * 2 / count;
         center.getWorld().spawnParticle(particle, center.clone().add(Math.cos(angle),0,Math.sin(angle)), 1, 0,0,0,speed);
      }
   }

   public static void cancelFor(Player player) {
      ClassicOpening opening = active.get(player.getUniqueId());
      if (opening != null) opening.finish();
   }

   public static void shutdown() {
      for (ClassicOpening opening : new ArrayList<>(active.values())) opening.finish();
   }

   private void finish() {
      if (closed) return;
      closed = true;
      for (ArmorStand entity : displays) entity.remove();
      active.remove(player.getUniqueId());
      data.setBusyOpening(false);
      data.setStatistic(PlayerData.Statistic.TIME_SPENT, data.getStatistic(PlayerData.Statistic.TIME_SPENT) + tick / 20);
      if (vault != null) vault.setDuringOpening(false);
      try { cancel(); } catch (IllegalStateException notScheduled) { /* Scheduling failed on shutdown. */ }
   }
}

