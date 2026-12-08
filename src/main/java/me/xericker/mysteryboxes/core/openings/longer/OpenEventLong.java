package me.xericker.mysteryboxes.core.openings.longer;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.data.BoxLoot;
import me.xericker.mysteryboxes.core.openings.OpenEventCore;
import me.xericker.mysteryboxes.core.openings.shorter.OpenEffectsShort;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.core.vaults.holograms.VaultHologram;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.utils.LocationUtils;
import me.xericker.mysteryboxes.utils.WorldUtils;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class OpenEventLong {
   private final Player player;
   private final Box box;
   private final Vault vault;
   private final int boxesToOpen;
   public static final int FINISH_TARGET_STEP = 80;
   public static final int MAIN_TASK_PERIOD = 1;
   public static final int CHARGE_TARGET_STEP = 80;
   public static final int CHARGE_TASK_PERIOD = 1;
   public static final int REVEAL_TARGET_STEP = 160;
   public static final int REVEAL_TASK_PERIOD = 20;
   public static final int OPEN_ANIMATION_TASK_PERIOD = 1;
   public static final int OPEN_MUSIC_TASK_PERIOD = 3;
   private List<BoxLoot> boxLoots;
   private List<VaultHologram> hiddenHolograms;
   private ArmorStand coreBoxEntity;
   private ArmorStand coreBoxEntityTag;
   private Map<ArmorStand, BoxLoot> boxEntities;
   private int openStep;
   private int finishStep;
   private boolean cancelled;
   private boolean finished;

   public OpenEventLong(Player player, Box box, Vault vault, int boxesToOpen) {
      this.player = player;
      this.box = box;
      this.vault = vault;
      this.boxesToOpen = boxesToOpen;
   }

   public void openBox() {
      PlayerData playerData = PlayerDataManager.getPlayerData(this.player);
      Location openingLoc = this.getOpeningLocation();
      this.boxLoots = OpenEventCore.getBoxLoots(this.box, this.boxesToOpen);
      this.hiddenHolograms = this.hideHolograms();
      this.boxEntities = new HashMap<>();
      if (this.vault != null) {
         this.vault.setDuringOpening(true);
      }

      playerData.setBusyOpening(true);
      this.coreBoxEntity = (ArmorStand)openingLoc.getWorld().spawn(openingLoc.clone().subtract(0.0, 2.0, 0.0), ArmorStand.class);
      this.boxEntities.put(this.coreBoxEntity, this.boxLoots.get(Main.getRandom().nextInt(this.boxLoots.size())));
      OpenEventCore.updateEntity(this.coreBoxEntity);
      OpenEventCore.updateBox(this.coreBoxEntity, OpenEventCore.BoxEntityUpdate.FIRST_STATE, this.box, this.boxEntities.get(this.coreBoxEntity));
      final OpenAnimationLong openAnimationLong = new OpenAnimationLong(this.player, this.coreBoxEntity);
      openAnimationLong.runTaskTimer(Main.getPlugin(), 5L, 1L);
      final OpenMusicLong openMusicStandard = new OpenMusicLong(openingLoc);
      openMusicStandard.runTaskTimer(Main.getPlugin(), 5L, 3L);
      (new BukkitRunnable() {
         public void run() {
            if (OpenEventLong.this.validateFinish()) {
               openAnimationLong.cancel();
               openMusicStandard.cancel();
               OpenEventLong.this.finishOpening();
               this.cancel();
            } else {
               if (OpenEventLong.this.openStep == 80) {
                  openMusicStandard.cancel();
                  if (OpenEventLong.this.boxesToOpen == 1) {
                     OpenEventLong.this.doChargeSingle();
                  } else {
                     OpenEventLong.this.doChargeMultiple();
                  }
               }

               if (OpenEventLong.this.openStep == 160) {
                  if (OpenEventLong.this.boxesToOpen == 1) {
                     OpenEventLong.this.doRevealSingle();
                  } else {
                     OpenEventLong.this.doRevealMultiple();
                  }
               }

               Location boxEffectLoc = OpenEventLong.this.coreBoxEntity.getEyeLocation().subtract(0.0, 0.075, 0.0);
               World boxEffectWorld = boxEffectLoc.getWorld();
               if (OpenEventLong.this.openStep <= 65) {
                  boxEffectWorld.playSound(boxEffectLoc, Sound.BLOCK_NOTE_BELL, 1.0F, 2.0F);

                  for (String particleValue : OpenEventLong.this.box.getParticleSettings().spiralParticles) {
                     WorldUtils.displayParticle(boxEffectLoc, particleValue);
                  }
               } else if (OpenEventLong.this.openStep == 130) {
                  boxEffectWorld.playSound(boxEffectLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
                  boxEffectWorld.playSound(boxEffectLoc, Sound.BLOCK_ENDERCHEST_OPEN, 1.0F, 0.0F);

                  for (String particleValue : OpenEventLong.this.box.getParticleSettings().explosionParticles) {
                     WorldUtils.displayParticle(boxEffectLoc, particleValue);
                  }
               } else {
                  for (String particleValue : OpenEventLong.this.box.getParticleSettings().boxParticles) {
                     WorldUtils.displayParticle(boxEffectLoc, particleValue);
                  }
               }

               OpenEventLong.this.openStep++;
               if (OpenEventLong.this.finished) {
                  OpenEventLong.this.finishStep++;
               }
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 1L);
   }

   public boolean validateFinish() {
      return this.finished && this.finishStep == 80 || !this.player.isOnline();
   }

   public void finishOpening() {
      for (ArmorStand boxEntity : this.boxEntities.keySet()) {
         boxEntity.remove();
      }

      if (this.coreBoxEntityTag != null) {
         this.coreBoxEntityTag.remove();
      }

      PlayerData playerData = PlayerDataManager.getPlayerData(this.player);
      playerData.setBusyOpening(false);

      for (VaultHologram vaultHologram : this.hiddenHolograms) {
         vaultHologram.showHologram();
      }

      if (this.vault != null) {
         this.vault.setDuringOpening(false);
      }

      this.coreBoxEntity.remove();
      this.cancelOpening();
   }

   public void doChargeSingle() {
      OpenEventCore.updateEntity(this.coreBoxEntity, this.box.getAnimationSettings().firstStateBoxName);
      OpenEffectsLong.effectChargeParticles(this.coreBoxEntity, false);
      OpenEffectsLong.effectChargeSound(this.coreBoxEntity, false);
   }

   public void doChargeMultiple() {
      List<Location> circleLocs = LocationUtils.getCircle(this.coreBoxEntity.getEyeLocation(), 3.0, this.boxesToOpen);

      for (int i = 0; i < this.boxesToOpen; i++) {
         ArmorStand otherBoxEntity = (ArmorStand)circleLocs.get(i).getWorld().spawn(circleLocs.get(i).clone().subtract(0.0, 3.0, 0.0), ArmorStand.class);
         this.boxEntities.put(otherBoxEntity, this.boxLoots.get(Main.getRandom().nextInt(this.boxLoots.size())));
         OpenEventCore.updateEntity(otherBoxEntity, this.box.getAnimationSettings().firstStateBoxName);
         OpenEventCore.updateBox(otherBoxEntity, OpenEventCore.BoxEntityUpdate.FIRST_STATE, this.box, this.boxEntities.get(this.coreBoxEntity));
         OpenEffectsLong.effectChargeParticles(otherBoxEntity, true);
         OpenEffectsLong.effectChargeSound(this.coreBoxEntity, true);
      }

      final List<ArmorStand> boxEntities2 = new ArrayList<>(this.boxEntities.keySet());
      boxEntities2.remove(this.coreBoxEntity);
      (new BukkitRunnable() {
         public void run() {
            if (OpenEventLong.this.isOpeningCancelled()) {
               this.cancel();
            } else {
               for (ArmorStand boxEntity : boxEntities2) {
                  if (!boxEntity.isDead()) {
                     Location boxEntityLoc = boxEntity.getLocation();
                     boxEntityLoc.setYaw(boxEntityLoc.getYaw() - 5.0F);
                     boxEntity.teleport(boxEntityLoc);
                  }
               }
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 1L);
   }

   public void doRevealSingle() {
      PlayerData playerData = PlayerDataManager.getPlayerData(this.player);
      BoxLoot boxLoot = this.boxEntities.get(this.coreBoxEntity);
      this.coreBoxEntityTag = (ArmorStand)this.coreBoxEntity.getWorld().spawn(this.coreBoxEntity.getLocation().clone().add(0.0, 0.25, 0.0), ArmorStand.class);
      OpenEventCore.updateEntity(this.coreBoxEntityTag, boxLoot.getAnimationSettings().secondStateBoxTopName);
      OpenEffectsShort.effectLootReveal(this.coreBoxEntity, this.box, boxLoot, this.player);
      OpenEventCore.updateBox(this.coreBoxEntity, OpenEventCore.BoxEntityUpdate.SECOND_STATE, this.box, this.boxEntities.get(this.coreBoxEntity));
      String boxBottomName = this.boxEntities.get(this.coreBoxEntity).getAnimationSettings().secondStateBoxBottomName;
      boxBottomName = PlaceholderUtils.translate(this.player, this.box, boxLoot, boxBottomName);
      OpenEventCore.updateEntity(this.coreBoxEntity, boxBottomName);
      OpenEventCore.lootMessages(this.player, this.box, boxLoot);
      OpenEventCore.lootBroadcasts(this.player, this.box, boxLoot);
      OpenEventCore.lootCommands(this.player, this.box, boxLoot);
      OpenEventCore.saveLootHistory(this.player, this.box, boxLoot);
      if (playerData.getBoxes(this.box) > 0) {
         playerData.setStatistic(PlayerData.Statistic.BOXES_OPENED, playerData.getStatistic(PlayerData.Statistic.BOXES_OPENED) + 1);
         playerData.setBoxes(this.box, playerData.getBoxes(this.box) - 1);
      }

      playerData.setLastOpening(Calendar.getInstance().getTime());
      this.finished = true;
   }

   public void doRevealMultiple() {
      final PlayerData playerData = PlayerDataManager.getPlayerData(this.player);
      final List<ArmorStand> boxEntities2 = new ArrayList<>(this.boxEntities.keySet());
      boxEntities2.remove(this.coreBoxEntity);
      (new BukkitRunnable() {
         int boxEntityIndex = 0;

         public void run() {
            if (OpenEventLong.this.isOpeningCancelled()) {
               this.cancel();
            } else {
               ArmorStand boxEntity = boxEntities2.get(this.boxEntityIndex);
               BoxLoot boxLoot = OpenEventLong.this.boxEntities.get(boxEntity);
               OpenEffectsShort.effectLootReveal(boxEntity, OpenEventLong.this.box, boxLoot, OpenEventLong.this.player);
               OpenEventCore.updateBox(boxEntity, OpenEventCore.BoxEntityUpdate.SECOND_STATE, OpenEventLong.this.box, boxLoot);
               String boxBottomName = boxLoot.getAnimationSettings().secondStateBoxBottomName;
               boxBottomName = PlaceholderUtils.translate(OpenEventLong.this.player, OpenEventLong.this.box, boxLoot, boxBottomName);
               OpenEventCore.updateEntity(OpenEventLong.this.coreBoxEntity, boxBottomName);
               OpenEventCore.lootMessages(OpenEventLong.this.player, OpenEventLong.this.box, boxLoot);
               OpenEventCore.lootBroadcasts(OpenEventLong.this.player, OpenEventLong.this.box, boxLoot);
               OpenEventCore.lootCommands(OpenEventLong.this.player, OpenEventLong.this.box, boxLoot);
               OpenEventCore.saveLootHistory(OpenEventLong.this.player, OpenEventLong.this.box, boxLoot);
               if (playerData.getBoxes(OpenEventLong.this.box) > 0) {
                  playerData.setStatistic(PlayerData.Statistic.BOXES_OPENED, playerData.getStatistic(PlayerData.Statistic.BOXES_OPENED) + 1);
                  playerData.setBoxes(OpenEventLong.this.box, playerData.getBoxes(OpenEventLong.this.box) - 1);
               }

               playerData.setLastOpening(Calendar.getInstance().getTime());
               this.boxEntityIndex++;
               if (this.boxEntityIndex == OpenEventLong.this.boxesToOpen) {
                  OpenEventLong.this.finished = true;
                  this.cancel();
               }
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 20L);
   }

   public Location getOpeningLocation() {
      Location openingLoc = this.vault != null && this.vault.getLocation() != null ? this.vault.getLocation().add(0.5, 0.75, 0.5) : this.player.getLocation();
      openingLoc.setYaw(this.player.getLocation().getYaw() - 180.0F);
      return openingLoc;
   }

   public List<VaultHologram> hideHolograms() {
      if (this.vault == null) {
         return new ArrayList<>();
      } else {
         for (VaultHologram vaultHologram : this.vault.getHolograms()) {
            if (!vaultHologram.isHologramHidden()) {
               vaultHologram.hideHologram();
               if (this.hiddenHolograms == null) {
                  this.hiddenHolograms = new ArrayList<>();
               }

               this.hiddenHolograms.add(vaultHologram);
            }
         }

         return this.hiddenHolograms;
      }
   }

   public boolean isOpeningCancelled() {
      return this.cancelled;
   }

   public void cancelOpening() {
      this.cancelled = true;
   }
}
