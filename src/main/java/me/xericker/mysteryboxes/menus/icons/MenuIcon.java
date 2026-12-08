package me.xericker.mysteryboxes.menus.icons;

import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

public class MenuIcon {
   private boolean enabled;
   private String viewPermission;
   private String iconName;
   private List<String> iconLore;
   private Material iconType;
   private byte iconData;
   private boolean playerHead;
   private String playerHeadOwner;
   private boolean customHead;
   private String customHeadValue;

   public MenuIcon(FileConfiguration fileConfig, String iconID, int index) {
      String path = "icon-settings." + iconID + ".icon-builder." + index + ".";
      if (index <= 0) {
         path = "icon-settings." + iconID + ".icon-builder.";
      }

      this.iconName = ConfigUtils.getInstanceValue(fileConfig, path + "icon-name");
      this.iconLore = ConfigUtils.getInstanceValueList(fileConfig, path + "icon-lore");
      this.iconType = Material.matchMaterial(fileConfig.getString(path + "icon-type"));
      this.iconData = (byte)fileConfig.getInt(path + "icon-data");
      this.playerHead = fileConfig.getBoolean(path + "player-head");
      this.playerHeadOwner = ConfigUtils.getInstanceValue(fileConfig, path + "player-head-owner");
      this.customHead = fileConfig.getBoolean(path + "custom-head");
      this.customHeadValue = ConfigUtils.getInstanceValue(fileConfig, path + "custom-head-value");
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setEnabled(boolean enabled) {
      this.enabled = enabled;
   }

   public String getViewPermission() {
      return this.viewPermission;
   }

   public void setViewPermission(String viewPermission) {
      this.viewPermission = viewPermission;
   }

   public String getIconName() {
      return this.iconName;
   }

   public void setIconName(String iconName) {
      this.iconName = iconName;
   }

   public List<String> getIconLore() {
      return this.iconLore;
   }

   public void setIconLore(List<String> iconLore) {
      this.iconLore = iconLore;
   }

   public Material getIconType() {
      return this.iconType;
   }

   public void setIconType(Material iconType) {
      this.iconType = iconType;
   }

   public byte getIconData() {
      return this.iconData;
   }

   public void setIconData(byte iconData) {
      this.iconData = iconData;
   }

   public boolean isPlayerHead() {
      return this.playerHead;
   }

   public void setPlayerHead(boolean playerHead) {
      this.playerHead = playerHead;
   }

   public String getPlayerHeadOwner() {
      return this.playerHeadOwner;
   }

   public void setPlayerHeadOwner(String playerHeadOwner) {
      this.playerHeadOwner = playerHeadOwner;
   }

   public boolean isCustomHead() {
      return this.customHead;
   }

   public void setCustomHead(boolean customHead) {
      this.customHead = customHead;
   }

   public String getCustomHeadValue() {
      return this.customHeadValue;
   }

   public void setCustomHeadValue(String customHeadValue) {
      this.customHeadValue = customHeadValue;
   }
}
