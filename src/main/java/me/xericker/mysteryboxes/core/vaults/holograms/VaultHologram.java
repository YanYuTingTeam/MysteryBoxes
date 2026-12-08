package me.xericker.mysteryboxes.core.vaults.holograms;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.vaults.Vault;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;

public class VaultHologram {
   private UUID hologramId = UUID.randomUUID();
   private Vault vault;
   private Player player;
   private List<ArmorStand> holograms;
   private boolean hologramHidden;
   private boolean hologramRemoved;

   public VaultHologram(Vault vault, Player player) {
      this.vault = vault;
      this.player = player;
      this.holograms = new ArrayList<>();
      this.updateHologram();
   }

   public void removeHologram() {
      for (ArmorStand hologram : this.holograms) {
         hologram.remove();
      }

      this.holograms.clear();
      this.hologramRemoved = true;
   }

   public void hideHologram() {
      for (ArmorStand hologram : this.getHolograms()) {
         Main.getEntityHider().hideEntity(this.player, hologram);
      }

      this.hologramHidden = true;
   }

   public void showHologram() {
      for (ArmorStand hologram : this.getHolograms()) {
         Main.getEntityHider().showEntity(this.player, hologram);
      }

      this.hologramHidden = false;
   }

   public void updateHologram() {
      if (!this.hologramRemoved && this.player != null && this.player.isOnline()) {
         List<String> lines = java.util.Arrays.asList(
               me.xericker.mysteryboxes.classic.ClassicSettings.text("holo-action"),
               me.xericker.mysteryboxes.classic.ClassicSettings.text("holo-title"));
         Location hologramLoc = this.vault.getLocation().add(0.5, 1, 0.5);
         if (this.holograms.size() < lines.size() || this.holograms.size() > lines.size()) {
            for (ArmorStand hologram : this.holograms) {
               hologram.remove();
            }

            this.holograms.clear();
            double heightDecrease = 0.0;

            for (int i = 0; i < lines.size(); i++) {
               ArmorStand hologram = (ArmorStand)hologramLoc.getWorld().spawn(hologramLoc.clone().subtract(0.0, heightDecrease, 0.0), ArmorStand.class);
               hologram.setMetadata(Main.getMetadataValue(), Main.getFixedMetadataValue());
               hologram.setGravity(false);
               hologram.setVisible(false);
               hologram.setMarker(true);
               hologram.setSmall(true);
               this.holograms.add(hologram);
               heightDecrease -= 0.25;
            }
         }

         for (int i = 0; i < lines.size(); i++) {
            ArmorStand hologram = this.holograms.get(i);
            hologram.setCustomNameVisible(true);
            hologram.setCustomName(PlaceholderUtils.translate(this.player, lines.get(i)));
         }
      }
   }

   public UUID getHologramId() {
      return this.hologramId;
   }

   public Vault getVault() {
      return this.vault;
   }

   public Player getPlayer() {
      return this.player;
   }

   public List<ArmorStand> getHolograms() {
      return this.holograms;
   }

   public boolean isHologramHidden() {
      return this.hologramHidden;
   }

   public boolean isHologramRemoved() {
      return this.hologramRemoved;
   }
}
