package me.xericker.mysteryboxes.core.openings.shorter;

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

public class OpenEventShort {
   private final Player player;
   private final Box box;
   private final Vault vault;
   private final int boxesToOpen;
   public static final int FINISH_TARGET_STEP = 80;
   public static final int MAIN_TASK_PERIOD = 1;
   public static final int CHARGE_TARGET_STEP = 40;
   public static final int CHARGE_TASK_PERIOD = 1;
   public static final int REVEAL_TARGET_STEP = 120;
   public static final int REVEAL_TASK_PERIOD = 10;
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

   public OpenEventShort(Player player, Box box, Vault vault, int boxesToOpen) {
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
      this.coreBoxEntity = (ArmorStand)openingLoc.getWorld().spawn(openingLoc, ArmorStand.class);
      this.boxEntities.put(this.coreBoxEntity, this.boxLoots.get(Main.getRandom().nextInt(this.boxLoots.size())));
      OpenEventCore.updateEntity(this.coreBoxEntity, this.box.getAnimationSettings().firstStateBoxName);
      OpenEventCore.updateBox(this.coreBoxEntity, OpenEventCore.BoxEntityUpdate.FIRST_STATE, this.box, this.boxEntities.get(this.coreBoxEntity));
      final OpenMusicShort openMusicShort = new OpenMusicShort(openingLoc);
      openMusicShort.runTaskTimer(Main.getPlugin(), 5L, 3L);
      (new BukkitRunnable() {
         public void run() {
            if (OpenEventShort.this.validateFinish()) {
               openMusicShort.cancel();
               OpenEventShort.this.finishOpening();
               this.cancel();
            } else {
               if (OpenEventShort.this.openStep == 40) {
                  openMusicShort.cancel();
                  if (OpenEventShort.this.boxesToOpen == 1) {
                     OpenEventShort.this.doChargeSingle();
                  } else {
                     OpenEventShort.this.doChargeMultiple();
                  }
               }

               if (OpenEventShort.this.openStep == 120) {
                  if (OpenEventShort.this.boxesToOpen == 1) {
                     OpenEventShort.this.doRevealSingle();
                  } else {
                     OpenEventShort.this.doRevealMultiple();
                  }
               }

               Location boxEffectLoc = OpenEventShort.this.coreBoxEntity.getEyeLocation().subtract(0.0, 0.075, 0.0);
               World boxEffectWorld = boxEffectLoc.getWorld();
               if (OpenEventShort.this.openStep == 90) {
                  boxEffectWorld.playSound(boxEffectLoc, Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
                  boxEffectWorld.playSound(boxEffectLoc, Sound.BLOCK_ENDERCHEST_OPEN, 1.0F, 0.0F);

                  for (String particleValue : OpenEventShort.this.box.getParticleSettings().explosionParticles) {
                     WorldUtils.displayParticle(boxEffectLoc, particleValue);
                  }
               } else {
                  for (String particleValue : OpenEventShort.this.box.getParticleSettings().boxParticles) {
                     WorldUtils.displayParticle(boxEffectLoc, particleValue);
                  }
               }

               OpenEventShort.this.openStep++;
               if (OpenEventShort.this.finished) {
                  OpenEventShort.this.finishStep++;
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
      OpenEffectsShort.effectChargeParticles(this.coreBoxEntity, false);
      OpenEffectsShort.effectChargeSound(this.coreBoxEntity, false);
   }

   public void doChargeMultiple() {
      List<Location> circleLocs = LocationUtils.getCircle(this.coreBoxEntity.getEyeLocation(), 3.0, this.boxesToOpen);

      for (int i = 0; i < this.boxesToOpen; i++) {
         ArmorStand otherBoxEntity = (ArmorStand)circleLocs.get(i).getWorld().spawn(circleLocs.get(i).clone().subtract(0.0, 3.0, 0.0), ArmorStand.class);
         this.boxEntities.put(otherBoxEntity, this.boxLoots.get(Main.getRandom().nextInt(this.boxLoots.size())));
         OpenEventCore.updateEntity(otherBoxEntity, this.box.getAnimationSettings().firstStateBoxName);
         OpenEventCore.updateBox(otherBoxEntity, OpenEventCore.BoxEntityUpdate.FIRST_STATE, this.box, this.boxEntities.get(this.coreBoxEntity));
         OpenEffectsShort.effectChargeParticles(otherBoxEntity, true);
         OpenEffectsShort.effectChargeSound(this.coreBoxEntity, true);
      }

      final List<ArmorStand> boxEntities2 = new ArrayList<>(this.boxEntities.keySet());
      boxEntities2.remove(this.coreBoxEntity);
      (new BukkitRunnable() {
         public void run() {
            if (OpenEventShort.this.isOpeningCancelled()) {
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
      OpenEventCore.updateBox(this.coreBoxEntity, OpenEventCore.BoxEntityUpdate.SECOND_STATE, this.box, boxLoot);
      String boxBottomName = boxLoot.getAnimationSettings().secondStateBoxBottomName;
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
            if (OpenEventShort.this.isOpeningCancelled()) {
               this.cancel();
            } else {
               ArmorStand boxEntity = boxEntities2.get(this.boxEntityIndex);
               BoxLoot boxLoot = OpenEventShort.this.boxEntities.get(boxEntity);
               OpenEffectsShort.effectLootReveal(boxEntity, OpenEventShort.this.box, boxLoot, OpenEventShort.this.player);
               OpenEventCore.updateBox(boxEntity, OpenEventCore.BoxEntityUpdate.SECOND_STATE, OpenEventShort.this.box, boxLoot);
               String boxBottomName = boxLoot.getAnimationSettings().secondStateBoxBottomName;
               boxBottomName = PlaceholderUtils.translate(OpenEventShort.this.player, OpenEventShort.this.box, boxLoot, boxBottomName);
               OpenEventCore.updateEntity(OpenEventShort.this.coreBoxEntity, boxBottomName);
               OpenEventCore.lootMessages(OpenEventShort.this.player, OpenEventShort.this.box, boxLoot);
               OpenEventCore.lootBroadcasts(OpenEventShort.this.player, OpenEventShort.this.box, boxLoot);
               OpenEventCore.lootCommands(OpenEventShort.this.player, OpenEventShort.this.box, boxLoot);
               OpenEventCore.saveLootHistory(OpenEventShort.this.player, OpenEventShort.this.box, boxLoot);
               if (playerData.getBoxes(OpenEventShort.this.box) > 0) {
                  playerData.setStatistic(PlayerData.Statistic.BOXES_OPENED, playerData.getStatistic(PlayerData.Statistic.BOXES_OPENED) + 1);
                  playerData.setBoxes(OpenEventShort.this.box, playerData.getBoxes(OpenEventShort.this.box) - 1);
               }

               playerData.setLastOpening(Calendar.getInstance().getTime());
               this.boxEntityIndex++;
               if (this.boxEntityIndex == OpenEventShort.this.boxesToOpen) {
                  OpenEventShort.this.finished = true;
                  this.cancel();
               }
            }
         }
      }).runTaskTimer(Main.getPlugin(), 0L, 10L);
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
