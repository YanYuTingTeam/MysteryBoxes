package me.xericker.mysteryboxes.core.vaults.tasks;

import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.core.vaults.VaultManager;
import me.xericker.mysteryboxes.core.vaults.holograms.VaultHologram;
import me.xericker.mysteryboxes.core.vaults.holograms.VaultHologramManager;
import org.bukkit.Bukkit;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public class TaskVaultHolograms extends BukkitRunnable {
   public void run() {
      if (!Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_HOLOGRAMS_ENABLED))) {
         this.cancel();
      } else {
         for (Player player : Bukkit.getOnlinePlayers()) {

            for (Vault vault : VaultManager.getVaultList()) {
               boolean alreadyExists = false;
               boolean sameWorld = vault.getLocation().getWorld() == player.getWorld();
               int renderDistance = Integer.parseInt(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_HOLOGRAMS_RENDER_DISTANCE));
               boolean withinRange = sameWorld && vault.getLocation().distance(player.getLocation()) <= renderDistance;

               for (VaultHologram vaultHologram : VaultHologramManager.getHologramList()) {
                  alreadyExists = vaultHologram.getPlayer().getUniqueId().equals(player.getUniqueId())
                     && vaultHologram.getVault().getVaultId().equals(vault.getVaultId());
                  if (alreadyExists) {
                     break;
                  }
               }

               if (!alreadyExists && withinRange) {
                  VaultHologram vaultHologramx = new VaultHologram(vault, player);
                  VaultHologramManager.getHologramList().add(vaultHologramx);
                  vault.getHolograms().add(vaultHologramx);
               } else if (alreadyExists && !withinRange) {
                  for (VaultHologram vaultHologramx : VaultHologramManager.getHologramList()) {
                     if (vaultHologramx.getPlayer().getUniqueId().equals(player.getUniqueId())
                        && vaultHologramx.getVault().getVaultId().equals(vault.getVaultId())) {
                        vaultHologramx.removeHologram();
                     }
                  }
               }

            }
         }

         for (int i = VaultHologramManager.getHologramList().size() - 1; i >= 0; i--) {
            VaultHologram vaultHologramxx = VaultHologramManager.getHologramList().get(i);
            if (vaultHologramxx.isHologramRemoved() || !vaultHologramxx.getPlayer().isOnline()) {
               VaultHologramManager.unregisterHologram(vaultHologramxx);
            }
         }

         for (VaultHologram vaultHologramxx : VaultHologramManager.getHologramList()) {
            vaultHologramxx.updateHologram();

            for (Player player : Bukkit.getOnlinePlayers()) {
               if (player != vaultHologramxx.getPlayer()) {
                  for (ArmorStand hologram : vaultHologramxx.getHolograms()) {
                     Main.getEntityHider().hideEntity(player, hologram);
                  }
               }
            }
         }
      }
   }
}
