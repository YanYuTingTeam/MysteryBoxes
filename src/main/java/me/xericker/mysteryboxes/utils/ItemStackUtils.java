package me.xericker.mysteryboxes.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.other.CustomHead;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.LeatherArmorMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.scheduler.BukkitRunnable;

public class ItemStackUtils {
   public static ItemStack getItemStack(Material material, int amount, boolean hideAttributes) {
      return getItemStack(material, amount, (byte)0, hideAttributes, null, null);
   }

   public static ItemStack getItemStack(Material material, int amount, boolean hideAttributes, String name) {
      return getItemStack(material, amount, (byte)0, hideAttributes, name, null);
   }

   public static ItemStack getItemStack(Material material, int amount, boolean hideAttributes, String name, List<String> lore) {
      return getItemStack(material, amount, (byte)0, hideAttributes, name, lore);
   }

   public static ItemStack getItemStack(Material material, int amount, byte data, boolean hideAttributes) {
      return getItemStack(material, amount, data, hideAttributes, null, null);
   }

   public static ItemStack getItemStack(Material material, int amount, byte data, boolean hideAttributes, String name) {
      return getItemStack(material, amount, data, hideAttributes, name, null);
   }

   public static ItemStack getItemStack(Material material, int amount, byte data, boolean hideAttributes, String name, List<String> lore) {
      ItemStack itemStack = new ItemStack(material, amount, data);
      ItemMeta itemMeta = itemStack.getItemMeta();
      if (name != null) {
         itemMeta.setDisplayName(name);
      }

      if (lore != null) {
         itemMeta.setLore(lore);
      }

      itemStack.setItemMeta(itemMeta);
      if (hideAttributes) {
         hideItemStackAttributes(itemStack);
      }

      return itemStack;
   }

   public static ItemStack getPlayerHead(String playerName, int amount, boolean hideAttributes) {
      return getPlayerHead(playerName, amount, hideAttributes, null, null);
   }

   public static ItemStack getPlayerHead(String playerName, int amount, boolean hideAttributes, String name) {
      return getPlayerHead(playerName, amount, hideAttributes, name, null);
   }

