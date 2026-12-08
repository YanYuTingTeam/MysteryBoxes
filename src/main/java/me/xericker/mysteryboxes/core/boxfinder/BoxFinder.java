package me.xericker.mysteryboxes.core.boxfinder;

import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.core.boxes.manager.data.SoundObject;
import org.bukkit.configuration.file.FileConfiguration;

public class BoxFinder {
   private FileConfiguration configFile;
   private String boxFinderId;
   private String boxId;
   private long pointsThreshold;
   private int skipPointsChance;
   private int halfPointsChance;
   private int doublePointsChance;
   private boolean resetPointsOnQuit;
   private long pointsPenalty;
   private int skipPointsPenaltyChance;
   private int halfPointsPenaltyChance;
   private int doublePointsPenaltyChance;
   private boolean findTitleEnabled;
   private String findTitleTop;
   private String findTitleBottom;
   private boolean findSoundsEnabled;
   private List<SoundObject> findSounds;

   public BoxFinder(String boxFinderId, FileConfiguration configFile) {
      if (!boxFinderId.isEmpty()) {
         this.boxFinderId = boxFinderId;
         this.configFile = configFile;
         this.boxId = configFile.getString("general-settings.box-id");
         this.pointsThreshold = configFile.getLong("playtime-points-settings.points-threshold");
         this.skipPointsChance = configFile.getInt("playtime-points-settings.skip-points-chance");
         this.halfPointsChance = configFile.getInt("playtime-points-settings.half-points-chance");
         this.doublePointsChance = configFile.getInt("playtime-points-settings.double-points-chance");
         this.resetPointsOnQuit = configFile.getBoolean("playtime-points-settings.reset-points-on-quit");
         this.pointsPenalty = configFile.getLong("points-penalty-settings.points-penalty");
         this.skipPointsPenaltyChance = configFile.getInt("points-penalty-settings.skip-points-penalty-chance");
         this.halfPointsPenaltyChance = configFile.getInt("points-penalty-settings.half-points-penalty-chance");
         this.doublePointsPenaltyChance = configFile.getInt("points-penalty-settings.double-points-penalty-chance");
         this.findTitleEnabled = configFile.getBoolean("title-settings.find-title-enabled");
         this.findTitleTop = ConfigUtils.getInstanceValue(configFile, "title-settings.find-title-top");
         this.findTitleBottom = ConfigUtils.getInstanceValue(configFile, "title-settings.find-title-bottom");
      }
   }

   public FileConfiguration getConfigFile() {
      return this.configFile;
   }

   public String getBoxFinderId() {
      return this.boxFinderId;
   }

   public String getBoxId() {
      return this.boxId;
   }

   public long getPointsThreshold() {
      return this.pointsThreshold;
   }

   public int getSkipPointsChance() {
      return this.skipPointsChance;
   }

   public int getHalfPointsChance() {
      return this.halfPointsChance;
   }

   public int getDoublePointsChance() {
      return this.doublePointsChance;
   }

   public boolean isResetPointsOnQuit() {
      return this.resetPointsOnQuit;
   }

   public long getPointsPenalty() {
      return this.pointsPenalty;
   }

   public int getSkipPointsPenaltyChance() {
      return this.skipPointsPenaltyChance;
   }

   public int getHalfPointsPenaltyChance() {
      return this.halfPointsPenaltyChance;
   }

   public int getDoublePointsPenaltyChance() {
      return this.doublePointsPenaltyChance;
   }

   public boolean isFindTitleEnabled() {
      return this.findTitleEnabled;
   }

   public String getFindTitleTop() {
      return this.findTitleTop;
   }

   public String getFindTitleBottom() {
      return this.findTitleBottom;
   }

   public boolean isFindSoundsEnabled() {
      return this.findSoundsEnabled;
   }

   public List<SoundObject> getFindSounds() {
      return this.findSounds;
   }
}
