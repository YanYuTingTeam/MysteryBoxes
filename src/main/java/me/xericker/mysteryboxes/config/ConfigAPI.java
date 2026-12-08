package me.xericker.mysteryboxes.config;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

public class ConfigAPI {
   private static List<ConfigAPI.Config> configs = new ArrayList<>();

   public static List<ConfigAPI.Config> getConfigs() {
      return configs;
   }

   public static ConfigAPI.Config getConfig(String configId) {
      for (ConfigAPI.Config config : configs) {
         if (config.getConfigId().equals(configId)) {
            return config;
         }
      }

      return null;
   }

   public static void registerConfig(String configId, String fileId, String directory, boolean copyDefaults, JavaPlugin javaPlugin) {
      try {
         File file = new File(directory, fileId);
         InputStream inputStream = javaPlugin.getResource(fileId);
         if (copyDefaults && !file.exists() && inputStream != null) {
            if (file.getParentFile() != null) {
               file.getParentFile().mkdirs();
            }

            copyConfig(inputStream, file);
         }

         ConfigAPI.Config config = new ConfigAPI.Config(configId, file);

         for (ConfigAPI.Config config2 : configs) {
            if (config2.equals(config)) {
               return;
            }
         }

         configs.add(config);
      } catch (Exception var10) {
         var10.printStackTrace();
      }
   }

   public static void unregisterConfig(String id) {
      configs.remove(getConfig(id));
   }

   public static void saveConfigs() {
      try {
         for (ConfigAPI.Config config : configs) {
            config.save();
         }
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   public static void saveConfig(String configId) {
      ConfigAPI.Config config = getConfig(configId);
      if (config != null) {
         try {
            config.save();
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }
   }

   public static void loadConfigs() {
      try {
         for (ConfigAPI.Config config : configs) {
            config.load();
         }
      } catch (Exception var2) {
         var2.printStackTrace();
      }
   }

   public static void loadConfig(String configId) {
      ConfigAPI.Config config = getConfig(configId);
      if (config != null) {
         try {
            config.load();
         } catch (Exception var3) {
            var3.printStackTrace();
         }
      }
   }

   private static void copyConfig(InputStream inputStream, File file) throws IOException {
      OutputStream outputStream = new FileOutputStream(file);
      byte[] buffer = new byte[1024];

      int length;
      while ((length = inputStream.read(buffer)) > 0) {
         outputStream.write(buffer, 0, length);
      }

      outputStream.close();
      inputStream.close();
   }

   public static void clearConfig(String configId) {
      ConfigAPI.Config config = getConfig(configId);
      if (config != null) {
         configs.remove(config);
         configs.add(new ConfigAPI.Config(config.getConfigId(), config.getFile()));
      }
   }

   public static class Config {
      private String configId;
      private File file;
      private FileConfiguration fileConfig;

      private Config(String configId, File file) {
         this.configId = configId;
         this.file = file;
         this.fileConfig = YamlConfiguration.loadConfiguration(file);
      }

      public String getConfigId() {
         return this.configId;
      }

      public File getFile() {
         return this.file;
      }

      public FileConfiguration getFileConfig() {
         return this.fileConfig;
      }

      public void save() {
         try {
            this.fileConfig.save(this.file);
         } catch (Exception var2) {
            var2.printStackTrace();
         }
      }

      public void load() {
         try {
            this.fileConfig.load(this.file);
         } catch (Exception var2) {
            var2.printStackTrace();
         }
      }

      public boolean equals(ConfigAPI.Config config) {
         return config.getConfigId().equals(this.configId);
      }
   }
}
