package me.xericker.mysteryboxes.playerdata.loothistory;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import org.bukkit.Material;

public class LootHistory {
   private PlayerData playerData;
   private UUID historyId;
   private Date acquireDate;
   private String boxId;
   private Material iconType;
   private String lootName;
   private String boxName;

   LootHistory(PlayerData playerData, String boxId, Material iconType, String lootName, String boxName) {
      this.playerData = playerData;
      this.historyId = UUID.randomUUID();
      this.boxId = boxId;
      this.iconType = iconType;
      this.lootName = lootName;
      this.boxName = boxName;
      this.registerDate(null);
   }

   LootHistory(PlayerData playerData, UUID historyId, String acquireDate, String boxId, Material iconType, String lootName, String boxName) {
      this.playerData = playerData;
      this.historyId = historyId;
      this.boxId = boxId;
      this.iconType = iconType;
      this.lootName = lootName;
      this.boxName = boxName;
      this.registerDate(acquireDate);
   }

   private void registerDate(String dateString) {
      if (dateString == null) {
         this.acquireDate = Calendar.getInstance().getTime();
      } else {
         try {
            DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy,HH:mm:ss");
            this.acquireDate = dateFormat.parse(dateString);
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }
   }

   public PlayerData getPlayerData() {
      return this.playerData;
   }

   public UUID getHistoryId() {
      return this.historyId;
   }

   public Date getAcquireDate() {
      return this.acquireDate;
   }

   public String getBoxId() {
      return this.boxId;
   }

   public Material getIconType() {
      return this.iconType;
   }

   public String getLootName() {
      return this.lootName;
   }

   public String getBoxName() {
      return this.boxName;
   }
}
