package me.xericker.mysteryboxes.core.vaults.tasks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.core.vaults.VaultManager;
import me.xericker.mysteryboxes.utils.LocationUtils;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.BlockFace;
import org.bukkit.scheduler.BukkitRunnable;

public class TaskVaultParticles extends BukkitRunnable {
   private Map<Integer, Integer> pointIndexes = new HashMap<>();
   private Map<Integer, Double> pointValues = new HashMap<>();
   private Map<Integer, BlockFace> pointDirections = new HashMap<>();
   private int particlePoints = 3;
   private int particlePointMultiplier = 10;

   public TaskVaultParticles() {
      BlockFace blockFace = BlockFace.UP;
      int i = 0;

      for (int y = 0; i < this.particlePoints; y += this.particlePoints * this.particlePointMultiplier / this.particlePoints) {
         this.pointIndexes.put(i, y);
         this.pointValues.put(i, 0.0);
         this.pointDirections.put(i, blockFace);
         if (blockFace == BlockFace.DOWN) {
            blockFace = BlockFace.UP;
         } else {
            blockFace = BlockFace.DOWN;
         }

         i++;
      }

      this.runTaskTimer(Main.getPlugin(), 0L, 1L);
   }

   public void run() {
      for (int i = 0; i < this.particlePoints; i++) {
         this.pointIndexes.put(i, this.pointIndexes.get(i) + 1);
         if (this.pointIndexes.get(i) >= this.particlePoints * this.particlePointMultiplier) {
            this.pointIndexes.put(i, 0);
         }
      }

      Particle particleType = Particle.valueOf(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_PARTICLE_TYPE));
      double circleSize = Double.parseDouble(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_CIRCLE_SIZE));
      double particleX = Integer.parseInt(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_PARTICLE_X_OFFSET));
      double particleY = Integer.parseInt(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_PARTICLE_Y_OFFSET));
      double particleZ = Integer.parseInt(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_PARTICLE_Z_OFFSET));
      double blockX = Double.parseDouble(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_BLOCK_X_OFFSET));
      double blockY = Double.parseDouble(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_BLOCK_Y_OFFSET));
      double blockZ = Double.parseDouble(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_BLOCK_Z_OFFSET));

      for (int circlePoint : this.pointIndexes.keySet()) {
         if (this.pointDirections.get(circlePoint) == BlockFace.UP) {
            this.pointValues.put(circlePoint, this.pointValues.get(circlePoint) + 0.045);
         } else if (this.pointDirections.get(circlePoint) == BlockFace.DOWN) {
            this.pointValues.put(circlePoint, this.pointValues.get(circlePoint) - 0.045);
         }

         if (this.pointValues.get(circlePoint) >= 0.65) {
            this.pointDirections.put(circlePoint, BlockFace.DOWN);
         } else if (this.pointValues.get(circlePoint) <= -0.65) {
            this.pointDirections.put(circlePoint, BlockFace.UP);
         }
      }

      for (Vault vault : VaultManager.getVaultList()) {
         if (!vault.isDuringOpening() && !vault.isDuringCrafting()) {
            Location vaultLoc = vault.getLocation();
            vaultLoc.add(blockX, blockY, blockZ);
            List<Location> circleLocs = LocationUtils.getCircle(vaultLoc, circleSize, this.particlePoints * this.particlePointMultiplier);

            for (int circlePoint : this.pointIndexes.keySet()) {
               Location location = circleLocs.get(this.pointIndexes.get(circlePoint));
               location.add(0.0, this.pointValues.get(circlePoint), 0.0);
               vaultLoc.getWorld().spawnParticle(particleType, location, 1, particleX, particleY, particleZ, 0.0);
            }
         }
      }
   }
}
