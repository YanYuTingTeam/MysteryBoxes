package me.xericker.mysteryboxes.core.boxes.manager.data.lootreveals;

import me.xericker.mysteryboxes.core.boxes.manager.Box;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class LootRevealItemConfetti {
   private Box.LootRevealStatus lootRevealStatus;
   private boolean enabled;
   private int confettiDuration;
   private int stayDuration;
   private Material itemType;
   private byte itemData;
   private boolean itemGlow;

   public LootRevealItemConfetti(FileConfiguration boxFile) {
      try {
         String path = "loot-reveal-settings.item-confetti.";
         this.enabled = boxFile.getBoolean(path + "enabled");
         this.confettiDuration = boxFile.getInt(path + "confetti-duration");
         this.stayDuration = boxFile.getInt(path + "stay-duration");
         this.itemType = Material.matchMaterial(boxFile.getString(path + "item-type"));
         this.itemData = (byte)boxFile.getInt(path + "item-data");
         this.itemGlow = boxFile.getBoolean(path + "item-glow");
         this.lootRevealStatus = Box.LootRevealStatus.VALID;
      } catch (Exception var3) {
         this.lootRevealStatus = Box.LootRevealStatus.INVALID;
      }
   }

   public Box.LootRevealStatus getLootRevealStatus() {
      return this.lootRevealStatus;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public int getConfettiDuration() {
      return this.confettiDuration;
   }

   public int getStayDuration() {
      return this.stayDuration;
   }

   public Material getItemType() {
      return this.itemType;
   }

   public byte getItemData() {
      return this.itemData;
   }

   public boolean isItemGlow() {
      return this.itemGlow;
   }
}
