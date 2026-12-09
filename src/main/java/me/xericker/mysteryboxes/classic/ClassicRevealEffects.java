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
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

/** Runs on the opening's clock so unloading the vault also removes its confetti. */
final class ClassicRevealEffects {
   private final List<Item> confettiItems = new ArrayList<>();
   private final List<FireworkObject> fireworks = new ArrayList<>();
   private Location center;
   private LootRevealItemConfetti confetti;
   private int fireworkPoints;
   private double fireworkRadius;
   private int fadeTicks;
   private long age;

   void play(Location location, Box box, BoxLoot loot, Player player) {
      center = location.clone();
      center.setYaw(player.getLocation().getYaw());
      if (loot.getSoundSettings().enabled) {
         for (SoundObject sound : loot.getSoundSettings().sounds) {
            if (!isBlast(sound.getSound().name())) {
               center.getWorld().playSound(center, sound.getSound(), sound.getVolume(), sound.getPitch());
            }
         }
      }
      if (loot.getFireworkSettings().enabled) {
         fireworks.addAll(loot.getFireworkSettings().fireworks);
         fireworkPoints = ClassicSettings.revealFireworkPoints();
         fireworkRadius = ClassicSettings.revealFireworkRadius();
         fadeTicks = ClassicSettings.revealFireworkFadeTicks();
      }
      if (box.getLootRevealLightning().isBoxLightningEnabled()) {
         center.getWorld().spigot().strikeLightningEffect(center, true);
      }
      if (box.getLootRevealLightning().isPlayerLightningEnabled()) {
         player.getWorld().spigot().strikeLightningEffect(player.getLocation(), true);
      }
      if (box.getLootRevealItemConfetti().isEnabled()) confetti = box.getLootRevealItemConfetti();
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
      if (!fireworks.isEmpty() && (age == 0 || age == fadeTicks)) {
         for (FireworkObject firework : fireworks) {
            SilentFirework.display(center, firework, age > 0, fireworkPoints, fireworkRadius);
         }
         if (age >= fadeTicks) fireworks.clear();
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