   public static ItemStack getPlayerHead(String playerName, int amount, boolean hideAttributes, String name, List<String> lore) {
      ItemStack itemStack = getItemStack(Material.SKULL_ITEM, amount, (byte)3, hideAttributes, name, lore);
      SkullMeta skullMeta = (SkullMeta)itemStack.getItemMeta();
      skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(playerName));
      itemStack.setItemMeta(skullMeta);
      return itemStack;
   }

   public static ItemStack getPlayerHead(UUID playerId, int amount, boolean hideAttributes) {
      return getPlayerHead(playerId, amount, hideAttributes, null, null);
   }

   public static ItemStack getPlayerHead(UUID playerId, int amount, boolean hideAttributes, String name) {
      return getPlayerHead(playerId, amount, hideAttributes, name, null);
   }

   public static ItemStack getPlayerHead(UUID playerId, int amount, boolean hideAttributes, String name, List<String> lore) {
      ItemStack itemStack = getItemStack(Material.SKULL_ITEM, amount, (byte)3, hideAttributes, name, lore);
      SkullMeta skullMeta = (SkullMeta)itemStack.getItemMeta();
      skullMeta.setOwningPlayer(Bukkit.getOfflinePlayer(playerId));
      itemStack.setItemMeta(skullMeta);
      return itemStack;
   }

   public static ItemStack getCustomHead(String skinValue) {
      return getCustomHead(skinValue, 1, false, null, null);
   }

   public static ItemStack getCustomHead(String skinValue, int amount, boolean hideAttributes) {
      return getCustomHead(skinValue, amount, hideAttributes, null, null);
   }

   public static ItemStack getCustomHead(String skinValue, int amount, boolean hideAttributes, String name) {
      return getCustomHead(skinValue, amount, hideAttributes, name, null);
   }

   public static ItemStack getCustomHead(String skinValue, int amount, boolean hideAttributes, String name, List<String> lore) {
      ItemStack itemStack = skinValue.isEmpty() ? new ItemStack(Material.SKULL_ITEM, 1, (short)3) : CustomHead.headFromBase64(skinValue);
      itemStack.setAmount(amount);
      ItemMeta meta = itemStack.getItemMeta();
      if (name != null) meta.setDisplayName(name);
      if (lore != null) meta.setLore(lore);
      if (hideAttributes) meta.addItemFlags(ItemFlag.values());
      itemStack.setItemMeta(meta);
      return itemStack;
   }

   public static ItemStack getArmor(Material material, int r, int g, int b, int amount, boolean hideAttributes) {
      return getArmor(material, Color.fromBGR(r, g, b), amount, hideAttributes, null, null);
   }

   public static ItemStack getArmor(Material material, int r, int g, int b, int amount, boolean hideAttributes, String name) {
      return getArmor(material, Color.fromBGR(r, g, b), amount, hideAttributes, name, null);
   }

   public static ItemStack getArmor(Material material, int r, int g, int b, int amount, boolean hideAttributes, String name, List<String> lore) {
      return getArmor(material, Color.fromBGR(r, g, b), amount, hideAttributes, name, lore);
   }

   public static ItemStack getArmor(Material material, Color color, int amount, boolean hideAttributes) {
      return getArmor(material, color, amount, hideAttributes, null, null);
   }

   public static ItemStack getArmor(Material material, Color color, int amount, boolean hideAttributes, String name) {
      return getArmor(material, color, amount, hideAttributes, name, null);
   }

   public static ItemStack getArmor(Material material, Color color, int amount, boolean hideAttributes, String name, List<String> lore) {
      ItemStack itemStack = getItemStack(material, amount, hideAttributes, name, lore);
      LeatherArmorMeta leatherArmorMeta = (LeatherArmorMeta)itemStack.getItemMeta();
      leatherArmorMeta.setColor(color);
      itemStack.setItemMeta(leatherArmorMeta);
      return itemStack;
   }

   public static ItemStack setItemStackName(ItemStack itemStack, String name) {
      ItemMeta itemMeta = itemStack.getItemMeta();
      itemMeta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
      itemStack.setItemMeta(itemMeta);
      return itemStack;
   }

   public static ItemStack setItemStackLore(ItemStack itemStack, List<String> lore) {
      List<String> strings = new ArrayList<>();

      for (String string : lore) {
         strings.add(ChatColor.translateAlternateColorCodes('&', string));
      }

      ItemMeta itemMeta = itemStack.getItemMeta();
      itemMeta.setLore(strings);
      itemStack.setItemMeta(itemMeta);
      return itemStack;
   }

   public static void hideItemStackAttributes(ItemStack itemStack) {
      ItemMeta itemMeta = itemStack.getItemMeta();

      for (ItemFlag itemFlag : ItemFlag.values()) {
         itemMeta.addItemFlags(new ItemFlag[]{itemFlag});
      }

      itemStack.setItemMeta(itemMeta);
   }

   public static Item dropItem(Location location, ItemStack itemStack, int duration) {
      final Item item = location.getWorld().dropItem(location, itemStack);
      (new BukkitRunnable() {
         public void run() {
            item.remove();
         }
      }).runTaskLater(Main.getPlugin(), duration);
      return item;
   }

   public static boolean isArmor(Material material) {
      Material[] materials = new Material[]{
         Material.LEATHER_HELMET,
         Material.LEATHER_CHESTPLATE,
         Material.LEATHER_LEGGINGS,
         Material.LEATHER_BOOTS,
         Material.CHAINMAIL_HELMET,
         Material.CHAINMAIL_CHESTPLATE,
         Material.CHAINMAIL_LEGGINGS,
         Material.CHAINMAIL_BOOTS,
         Material.IRON_HELMET,
         Material.IRON_CHESTPLATE,
         Material.IRON_LEGGINGS,
         Material.IRON_BOOTS,
         Material.GOLD_HELMET,
         Material.GOLD_CHESTPLATE,
         Material.GOLD_LEGGINGS,
         Material.GOLD_BOOTS,
         Material.DIAMOND_HELMET,
         Material.DIAMOND_CHESTPLATE,
         Material.DIAMOND_LEGGINGS,
         Material.DIAMOND_BOOTS
      };
      return Arrays.asList(materials).contains(material);
   }

   public static boolean isHelmet(Material material) {
      Material[] materials = new Material[]{
         Material.LEATHER_HELMET, Material.CHAINMAIL_HELMET, Material.IRON_HELMET, Material.GOLD_HELMET, Material.DIAMOND_HELMET
      };
      return Arrays.asList(materials).contains(material);
   }

   public static boolean isChestplate(Material material) {
      Material[] materials = new Material[]{
         Material.LEATHER_CHESTPLATE, Material.CHAINMAIL_CHESTPLATE, Material.IRON_CHESTPLATE, Material.GOLD_CHESTPLATE, Material.DIAMOND_CHESTPLATE
      };
      return Arrays.asList(materials).contains(material);
   }

   public static boolean isLeggings(Material material) {
      Material[] materials = new Material[]{
         Material.LEATHER_LEGGINGS, Material.CHAINMAIL_LEGGINGS, Material.IRON_LEGGINGS, Material.GOLD_LEGGINGS, Material.DIAMOND_LEGGINGS
      };
      return Arrays.asList(materials).contains(material);
   }

   public static boolean isBoots(Material material) {
      Material[] materials = new Material[]{
         Material.LEATHER_BOOTS, Material.CHAINMAIL_BOOTS, Material.IRON_BOOTS, Material.GOLD_BOOTS, Material.DIAMOND_BOOTS
      };
      return Arrays.asList(materials).contains(material);
   }
}
