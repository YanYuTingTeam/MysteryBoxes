package me.xericker.mysteryboxes.core.boxes.utils;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.core.PlaceholderUtils;
import me.xericker.mysteryboxes.core.boxes.manager.Box;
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

   public static ItemStack baseIcon(Box box) {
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

      return boxIcon;
   }

   public static ItemStack menuIcon(Player player, Box box) {
      ItemStack icon = baseIcon(box);
      ItemStackUtils.setItemStackName(icon, PlaceholderUtils.translate(player, box, box.getIconSettings().iconName));
      ItemStackUtils.setItemStackLore(icon, iconLore(box, player));
      return icon;
   }

   public static ItemStack descriptionIcon(Player player, Box box) {
      ItemStack icon = baseIcon(box);
      ItemStackUtils.setItemStackName(icon, PlaceholderUtils.translate(player, box, box.getBoxSettings().boxName));
      ItemStackUtils.setItemStackLore(icon, getBoxDescription(box, player));
      return icon;
   }

   private static List<String> iconLore(Box box, Player player) {
      List<String> lore = new ArrayList<>();
      for (String line : box.getIconSettings().iconLore) {
         if (line.contains("{BOX_DESCRIPTION}")) {
            String prefix = line.replace("{BOX_DESCRIPTION}", "");
            for (String description : getBoxDescription(box, player)) lore.add(prefix + description);
         } else {
            lore.add(line);
         }
      }
      return PlaceholderUtils.translate(player, box, lore);
   }
}
