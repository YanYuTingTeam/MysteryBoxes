package me.xericker.mysteryboxes.core.openings.shorter;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.boxes.manager.data.FireworkObject;
import me.xericker.mysteryboxes.core.boxes.manager.data.SoundObject;
import me.xericker.mysteryboxes.utils.WorldUtils;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class OpenEffectsShort {
   public static void effectChargeSound(ArmorStand boxEntity, boolean reduceVolume) {
      effectChargeSound(boxEntity.getEyeLocation(), reduceVolume);
   }

   public static void effectChargeSound(final Location location, final boolean reduceVolume) {
      (new BukkitRunnable() {
         float pitch = 0.85F;

         public void run() {
            location.getWorld().playSound(location, Sound.ENTITY_FIREWORK_TWINKLE_FAR, reduceVolume ? 0.25F : 1.0F, this.pitch);
            this.pitch += 0.05F;
            if (this.pitch >= 1.1F) {
               this.cancel();
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 3L);
   }

   public static void effectChargeParticles(ArmorStand boxEntity, boolean reduceParticles) {
      effectChargeParticles(boxEntity.getEyeLocation().add(0.0, 1.0, 0.0), reduceParticles);
   }

   public static void effectChargeParticles(Location location, boolean reduceParticles) {
      for (int i = 0; i < (reduceParticles ? 100 : 500); i++) {
         Location randomLoc = location.clone();
         randomLoc.add((Main.getRandom().nextDouble() - 0.5) / 2.0, (Main.getRandom().nextDouble() - 0.5) / 2.0, (Main.getRandom().nextDouble() - 0.5) / 2.0);
         Vector vector = randomLoc.toVector().subtract(location.toVector()).normalize();
         Vector direction = vector.multiply(1.5 + Main.getRandom().nextDouble() * 5.0);
         location.getWorld().spawnParticle(Particle.ENCHANTMENT_TABLE, location, 0, direction.getX(), direction.getY(), direction.getZ(), 5.0);
      }
   }

   public static void effectLootReveal(ArmorStand boxEntity, Box box, BoxLoot boxLoot, Player player) {
      effectLootReveal(boxEntity, box, boxLoot, player, true);
   }

   public static void effectLootReveal(ArmorStand boxEntity, Box box, BoxLoot boxLoot, Player player, boolean skyText) {
      if (boxLoot.getSoundSettings().enabled) {
         for (SoundObject soundObject : boxLoot.getSoundSettings().sounds) {
            boxEntity.getWorld().playSound(boxEntity.getEyeLocation(), soundObject.getSound(), soundObject.getVolume(), soundObject.getPitch());
         }
      }

      if (boxLoot.getFireworkSettings().enabled) {
         for (FireworkObject FIreworkObject : boxLoot.getFireworkSettings().fireworks) {
            WorldUtils.spawnFirework(
               boxEntity.getEyeLocation(),
               FIreworkObject.getType(),
               FIreworkObject.isFlicker(),
               FIreworkObject.isTrail(),
               FIreworkObject.getPower(),
               FIreworkObject.getColors(),
               FIreworkObject.getFadeColors()
            );
         }
      }

      if (box.getLootRevealLightning().isBoxLightningEnabled()) {
         boxEntity.getWorld().strikeLightningEffect(boxEntity.getEyeLocation());
      }

      if (box.getLootRevealLightning().isPlayerLightningEnabled()) {
         player.getWorld().strikeLightningEffect(player.getLocation());
      }

      if (box.getLootRevealItemConfetti().isEnabled()) {
         effectItemConfetti(box, boxEntity);
      }

      if (skyText && box.getLootRevealTextHologram().isEnabled()) {
         box.getLootRevealTextHologram().display(boxEntity.getLocation());
      }
   }

   private static void effectItemConfetti(final Box box, final ArmorStand boxEntity) {
      (new BukkitRunnable() {
            int confettiStep = 0;
            int stayStep = 0;
            ItemStack itemStack = new ItemStack(box.getLootRevealItemConfetti().getItemType(), 1, box.getLootRevealItemConfetti().getItemData());
            List<Item> items = new ArrayList<>();

            public void run() {
               this.stayStep++;
               if (this.stayStep != box.getLootRevealItemConfetti().getStayDuration() * 6) {
                  this.confettiStep++;
                  if (this.confettiStep <= box.getLootRevealItemConfetti().getConfettiDuration() * 6) {
                     boxEntity.getWorld().playSound(boxEntity.getEyeLocation().add(0.0, 0.5, 0.0), Sound.ENTITY_CHICKEN_EGG, 1.0F, 1.0F);
                     boxEntity.getWorld().playSound(boxEntity.getEyeLocation().add(0.0, 0.5, 0.0), Sound.BLOCK_NOTE_CHIME, 1.0F, 2.0F);
                     Item item = boxEntity.getWorld().dropItem(boxEntity.getEyeLocation().add(0.0, 0.5, 0.0), this.itemStack);
                     item.setMetadata(Main.getMetadataValue(), Main.getFixedMetadataValue());
                     this.items.add(item);
                     Vector vector = new Vector(
                        (Main.getRandom().nextDouble() - 0.5) / 2.15, 0.15 + Main.getRandom().nextDouble() / 3.0, (Main.getRandom().nextDouble() - 0.5) / 2.15
                     );
                     item.setVelocity(vector);
                     item.setVelocity(vector);
                  }
               } else {
                  for (Item item : this.items) {
                     item.remove();
                  }

                  this.cancel();
               }
            }
         })
         .runTaskTimer(Main.getPlugin(), 0L, 3L);
   }

}
