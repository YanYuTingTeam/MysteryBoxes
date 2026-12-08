package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class LanguageInstanceValues {
   private static final ConfigInstanceManager.ConfigInstance CONFIG_FILE = ConfigInstanceManager.ConfigInstance.LANGUAGE;

   public static ConfigInstanceManager.ConfigInstance getConfigFile() {
      return CONFIG_FILE;
   }

   public static String getCategory(LanguageInstanceValues.LanguageValue languageValue) {
      return languageValue.category;
   }

   public static String getPath(LanguageInstanceValues.LanguageValue languageValue) {
      return languageValue.path;
   }

   public static String get(LanguageInstanceValues.LanguageValue languageValue) {
      try {
         FileConfiguration configFile = ConfigInstanceManager.getInstance(getConfigFile());
         String value = configFile.getString(getCategory(languageValue) + "." + getPath(languageValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(languageValue));
         return null;
      }
   }

   public static List<String> getList(LanguageInstanceValues.LanguageValue languageValue) {
      try {
         FileConfiguration configFile = ConfigInstanceManager.getInstance(getConfigFile());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(languageValue) + "." + getPath(languageValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(languageValue));
         return null;
      }
   }

   public static enum LanguageValue {
      PLUGIN_RELATED_INVALID_ARGUMENTS("plugin-related", "invalid-arguments"),
      PLUGIN_RELATED_INVALID_PERMISSION("plugin-related", "invalid-permission"),
      PLUGIN_RELATED_INVALID_SENDER("plugin-related", "invalid-sender"),
      PLUGIN_RELATED_PLAYER_NOT_FOUND("plugin-related", "player-not-found"),
      PLUGIN_RELATED_PLAYERS_NOT_FOUND("plugin-related", "players-not-found"),
      VAULT_RELATED_VAULT_BUSY("vault-related", "vault-busy"),
      BOX_RELATED_BOX_SET("box-related.edit", "set"),
      BOX_RELATED_BOX_ADD("box-related.edit", "add"),
      BOX_RELATED_BOX_REMOVE("box-related.edit", "remove"),
      BOX_RELATED_BOX_ALL_SET("box-related.edit-all", "set"),
      BOX_RELATED_BOX_ALL_ADD("box-related.edit-all", "add"),
      BOX_RELATED_BOX_ALL_REMOVE("box-related.edit-all", "remove"),
      BOX_RELATED_BOX_RANDOM_ADD("box-related.random-edit", "add"),
      BOX_RELATED_BOX_ALL_RANDOM_ADD("box-related.random-edit-all", "add"),
      BOX_RELATED_PLAYER_DURING_OPENING("box-related.opening", "player-during-opening"),
      BOX_RELATED_CONSOLE_DURING_OPENING("box-related.opening", "console-during-opening"),
      BOX_RELATED_PLAYER_CANNOT_OPEN("box-related.opening", "player-cannot-open-box"),
      BOX_RELATED_CONSOLE_CANNOT_OPEN("box-related.opening", "console-cannot-open-box"),
      BOX_RELATED_PLAYER_DURING_CRAFTING("box-related.crafting", "player-during-crafting"),
      BOX_RELATED_CONSOLE_DURING_CRAFTING("box-related.crafting", "console-during-crafting"),
      BOX_RELATED_PLAYER_CANNOT_CRAFT("box-related.crafting", "player-cannot-craft"),
      BOX_RELATED_PLAYER_NOT_ENOUGH_DUST("box-related.crafting", "player-not-enough-dust"),
      BOX_RELATED_PLAYER_CRAFTED("box-related.crafting", "player-crafted"),
      BOX_RELATED_PLAYER_NOT_ENOUGH_BOXES("box-related.not-enough-boxes", "player-not-enough-boxes"),
      BOX_RELATED_CONSOLE_NOT_ENOUGH_BOXES("box-related.not-enough-boxes", "console-not-enough-boxes"),
      BOX_RELATED_PLAYER_NO_BOXES("box-related.not-enough-boxes", "player-no-boxes"),
      BOX_RELATED_CONSOLE_NO_BOXES("box-related.not-enough-boxes", "console-no-boxes"),
      BOX_RELATED_OPEN_LIMIT_UPGRADE("box-related.open-limit", "upgrade"),
      BOX_RELATED_OPEN_LIMIT_NOT_ENOUGH_DUST("box-related.open-limit", "not-enough-dust"),
      BOX_RELATED_INVALID_BOX_ID("box-related.invalid-arguments", "invalid-box-id"),
      BOX_RELATED_INVALID_LOOT_ID("box-related.invalid-arguments", "invalid-loot-id"),
      BOX_RELATED_PLAYER_NO_PERMISSION("box-related.other", "player-no-permission"),
      BOX_RELATED_NO_BOXES_REGISTERED("box-related.other", "no-boxes-registered"),
      DUST_RELATED_DUST_SET("dust-related.edit", "set"),
      DUST_RELATED_DUST_ADD("dust-related.edit", "add"),
      DUST_RELATED_DUST_REMOVE("dust-related.edit", "remove"),
      DUST_RELATED_DUST_ALL_SET("dust-related.edit-all", "set"),
      DUST_RELATED_DUST_ALL_ADD("dust-related.edit-all", "add"),
      DUST_RELATED_DUST_ALL_REMOVE("dust-related.edit-all", "emove");

      private String category;
      private String path;

      private LanguageValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
