package me.xericker.mysteryboxes.core.boxes.manager.data.lootreveals;

import me.xericker.mysteryboxes.core.boxes.manager.Box;
import org.bukkit.configuration.file.FileConfiguration;

public class LootRevealLightning {
   private Box.LootRevealStatus lootRevealStatus;
   private boolean boxLightningEnabled;
   private boolean playerLightningEnabled;

   public LootRevealLightning(FileConfiguration boxFile) {
      try {
         String path = "loot-reveal-settings.";
         this.boxLightningEnabled = boxFile.getBoolean(path + "box-lightning.enabled");
         this.playerLightningEnabled = boxFile.getBoolean(path + "player-lightning.enabled");
         this.lootRevealStatus = Box.LootRevealStatus.VALID;
      } catch (Exception var3) {
         this.lootRevealStatus = Box.LootRevealStatus.INVALID;
      }
   }

   public Box.LootRevealStatus getLootRevealStatus() {
      return this.lootRevealStatus;
   }

   public boolean isBoxLightningEnabled() {
      return this.boxLightningEnabled;
   }

   public boolean isPlayerLightningEnabled() {
      return this.playerLightningEnabled;
   }
}
