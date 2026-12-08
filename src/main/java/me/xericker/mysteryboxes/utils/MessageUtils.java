package me.xericker.mysteryboxes.utils;

import java.util.List;
import me.xericker.mysteryboxes.other.DefaultFontInfo;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.ChatColor;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

public class MessageUtils {
   public static void sendMessage(Player player, String message) {
      sendMessage(player, null, 0.0F, 0.0F, message);
   }

   public static void sendMessage(List<Player> players, String message) {
      for (Player player : players) {
         sendMessage(player, null, 0.0F, 0.0F, message);
      }
   }

   public static void sendMessage(List<Player> players, Sound sound, float volume, float pitch, String message) {
      for (Player player : players) {
         sendMessage(player, sound, volume, pitch, message);
      }
   }

   public static void sendMessage(Player player, Sound sound, float volume, float pitch, String message) {
      if (player.isOnline()) {
         player.sendMessage(message);
         if (sound != null) {
            player.playSound(player.getLocation(), sound, volume, pitch);
         }
      }
   }

   public static void sendActionBar(Player player, String message) {
      sendActionBar(player, null, 0.0F, 0.0F, message);
   }

   public static void sendActionBar(List<Player> players, String message) {
      for (Player player : players) {
         sendActionBar(player, null, 0.0F, 0.0F, message);
      }
   }

   public static void sendActionBar(List<Player> players, Sound sound, float volume, float pitch, String message) {
      for (Player player : players) {
         sendActionBar(player, sound, volume, pitch, message);
      }
   }

   public static void sendActionBar(Player player, Sound sound, float volume, float pitch, String message) {
      if (player.isOnline()) {
         player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(""));
         player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(message));
         if (sound != null) {
            player.playSound(player.getLocation(), sound, volume, pitch);
         }
      }
   }

   public static void sendTitle(Player player, int fadeIn, int stay, int fadeOut, String top, String bottom) {
      sendTitle(player, null, 0.0F, 0.0F, fadeIn, stay, fadeOut, top, bottom);
   }

   public static void sendTitle(List<Player> players, int fadeIn, int stay, int fadeOut, String top, String bottom) {
      for (Player player : players) {
         sendTitle(player, null, 0.0F, 0.0F, fadeIn, stay, fadeOut, top, bottom);
      }
   }

   public static void sendTitle(List<Player> players, Sound sound, float volume, float pitch, int fadeIn, int stay, int fadeOut, String top, String bottom) {
      for (Player player : players) {
         sendTitle(player, sound, volume, pitch, fadeIn, stay, fadeOut, top, bottom);
      }
   }

   public static void sendTitle(Player player, Sound sound, float volume, float pitch, int fadeIn, int stay, int fadeOut, String top, String bottom) {
      if (player.isOnline()) {
         player.sendTitle(top, bottom, fadeIn, stay, fadeOut);
         if (sound != null) {
            player.playSound(player.getLocation(), sound, volume, pitch);
         }
      }
   }

   public static String getChatSeparator() {
      return getChatSeparator(null, null);
   }

   public static String getChatSeparator(ChatColor chatColor) {
      return getChatSeparator(chatColor, chatColor);
   }

   public static String getChatSeparator(ChatColor chatColor1, ChatColor chatColor2) {
      StringBuilder lines = new StringBuilder();

      for (int i = 0; i < 26; i++) {
         ChatColor chatColor = null;
         if (chatColor1 != null && chatColor2 != null) {
            chatColor = i % 2 == 0 ? chatColor1 : chatColor2;
         }

         lines.append(chatColor == null ? "--" : chatColor + "--");
         if (i == 25) {
            lines.append(chatColor == null ? "-" : chatColor + "-");
         }
      }

      return lines.toString();
   }

   public static String getCenteredMessage(String message) {
      if (message != null && !message.equals("")) {
         String var10 = ChatColor.translateAlternateColorCodes('&', message);
         int centerPx = 154;
         int stringPx = 0;
         boolean bold = false;
         boolean previousCode = false;

         for (char c : var10.toCharArray()) {
            if (c == 167) {
               previousCode = true;
            } else if (previousCode) {
               previousCode = false;
               bold = c == 'l' || c == 'L';
            } else {
               DefaultFontInfo defaultFontInfo = DefaultFontInfo.getDefaultFontInfo(c);
               stringPx += bold ? defaultFontInfo.getBoldLength() : defaultFontInfo.getLength();
               stringPx++;
            }
         }

         int halvedSize = stringPx / 2;
         int spaceLength = DefaultFontInfo.SPACE.getLength() + 1;
         int toCompensate = centerPx - halvedSize;
         int compensated = 0;

         StringBuilder stringBuilder;
         for (stringBuilder = new StringBuilder(); compensated < toCompensate; compensated += spaceLength) {
            stringBuilder.append(" ");
         }

         return stringBuilder + var10;
      } else {
         return message;
      }
   }
}
