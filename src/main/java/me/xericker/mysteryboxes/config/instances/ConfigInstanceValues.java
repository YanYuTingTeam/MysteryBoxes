package me.xericker.mysteryboxes.config.instances;

import java.util.ArrayList;
import java.util.List;
import me.xericker.mysteryboxes.config.ConfigUtils;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;

public class ConfigInstanceValues {
   private static final ConfigInstanceManager.ConfigInstance CONFIG_FILE = ConfigInstanceManager.ConfigInstance.CONFIG;

   public static ConfigInstanceManager.ConfigInstance getConfigFile() {
      return CONFIG_FILE;
   }

   public static String getCategory(ConfigInstanceValues.ConfigValue configValue) {
      return configValue.category;
   }

   public static String getPath(ConfigInstanceValues.ConfigValue configValue) {
      return configValue.path;
   }

   public static String get(ConfigInstanceValues.ConfigValue configValue) {
      try {
         FileConfiguration configFile = ConfigInstanceManager.getInstance(getConfigFile());
         String value = configFile.getString(getCategory(configValue) + "." + getPath(configValue));
         if (value != null) {
            value = ChatColor.translateAlternateColorCodes('&', value);
         }

         return value;
      } catch (NullPointerException var3) {
         ConfigUtils.reportInstancePath(getPath(configValue));
         return null;
      }
   }

   public static List<String> getList(ConfigInstanceValues.ConfigValue configValue) {
      try {
         FileConfiguration configFile = ConfigInstanceManager.getInstance(getConfigFile());
         List<String> values = new ArrayList<>();

         for (String value : configFile.getStringList(getCategory(configValue) + "." + getPath(configValue))) {
            if (value != null) {
               value = ChatColor.translateAlternateColorCodes('&', value);
            }

            values.add(value);
         }

         return values;
      } catch (NullPointerException var5) {
         ConfigUtils.reportInstancePath(getPath(configValue));
         return null;
      }
   }

   public static enum ConfigValue {
      DEFAULT_CONFIG_GENERATE_COMMON_BOX("default-config-settings", "generate-common-box"),
      DEFAULT_CONFIG_GENERATE_RARE_BOX("default-config-settings", "generate-rare-box"),
      DEFAULT_CONFIG_GENERATE_EPIC_BOX("default-config-settings", "generate-epic-box"),
      DEFAULT_CONFIG_GENERATE_CRAFTED_BOX("default-config-settings", "generate-crafted-box"),
      DEFAULT_CONFIG_GENERATE_EXAMPLE_PRIZE("default-config-settings", "generate-example-prize"),
      DEFAULT_CONFIG_GENERATE_EXAMPLE_BOX_FINDER("default-config-settings", "generate-example-box-finder"),
      DEFAULT_CONFIG_GENERATE_EXAMPLE_DUST_FINDER("default-config-settings", "generate-example-dust-finder"),
      UNLOCK_PERMISSIONS("unlock-settings", "unlock-permissions"),
      UNLOCK_BOXES("unlock-settings", "unlock-boxes"),
      UNLOCK_DUST("unlock-settings", "unlock-dust"),
      PERMISSION_UNLOCK_MENUS("permission-settings", "unlock-menus"),
      PERMISSION_UNLOCK_ICONS("permission-settings", "unlock-icons"),
      PERMISSION_UNLOCK_OPENINGS("permission-settings", "unlock-openings"),
      PERMISSION_UNLOCK_CRAFTINGS("permission-settings", "unlock-craftings"),
      MYSQL_ENABLED("mysql-settings", "enabled"),
      MYSQL_HOST("mysql-settings", "credentials.host"),
      MYSQL_PORT("mysql-settings", "credentials.port"),
      MYSQL_NAME("mysql-settings", "credentials.name"),
      MYSQL_USER("mysql-settings", "credentials.user"),
      MYSQL_PASS("mysql-settings", "credentials.pass"),
      MYSQL_VARIABLES("mysql-settings", "credentials.variables"),
      VAULT_OPEN_PERMISSION("vault-settings", "open-permission"),
      VAULT_BOXES_ALERT_ENABLED("vault-settings", "boxes-alert.enabled"),
      VAULT_BOXES_ALERT_BOXES_REQUIRED("vault-settings", "boxes-alert.boxes-required"),
      VAULT_BOXES_ALERT_MESSAGE("vault-settings", "boxes-alert.message"),
      VAULT_HOLOGRAMS_ENABLED("vault-holograms-settings", "enabled"),
      VAULT_HOLOGRAMS_REFRESH_RATE("vault-holograms-settings", "refresh-rate"),
      VAULT_HOLOGRAMS_RENDER_DISTANCE("vault-holograms-settings", "render-distance"),
      VAULT_HOLOGRAMS_LINE_BOXES_PLACEHOLDER("vault-holograms-settings", "hologram-lines.boxes-placeholder"),
      VAULT_HOLOGRAMS_LINE_DUST_PLACEHOLDER("vault-holograms-settings", "hologram-lines.dust-placeholder"),
      VAULT_HOLOGRAMS_LINES_MYSTERY_VAULT("vault-holograms-settings", "hologram-lines.mystery-vault"),
      VAULT_HOLOGRAMS_X_OFFSET("vault-holograms-settings", "block-offsets.x"),
      VAULT_HOLOGRAMS_Y_OFFSET("vault-holograms-settings", "block-offsets.y"),
      VAULT_HOLOGRAMS_Z_OFFSET("vault-holograms-settings", "block-offsets.z"),
      VAULT_PARTICLES_ENABLED("vault-particles-settings", "enabled"),
      VAULT_PARTICLES_CIRCLE_SIZE("vault-particles-settings", "circle-size"),
      VAULT_PARTICLES_PARTICLE_TYPE("vault-particles-settings", "particle-type"),
      VAULT_PARTICLES_PARTICLE_X_OFFSET("vault-particles-settings", "particle-offsets.x"),
      VAULT_PARTICLES_PARTICLE_Y_OFFSET("vault-particles-settings", "particle-offsets.y"),
      VAULT_PARTICLES_PARTICLE_Z_OFFSET("vault-particles-settings", "particle-offsets.z"),
      VAULT_PARTICLES_BLOCK_X_OFFSET("vault-particles-settings", "block-offsets.x"),
      VAULT_PARTICLES_BLOCK_Y_OFFSET("vault-particles-settings", "block-offsets.y"),
      VAULT_PARTICLES_BLOCK_Z_OFFSET("vault-particles-settings", "block-offsets.z");

      private String category;
      private String path;

      private ConfigValue(String category, String path) {
         this.category = category;
         this.path = path;
      }
   }
}
