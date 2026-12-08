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
import org.bukkit.Sound;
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
                                  : vault.getLocation().add(0.5, 0.4, 0.5);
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
         int reveal = 92 + 10 * animation;
         if (tick < reveal) {
            for (int i = 0; i < displays.size(); i++) move(displays.get(i), i, reveal);
            if (tick % 6 == 0) origin.getWorld().playSound(origin, Sound.BLOCK_NOTE_CHIME, 0.55F, 0.65F + tick / (float)reveal);
         } else if (delivered < rewards.size() && (tick - reveal) % 4 == 0) {
            int index = delivered++;
            reveal(index);
            if (closed) return;
         } else if (tick > reveal + 4 * rewards.size() + 35) { finish(); return; }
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
      Material fallback = first ? Material.ENDER_CHEST : ClassicSettings.revealBlock(box);
      Material material = Material.matchMaterial(box.getConfigFile().getString(prefix + "type", fallback.name()));
      return new ItemStack(material == null ? fallback : material, 1, (short)box.getConfigFile().getInt(prefix + "data"));
   }

   private void spawnDisplays() {
      String stars = "✬✬✬✬";
      String label = box.getConfigFile().getString("falling-mystery-box-type-name", "&bMystery Box &7(&e" +
            stars.substring(0, animation) + "&8" + stars.substring(animation) + "&7)");
      spawnDisplay(stageItem(true), ChatColor.translateAlternateColorCodes('&', label), false);
      Material[] orbit = {Material.ENDER_CHEST, Material.GOLD_BLOCK, Material.EMERALD_BLOCK, Material.DIAMOND_BLOCK};
      Material type = Material.matchMaterial(box.getConfigFile().getString("classic-orbit-material", orbit[animation - 1].name()));
      for (int i = 0; i < 4; i++) spawnDisplay(new ItemStack(type == null ? orbit[animation - 1] : type), null, true);
   }

   private void spawnDisplay(ItemStack item, String name, boolean small) {
      ArmorStand stand = origin.getWorld().spawn(origin, ArmorStand.class);
      displays.add(stand);
      OpenEventCore.updateEntity(stand, name);
      stand.setSmall(small);
      stand.setMarker(true);
      stand.setHelmet(item);
   }

   private void move(ArmorStand stand, int index, int duration) {
      double phase = tick / (double)duration;
      Location pos = origin.clone();
      double rise = Math.min(1, phase * 3);
      if (index == 0) {
         pos.add(0, 0.1 + rise * 0.7, 0);
      } else {
         double angle = (index - 1) * Math.PI / 2 + tick * (0.075 + animation * 0.018);
         double radius = (0.4 + 0.6 * rise) * (1 - 0.6 * Math.max(0, (phase - 0.7) / 0.3));
         double arc = animation == 1 ? 0 : Math.sin(angle * 2 + phase * Math.PI) * animation * 0.055;
         pos.add(radius * Math.cos(angle), -0.15 + arc, radius * Math.sin(angle));
         if (tick % 2 == 0) {
            double[][] colors = {{0.68,0.12,0.8},{1,0.65,0.08},{0.02,0.8,0.28},{0.03,0.85,1}};
            double[] rgb = colors[animation - 1];
            Location particle = pos.clone().add(0, 0.8, 0);
            particle.getWorld().spawnParticle(Particle.REDSTONE, particle, 0, rgb[0], rgb[1], rgb[2], 1);
            particle.getWorld().spawnParticle(Particle.FIREWORKS_SPARK, particle, 1, 0, 0, 0, 0);
         }
      }
      pos.setYaw(origin.getYaw() + tick * (6 + animation));
      stand.teleport(pos);
      if (index == 0 && phase > 0.65 && tick % 2 == 0) {
         pos.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, stand.getEyeLocation(), 16, 0.4, 0.4, 0.4, 0.4);
      }
   }

   private void reveal(int index) {
      boolean unlimited = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigValue.UNLOCK_BOXES));
      if (!unlimited && data.getBoxes(box) <= 0) { finish(); return; }
      BoxLoot loot = rewards.get(index);
      ArmorStand stand = displays.get(0);
      String label = box.getConfigFile().getString("falling-mystery-box-loot-name", "&rLoot: {LOOT_NAME}");
      stand.setCustomName(ChatColor.translateAlternateColorCodes('&',label.replace("{LOOT_NAME}", loot.getLootSettings().lootName)));
      Location loc = stand.getEyeLocation();
      World world = loc.getWorld();
      if (index == 0) {
         for (int i = 1; i < displays.size(); i++) displays.get(i).remove();
         stand.setHelmet(stageItem(false));
         world.spawnParticle(Particle.LAVA, loc, 15, 0.3, 0.3, 0.3, 0);
         world.spawnParticle(Particle.FLAME, loc, 40, 0.3, 0.3, 0.3, 0.05);
         world.spawnParticle(Particle.SMOKE_NORMAL, loc, 40, 0.3, 0.3, 0.3, 0.05);
         world.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 0.8F, 1F);
         if (box.getConfigFile().getBoolean("effects.particle-wave.enabled")) particleWave(loc);
      }
      world.spawnParticle(Particle.EXPLOSION_NORMAL, loc, 12, 0.3, 0.3, 0.3, 0.05);
      world.spawnParticle(Particle.CRIT_MAGIC, loc, 12, 0.25, 0.25, 0.25, 0.05);
      if (!unlimited) data.setBoxes(box, data.getBoxes(box) - 1);
      data.setStatistic(PlayerData.Statistic.BOXES_OPENED, data.getStatistic(PlayerData.Statistic.BOXES_OPENED) + 1);
      data.setLastOpening(Calendar.getInstance().getTime());
      ClassicRewards.grant(player, data, box, loot);
      if (index == 0 && !closed) me.xericker.mysteryboxes.core.openings.shorter.OpenEffectsShort.effectLootReveal(stand, box, loot, player, false);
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

