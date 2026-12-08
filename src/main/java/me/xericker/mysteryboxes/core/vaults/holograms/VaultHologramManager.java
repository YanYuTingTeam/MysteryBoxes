package me.xericker.mysteryboxes.core.vaults.holograms;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class VaultHologramManager {
   private static List<VaultHologram> hologramList = new ArrayList<>();

   public static List<VaultHologram> getHologramList() {
      return hologramList;
   }

   public static List<VaultHologram> getHolograms(Player player) {
      List<VaultHologram> holograms = new ArrayList<>();

      for (VaultHologram vaultHologram : getHologramList()) {
         if (vaultHologram.getPlayer().getUniqueId().equals(player.getUniqueId())) {
            holograms.add(vaultHologram);
         }
      }

      return holograms;
   }

   public static void unregisterHolograms() {
      for (Player player : Bukkit.getOnlinePlayers()) {
         unregisterHolograms(player);
      }
   }

   public static void unregisterHolograms(Player player) {
      for (VaultHologram vaultHologram : getHolograms(player)) {
         unregisterHologram(vaultHologram);
      }
   }

   public static void unregisterHologram(VaultHologram vaultHologram) {
      vaultHologram.getVault().getHolograms().remove(vaultHologram);
      vaultHologram.removeHologram();
      hologramList.remove(vaultHologram);
   }
}
