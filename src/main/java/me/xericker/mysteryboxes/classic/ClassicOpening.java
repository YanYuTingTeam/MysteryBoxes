package me.xericker.mysteryboxes.classic;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues.ConfigValue;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.openings.OpenEventCore;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.other.CustomHead;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.ChatColor;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

/** One opening owns its display entities, vault reservation and pending rewards. */
public final class ClassicOpening extends BukkitRunnable {
   private static final Set<ClassicOpening> active = new HashSet<>();
   private final Player player;
   private final PlayerData data;
   private final Box box;
   private final Vault vault;
   private final Location origin;
   private final List<BoxLoot> rewards;
   private final PlayerData.BoxReservation reservation;
   private final OpeningSequence sequence = ClassicSettings.sequence();
   private final OpeningSequence.SoundSink sounds;
   private final ClassicRevealEffects revealEffects = new ClassicRevealEffects();
   private final List<ArmorStand> displays = new ArrayList<>();
   private final List<ArmorStand> orbiters = new ArrayList<>();
   private ArmorStand gift;
   private ArmorStand title;
   private double giftHelmetOffset;
   private double orbitHelmetOffset;
   private int tick;
   private boolean released;
   private boolean closed;

   private ClassicOpening(Player player, PlayerData data, Box box, int amount) {
      this.player = player;
      this.data = data;
      this.box = box;
      this.vault = data.getClickedVault();
      this.origin = vault == null ? player.getLocation().add(player.getLocation().getDirection().setY(0).multiply(1.6))
                                  : vault.getLocation().add(0.5, 0, 0.5);
      this.sounds = (sound, volume, pitch) -> origin.getWorld().playSound(origin, sound, volume, pitch);
      this.rewards = OpenEventCore.getBoxLoots(box, amount);
      boolean unlimited = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigValue.UNLOCK_BOXES));
      this.reservation = data.reserveBoxes(box, unlimited ? 0 : amount);
   }

   public static void start(Player player, Box box, int amount) {
      if (box == null || amount < 1 || amount > 5 || OpenTryResults.sendTryResult(player, box, amount)) return;
      PlayerData data = PlayerDataManager.getPlayerData(player);
      ClassicOpening opening = new ClassicOpening(player, data, box, amount);
      if (opening.reservation == null) return;
      // The result can remain visible after settlement, until the next opening uses this space.
      active.add(opening);
      data.setBusyOpening(true);
      if (opening.vault != null) opening.vault.setDuringOpening(true);
      try {
         for (ClassicOpening previous : new ArrayList<>(active)) {
            if (previous.released && previous.vault == opening.vault && (opening.vault != null || previous.player.equals(player))) {
               previous.finish();
            }
         }
         opening.runTaskTimer(Main.getPlugin(), 1L, 1L);
      } catch (RuntimeException | LinkageError error) {
         opening.finish();
         throw error;
      }
   }

   @Override public void run() {
      try {
         if (!player.isOnline() || (vault == null && !origin.getWorld().equals(player.getWorld()))) { finish(); return; }
         if (tick == 0) spawnDisplays();
         sequence.play(tick, sounds);
         if (tick < sequence.burstTick) {
            moveGift(origin.getYaw() + sequence.giftYaw(tick));
            moveOrbiters();
            sequence.risingParticles(origin, tick);
         } else if (tick == sequence.burstTick) {
            moveGift(yawToward(gift.getLocation(), player.getLocation()));
            for (ArmorStand satellite : orbiters) {
               removeDisplay(satellite);
            }
            orbiters.clear();
         } else if (tick == sequence.rewardTick) {
            if (!sequence.keepGiftDuringResult) {
               removeDisplay(gift);
               removeDisplay(title);
            }
            settle();
            if (closed) return;
            release();
         }
         int burstAge = tick - sequence.burstTick;
         if (burstAge >= 0 && burstAge < ClassicParticles.LAVA_FRAMES && tick < sequence.rewardTick) {
            sequence.lavaBurst(helmetCenter(gift, giftHelmetOffset), burstAge);
         }
         revealEffects.tick();
         if (tick >= sequence.rewardTick + sequence.resultTicks) {
            removeDisplays();
            if (!revealEffects.hasPendingEffects()) { finish(); return; }
         }
         tick++;
      } catch (RuntimeException | LinkageError error) {
         finish();
         throw error;
      }
   }

   private ItemStack giftItem() {
      FileConfiguration config = box.getConfigFile();
      String prefix = "falling-mystery-box-";
      String texture = config.getString(prefix + "head-texture", "");
      if (!texture.isEmpty()) return CustomHead.headFromBase64(texture);
      String owner = config.getString(prefix + "head-owner-name", "");
      if (config.getBoolean("use-player-head-instead-of-block") && !owner.isEmpty()) {
         return ItemStackUtils.getPlayerHead(owner, 1, true, null, null);
      }
      Material legacy = Material.matchMaterial(config.getString(prefix + "type", ""));
      if (legacy != null) return new ItemStack(legacy, 1, (short)config.getInt(prefix + "data"));

      Box.AnimationSettings first = box.getAnimationSettings();
      if (first.firstStateBoxPlayerHead) return ItemStackUtils.getPlayerHead(first.firstStateBoxPlayerHeadOwner, 1, true, null, null);
      if (first.firstStateBoxCustomHead) return CustomHead.headFromBase64(first.firstStateBoxCustomHeadValue);
      Material type = first.firstStateBoxType == null ? Material.ENDER_CHEST : first.firstStateBoxType;
      if (type == Material.ENDER_CHEST && !sequence.giftTexture.isEmpty()) return CustomHead.headFromUrl(sequence.giftTexture);
      return new ItemStack(type, 1, first.firstStateBoxData);
   }

   private void spawnDisplays() {
      gift = spawnDisplay(origin);
      ItemStack giftHelmet = giftItem();
      gift.setHelmet(giftHelmet);
      giftHelmetOffset = helmetOffset(giftHelmet.getType(), false);
      title = spawnDisplay(giftCenter().add(0, sequence.labelOffset, 0));
      title.setCustomName(PlaceholderUtils.translate(player, box, box.getBoxSettings().boxName));
      title.setCustomNameVisible(true);
      Material orbit = Material.matchMaterial(box.getConfigFile().getString("classic-orbit-material", sequence.orbitMaterial.name()));
      if (orbit == null) orbit = sequence.orbitMaterial;
      orbitHelmetOffset = helmetOffset(orbit, sequence.smallOrbiters);
      for (int i = 0; i < sequence.orbitCount; i++) {
         ArmorStand satellite = spawnDisplay(sequence.orbiterFeet(origin, 0, i, orbitHelmetOffset));
         satellite.setSmall(sequence.smallOrbiters);
         satellite.setHelmet(new ItemStack(orbit));
         orbiters.add(satellite);
      }
   }

   private ArmorStand spawnDisplay(Location position) {
      ArmorStand stand = position.getWorld().spawn(position, ArmorStand.class);
      displays.add(stand);
      stand.setMetadata(Main.getMetadataValue(), Main.getFixedMetadataValue());
      stand.setGravity(false);
      stand.setVisible(false);
      stand.setRemoveWhenFarAway(false);
      stand.setMarker(true);
      return stand;
   }

   private Location giftCenter() {
      return origin.clone().add(0, sequence.giftHeight(tick), 0);
   }

   static float yawToward(Location from, Location target) {
      double dx = target.getX() - from.getX(), dz = target.getZ() - from.getZ();
      if (from.getWorld() != target.getWorld() || (dx == 0 && dz == 0)) return from.getYaw();
      return (float)Math.toDegrees(Math.atan2(-dx, dz)); // Bukkit yaw: 0 = +Z, -90 = +X.
   }

   private void moveGift(float yaw) {
      Location center = giftCenter();
      Location feet = center.clone().subtract(0, giftHelmetOffset, 0);
      feet.setYaw(yaw);
      feet.setPitch(0);
      gift.teleport(feet);
      title.teleport(center.add(0, sequence.labelOffset, 0));
   }

   private void moveOrbiters() {
      Location giftCenter = helmetCenter(gift, giftHelmetOffset);
      for (int i = 0; i < orbiters.size(); i++) {
         Location feet = sequence.orbiterFeet(origin, tick, i, orbitHelmetOffset);
         ArmorStand satellite = orbiters.get(i);
         if (satellite.teleport(feet)) {
            sequence.linkParticles(tick, giftCenter, helmetCenter(satellite, orbitHelmetOffset));
         }
      }
   }

   private static Location helmetCenter(ArmorStand stand, double offset) {
      return stand.getLocation().add(0, offset, 0);
   }

   private static double helmetOffset(Material type, boolean small) {
      // Feet to model centre with the vanilla 1.12 head transform. Keep the existing
      // full-size anchor for custom display items with different model geometry.
      double fullSize = 1.78;
      if (type == Material.ENDER_CHEST) fullSize = 1.64944;
      if (type == Material.SKULL_ITEM) fullSize = 1.73538;
      // The child head layer scales its equipment to 70% and lowers its pivot.
      return small ? 0.7 * fullSize - 0.28095 : fullSize;
   }

   private void settle() {
      BoxLoot first = null;
      int highestLevel = -1;
      for (BoxLoot loot : rewards) {
         if (!reservation.consumeOne()) break;
         data.setStatistic(PlayerData.Statistic.BOXES_OPENED, data.getStatistic(PlayerData.Statistic.BOXES_OPENED) + 1);
         data.setLastOpening(Calendar.getInstance().getTime());
         ClassicRewards.grant(player, data, box, loot);
         if (closed) return; // A configured reward command can disconnect the player or disable the plugin.
         highestLevel = Math.max(highestLevel, loot.getLevel());
         if (first == null) first = loot;
      }
      if (first == null) return;
      Location center = giftCenter();
      // The batch shares one reveal. Individual grants still use each drop's own configuration.
      String name = box.getConfigFile().getString("falling-mystery-box-loot-name", first.getAnimationSettings().secondStateBoxBottomName);
      String top = PlaceholderUtils.translate(player, box, first, first.getAnimationSettings().secondStateBoxTopName);
      double rewardY = sequence.labelOffset + (sequence.keepGiftDuringResult ? sequence.lineSpacing : 0);
      // Many boxes use the box name again as their reward heading. Keep the original title instead.
      if (!sequence.keepGiftDuringResult || hasDistinctHeading(title.getCustomName(), top)) {
         showLabel(center.clone().add(0, rewardY + sequence.lineSpacing, 0), top);
      }
      showLabel(center.clone().add(0, rewardY, 0), PlaceholderUtils.translate(player, box, first, name));
      revealEffects.play(center, box, first, player, highestLevel);
   }

   static boolean hasDistinctHeading(String title, String heading) {
      String visible = ChatColor.stripColor(heading).trim();
      return !visible.isEmpty() && !visible.equals(ChatColor.stripColor(title).trim());
   }

   private void showLabel(Location position, String name) {
      ArmorStand label = spawnDisplay(position);
      label.setCustomName(name);
      label.setCustomNameVisible(true);
   }

   private void removeDisplay(ArmorStand stand) {
      stand.remove();
      displays.remove(stand);
   }

   private void removeDisplays() {
      for (ArmorStand stand : displays) stand.remove();
      displays.clear();
   }

   public static boolean isVirtualVaultBusy(Player player) {
      return active.stream().anyMatch(opening -> opening.vault == null && !opening.released && opening.player.equals(player));
   }

   public static void cancelFor(Player player) {
      for (ClassicOpening opening : new ArrayList<>(active)) {
         if (opening.player.equals(player)) opening.finish();
      }
   }

   public static void unload(Chunk chunk) {
      for (ClassicOpening opening : new ArrayList<>(active)) {
         if (opening.usesChunk(chunk)) opening.finish();
      }
   }

   private boolean usesChunk(Chunk chunk) {
      if (!origin.getWorld().equals(chunk.getWorld())) return false;
      if (inChunk(origin, chunk) || revealEffects.usesChunk(chunk)) return true;
      for (ArmorStand stand : displays) {
         if (inChunk(stand.getLocation(), chunk)) return true;
      }
      return false;
   }

   static boolean inChunk(Location position, Chunk chunk) {
      return (position.getBlockX() >> 4) == chunk.getX() && (position.getBlockZ() >> 4) == chunk.getZ();
   }

   public static void unload(World world) {
      for (ClassicOpening opening : new ArrayList<>(active)) {
         if (opening.origin.getWorld().equals(world)) opening.finish();
      }
   }

   public static void shutdown() {
      for (ClassicOpening opening : new ArrayList<>(active)) opening.finish();
   }

   private void release() {
      if (released) return;
      released = true;
      reservation.release();
      data.setBusyOpening(active.stream().anyMatch(opening -> opening.data == data && !opening.released));
      if (vault != null) vault.setDuringOpening(false);
      data.setStatistic(PlayerData.Statistic.TIME_SPENT, data.getStatistic(PlayerData.Statistic.TIME_SPENT) + tick / 20);
   }

   private void finish() {
      if (closed) return;
      closed = true;
      try {
         removeDisplays();
         revealEffects.clear();
      } finally {
         active.remove(this);
         release();
         try { cancel(); } catch (IllegalStateException notScheduled) { /* Scheduling failed on shutdown. */ }
      }
   }
}
