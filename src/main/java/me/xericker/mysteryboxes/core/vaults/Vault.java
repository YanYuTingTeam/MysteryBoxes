package me.xericker.mysteryboxes.core.vaults;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import me.xericker.mysteryboxes.core.vaults.holograms.VaultHologram;
import org.bukkit.Location;

public class Vault {
   private UUID vaultId = UUID.randomUUID();
   private Date creationDate;
   private Location location;
   private List<VaultHologram> holograms;
   private boolean duringOpening;
   private boolean duringCrafting;

   Vault(Location location, Date creationDate) {
      this.creationDate = creationDate;
      this.location = location;
      this.holograms = new ArrayList<>();
   }

   public UUID getVaultId() {
      return this.vaultId;
   }

   public Date getCreationDate() {
      return this.creationDate;
   }

   public Location getLocation() {
      return this.location.clone();
   }

   public List<VaultHologram> getHolograms() {
      return this.holograms;
   }

   public boolean isDuringOpening() {
      return this.duringOpening;
   }

   public void setDuringOpening(boolean duringOpening) {
      this.duringOpening = duringOpening;
   }

   public boolean isDuringCrafting() {
      return this.duringCrafting;
   }

   public void setDuringCrafting(boolean duringCrafting) {
      this.duringCrafting = duringCrafting;
   }
}
