package me.xericker.mysteryboxes;

import de.slikey.effectlib.EffectLib;
import de.slikey.effectlib.EffectManager;
import java.util.Random;
import java.util.logging.Level;
import me.xericker.mysteryboxes.commands.CommandCore;
import me.xericker.mysteryboxes.commands.CommandTabs;
import me.xericker.mysteryboxes.config.LegacyDefaults;
import me.xericker.mysteryboxes.config.instances.ConfigInstanceValues;
import me.xericker.mysteryboxes.config.managers.ConfigInstanceManager;
import me.xericker.mysteryboxes.core.boxes.manager.BoxManager;
import me.xericker.mysteryboxes.core.vaults.VaultManager;
import me.xericker.mysteryboxes.core.vaults.tasks.TaskVaultHolograms;
import me.xericker.mysteryboxes.core.vaults.tasks.TaskVaultParticles;
import me.xericker.mysteryboxes.events.EventEntityBlockForm;
import me.xericker.mysteryboxes.events.EventEntityDamage;
import me.xericker.mysteryboxes.events.EventEntityDamageByEntity;
import me.xericker.mysteryboxes.events.EventEntityExplode;
import me.xericker.mysteryboxes.events.EventEntityPickupItem;
import me.xericker.mysteryboxes.events.EventEntityTarget;
import me.xericker.mysteryboxes.events.EventItemMerge;
import me.xericker.mysteryboxes.events.EventOpeningUnload;
import me.xericker.mysteryboxes.events.EventPlayerArmorStandManipulate;
import me.xericker.mysteryboxes.events.EventPlayerInteract;
import me.xericker.mysteryboxes.events.EventPlayerInteractAtEntity;
import me.xericker.mysteryboxes.events.EventPlayerInteractEntity;
import me.xericker.mysteryboxes.events.EventPlayerJoin;
import me.xericker.mysteryboxes.events.EventPlayerQuit;
import me.xericker.mysteryboxes.menus.MenuData;
import me.xericker.mysteryboxes.menus.MenuDataManager;
import me.xericker.mysteryboxes.mysql.MySQLConnection;
import me.xericker.mysteryboxes.other.EntityHider;
import me.xericker.mysteryboxes.other.UpdateCheck;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerData;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataManager;
import me.xericker.mysteryboxes.playerdata.playerdata.PlayerDataTask;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
   private static Main plugin;
   private static Metrics metrics;
   private static UpdateCheck updateCheck;
   private static MySQLConnection mySQLConnection;
   private static String pluginPrefix;
   private static final int PLUGIN_ID = 12330;
   private static final int METRICS_ID = 6820;
   private static final long PLAYER_DATA_EXPIRY = 10L;
   private static EffectManager effectManager;
   private static EntityHider entityHider;
   private static TaskVaultHolograms taskVaultHolograms;
   private static TaskVaultParticles taskVaultParticles;

   private boolean startupStarted;

   @Override
   public void onEnable() {
      String version = Bukkit.getBukkitVersion();
      if (!ServerVersion.withinLegacyCeiling(version)) {
         getLogger().severe("Unsupported Bukkit version " + version + ". This build targets Minecraft up to " + ServerVersion.MAXIMUM + ".");
         Bukkit.getPluginManager().disablePlugin(this);
         return;
      }
      try {
         LegacyDefaults.migrate(getDataFolder().toPath(), getLogger());
         startupStarted = true;
         plugin = this;
         me.xericker.mysteryboxes.classic.ClassicSettings.load(this);
         metrics = new Metrics(this, 6820);
         pluginPrefix = "§8[§dMysteryBoxes§8]: §r";
         this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
         this.getLogger().log(Level.INFO, "| " + this.getDescription().getName() + " - Version: " + this.getDescription().getVersion());
         this.getLogger().log(Level.INFO, "| Enabling the plugin...");
         boolean pluginRegistered = this.registerPlugin();
         if (!pluginRegistered) {
            Bukkit.getPluginManager().disablePlugin(this);
            return;
         }

         this.getLogger().log(Level.INFO, "| The plugin has been");
         this.getLogger().log(Level.INFO, "| successfully enabled!");
         this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
      } catch (Exception var2) {
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         this.getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var2.printStackTrace();
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         Bukkit.getPluginManager().disablePlugin(this);
      }
   }

   @Override
   public void onDisable() {
      if (!startupStarted) return;
      startupStarted = false;
      try {
         this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
         this.getLogger().log(Level.INFO, "| " + this.getDescription().getName() + " - Version: " + this.getDescription().getVersion());
         this.getLogger().log(Level.INFO, "| Disabling the plugin...");
         me.xericker.mysteryboxes.classic.ClassicOpening.shutdown();
         me.xericker.mysteryboxes.classic.ClassicMenus.closeAll();
         boolean pluginUnregistered = this.unregisterPlugin();
         if (!pluginUnregistered) {
            return;
         }

         this.getLogger().log(Level.INFO, "| The plugin has been");
         this.getLogger().log(Level.INFO, "| successfully disabled!");
         this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
      } catch (Exception var2) {
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         this.getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var2.printStackTrace();
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
      }
   }

   private boolean registerPlugin() {
      try {
         updateCheck = new UpdateCheck(getPluginId());
         ConfigInstanceManager.registerInstances();
         boolean dependsRegistered = this.registerDepends();
         if (!dependsRegistered) {
            return false;
         } else {
            boolean commandsRegistered = this.registerCommands();
            if (!commandsRegistered) {
               this.getLogger().log(Level.INFO, "| An unexpected error has occurred!");
               this.getLogger().log(Level.INFO, "| The error occurred at: registerCommands();");
               this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
               return false;
            } else {
               boolean eventsRegistered = this.registerEvents();
               if (!eventsRegistered) {
                  this.getLogger().log(Level.INFO, "| An unexpected error has occurred!");
                  this.getLogger().log(Level.INFO, "| The error occurred at: registerEvents();");
                  this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
                  return false;
               } else {
                  BoxManager.registerBoxes();
                  VaultManager.registerVaults();
                  int hologramsRefreshRate = 20;
                  String hologramsRefreshRateString = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_HOLOGRAMS_REFRESH_RATE);
                  if (hologramsRefreshRateString != null) {
                     hologramsRefreshRate = Integer.parseInt(hologramsRefreshRateString);
                  }

                  boolean vaultParticles = true;
                  String vaultParticlesString = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_ENABLED);
                  if (vaultParticlesString != null) {
                     vaultParticles = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.VAULT_PARTICLES_ENABLED));
                  }

                  taskVaultHolograms = new TaskVaultHolograms();
                  taskVaultHolograms.runTaskTimer(getPlugin(), 0L, hologramsRefreshRate);

                  if (vaultParticles) {
                     taskVaultParticles = new TaskVaultParticles();
                  }

                  boolean mySQLEnabled = false;
                  String mySQLEnabledString = ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_ENABLED);
                  if (mySQLEnabledString != null) {
                     mySQLEnabled = Boolean.parseBoolean(ConfigInstanceValues.get(ConfigInstanceValues.ConfigValue.MYSQL_ENABLED));
                  }

                  if (mySQLEnabled) {
                     mySQLConnection = new MySQLConnection();
                     mySQLConnection.openConnection();
                  }

                  new PlayerDataTask().runTaskTimerAsynchronously(getPlugin(), 0L, 200L);
                  return true;
               }
            }
         }
      } catch (Exception var10) {
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         this.getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var10.printStackTrace();
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         return false;
      }
   }

   private boolean unregisterPlugin() {
      try {
         for (PlayerData playerData : PlayerDataManager.getPlayerDataList()) {
            PlayerDataManager.saveData(playerData, false);
         }

         for (MenuData menuData : MenuDataManager.getMenuDataList()) {
            if (Bukkit.getPlayer(menuData.getPlayerId()) != null) {
               Bukkit.getPlayer(menuData.getPlayerId()).closeInventory();
            }
         }

         for (World world : Bukkit.getWorlds()) {
            for (Entity entity : world.getEntities()) {
               if (entity.hasMetadata(getMetadataValue())) {
                  entity.remove();
               }
            }
         }

         return true;
      } catch (Exception var5) {
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         this.getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var5.printStackTrace();
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         return false;
      }
   }

   private boolean registerEvents() {
      try {
         PluginManager pluginManager = Bukkit.getPluginManager();
         pluginManager.registerEvents(new EventPlayerQuit(), this);
         pluginManager.registerEvents(new EventOpeningUnload(), this);
         pluginManager.registerEvents(new EventPlayerJoin(), this);
         pluginManager.registerEvents(new EventPlayerInteractEntity(), this);
         pluginManager.registerEvents(new EventPlayerInteractAtEntity(), this);
         pluginManager.registerEvents(new EventPlayerInteract(), this);
         pluginManager.registerEvents(new EventPlayerArmorStandManipulate(), this);
         pluginManager.registerEvents(new EventItemMerge(), this);
         pluginManager.registerEvents(new EventEntityTarget(), this);
         pluginManager.registerEvents(new EventEntityPickupItem(), this);
         pluginManager.registerEvents(new EventEntityExplode(), this);
         pluginManager.registerEvents(new EventEntityDamageByEntity(), this);
         pluginManager.registerEvents(new EventEntityDamage(), this);
         pluginManager.registerEvents(new EventEntityBlockForm(), this);
         pluginManager.registerEvents(new me.xericker.mysteryboxes.classic.ClassicMenus(), this);
         return true;
      } catch (Exception var2) {
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         this.getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var2.printStackTrace();
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         return false;
      }
   }

   private boolean registerCommands() {
      try {
         this.getCommand("mysteryboxes").setExecutor(new CommandCore());
         this.getCommand("mysteryboxes").setTabCompleter(new CommandTabs());
         return true;
      } catch (Exception var2) {
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         this.getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var2.printStackTrace();
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         return false;
      }
   }

   private boolean registerDepends() {
      try {
         Plugin effectLib = Bukkit.getPluginManager().getPlugin("EffectLib");
         if (effectLib != null && effectLib.isEnabled()) {
            effectManager = new EffectManager(EffectLib.instance());
            Plugin protocolLib = Bukkit.getPluginManager().getPlugin("ProtocolLib");
            if (protocolLib != null && protocolLib.isEnabled()) {
               entityHider = new EntityHider(getPlugin(), EntityHider.Policy.BLACKLIST);
               return true;
            } else {
               this.getLogger().log(Level.INFO, "| ProtocolLib not found! Please install it and restart the server.");
               this.getLogger().log(Level.INFO, "| Download: https://www.spigotmc.org/resources/protocollib.1997/");
               this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
               return false;
            }
         } else {
            this.getLogger().log(Level.INFO, "| EffectLib not found! Please install it and restart the server.");
            this.getLogger().log(Level.INFO, "| Download: https://dev.bukkit.org/projects/effectlib");
            this.getLogger().log(Level.INFO, "|--------------------------------------------------|");
            return false;
         }
      } catch (Exception var3) {
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         this.getLogger().log(Level.WARNING, "| An unexpected error has occurred!");
         var3.printStackTrace();
         this.getLogger().log(Level.WARNING, "|--------------------------------------------------|");
         return false;
      }
   }

   public static Main getPlugin() {
      return plugin;
   }

   public static Metrics getMetrics() {
      return metrics;
   }

   public static UpdateCheck getUpdateCheck() {
      return updateCheck;
   }

   public static MySQLConnection getMySQLConnection() {
      return mySQLConnection;
   }

   public static String getPluginPrefix() {
      return pluginPrefix;
   }

   public static int getPluginId() {
      return 12330;
   }

   public static long getPlayerDataExpiry() {
      return 10L;
   }

   public static EffectManager getEffectManager() {
      return effectManager;
   }

   public static EntityHider getEntityHider() {
      return entityHider;
   }

   public static Random getRandom() {
      return new Random();
   }

   public static String getMetadataValue() {
      return getPlugin().getDescription().getName();
   }

   public static FixedMetadataValue getFixedMetadataValue() {
      return new FixedMetadataValue(plugin, true);
   }
}
