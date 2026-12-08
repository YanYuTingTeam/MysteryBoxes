package me.xericker.mysteryboxes.core.boxes.utils;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
import me.xericker.mysteryboxes.core.craftings.CraftTryResults;
import me.xericker.mysteryboxes.core.openings.OpenTryResults;
import me.xericker.mysteryboxes.other.CustomHead;
import me.xericker.mysteryboxes.utils.ItemStackUtils;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class BoxIconUtils {
   public static List<String> getBoxDescription(Box box, Player player) {
      return PlaceholderUtils.translate(player, box, new ArrayList<>(box.getBoxSettings().boxDescription));
   }

   public static ItemStack getOpenBoxIcon(Player player, Box box, boolean applyItemMeta, OpenTryResults.OpenTryResult openTryResult) {
      Material material = box.getIconSettings().iconType;
      int amount = box.getIconSettings().iconAmount;
      byte data = box.getIconSettings().iconData;
      boolean glow = box.getIconSettings().iconGlow;
      ItemStack boxIcon = ItemStackUtils.getItemStack(material, amount, data, true, null, null);
      if (box.getIconSettings().customHead) {
         boxIcon = CustomHead.headFromBase64(box.getIconSettings().customHeadValue);
      }

      if (glow) {
         boxIcon.addUnsafeEnchantment(Enchantment.SILK_TOUCH, 1);
      }

      if (!applyItemMeta) {
         return boxIcon;
      } else {
         List<String> lore;
         String name;
         if (openTryResult != null) {
            name = box.getIconSettings().iconName;
            name = OpenTryResults.translateTryResult(box, openTryResult, name);
            name = PlaceholderUtils.translate(player, box, name);
            lore = getOpenBoxIconLore(box, openTryResult, player);
         } else {
            name = box.getBoxSettings().boxName;
            name = PlaceholderUtils.translate(player, box, name);
            lore = getBoxDescription(box, player);
         }

         ItemStackUtils.setItemStackName(boxIcon, name);
         ItemStackUtils.setItemStackLore(boxIcon, lore);
         return boxIcon;
      }
   }

   public static List<String> getOpenBoxIconLore(Box box, OpenTryResults.OpenTryResult openTryResult, Player player) {
      List<String> lore = new ArrayList<>();

      for (String string : box.getIconSettings().iconLore) {
         if (string.contains("{BOX_DESCRIPTION}")) {
            string = string.replace("{BOX_DESCRIPTION}", "");
            List<String> translatedLore = new ArrayList<>();

            for (String string2 : getBoxDescription(box, player)) {
               translatedLore.add(string + string2);
            }

            lore.addAll(translatedLore);
         } else {
            string = string.replace("{TRY_RESULT}", OpenTryResults.translateTryResult(box, openTryResult, string));
            lore.add(string);
         }
      }

      return PlaceholderUtils.translate(player, box, lore);
   }

   public static ItemStack getCraftBoxIcon(Player player, Box box, boolean applyItemMeta, CraftTryResults.CraftTryResult craftTryResult) {
      Material material = box.getIconSettings().iconType;
      int amount = box.getIconSettings().iconAmount;
      byte data = box.getIconSettings().iconData;
      boolean glow = box.getIconSettings().iconGlow;
      ItemStack boxIcon = ItemStackUtils.getItemStack(material, amount, data, true, null, null);
      if (box.getIconSettings().customHead) {
         boxIcon = CustomHead.headFromBase64(box.getIconSettings().customHeadValue);
      }

      if (glow) {
         boxIcon.addUnsafeEnchantment(Enchantment.SILK_TOUCH, 1);
      }

      if (!applyItemMeta) {
         return boxIcon;
      } else {
         List<String> lore;
         String name;
         if (craftTryResult != null) {
            name = box.getIconSettings().iconName;
            name = CraftTryResults.translateTryResult(box, craftTryResult, name);
            name = PlaceholderUtils.translate(player, box, name);
            lore = getCraftBoxIconLore(box, craftTryResult, player);
         } else {
            name = box.getBoxSettings().boxName;
            name = PlaceholderUtils.translate(player, box, name);
            lore = getBoxDescription(box, player);
         }

         ItemStackUtils.setItemStackName(boxIcon, name);
         ItemStackUtils.setItemStackLore(boxIcon, lore);
         return boxIcon;
      }
   }

   public static List<String> getCraftBoxIconLore(Box box, CraftTryResults.CraftTryResult craftTryResult, Player player) {
      List<String> lore = new ArrayList<>();

      for (String string : box.getIconSettings().iconLore) {
         if (string.contains("{BOX_DESCRIPTION}")) {
            string = string.replace("{BOX_DESCRIPTION}", "");
            List<String> translatedLore = new ArrayList<>();

            for (String string2 : getBoxDescription(box, player)) {
               translatedLore.add(string + string2);
            }

            lore.addAll(translatedLore);
         } else {
            string = string.replace("{TRY_RESULT}", CraftTryResults.translateTryResult(box, craftTryResult, string));
            lore.add(string);
         }
      }

      return PlaceholderUtils.translate(player, box, lore);
   }
}
