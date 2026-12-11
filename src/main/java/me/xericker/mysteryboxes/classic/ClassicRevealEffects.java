package me.xericker.mysteryboxes.classic;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.boxes.manager.data.FireworkObject;
import me.xericker.mysteryboxes.core.boxes.manager.data.SoundObject;
import me.xericker.mysteryboxes.core.boxes.manager.data.lootreveals.LootRevealItemConfetti;
import org.bukkit.Chunk;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.util.Vector;

/** Runs on the opening's clock so unloading the vault also removes its confetti. */
final class ClassicRevealEffects {
   private static final Sound PORTAL_TRIGGER = OpeningSequence.sound("BLOCK_PORTAL_TRIGGER", "PORTAL_TRIGGER");
   private static final Sound DRAGON_GROWL = OpeningSequence.sound("ENTITY_ENDERDRAGON_GROWL", "ENDERDRAGON_GROWL");
   private final List<Item> confettiItems = new ArrayList<>();
   private final List<FireworkObject> fireworks = new ArrayList<>();
   private Location center;
   private LootRevealItemConfetti confetti;
   private SilentFirework fireworkDisplay;
   private long age;

   void play(Location location, Box box, BoxLoot loot, Player player, int highestLevel) {
      center = location.clone();
      center.setYaw(player.getLocation().getYaw());
      if (loot.getSoundSettings().enabled) {
         Sound qualitySound = soundForLevel(highestLevel);
         for (SoundObject sound : loot.getSoundSettings().sounds) {
            if (!isBlast(sound.getSound().name())) {
               center.getWorld().playSound(center, sound.getSound(), sound.getVolume(), sound.getPitch());
               if (sound.getSound() == qualitySound) qualitySound = null;
            }
         }
         if (qualitySound != null) center.getWorld().playSound(center, qualitySound, 1F, 1F);
      }
      if (loot.getFireworkSettings().enabled) {
         if (ClassicSettings.useWhiteRocket()) {
            // The batch has one main gift and one native detonation, at its final display centre.
            detonateWhiteRocket(center, Main.getMetadataValue(), Main.getFixedMetadataValue());
         } else {
            fireworks.addAll(loot.getFireworkSettings().fireworks);
            fireworkDisplay = ClassicSettings.revealFirework();
         }
      }
      if (box.getLootRevealLightning().isBoxLightningEnabled()) {
         center.getWorld().spigot().strikeLightningEffect(center, true);
      }
      if (box.getLootRevealLightning().isPlayerLightningEnabled()) {
         player.getWorld().spigot().strikeLightningEffect(player.getLocation(), true);
      }
      if (box.getLootRevealItemConfetti().isEnabled()) confetti = box.getLootRevealItemConfetti();
   }

   private static Sound soundForLevel(int level) {
      if (level < 0) return null;
      return level == 0 ? PORTAL_TRIGGER : DRAGON_GROWL;
   }

   static void detonateWhiteRocket(Location center, String metadataKey, MetadataValue marker) {
      // 1.12 sends the rocket item to viewers on spawn. Setting its star afterwards
      // can deliver the detonation packet before the client learns the colour.
      Firework rocket = center.getWorld().spawn(center, Firework.class, firework -> {
         FireworkMeta meta = firework.getFireworkMeta();
         meta.setPower(0);
         meta.addEffect(FireworkEffect.builder().with(FireworkEffect.Type.BALL).withColor(Color.WHITE).build());
         firework.setFireworkMeta(meta);
         firework.setVelocity(new Vector());
         firework.setMetadata(metadataKey, marker);
      });
      rocket.detonate();
   }

   static boolean isBlast(String sound) {
      switch (sound) {
         case "EXPLODE":
         case "ENTITY_GENERIC_EXPLODE":
         case "FIREWORK_BLAST":
         case "FIREWORK_BLAST2":
         case "FIREWORK_LARGE_BLAST":
         case "FIREWORK_LARGE_BLAST2":
         case "ENTITY_FIREWORK_BLAST":
         case "ENTITY_FIREWORK_BLAST_FAR":
         case "ENTITY_FIREWORK_LARGE_BLAST":
         case "ENTITY_FIREWORK_LARGE_BLAST_FAR":
            return true;
         default:
            return false;
      }
   }

   void tick() {
      if (!hasPendingEffects()) return;
      if (!fireworks.isEmpty()) {
         fireworkDisplay.display(center, fireworks, (int)age);
         if (age >= fireworkDisplay.fadeTicks) fireworks.clear();
      }
      if (confetti != null) {
         // The v380 settings use six three-tick steps per configured second.
         if (age >= confetti.getStayDuration() * 18L) {
            removeConfetti();
         } else if (age % 3 == 0 && age < confetti.getConfettiDuration() * 18L) {
            ItemStack stack = new ItemStack(confetti.getItemType(), 1, confetti.getItemData());
            Item item = center.getWorld().dropItem(center, stack);
            confettiItems.add(item);
            item.setMetadata(Main.getMetadataValue(), Main.getFixedMetadataValue());
            item.setPickupDelay(Integer.MAX_VALUE);
            ThreadLocalRandom random = ThreadLocalRandom.current();
            item.setVelocity(new Vector((random.nextDouble() - 0.5) / 2.15, 0.15 + random.nextDouble() / 3,
                  (random.nextDouble() - 0.5) / 2.15));
         }
      }
      age++;
   }

   boolean hasPendingEffects() {
      return !fireworks.isEmpty() || confetti != null;
   }

   boolean usesChunk(Chunk chunk) {
      for (Item item : confettiItems) {
         Location at = item.getLocation();
         if (at.getWorld() == chunk.getWorld() && ClassicOpening.inChunk(at, chunk)) return true;
      }
      return false;
   }

   void clear() {
      fireworks.clear();
      removeConfetti();
   }

   private void removeConfetti() {
      confetti = null;
      for (Item item : confettiItems) item.remove();
      confettiItems.clear();
   }
}
