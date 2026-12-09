package me.xericker.mysteryboxes.playerdata.playerdata;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.boxfinder.BoxFinder;
import me.xericker.mysteryboxes.core.vaults.Vault;
import me.xericker.mysteryboxes.playerdata.loothistory.LootHistory;

public class PlayerData {
   private final UUID playerId;
   private String playerName;
   private long expiryTime;
   private Map<Box, Integer> boxList = new HashMap<>();
   // Pending openings reserve their own share. Only settled draws change the saved balance.
   private final Map<Box, Integer> reservedBoxes = new HashMap<>();
   private Map<PlayerData.Statistic, Integer> statisticList = new HashMap<>();
   private List<LootHistory> lootHistoryList = new ArrayList<>();
   private Map<BoxFinder, Double> boxFinderPlayTimeList = new HashMap<>();
   private Map<BoxFinder, Long> boxFinderPenaltyList = new HashMap<>();
   private Map<BoxFinder, Long> dustFinderList = new HashMap<>();
   private Map<BoxFinder, Long> blockedDustFinderList = new HashMap<>();
   private int dust;
   private int openLimit;
   private Date lastOpening;
   private Date lastCrafting;
   private Box boxToOpen;
   private int boxesToOpen;
   private Vault clickedVault;
   private boolean vaultEditor;
   private boolean boxesAvailableAlert;
   private boolean busyOpening;
   private boolean busyCrafting;

   public PlayerData(UUID playerId) {
      this.playerId = playerId;
      this.openLimit = 1;
   }

   public UUID getPlayerId() {
      return this.playerId;
   }

   public String getPlayerName() {
      return this.playerName;
   }

   public void setPlayerName(String playerName) {
      this.playerName = playerName;
   }

   public long getExpiryTime() {
      return this.expiryTime;
   }

   public void setExpiryTime(long expiryTime) {
      this.expiryTime = expiryTime;
   }

   public Map<Box, Integer> getBoxList() {
      return this.boxList;
   }

   public int getBoxes(Box box) {
      return this.boxList.getOrDefault(box, 0);
   }

   public void setBoxes(Box box, int value) {
      this.boxList.put(box, Math.max(0, value));
   }

   public int getAvailableBoxes(Box box) {
      return Math.max(0, getBoxes(box) - reservedBoxes.getOrDefault(box, 0));
   }

   public BoxReservation reserveBoxes(Box box, int count) {
      if (count < 0 || count > getAvailableBoxes(box)) return null;
      if (count > 0) reservedBoxes.merge(box, count, Integer::sum);
      return new BoxReservation(box, count);
   }

   public final class BoxReservation {
      private final Box box;
      private final boolean unlimited;
      private int remaining;

      private BoxReservation(Box box, int remaining) {
         this.box = box;
         this.unlimited = remaining == 0;
         this.remaining = remaining;
      }

      public boolean consumeOne() {
         if (unlimited) return true;
         if (remaining == 0 || getBoxes(box) == 0) return false;
         release(1);
         setBoxes(box, getBoxes(box) - 1);
         return true;
      }

      public void release() {
         if (remaining > 0) release(remaining);
      }

      private void release(int amount) {
         remaining -= amount;
         int total = reservedBoxes.get(box) - amount;
         if (total == 0) reservedBoxes.remove(box);
         else reservedBoxes.put(box, total);
      }
   }

   public int getBoxesAvailable() {
      int boxesAvailable = 0;

      for (Box box : BoxManager.getBoxList()) {
         boxesAvailable += this.getAvailableBoxes(box);
      }

      return boxesAvailable;
   }

   public Map<PlayerData.Statistic, Integer> getStatisticList() {
      return this.statisticList;
   }

   public int getStatistic(PlayerData.Statistic statistic) {
      return this.statisticList.getOrDefault(statistic, 0);
   }

   public void setStatistic(PlayerData.Statistic statistic, int value) {
      if (value < 0) {
         value = 0;
      }

      this.statisticList.put(statistic, value);
   }

   public List<LootHistory> getLootHistoryList() {
      return this.lootHistoryList;
   }

   public Map<BoxFinder, Double> getBoxFinderPlayTimeList() {
      return this.boxFinderPlayTimeList;
   }

   public double getBoxFinderPlayTime(BoxFinder boxFinder) {
      return this.boxFinderPlayTimeList.getOrDefault(boxFinder, 0.0);
   }

   public void setBoxFinderPlayTime(BoxFinder boxFinder, double value) {
      if (value < 0.0) {
         value = 0.0;
      }

      this.boxFinderPlayTimeList.put(boxFinder, value);
   }

   public Map<BoxFinder, Long> getBoxFinderPenaltyList() {
      return this.boxFinderPenaltyList;
   }

   public long getBoxFinderPenalty(BoxFinder boxFinder) {
      return this.boxFinderPenaltyList.getOrDefault(boxFinder, 0L);
   }

   public void setBoxFinderPenalty(BoxFinder boxFinder, long value) {
      if (value < 0L) {
         value = 0L;
      }

      this.boxFinderPenaltyList.put(boxFinder, value);
   }

   public Map<BoxFinder, Long> getDustFinderList() {
      return this.dustFinderList;
   }

   public int getDust() {
      return this.dust;
   }

   public void setDust(int value) {
      if (value < 0) {
         value = 0;
      }

      this.dust = value;
   }

   public int getOpenLimit() {
      return this.openLimit;
   }

   public void setOpenLimit(int openLimit) {
      this.openLimit = openLimit;
   }

   public Date getLastOpening() {
      return this.lastOpening;
   }

   public void setLastOpening(Date lastOpening) {
      this.lastOpening = lastOpening;
   }

   public Date getLastCrafting() {
      return this.lastCrafting;
   }

   public void setLastCrafting(Date lastCrafting) {
      this.lastCrafting = lastCrafting;
   }

   public Box getBoxToOpen() {
      return this.boxToOpen;
   }

   public void setBoxToOpen(Box box) {
      this.boxToOpen = box;
   }

   public int getBoxesToOpen() {
      return this.boxesToOpen;
   }

   public void setBoxesToOpen(int boxesToOpen) {
      if (boxesToOpen <= 0) {
         boxesToOpen = 1;
      }

      this.boxesToOpen = boxesToOpen;
   }

   public Vault getClickedVault() {
      return this.clickedVault;
   }

   public void setClickedVault(Vault vault) {
      this.clickedVault = vault;
   }

   public boolean isVaultEditor() {
      return this.vaultEditor;
   }

   public void setVaultEditor(boolean vaultEditor) {
      this.vaultEditor = vaultEditor;
   }

   public boolean isBoxesAvailableAlert() {
      return this.boxesAvailableAlert;
   }

   public void setBoxesAvailableAlert(boolean boxesAvailableAlert) {
      this.boxesAvailableAlert = boxesAvailableAlert;
   }

   public boolean isBusyOpening() {
      return this.busyOpening;
   }

   public void setBusyOpening(boolean busyOpening) {
      this.busyOpening = busyOpening;
   }

   public boolean isBusyCrafting() {
      return this.busyCrafting;
   }

   public void setBusyCrafting(boolean busyCrafting) {
      this.busyCrafting = busyCrafting;
   }

   public static enum Statistic {
      BOXES_OPENED,
      BOXES_CRAFTED,
      DUST_GAINED,
      TIME_SPENT;
   }
}
