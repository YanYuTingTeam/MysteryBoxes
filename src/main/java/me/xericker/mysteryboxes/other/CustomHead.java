package me.xericker.mysteryboxes.other;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Base64;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public class CustomHead {
   @Deprecated
   public static ItemStack headFromName(String playerName) {
      ItemStack item = getPlayerSkullItem();
      return headFromName(item, playerName);
   }

   @Deprecated
   public static ItemStack headFromName(ItemStack itemStack, String playerName) {
      notNull(itemStack, "item");
      notNull(playerName, "name");
      return Bukkit.getUnsafe().modifyItemStack(itemStack, "{SkullOwner:\"" + playerName + "\"}");
   }

   public static ItemStack headFromPlayerId(UUID playerId) {
      ItemStack item = getPlayerSkullItem();
      return headFromPlayerId(item, playerId);
   }

   public static ItemStack headFromPlayerId(ItemStack itemStack, UUID playerId) {
      notNull(itemStack, "item");
      notNull(playerId, "id");
      SkullMeta meta = (SkullMeta)itemStack.getItemMeta();
      meta.setOwningPlayer(Bukkit.getOfflinePlayer(playerId));
      itemStack.setItemMeta(meta);
      return itemStack;
   }

   public static ItemStack headFromUrl(String url) {
      ItemStack item = getPlayerSkullItem();
      return headFromUrl(item, url);
   }

   public static ItemStack headFromUrl(ItemStack itemStack, String url) {
      notNull(itemStack, "item");
      notNull(url, "url");
      return headFromBase64(itemStack, urlToBase64(url));
   }

   public static ItemStack headFromBase64(String base64) {
      ItemStack item = getPlayerSkullItem();
      return headFromBase64(item, base64);
   }

   public static ItemStack headFromBase64(ItemStack itemStack, String base64) {
      notNull(itemStack, "item");
      notNull(base64, "base64");
      UUID hashAsId = new UUID(base64.hashCode(), base64.hashCode());
      return Bukkit.getUnsafe().modifyItemStack(itemStack, "{SkullOwner:{Id:\"" + hashAsId + "\",Properties:{textures:[{Value:\"" + base64 + "\"}]}}}");
   }

   private static void notNull(Object object, String name) {
      if (object == null) {
         throw new NullPointerException(name + " is null!");
      }
   }

   private static ItemStack getPlayerSkullItem() {
      return new ItemStack(Material.SKULL_ITEM, 1, (short)3);
   }

   private static String urlToBase64(String url) {
      URI actualUrl;
      try {
         actualUrl = new URI(url);
      } catch (URISyntaxException var3) {
         throw new RuntimeException(var3);
      }

      String toEncode = "{\"textures\":{\"SKIN\":{\"url\":\"" + actualUrl.toString() + "\"}}}";
      return Base64.getEncoder().encodeToString(toEncode.getBytes());
   }
}
