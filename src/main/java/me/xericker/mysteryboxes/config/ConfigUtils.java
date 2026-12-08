package me.xericker.mysteryboxes.config;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import me.xericker.mysteryboxes.Main;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigUtils {
   public static String getInstanceValue(String path) {
      return ChatColor.translateAlternateColorCodes('&', ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.LANGUAGE).getString(path));
   }

   public static String getInstanceValue(FileConfiguration fileConfig, String path) {
      return ChatColor.translateAlternateColorCodes('&', fileConfig.getString(path));
   }

   public static List<String> getInstanceValueList(String path) {
      List<String> strings = new ArrayList<>();

      for (String string : ConfigInstanceManager.getInstance(ConfigInstanceManager.ConfigInstance.LANGUAGE).getStringList(path)) {
         strings.add(ChatColor.translateAlternateColorCodes('&', string));
      }

      return strings;
   }

   public static List<String> getInstanceValueList(FileConfiguration fileConfig, String path) {
      List<String> strings = new ArrayList<>();

      for (String string : fileConfig.getStringList(path)) {
         strings.add(ChatColor.translateAlternateColorCodes('&', string));
      }

      return strings;
   }

   public static void reportInstancePath(String path) {
      Bukkit.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
      Bukkit.getLogger()
         .log(Level.WARNING, "| " + Main.getPlugin().getDescription().getName() + " - Version: " + Main.getPlugin().getDescription().getVersion());
      Bukkit.getLogger().log(Level.WARNING, "| ");
      Bukkit.getLogger().log(Level.WARNING, "| An expected error occurred while");
      Bukkit.getLogger().log(Level.WARNING, "| gathering info from a config file.");
      Bukkit.getLogger().log(Level.WARNING, "| ");
      Bukkit.getLogger().log(Level.WARNING, "| Path: " + path);
      Bukkit.getLogger().log(Level.WARNING, "| Plugin Version: " + Main.getPlugin().getDescription().getVersion());
      Bukkit.getLogger().log(Level.WARNING, "| Server Version: " + Bukkit.getBukkitVersion());
      Bukkit.getLogger().log(Level.WARNING, "| ");
      Bukkit.getLogger().log(Level.WARNING, "| Please send this message");
      Bukkit.getLogger().log(Level.WARNING, "| to the plugin's developer.");
      Bukkit.getLogger().log(Level.WARNING, "| ");
      Bukkit.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
   }
}
