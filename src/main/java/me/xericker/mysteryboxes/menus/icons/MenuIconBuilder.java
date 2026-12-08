package me.xericker.mysteryboxes.menus.icons;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.other.CustomHead;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import me.xericker.mysteryboxes.utils.PluginUtils;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class MenuIconBuilder {
   private Inventory inventory;
   private Player player;
   private FileConfiguration fileConfig;
   private String iconID;
   private boolean enabled;
   private boolean animated;
   private int iconSlot;
   private String permission;
   private List<MenuIcon> menuIcons;
   private int animationIndex;

   public MenuIconBuilder(Inventory inventory, Player player, FileConfiguration fileConfig, String iconID) {
      this.inventory = inventory;
      this.player = player;
      this.fileConfig = fileConfig;
      this.iconID = iconID;
      this.register();
   }

   private void register() {
      String path = "icon-settings." + this.iconID + ".";
      this.enabled = Boolean.parseBoolean(this.fileConfig.getString(path + ".enabled"));
      this.animated = Boolean.parseBoolean(this.fileConfig.getString(path + ".animated"));
      this.iconSlot = Integer.parseInt(this.fileConfig.getString(path + ".icon-slot"));
      this.permission = this.fileConfig.getString("icon-settings." + this.iconID + ".permission");
      this.menuIcons = new ArrayList<>();
      if (this.animated) {
         ConfigurationSection configSection = this.fileConfig.getConfigurationSection(path + ".icon-builder");
         if (configSection == null) {
            return;
         }

         for (String animationID : configSection.getKeys(false)) {
            if (!PluginUtils.isInteger(animationID)) {
               return;
            }

            MenuIcon menuIcon = new MenuIcon(this.fileConfig, this.iconID, Integer.parseInt(animationID));
            this.menuIcons.add(menuIcon);
         }
      } else {
         MenuIcon menuIcon = new MenuIcon(this.fileConfig, this.iconID, 0);
         this.menuIcons.add(menuIcon);
      }
   }

   public void build() {
      String unlockIcons = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.PERMISSION_UNLOCK_ICONS);
      if (this.player.hasPermission(unlockIcons) || this.player.hasPermission(this.permission)) {
         MenuIcon menuIcon = this.menuIcons.get(0);
         if (this.animated) {
            menuIcon = this.menuIcons.get(this.animationIndex);
            this.animationIndex++;
            if (this.animationIndex == this.menuIcons.size()) {
               this.animationIndex = 0;
            }
         }

         String name = PlaceholderUtils.translate(this.player, menuIcon.getIconName());
         List<String> lore = new ArrayList<>();

         for (String string : menuIcon.getIconLore()) {
            string = PlaceholderUtils.translate(this.player, string);
            lore.add(string);
         }

         ItemStack itemStack;
         if (menuIcon.isPlayerHead()) {
            String playerHeadOwner = PlaceholderUtils.translate(this.player, menuIcon.getPlayerHeadOwner());
            itemStack = ItemStackUtils.getPlayerHead(playerHeadOwner, 1, false, name, lore);
         } else if (menuIcon.isCustomHead()) {
            itemStack = CustomHead.headFromBase64(menuIcon.getCustomHeadValue());
            ItemStackUtils.setItemStackName(itemStack, name);
            ItemStackUtils.setItemStackLore(itemStack, lore);
         } else {
            itemStack = ItemStackUtils.getItemStack(menuIcon.getIconType(), 1, menuIcon.getIconData(), false, name, lore);
         }

         this.inventory.setItem(this.getIconSlot(), itemStack);
      }
   }

   public List<MenuIcon> getMenuIcons() {
      return this.menuIcons;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public boolean isAnimated() {
      return this.animated;
   }

   public int getIconSlot() {
      return this.iconSlot;
   }
}
